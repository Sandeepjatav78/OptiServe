/* supervisor.js – Floor Supervisor (scoped to the supervisor's 1–2 floors): Dashboard, Tasks (monitoring +
   deadline + creation), Escalations, Staff (live, read-only), Room Inspection, Inventory (floor stock + requests).
   Staff never pick tasks and supervisors never pick staff – the engine assigns; supervisors mark Start / Complete. */
(function () {
  const { esc, badge, act, pageHeader, panel, kpis } = UI;
  const FS = ['floorsupervisor'];
  const myFloors = () => Auth.floors() || [];
  const T = () => Shared.tasks();
  const open = Shared.open;
  const myRooms = () => store.rooms.filter(r => Auth.inScope(r.floor));
  const fl = () => Auth.floorLabel(myFloors());
  const me = () => Auth.session().name;
  const staffHere = () => store.employees.filter(e => e.status === 'Active' && (myFloors().includes(e.homeFloor) || T().some(t => open(t) && t.staffId === e.id)));

  const actionsCell = t => {
    const b = [act('View', 'view', t.id)];
    if (t.status === 'Assigned') b.push(act('Start', 'start', t.id, 'btn-primary'));
    if (t.status === 'In Progress') b.push(act('Complete', 'complete', t.id, 'btn-primary'));
    if (open(t)) b.push(act('Escalate', 'escalate', t.id, Engine.isOverdue(t) ? 'btn-danger' : 'btn-danger-outline'));
    return `<div class="row" style="gap:6px;flex-wrap:nowrap">${b.join('')}</div>`;
  };
  const onTaskAction = (a, id, t) => {
    const again = () => Nav.render();
    if (a === 'view') return Nav.go('task-details', { id });
    if (a === 'start') return Shared.startTask(t, again);
    if (a === 'complete') return Shared.completeDialog(t, again);
    if (a === 'escalate') return Shared.escalateDialog(t, again);
  };

  /* ---------- Dashboard ---------- */
  Dashboards.floorsupervisor = el => {
    const t = T(), o = t.filter(open), overdue = o.filter(Engine.isOverdue), waiting = t.filter(x => x.status === 'Waiting');
    const st = staffHere().map(Engine.staffState);
    el.innerHTML = pageHeader('Floor Supervisor Dashboard', `${fl()} · tasks are auto-assigned – you monitor, mark progress and escalate`, UI.go('New Task', 'tasks', 'new=1', 'btn-primary')) +
      kpis([
        { label: 'Open Tasks', value: o.length, icon: 'clipboard', tone: 'info', go: 'tasks' }, { label: 'In Progress', value: t.filter(x => x.status === 'In Progress').length, icon: 'refresh', go: 'tasks' },
        { label: 'Overdue', value: overdue.length, icon: 'alarm', tone: overdue.length ? 'danger' : '', go: 'tasks', params: 'deadline=Overdue' },
        { label: 'Waiting for Staff', value: waiting.length, icon: 'hourglass', tone: waiting.length ? 'warning' : '', go: 'tasks', params: 'status=Waiting' },
        { label: 'Rooms to Inspect', value: myRooms().filter(r => r.status === 'Inspection Pending').length, icon: 'search', tone: 'gold', go: 'room-inspection' },
        { label: 'Staff Free Now', value: st.filter(s => s.live === 'Free').length, sub: st.filter(s => s.onShift && s.live !== 'Absent' && s.live !== 'On Leave').length + ' on shift', icon: 'users', tone: 'success', go: 'staff' }
      ]) +
      overdue.map(x => `<div class="threshold-alert"><span><b>Overdue:</b> ${esc(x.id)} ${esc(x.name)} (${esc(Shared.loc(x))}) – ${esc(x.assignedTo)} · due ${esc(x.due.slice(11))}</span><button class="btn btn-sm btn-danger" data-esc="${esc(x.id)}">Escalate</button></div>`).join('') +
      '<div class="grid-2"><div>' +
      panel('Needs Attention', `<table class="mini-table"><thead><tr><th>Task</th><th>Location</th><th>Status</th><th>Assigned</th></tr></thead><tbody>${o.slice().sort((a, b) => Engine.isOverdue(b) - Engine.isOverdue(a) || (b.status === 'Waiting') - (a.status === 'Waiting')).slice(0, 7).map(x => `<tr><td>${Shared.idCell(x)} ${esc(x.name)}</td><td>${esc(Shared.loc(x))}</td><td>${Shared.statusCell(x)}</td><td>${Shared.assigneeCell(x)}</td></tr>`).join('') || '<tr><td colspan="4" class="muted">All clear</td></tr>'}</tbody></table>`, UI.go('All tasks', 'tasks', '', 'btn-outline btn-sm')) +
      '</div><div>' +
      panel('Open Tasks by Floor', UI.bars(myFloors().map(f => ({ label: 'Floor ' + f, value: o.filter(x => x.floor === f).length })))) +
      panel('Quick Actions', `<div class="quick-actions">${UI.go('Tasks', 'tasks')}${UI.go('Escalations', 'escalations')}${UI.go('Room Inspection', 'room-inspection')}${UI.go('Inventory', 'floor-inventory')}</div>`) +
      '</div></div>';
    el.querySelectorAll('[data-esc]').forEach(b => b.onclick = () => Shared.escalateDialog(store.tasks.find(x => x.id === b.dataset.esc), () => Nav.render()));
  };

  /* ---------- Tasks: monitoring + deadline + creation ---------- */
  function newTask(done) {
    const tpls = store.taskTemplates.filter(x => x.category !== 'Inventory');
    Modal.form({
      title: 'New Task', submitText: 'Create & Auto-Assign',
      intro: `<p class="muted" style="margin-top:0">The engine picks the best staff member instantly using the ${Engine.MODES[Engine.mode()].label} mode. Rooms are limited to ${fl()}.</p>`,
      fields: [
        { name: 'templateId', label: 'Task Template', type: 'select', options: tpls.map(x => ({ value: x.id, label: `${x.name} · ${x.duration} min · ${x.skills.join('/')}` })) },
        { name: 'room', label: 'Room', type: 'select', options: myRooms().map(r => ({ value: r.number, label: `${r.number} · ${r.type} · ${r.status}` })) },
        { name: 'priority', label: 'Priority', type: 'select', options: Engine.PRIORITIES, hint: 'Defaults to the template priority' },
        { name: 'description', label: 'Instructions', type: 'textarea', optional: true }
      ],
      onChange: (n, v, f) => { if (n === 'templateId') { const tp = store.taskTemplates.find(x => x.id === v); if (tp) f.setValue('priority', tp.priority); } },
      onSubmit: v => {
        const { task, res } = Engine.create({ templateId: v.templateId, room: +v.room, priority: v.priority, source: 'Manual', by: me(), description: v.description || undefined });
        store.save();
        Modal.open({ title: res.ok ? `${task.id} assigned to ${res.staff.name}` : `${task.id} is waiting for staff`, body:
          (res.ok ? UI.alert(`<b>${esc(task.name)}</b> for room ${task.room} was auto-assigned to <b>${esc(res.staff.name)}</b> with score <b>${res.score}</b>.`, 'success') + Engine.breakdownHtml(task)
            : UI.alert(`No eligible staff right now – ${esc(res.reason)}. The task is in the waiting queue and will be assigned automatically.`, 'warning')) +
          `<div class="form-actions mt">${UI.go('Open Task', 'task-details', 'id=' + task.id, 'btn-primary')}</div>`, onClose: done });
      }
    });
  }
  Nav.register('tasks', 'Tasks', FS, (el, p) => {
    const t = T();
    el.innerHTML = pageHeader('Tasks', `All tasks on ${fl()} – live status, deadlines and engine assignment`, '<button class="btn btn-primary" id="new">' + Icon.svg('plus', 16) + 'New Task</button>') +
      kpis([{ label: 'Waiting', value: t.filter(x => x.status === 'Waiting').length, icon: 'hourglass', tone: 'warning' }, { label: 'Assigned', value: t.filter(x => x.status === 'Assigned').length, icon: 'user', tone: 'info' },
        { label: 'In Progress', value: t.filter(x => x.status === 'In Progress').length, icon: 'refresh' }, { label: 'Overdue', value: t.filter(Engine.isOverdue).length, icon: 'alarm', tone: 'danger' }, { label: 'Completed', value: t.filter(x => x.status === 'Completed').length, icon: 'checkCircle', tone: 'success' }]) +
      '<div id="tbl"></div>';
    el.querySelector('#new').onclick = () => newTask(() => Nav.render());
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => T().slice().sort((a, b) => Engine.isOverdue(b) - Engine.isOverdue(a) || open(b) - open(a) || String(b.created).localeCompare(String(a.created))), pageSize: 10,
      search: { placeholder: 'Search task, room, staff', keys: ['id', 'name', 'room', 'assignedTo'] },
      filters: Shared.taskFilters().concat(myFloors().length > 1 ? [{ key: 'floor', label: 'Floor', options: myFloors().map(String), all: 'Both Floors' }] : []),
      initialFilters: { status: p.status || '', deadline: p.deadline || '' },
      columns: Shared.taskColumns([{ label: 'Actions', sort: false, render: actionsCell }]),
      onAction: onTaskAction
    });
    if (p.new) newTask(() => Nav.go('tasks'));
  });

  /* ---------- Escalations (task + priority) ---------- */
  Nav.register('escalations', 'Escalations', FS, el => {
    const E = () => Shared.scoped(store.escalations);
    const cand = () => T().filter(open).sort((a, b) => Engine.isOverdue(b) - Engine.isOverdue(a) || Engine.queueOrder(a, b));
    el.innerHTML = pageHeader('Escalations', 'Escalate a delayed or overdue task – the engine re-runs and excludes the previous staff. Raise priority if the room became urgent.') +
      UI.flow(['Task Delayed / Overdue', 'Escalate', 'Engine Re-run (previous staff excluded)', 'New Staff Assigned'], 1) +
      kpis([{ label: 'Overdue Now', value: cand().filter(Engine.isOverdue).length, icon: 'alarm', tone: 'danger' }, { label: 'Escalations', value: E().length, icon: 'alertCircle' },
        { label: 'Re-assigned', value: E().filter(x => x.result === 'Re-assigned').length, icon: 'repeat', tone: 'success' }, { label: 'Went to Waiting', value: E().filter(x => x.result === 'Waiting').length, icon: 'hourglass', tone: 'warning' }]) +
      panel('Open Tasks – escalate if needed', '<div id="cand"></div>') + panel('Escalation History', '<div id="hist"></div>');
    UI.dataTable(el.querySelector('#cand'), {
      rows: cand, pageSize: 6, search: { placeholder: 'Search task, room', keys: ['id', 'name', 'room', 'assignedTo'] },
      filters: [{ key: 'deadline', label: 'Deadline', options: ['Overdue', 'Due Soon', 'On Track'], all: 'Any', match: (t, v) => Engine.deadline(t) === v }],
      columns: Shared.taskColumns([{ key: 'escalations', label: 'Times Escalated' }, { label: 'Action', sort: false, render: t => act('Escalate', 'escalate', t.id, Engine.isOverdue(t) ? 'btn-danger' : 'btn-danger-outline') }]),
      onAction: onTaskAction
    });
    UI.dataTable(el.querySelector('#hist'), {
      rows: E, pageSize: 6, search: { placeholder: 'Search', keys: ['id', 'taskId', 'from', 'to'] }, filters: [{ key: 'issue', label: 'Issue', options: ['Overdue', 'Delay', 'Staff Unavailable', 'Quality Issue', 'Guest Complaint'], all: 'All Issues' }],
      columns: [{ key: 'id', label: 'ID' }, { key: 'taskId', label: 'Task', render: x => `<a href="#/task-details?id=${esc(x.taskId)}">${esc(x.taskId)}</a> ${esc(x.task)}` }, { key: 'room', label: 'Location', render: x => (x.room ? 'Room ' + x.room : 'Floor ' + x.floor) },
        { key: 'issue', label: 'Issue' }, { key: 'priority', label: 'Priority', render: x => badge(x.priority) }, { key: 'from', label: 'From' }, { key: 'to', label: 'To (score)', render: x => esc(x.to) + (x.score != null ? ` <span class="muted">· ${x.score}</span>` : '') },
        { key: 'result', label: 'Result', render: x => badge(x.result) }, { key: 'date', label: 'Time' }]
    });
  });

  /* ---------- Staff (live, read-only) ---------- */
  Nav.register('staff', 'Staff', FS, el => {
    const rows = () => staffHere().map(e => { const s = Engine.staffState(e); return Object.assign({ _s: s, live: s.live, onFloor: T().filter(t => open(t) && t.staffId === e.id).length }, e); });
    const R = rows();
    el.innerHTML = pageHeader('Staff', `Staff based on or working on ${fl()} – live from the engine (read-only)`) +
      kpis([{ label: 'Free', value: R.filter(r => r.live === 'Free').length, icon: 'checkCircle', tone: 'success' }, { label: 'Queued / Busy', value: R.filter(r => ['Queued', 'Busy'].includes(r.live)).length, icon: 'refresh', tone: 'info' },
        { label: 'Near Shift End', value: R.filter(r => r._s.onShift && r._s.shiftLeft < 60).length, icon: 'alarm', tone: 'warning' }, { label: 'Not Assignable', value: R.filter(r => !r._s.assignable).length, icon: 'ban', tone: 'danger' }]) +
      '<div id="tbl"></div>' + UI.alert('Staff cannot be assigned by hand. Mark Start / Complete on their tasks from the Tasks page – completing a task frees them for the next one automatically.', 'info');
    UI.dataTable(el.querySelector('#tbl'), {
      rows, pageSize: 10, search: { placeholder: 'Search staff', keys: ['name', 'designation'] },
      filters: [{ key: 'live', label: 'Live Status', options: ['Free', 'Queued', 'Busy', 'Off Shift', 'Absent', 'On Leave'], all: 'Any' }, { key: 'shift', label: 'Shift', options: store.shifts.map(s => s.key), all: 'All Shifts' }],
      columns: [{ key: 'name', label: 'Staff', render: r => `<b>${esc(r.name)}</b><div class="muted" style="font-size:12px">${esc(r.designation)}</div>` }, { key: 'primarySkills', label: 'Skills', sort: false, render: r => UI.chips(r.primarySkills) + UI.chips(r.secondarySkills, true) },
        { key: 'live', label: 'Live Status', render: r => badge(r.live) }, { key: 'shift', label: 'Shift', render: r => `${esc(r.shift)} <span class="muted">${esc(r._s.shiftLabel)}</span>` },
        { label: 'Shift Left', render: r => (r._s.onShift ? `<span class="${r._s.shiftLeft < 60 ? 'txt-danger' : ''}">${Math.floor(r._s.shiftLeft / 60)}h ${r._s.shiftLeft % 60}m</span>` : '—'), sortValue: r => r._s.shiftLeft },
        { label: 'Current Floor', render: r => r._s.floor, sortValue: r => r._s.floor }, { label: 'Pending', render: r => `${r._s.pending} <span class="muted">(${r._s.pendingMin} min)</span>`, sortValue: r => r._s.pending },
        { label: 'Assignable', render: r => (r._s.assignable ? badge('Yes') : `${badge('No')} <span class="muted" style="font-size:12px">${esc(r._s.reason)}</span>`), sortValue: r => (r._s.assignable ? 0 : 1) },
        { label: 'Excluded From', sort: false, render: r => { const x = T().filter(t => open(t) && (t.excluded || []).includes(r.id)); return x.length ? x.map(t => `<a href="#/task-details?id=${t.id}">${t.id}</a>`).join(', ') : '<span class="muted">—</span>'; } }]
    });
  });

  /* ---------- Room Inspection (follow-ups auto-created) ---------- */
  const FIND = ['Missing Towels', 'Missing Toiletries', 'Damaged Bedsheet', 'Maintenance Issue'];
  const FOLLOW = { 'Missing Towels': ['Towels', 2], 'Missing Toiletries': ['Toiletries Kit', 1], 'Damaged Bedsheet': ['Bed Sheets', 1] };
  function inventoryRequest(itemName, qty, floor, room, reason, source) {
    const it = store.inventory.find(i => i.name === itemName);
    const rq = { id: store.nextId('IR-', store.requests), itemId: it.id, item: it.name, category: it.category, qty, approvedQty: 0, floor, room: room || '', source: source || 'Manual', requestedBy: 'Floor Supervisor', requesterName: me(), status: 'Pending', date: store.today(), reason };
    store.requests.unshift(rq);
    store.notify(`New inventory request ${rq.id}: ${qty} ${it.name} for floor ${floor}`, { roles: ['inventorymanager'] });
    return rq;
  }
  Nav.register('room-inspection', 'Room Inspection', FS, (el, p) => {
    const rooms = myRooms().slice().sort((a, b) => (b.status === 'Inspection Pending') - (a.status === 'Inspection Pending') || a.number - b.number);
    el.innerHTML = pageHeader('Room Inspection', `Inspect rooms on ${fl()} – findings automatically raise inventory requests and maintenance tasks`) +
      UI.flow(['Task Completed', 'Room Inspection', 'Follow-ups auto-created', 'Room Available'], 1) + '<div id="msg"></div>' +
      '<div class="grid-2"><div>' + panel('Inspection Form', '<div id="f"></div>') + '</div><div>' +
      panel('Rooms Awaiting Inspection', `<div class="row">${rooms.filter(r => r.status === 'Inspection Pending').map(r => `<a class="chip" href="#/room-inspection?room=${r.number}">${r.number}</a>`).join('') || '<span class="muted">None</span>'}</div>`) +
      panel('Inspection Records', '<div id="tbl"></div>') + '</div></div>';
    UI.form(el.querySelector('#f'), {
      cols: 1, submitText: 'Save Inspection', resetText: 'Reset', initial: { room: p.room || '', findings: [] },
      fields: [
        { name: 'room', label: 'Room Number', type: 'select', options: rooms.map(r => ({ value: r.number, label: `${r.number} · ${r.type} · ${r.status}` })) },
        { name: 'findings', label: 'Findings (tick any issues)', type: 'checkboxes', options: FIND, optional: true, vertical: true },
        { name: 'maintCategory', label: 'Maintenance Category (if Maintenance Issue)', type: 'select', options: Object.keys(Engine.MAP.maintenance), optional: true },
        { name: 'remarks', label: 'Remarks', type: 'textarea', optional: true }
      ],
      onSubmit: (v, f) => {
        if (v.findings.includes('Maintenance Issue') && !v.maintCategory) { f.showError('maintCategory', 'Select the maintenance category'); Toast.error('Select the maintenance category'); return; }
        const room = store.rooms.find(r => r.number === +v.room), ups = [], lines = [];
        v.findings.filter(x => FOLLOW[x]).forEach(x => {
          const rq = inventoryRequest(FOLLOW[x][0], FOLLOW[x][1], room.floor, room.number, `${x} found during inspection of room ${room.number}.`, 'Room Inspection');
          ups.push(rq.id); lines.push(`Inventory request <b>${rq.id}</b> – ${rq.qty} ${esc(rq.item)}`);
        });
        if (v.findings.includes('Maintenance Issue')) {
          const m = { id: 'MR-' + (1001 + store.maintenanceRequests.length), room: room.number, floor: room.floor, category: v.maintCategory, priority: 'High', description: `${v.maintCategory} issue found during room inspection. ${v.remarks || ''}`.trim(), source: 'Room Inspection', created: store.stamp() };
          store.maintenanceRequests.unshift(m);
          room.status = 'Maintenance';
          const { task, res } = Engine.create({ templateId: Engine.MAP.maintenance[v.maintCategory], room: room.number, priority: 'High', source: 'Maintenance', sourceRef: m.id, by: me(), description: m.description });
          ups.push(m.id); lines.push(`Maintenance <b>${m.id}</b> → task <b>${task.id}</b> ${res.ok ? 'assigned to <b>' + esc(res.staff.name) + '</b> (score ' + res.score + ')' : 'waiting for staff'}`);
        } else if (['Inspection Pending', 'Cleaning'].includes(room.status)) room.status = 'Available';
        const insp = { id: store.nextId('INSP', store.inspections, 3), room: room.number, floor: room.floor, date: store.today(), status: v.findings.length ? 'Issues Found' : 'Completed', findings: v.findings, remarks: v.remarks, by: me(), followUps: ups };
        store.inspections.unshift(insp); store.save();
        Toast.success('Inspection saved');
        el.querySelector('#msg').innerHTML = v.findings.length ? UI.alert(`Inspection <b>${insp.id}</b> – room ${room.number}: issues found. Follow-ups created automatically:<ul style="margin:6px 0 0 18px;padding:0">${lines.map(l => '<li>' + l + '</li>').join('')}</ul>`, 'warning') : UI.alert(`Inspection <b>${insp.id}</b> passed – room ${room.number} is now <b>Available</b>.`, 'success');
        f.reset(); dt.refresh();
      }
    });
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => Shared.scoped(store.inspections), pageSize: 5, search: { placeholder: 'Room no.', keys: ['room', 'id'] }, filters: [{ key: 'status', label: 'Status', options: ['Completed', 'Issues Found'], all: 'All' }],
      columns: [{ key: 'id', label: 'ID' }, { key: 'room', label: 'Room' }, { key: 'date', label: 'Date', render: r => UI.fmtDate(r.date) }, { key: 'status', label: 'Status', render: r => badge(r.status) }, { label: '', sort: false, render: r => act('View', 'view', r.id) }],
      onAction: (a, id, r) => Modal.open({ title: 'Inspection ' + r.id, size: 'sm', body: UI.kv({ Room: r.room, Date: UI.fmtDate(r.date), Inspector: esc(r.by), Status: badge(r.status), Findings: UI.chips(r.findings), 'Follow-ups': UI.chips(r.followUps), Remarks: esc(r.remarks || '—') }) })
    });
  });

  /* ---------- Inventory: Floor Stock + My Requests ---------- */
  Nav.register('floor-inventory', 'Inventory', FS, (el, p) => {
    const tab = p.tab === 'requests' ? 'requests' : 'stock';
    el.innerHTML = pageHeader('Inventory', `Stock held on ${fl()} and your requests to the Inventory Manager`, '<button class="btn btn-primary" id="new">' + Icon.svg('plus', 16) + 'New Request</button>') +
      UI.tabsHtml([{ id: 'stock', label: 'Floor Stock' }, { id: 'requests', label: 'My Requests' }], tab) + '<div id="body"></div>';
    UI.bindTabs(el, t => Nav.go('floor-inventory', { tab: t }));
    el.querySelector('#new').onclick = () => Modal.form({
      title: 'New Inventory Request', submitText: 'Submit',
      fields: [{ name: 'item', label: 'Resource Name', type: 'select', options: store.inventory.map(i => i.name) }, { name: 'qty', label: 'Quantity Required', type: 'number', rule: 'qty', min: 1 },
        { name: 'floor', label: 'Floor', type: 'select', options: myFloors() }, { name: 'reason', label: 'Reason', type: 'textarea', rule: 'desc' }],
      onSubmit: v => { const rq = inventoryRequest(v.item, +v.qty, +v.floor, '', v.reason, 'Manual'); store.save(); Toast.success(`Request ${rq.id} submitted`); Nav.go('floor-inventory', { tab: 'requests' }); }
    });
    const body = el.querySelector('#body');
    if (tab === 'stock') {
      const rows = [];
      store.inventory.forEach(i => myFloors().forEach(f => rows.push({ id: i.id + '-' + f, name: i.name, category: i.category, floor: f, stock: i.floors[f] || 0, par: i.floorPar, unit: i.unit })));
      body.innerHTML = '<div id="tbl"></div>';
      UI.dataTable(body.querySelector('#tbl'), {
        rows: () => rows, pageSize: 12, search: { placeholder: 'Search item', keys: ['name', 'category'] },
        filters: [{ key: 'state', label: 'Status', options: ['Below Par', 'Available'], all: 'All', match: (r, v) => (r.stock < r.par ? 'Below Par' : 'Available') === v }].concat(myFloors().length > 1 ? [{ key: 'floor', label: 'Floor', options: myFloors().map(String), all: 'All Floors' }] : []),
        columns: [{ key: 'name', label: 'Item' }, { key: 'category', label: 'Category' }, { key: 'floor', label: 'Floor' }, { key: 'stock', label: 'On Floor', render: r => `${r.stock} ${esc(r.unit)}` }, { key: 'par', label: 'Par Level' },
          { label: 'Status', sort: false, render: r => badge(r.stock < r.par ? 'Below Par' : 'Available') }]
      });
    } else {
      body.innerHTML = '<div id="tbl"></div>';
      UI.dataTable(body.querySelector('#tbl'), {
        rows: () => Shared.scoped(store.requests), pageSize: 10, search: { label: 'Request ID / Resource', placeholder: 'Search request', keys: ['id', 'item'] },
        filters: [{ key: 'status', label: 'Status', options: ['Pending', 'Accepted', 'Delivered', 'Rejected'], all: 'All Status' }, { key: 'requestedBy', label: 'Raised By', options: ['Floor Supervisor', 'Staff Manager'], all: 'All' }],
        columns: [{ key: 'id', label: 'Request ID' }, { key: 'item', label: 'Resource' }, { key: 'qty', label: 'Qty' }, { key: 'approvedQty', label: 'Approved', render: r => r.approvedQty || '—' }, { key: 'floor', label: 'Floor' },
          { key: 'requesterName', label: 'Raised By', render: r => esc(r.requesterName) + (r.source !== 'Manual' ? ` <span class="muted">· ${esc(r.source)}</span>` : '') }, { key: 'date', label: 'Date', render: r => UI.fmtDate(r.date) },
          { key: 'status', label: 'Status', render: r => badge(r.status) }, { label: 'Delivery', sort: false, render: r => { const t = store.tasks.find(x => x.source === 'Inventory Delivery' && x.sourceRef === r.id); return t ? `<a href="#/task-details?id=${t.id}">${t.id}</a> ${badge(t.status)}` : '<span class="muted">—</span>'; } }]
      });
    }
  });
})();
