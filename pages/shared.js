/* shared.js – task cells, task details page, escalation / completion / override dialogs and
   the Assignments page. Used by Super Admin, Staff Manager and Floor Supervisor portals. */
const Shared = (function () {
  const { esc, badge, pageHeader, panel, kpis } = UI;

  /* ---------- scoping ---------- */
  const scoped = list => list.filter(x => Auth.inScope(x.floor));
  const tasks = () => scoped(store.tasks);
  const open = t => Engine.OPEN.includes(t.status);
  const emp = id => store.employees.find(e => e.id === id);

  /* ---------- table cells ---------- */
  const loc = t => (t.room ? 'Room ' + t.room : 'Floor ' + t.floor + ' store');
  const dueCell = t => {
    const d = Engine.deadline(t);
    return `<span class="${d === 'Overdue' ? 'txt-danger' : ''}">${esc(String(t.due).slice(11, 16) || UI.fmtDate(t.due))}</span> ${t.status === 'Completed' ? '' : badge(d)}`;
  };
  const statusCell = t => badge(t.status) + (Engine.isAlert(t) ? ' ' + badge('Alert') : '');
  const assigneeCell = t => (t.assignedTo
    ? `${esc(t.assignedTo)}${t.score != null ? ` <span class="muted">· ${t.score}</span>` : ''}${t.assignType === 'Override' ? ' ' + badge('Override') : ''}`
    : `<span class="muted">${t.status === 'Waiting' ? 'Waiting for staff' : '—'}</span>`);
  const idCell = t => `<a href="#/task-details?id=${esc(t.id)}" class="${Engine.isOverdue(t) ? 'txt-danger' : ''}"><b>${esc(t.id)}</b></a>`;
  const taskColumns = extra => [
    { key: 'id', label: 'Task ID', render: idCell }, { key: 'name', label: 'Task' }, { key: 'room', label: 'Location', render: loc, sortValue: t => t.room || t.floor * 100 },
    { key: 'priority', label: 'Priority', render: t => badge(t.priority), sortValue: t => Engine.PRIORITIES.indexOf(t.priority) },
    { key: 'assignedTo', label: 'Assigned To (score)', render: assigneeCell }, { key: 'status', label: 'Status', render: statusCell },
    { key: 'due', label: 'Deadline', render: dueCell }
  ].concat(extra || []);
  const taskFilters = () => [
    { key: 'status', label: 'Status', options: ['Waiting', 'Assigned', 'In Progress', 'Completed'], all: 'All Status' },
    { key: 'priority', label: 'Priority', options: Engine.PRIORITIES, all: 'All Priorities' },
    { key: 'deadline', label: 'Deadline', options: ['Overdue', 'Due Soon', 'On Track', 'Completed'], all: 'Any Deadline', match: (t, v) => Engine.deadline(t) === v }
  ];

  /* ---------- mode / weights ---------- */
  const weightsHtml = key => {
    const W = Engine.MODES[key].weights;
    return `<div class="weights">${Engine.PARAMS.map(p => `<div class="w-row"><span>${esc(p.label)}</span><div class="bar-track"><div class="bar-fill" style="width:${W[p.key] * 2.5}%"></div></div><b>${W[p.key]}%</b></div>`).join('')}</div>`;
  };

  /* ---------- dialogs ---------- */
  function escalateDialog(t, done) {
    const higher = Engine.PRIORITIES.slice(Engine.PRIORITIES.indexOf(t.priority));
    Modal.form({
      title: 'Escalate ' + t.id, submitText: 'Escalate & Re-run Engine',
      intro: UI.alert(`The engine re-runs for <b>${esc(t.name)}</b> (${loc(t)}) and <b>excludes ${esc(t.assignedTo || 'previous staff')}</b>. ${t.excluded && t.excluded.length ? 'Already excluded: ' + t.excluded.map(id => esc((emp(id) || {}).name || id)).join(', ') + '.' : ''}`, 'info'),
      initial: { issue: Engine.isOverdue(t) ? 'Overdue' : '', priority: t.priority },
      fields: [
        { name: 'issue', label: 'Issue Type', type: 'select', options: ['Overdue', 'Delay', 'Staff Unavailable', 'Quality Issue', 'Guest Complaint'] },
        { name: 'priority', label: 'Priority', type: 'select', options: higher, hint: 'Raise the priority if the room is now more urgent' },
        { name: 'reason', label: 'Reason', type: 'textarea', rule: 'desc', full: true }
      ],
      onSubmit: v => {
        const { res } = Engine.escalate(t, { issue: v.issue, reason: v.reason, priority: v.priority, by: Auth.session().name });
        store.save();
        if (res.ok) Toast.success(`${t.id} re-assigned to ${res.staff.name} (score ${res.score})`);
        else Toast.warning(`${t.id} is waiting – ${res.reason}`);
        done && done();
      }
    });
  }
  function startTask(t, done) { Engine.start(t); store.save(); Toast.success(`${t.id} marked In Progress for ${t.assignedTo}`); done && done(); }
  function completeDialog(t, done) {
    Modal.form({
      title: 'Complete ' + t.id, submitText: 'Mark Completed', cols: 1,
      intro: `<p class="muted" style="margin-top:0">Marking on behalf of <b>${esc(t.assignedTo)}</b>. Completing frees the staff member and re-runs the waiting queue.</p>`,
      fields: [{ name: 'remarks', label: 'Completion Remarks', type: 'textarea', optional: true, placeholder: 'Optional remarks' }],
      onSubmit: v => {
        const before = store.tasks.filter(x => x.status === 'Waiting').length;
        Engine.complete(t, v.remarks); store.save();
        const picked = before - store.tasks.filter(x => x.status === 'Waiting').length;
        Toast.success(`${t.id} completed${picked > 0 ? ` – ${picked} waiting task(s) auto-assigned` : ''}`);
        done && done();
      }
    });
  }
  function overrideDialog(t, done) {
    const skills = (store.taskTemplates.find(x => x.id === t.templateId) || {}).skills || [];
    const opts = store.employees.filter(e => e.status === 'Active' && e.attendance === 'Present' && e.id !== t.staffId).map(e => {
      const s = Engine.staffState(e), sk = skills.some(k => e.primarySkills.includes(k) || e.secondarySkills.includes(k));
      return { value: e.id, label: `${e.name} – ${e.designation}${sk ? '' : ' (no skill match)'} · ${s.live} · ${s.pending} pending` };
    });
    Modal.form({
      title: 'Emergency Manual Override – ' + t.id, submitText: 'Override Assignment', cols: 1,
      intro: UI.alert('Use only in an emergency. The engine is bypassed and this action is logged in the task history with your name and reason.', 'warning'),
      fields: [
        { name: 'staff', label: 'Assign To', type: 'select', options: opts },
        { name: 'reason', label: 'Emergency Reason', type: 'textarea', rule: 'desc' }
      ],
      onSubmit: v => { const e = emp(v.staff); Engine.override(t, e, v.reason, Auth.session().name); store.save(); Toast.success(`${t.id} assigned to ${e.name} by override`); done && done(); }
    });
  }

  /* ---------- Task details (drill-down) ---------- */
  Nav.register('task-details', 'Task Details', ['superadmin', 'staffmanager', 'floorsupervisor'], (el, p) => {
    const t = store.tasks.find(x => x.id === p.id);
    const role = Auth.role(), back = role === 'floorsupervisor' ? 'tasks' : 'assignments';
    if (!t || !Auth.inScope(t.floor)) { el.innerHTML = pageHeader('Task Details', '', UI.go('Back', back)) + UI.alert('Task not found on your floors.', 'warning'); return; }
    const render = () => Nav.render();
    const btns = [];
    if (role === 'floorsupervisor') {
      if (t.status === 'Assigned') btns.push('<button class="btn btn-primary" data-x="start">Mark Started</button>');
      if (t.status === 'In Progress') btns.push('<button class="btn btn-primary" data-x="complete">Mark Completed</button>');
      if (open(t)) btns.push('<button class="btn btn-danger-outline" data-x="escalate">Escalate</button>');
    }
    if (role === 'staffmanager' && open(t)) btns.push('<button class="btn btn-danger-outline" data-x="override">Emergency Override</button>');
    const tpl = store.taskTemplates.find(x => x.id === t.templateId) || {};
    el.innerHTML = pageHeader(`${t.id} · ${t.name}`, t.description, UI.go('Back', back)) +
      (Engine.isOverdue(t) ? UI.alert(`<b>Overdue</b> – deadline was ${esc(t.due)}. ${role === 'floorsupervisor' ? 'Escalate to re-run the engine without the current staff.' : ''}`, 'error') : '') +
      (t.status === 'Waiting' ? UI.alert(`<b>Waiting for staff</b> – ${esc(t.waitingReason || 'no eligible staff')}. Waiting ${Engine.waitMins(t)} min; it is assigned automatically as soon as someone eligible is free.`, 'warning') : '') +
      '<div class="grid-2"><div>' +
      panel('Task Information', UI.kv({
        Status: statusCell(t), Location: esc(loc(t)) + ` (Floor ${t.floor})`, Priority: badge(t.priority), 'Room Priority Score': Engine.roomPriority(t),
        Category: esc(t.category), 'Required Skills': UI.chips(tpl.skills), Duration: Engine.durationOf(t) + ' min', Source: esc(t.source) + (t.sourceRef ? ' · ' + esc(t.sourceRef) : ''),
        Created: esc(t.created), Deadline: dueCell(t), 'Assigned To': assigneeCell(t), 'Assignment Type': esc(t.assignType || '—'), Escalations: t.escalations || 0
      }) + (btns.length ? `<div class="task-actions">${btns.join('')}</div>` : '')) +
      '</div><div>' +
      panel('Why this staff? – Engine Score Breakdown', Engine.breakdownHtml(t)) +
      panel('History', `<ul class="timeline">${(t.history || []).slice().reverse().map(h => `<li>${esc(h.text)}<small>${esc(h.time)}</small></li>`).join('')}</ul>`) +
      '</div></div>';
    el.querySelectorAll('[data-x]').forEach(b => b.onclick = () => ({ start: () => startTask(t, render), complete: () => completeDialog(t, render), escalate: () => escalateDialog(t, render), override: () => overrideDialog(t, render) })[b.dataset.x]());
  });

  /* ---------- Assignments page (Super Admin + Staff Manager) ---------- */
  Nav.register('assignments', 'Assignments', ['superadmin', 'staffmanager'], (el, p) => {
    const isSM = Auth.role() === 'staffmanager';
    const m = Engine.mode(), waiting = store.tasks.filter(t => t.status === 'Waiting').sort(Engine.queueOrder), alerts = waiting.filter(Engine.isAlert);
    const today = store.today(), autoToday = store.assignments.filter(a => a.time.startsWith(today));
    el.innerHTML = pageHeader('Assignments', 'Every task is assigned automatically by the engine. Choose the assignment mode and watch the results.') +
      kpis([{ label: 'Assignment Mode', value: Engine.MODES[m].short, icon: 'cpu', tone: 'gold' }, { label: 'Auto-Assigned Today', value: autoToday.length, icon: 'checkCircle', tone: 'success' },
        { label: 'Waiting Queue', value: waiting.length, icon: 'hourglass', tone: waiting.length ? 'warning' : '' }, { label: `Alerts (> ${store.config.alertMinutes} min)`, value: alerts.length, icon: 'alert', tone: alerts.length ? 'danger' : '' }]) +
      '<div class="grid-2"><div>' + panel('Assignment Mode', `<div id="modes">${Object.keys(Engine.MODES).map(k => `<label class="radio-card ${k === m ? 'selected' : ''}"><span class="rc-title"><input type="radio" name="mode" value="${k}"${k === m ? ' checked' : ''}> ${esc(Engine.MODES[k].label)}</span><p>${esc(Engine.MODES[k].desc)}</p><div class="info">${weightsHtml(k)}</div></label>`).join('')}</div>
        <p class="muted" style="margin:0">Weights are fixed for safety and shown read-only. Switching mode applies to every new assignment and the waiting queue.</p>`) +
      '</div><div>' + panel('Alert Setting', '<div id="alertForm"></div>') +
      panel('How the engine decides', `<div class="stat-line"><span>Eligibility</span><span class="muted">Active · Present · on shift · has skill · &lt; ${store.config.maxPending} open tasks · enough shift time</span></div>
        <div class="stat-line"><span>Re-runs when</span><span class="muted">New task · task completed · staff marked Present · shift starts · escalation</span></div>
        <div class="stat-line"><span>No skill match</span><span class="muted">Task waits in the queue (ordered by room priority, then age)</span></div>
        <div class="stat-line"><span>Escalation</span><span class="muted">Floor Supervisor re-runs the engine excluding previous staff</span></div>
        <div class="stat-line"><span>Manual override</span><span class="muted">Emergency only · Staff Manager · reason logged</span></div>`) + '</div></div>' +
      panel(`Waiting Queue${isSM ? ' & 15-min Alerts' : ''}`, '<div id="wq"></div>') +
      panel('Recent Auto-Assignments', '<div id="log"></div>');

    el.querySelector('#modes').addEventListener('change', e => {
      if (e.target.name !== 'mode' || e.target.value === Engine.mode()) return;
      store.config.assignmentMode = e.target.value;
      store.notify(`Assignment mode switched to ${Engine.MODES[e.target.value].label} by ${Auth.session().name}`, { roles: ['superadmin', 'staffmanager'] });
      const n = Engine.runQueue(); store.save();
      Toast.success(`${Engine.MODES[e.target.value].label} mode active${n ? ` – ${n} waiting task(s) assigned` : ''}`);
      Nav.render();
    });
    UI.form(el.querySelector('#alertForm'), {
      cols: 1, submitText: 'Save Setting', initial: { alertMinutes: store.config.alertMinutes },
      fields: [{ name: 'alertMinutes', label: 'Alert Staff Manager when a task is unassigned for (minutes)', type: 'number', min: 5, max: 120, validate: v => (+v < 5 || +v > 120 ? 'Enter 5 – 120 minutes' : '') }],
      onSubmit: v => { store.config.alertMinutes = +v.alertMinutes; store.tasks.forEach(t => { if (t.status === 'Waiting') t.alerted = false; }); Engine.checkAlerts(); store.save(); Toast.success('Alert setting saved'); Nav.render(); }
    });
    UI.dataTable(el.querySelector('#wq'), {
      rows: () => store.tasks.filter(t => t.status === 'Waiting').sort(Engine.queueOrder), pageSize: 6,
      filters: isSM ? [{ key: 'alert', label: 'Show', options: ['Alerts only'], all: 'All waiting', match: t => Engine.isAlert(t) }] : [],
      initialFilters: p.alerts ? { alert: 'Alerts only' } : {},
      columns: [{ key: 'id', label: 'Task ID', render: idCell }, { key: 'name', label: 'Task' }, { key: 'room', label: 'Location', render: loc }, { key: 'priority', label: 'Priority', render: t => badge(t.priority) },
        { key: 'waitingReason', label: 'Why Waiting', render: t => `<span class="muted">${esc(t.waitingReason)}</span>` },
        { key: 'waitingSince', label: 'Waiting', render: t => `<span class="${Engine.isAlert(t) ? 'txt-danger' : ''}">${Engine.waitMins(t)} min</span>${Engine.isAlert(t) ? ' ' + badge('Alert') : ''}`, sortValue: t => Engine.waitMins(t) }]
        .concat(isSM ? [{ label: 'Action', sort: false, render: t => UI.act('Emergency Override', 'ov', t.id, 'btn-danger-outline') }] : []),
      onAction: (a, id, t) => overrideDialog(t, () => Nav.render())
    });
    UI.dataTable(el.querySelector('#log'), {
      rows: () => store.assignments, pageSize: 8, search: { placeholder: 'Search task, staff', keys: ['taskId', 'task', 'employee', 'room'] },
      filters: [{ key: 'type', label: 'Type', options: ['Auto', 'Queue', 'Escalation', 'Override'], all: 'All Types' }, { key: 'mode', label: 'Mode', options: ['Skill', 'TAT'], all: 'Both Modes' }],
      columns: [{ key: 'time', label: 'Time', render: a => esc(a.time) }, { key: 'taskId', label: 'Task', render: a => `<a href="#/task-details?id=${esc(a.taskId)}">${esc(a.taskId)}</a> ${esc(a.task)}` }, { key: 'room', label: 'Location', render: a => (a.room ? 'Room ' + a.room : 'Floor ' + a.floor) },
        { key: 'employee', label: 'Assigned To' }, { key: 'score', label: 'Score', render: a => (a.score == null ? '—' : UI.scoreBar(a.score)) }, { key: 'type', label: 'Type', render: a => badge(a.type) }, { key: 'mode', label: 'Mode' }]
    });
  });

  return { scoped, tasks, open, loc, dueCell, statusCell, assigneeCell, idCell, taskColumns, taskFilters, weightsHtml, escalateDialog, startTask, completeDialog, overrideDialog };
})();
