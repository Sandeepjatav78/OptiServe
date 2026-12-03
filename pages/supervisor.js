/* supervisor.js – Floor Supervisor screens US021-US038 + Inventory Requests */
(function () {
  const { esc, badge, act, pageHeader, panel, kpis } = UI;
  const FS = ['floorsupervisor'];
  const T = () => store.tasks, E = () => store.employees;
  const taskById = id => T().find(t => t.id === id);
  const OPEN = t => t.status !== 'Completed';
  const hhmm = () => new Date().toTimeString().slice(0, 5);
  const PRIO = ['Low', 'Medium', 'High', 'Critical'];
  const taskOptions = fn => T().filter(fn || (() => true)).map(t => ({ value: t.id, label: `${t.id} – ${t.name} (Room ${t.room})` }));

  /* ---------- shared task modals (US028 status update, US031 escalation) ---------- */
  const Sup = {
    statusModal(task, done) {
      Modal.form({
        title: 'Update Task Status', initial: { id: task.id, status: task.status, remarks: '' },
        fields: [{ name: 'id', label: 'Task ID', readonly: true }, { name: 'status', label: 'Task Status', type: 'select', options: ['Assigned', 'In Progress', 'On Hold', 'Completed'] }, { name: 'remarks', label: 'Remarks', type: 'textarea', optional: true }],
        submitText: 'Update',
        onSubmit: v => {
          if (v.status === 'Completed') { Toast.info('Complete the checklist to finish this task'); Nav.go('task-completion', { id: task.id, remarks: v.remarks }); return; }
          if (v.status !== 'Assigned' && !task.assignedTo) { Toast.error('Assign the task to a staff member first'); return false; }
          task.status = v.status; store.addHistory(task, 'Status changed to ' + v.status + (v.remarks ? ' – ' + v.remarks : '')); store.notify(`Task ${task.id} status: ${v.status}`); store.save();
          Toast.success('Status updated successfully'); done && done();
        }
      });
    },
    escalateModal(task, done) {
      Modal.form({
        title: 'Escalate Task', initial: { id: task.id, priority: task.priority === 'Critical' ? 'Critical' : 'High' },
        fields: [{ name: 'id', label: 'Task ID', readonly: true }, { name: 'issue', label: 'Issue', type: 'select', options: ['Delay', 'Staff Unavailable', 'Resource Shortage', 'Guest Complaint', 'Safety Concern'] }, { name: 'reason', label: 'Reason', type: 'textarea', rule: 'desc', placeholder: 'Enter escalation reason' }, { name: 'priority', label: 'Priority', type: 'select', options: PRIO }],
        submitText: 'Escalate',
        onSubmit: v => {
          store.escalations.unshift({ id: store.nextId('ESC', store.escalations, 3), taskId: task.id, issue: v.issue, reason: v.reason, priority: v.priority, date: store.stamp(), status: 'Open' });
          task.status = 'Escalated'; task.priority = v.priority; store.addHistory(task, `Escalated (${v.issue}) – priority ${v.priority}`); store.notify(`Task ${task.id} escalated (${v.priority})`); store.save();
          Toast.success('Task escalated successfully'); done && done();
        }
      });
    }
  };
  window.Sup = Sup;

  /* ---------- Dashboard ---------- */
  Dashboards.floorsupervisor = el => {
    const c = s => T().filter(t => t.status === s).length;
    el.innerHTML = pageHeader('Floor Supervisor Dashboard', 'Operations overview for your floors') +
      kpis([{ label: 'Open Tasks', value: T().filter(OPEN).length, icon: 'clipboard', go: 'task-monitoring' }, { label: 'Unassigned', value: c('Unassigned'), tone: 'warning', icon: 'target', go: 'task-assignment' }, { label: 'In Progress', value: c('In Progress'), tone: 'info', icon: 'refresh', go: 'task-monitoring' },
        { label: 'Escalated', value: c('Escalated'), tone: 'danger', icon: 'alertCircle', go: 'priority-escalation' }, { label: 'Rooms to Inspect', value: store.rooms.filter(r => r.status === 'Inspection Pending').length, tone: 'gold', icon: 'search', go: 'room-inspection' }, { label: 'Available Staff', value: E().filter(e => e.availability === 'Available' && e.attendance === 'Present').length, tone: 'success', icon: 'users', go: 'shift-availability' }]) +
      UI.flow(['Check-Out', 'Generated Task', 'Assignment', 'Monitoring', 'Completion', 'Room Inspection'], 2) +
      '<div class="grid-2">' + panel('Tasks needing attention', `<table class="mini-table"><thead><tr><th>Task</th><th>Room</th><th>Status</th><th></th></tr></thead><tbody>${T().filter(t => ['Unassigned', 'Escalated'].includes(t.status)).slice(0, 6).map(t => `<tr><td>${esc(t.id)} ${esc(t.name)}</td><td>${t.room}</td><td>${badge(t.status)}</td><td>${UI.go(t.status === 'Unassigned' ? 'Assign' : 'View', t.status === 'Unassigned' ? 'staff-recommendation' : 'task-details', 'id=' + t.id, 'btn-outline btn-sm')}</td></tr>`).join('') || '<tr><td colspan="4">All clear</td></tr>'}</tbody></table>`) +
      panel('Quick Actions', `<div class="quick-actions">${UI.go('Create Task', 'task-creation')}${UI.go('Room Inspection', 'room-inspection')}${UI.go('Deadline Monitoring', 'deadline-monitoring')}${UI.go('Inventory Requests', 'inventory-requests')}</div>`) + '</div>';
  };

  /* ---------- US021 Shift Availability ---------- */
  Nav.register('shift-availability', 'Shift Availability', FS, el => {
    const avail = s => E().filter(e => e.shift === s && e.attendance === 'Present' && e.availability === 'Available').length;
    el.innerHTML = pageHeader('Shift Availability Dashboard', 'Who is on shift and ready to take tasks') +
      kpis(['Morning', 'Evening', 'Night'].map(s => ({ label: s + ' Shift – Available', value: avail(s), tone: 'success', sub: E().filter(e => e.shift === s).length + ' rostered' }))) + '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => E().filter(e => e.status === 'Active'), pageSize: 8, search: { placeholder: 'Search staff', keys: ['name', 'designation'] },
      filters: [{ key: 'shift', label: 'Shift', options: ['Morning', 'Evening', 'Night'], all: 'All Shifts' }, { key: 'availability', label: 'Availability', options: ['Available', 'Occupied', 'Unavailable'], all: 'All' }],
      columns: [{ key: 'name', label: 'Staff' }, { key: 'designation', label: 'Designation' }, { key: 'shift', label: 'Shift' }, { key: 'attendance', label: 'Attendance', render: r => badge(r.attendance) }, { key: 'availability', label: 'Availability', render: r => badge(r.availability) }, { label: 'Skills', sort: false, render: r => UI.chips(r.primarySkills) }]
    });
  });

  /* ---------- US022 Shift-End Guardrail ---------- */
  Nav.register('shift-guardrail', 'Shift-End Guardrail', FS, el => {
    const left = e => 20 + ((E().indexOf(e) * 37) % 200);                // static demo minutes remaining
    const state = e => (left(e) < 45 ? 'Blocked' : left(e) < 90 ? 'Near Shift End' : 'Safe');
    el.innerHTML = pageHeader('Shift-End Guardrail Dashboard', 'Prevents assigning long tasks to staff whose shift is about to end (demo values)') +
      kpis([{ label: 'Safe to Assign', value: E().filter(e => state(e) === 'Safe').length, tone: 'success' }, { label: 'Near Shift End', value: E().filter(e => state(e) === 'Near Shift End').length, tone: 'warning' }, { label: 'Blocked', value: E().filter(e => state(e) === 'Blocked').length, tone: 'danger' }]) + '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => E().filter(e => e.status === 'Active'), pageSize: 8, search: { placeholder: 'Search staff', keys: ['name'] }, filters: [{ key: 'guard', label: 'Guardrail', options: ['Safe', 'Near Shift End', 'Blocked'], all: 'All', match: (r, v) => state(r) === v }],
      columns: [{ key: 'name', label: 'Staff' }, { key: 'shift', label: 'Shift' }, { label: 'Shift Ends', sort: false, render: r => (store.shifts.find(s => s.key === r.shift) || { end: '—' }).end }, { label: 'Time Remaining', sort: false, render: r => left(r) + ' min' }, { label: 'Active Tasks', sort: false, render: r => T().filter(t => t.assignedTo === r.name && OPEN(t)).length }, { label: 'Guardrail', sort: false, render: r => badge(state(r)) }]
    });
  });

  /* ---------- US023 Task Assignment Dashboard ---------- */
  Nav.register('task-assignment', 'Task Assignment', FS, el => {
    const pend = () => T().filter(t => ['Unassigned', 'Escalated'].includes(t.status));
    el.innerHTML = pageHeader('Task Assignment Dashboard', 'Tasks waiting for a staff member – open the recommendation table to assign') + UI.flow(['Generated Task', 'Task Assignment Dashboard', 'Staff Recommendation', 'Task Monitoring'], 1) +
      kpis([{ label: 'Awaiting Assignment', value: T().filter(t => t.status === 'Unassigned').length, tone: 'warning' }, { label: 'Escalated', value: T().filter(t => t.status === 'Escalated').length, tone: 'danger' }, { label: 'Assigned Today', value: store.assignments.length, tone: 'success' }, { label: 'Assignment Mode', value: store.config.assignmentMode === 'primary' ? 'Primary Skills' : 'Time Based', tone: 'info' }]) + '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: pend, pageSize: 8, search: { placeholder: 'Search task, room', keys: ['id', 'name', 'room'] }, filters: [{ key: 'priority', label: 'Priority', options: PRIO, all: 'All' }, { key: 'source', label: 'Source', options: ['Check-Out', 'Service Request', 'Manual'], all: 'All' }],
      columns: [{ key: 'id', label: 'Task ID' }, { key: 'name', label: 'Task' }, { key: 'room', label: 'Room' }, { key: 'source', label: 'Source' }, { key: 'priority', label: 'Priority', render: r => badge(r.priority) }, { key: 'status', label: 'Status', render: r => badge(r.status) }, { key: 'due', label: 'Due', render: r => UI.fmtDate(r.due) }, { label: 'Action', render: r => UI.go('Find Staff', 'staff-recommendation', 'id=' + r.id, 'btn-primary btn-sm') }]
    });
  });

  /* ---------- US024 Staff Recommendation (static demo scores) ---------- */
  Nav.register('staff-recommendation', 'Staff Recommendation', FS, (el, p) => {
    const pending = taskOptions(t => ['Unassigned', 'Escalated'].includes(t.status));
    el.innerHTML = pageHeader('Staff Recommendation Dashboard', 'Ranking table produced by the Assignment Engine (static demo scores in Sprint 1)') + '<div class="toolbar"><div class="tf"><label>Task</label><select id="tsel">' + UI.options(pending, p.id, 'Select task') + '</select></div></div><div id="out"></div>';
    function draw(id) {
      const out = el.querySelector('#out'), t = taskById(id);
      if (!t) { out.innerHTML = UI.alert('Select a task above to see recommendations.', 'info'); return; }
      const w = store.config.engine.weights;
      const rows = E().filter(e => e.status === 'Active' && e.attendance === 'Present' && e.availability !== 'Unavailable').sort((a, b) => b.scores.total - a.scores.total);
      out.innerHTML = panel(`Task ${esc(t.id)} – ${esc(t.name)} · Room ${t.room} ${badge(t.priority)}`, `<p class="muted">Mode: <b>${store.config.assignmentMode === 'primary' ? 'Primary Skills Based' : 'Time Based'}</b> · Weights – Competency ${w.competency}%, Availability ${w.availability}%, Attendance ${w.attendance}%, Workload ${w.workload}%, Shift ${w.shift}%</p>
        <div class="table-wrap"><table class="tbl"><thead><tr><th>Rank</th><th>Employee</th><th>Skills</th><th>Competency</th><th>Availability</th><th>Attendance</th><th>Workload</th><th>Shift</th><th>Allocation Score</th><th>Action</th></tr></thead><tbody>
        ${rows.map((e, i) => `<tr><td><span class="rank ${i === 0 ? 'r1' : ''}">${i + 1}</span></td><td><b>${esc(e.name)}</b><br><small class="muted">${esc(e.designation)}</small></td><td>${UI.chips(e.primarySkills.slice(0, 2))}</td>
          <td>${UI.scoreBar(e.scores.competency)}</td><td>${UI.scoreBar(e.scores.availability)}</td><td>${UI.scoreBar(e.scores.attendance)}</td><td>${UI.scoreBar(e.scores.workload)}</td><td>${UI.scoreBar(e.scores.shift)}</td><td><b style="font-size:16px">${e.scores.total}</b></td>
          <td>${act('Assign', 'assign', e.id, 'btn-primary')}</td></tr>`).join('')}</tbody></table></div>`);
      out.querySelectorAll('[data-act="assign"]').forEach(b => b.onclick = () => {
        const e = E().find(x => x.id === b.dataset.id);
        t.assignedTo = e.name; t.status = 'Assigned'; store.addHistory(t, 'Assigned to ' + e.name + ' (engine rank ' + (rows.indexOf(e) + 1) + ')');
        store.assignments.push({ id: store.nextId('ASG', store.assignments, 3), taskId: t.id, employee: e.name, assignedOn: store.stamp() }); store.notify(`Task ${t.id} assigned to ${e.name}`); store.save();
        Toast.success('Task assigned successfully'); Nav.go('task-details', { id: t.id });
      });
    }
    el.querySelector('#tsel').onchange = e => draw(e.target.value);
    draw(p.id);
  });

  /* ---------- US025 Task Creation ---------- */
  Nav.register('task-creation', 'Task Creation', FS, el => {
    el.innerHTML = pageHeader('Create Operational Task', 'Create a task manually – it appears in Task Monitoring and Task Assignment') + '<div id="msg"></div>' + panel('New Task', '<div id="f"></div>') + panel('Recent Tasks', '<div id="tbl"></div>');
    UI.form(el.querySelector('#f'), {
      submitText: 'Create Task', resetText: 'Reset', initial: { priority: store.config.taskConfig.defaultPriority, due: store.today() },
      fields: [{ name: 'name', label: 'Task Name', rule: 'title' }, { name: 'room', label: 'Room Number', type: 'select', options: UI.roomOptions() }, { name: 'category', label: 'Task Category', type: 'select', options: ['Housekeeping', 'Maintenance', 'Guest Service', 'Inventory'] }, { name: 'priority', label: 'Priority', type: 'select', options: PRIO },
        { name: 'due', label: 'Due Date', type: 'date' }, { name: 'time', label: 'Due Time', type: 'time', rule: 'time' }, { name: 'description', label: 'Description', type: 'textarea', rule: 'desc', placeholder: 'Enter task description' }],
      onSubmit: (v, f) => {
        const t = { id: store.nextId('TSK', T(), 3), name: v.name, category: v.category, room: +v.room, priority: v.priority, status: 'Unassigned', assignedTo: '', due: v.due + ' ' + v.time, created: store.stamp(), source: 'Manual', description: v.description, deadlineState: 'On Track', history: [] };
        store.addHistory(t, 'Task created by Floor Supervisor'); T().unshift(t); store.notify('Task ' + t.id + ' created'); store.save(); Toast.success('Task created successfully');
        el.querySelector('#msg').innerHTML = `<div class="alert alert-success">Task <b>${t.id}</b> created.<span class="spacer"></span>${UI.go('Assign Now', 'staff-recommendation', 'id=' + t.id, 'btn-primary btn-sm')}${UI.go('Open in Task Monitoring', 'task-monitoring', 'q=' + t.id, 'btn-outline btn-sm')}</div>`;
        f.reset(); rt.refresh();
      }
    });
    const rt = UI.dataTable(el.querySelector('#tbl'), { rows: () => T().slice(0, 6), pageSize: 6, columns: [{ key: 'id', label: 'Task ID' }, { key: 'name', label: 'Task Name' }, { key: 'room', label: 'Room Number' }, { key: 'priority', label: 'Priority', render: r => badge(r.priority) }, { key: 'status', label: 'Status', render: r => badge(r.status) }, { key: 'created', label: 'Created On', render: r => UI.fmtDate(r.created) }] });
  });

  /* ---------- US026 Task Monitoring ---------- */
  Nav.register('task-monitoring', 'Task Monitoring', FS, (el, p) => {
    el.innerHTML = pageHeader('Task Monitoring', 'Track every operational task', UI.go('+ New Task', 'task-creation', '', 'btn-primary')) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: T, pageSize: 8, search: { label: 'Task ID / Room / Staff', placeholder: 'Search task, room or staff', keys: ['id', 'name', 'room', 'assignedTo'] },
      filters: [{ key: 'assignedTo', label: 'Assigned Staff', options: Array.from(new Set(T().map(t => t.assignedTo).filter(Boolean))), all: 'All Staff' }, { key: 'priority', label: 'Priority', options: PRIO, all: 'All Priorities' }, { key: 'status', label: 'Status', options: ['Unassigned', 'Assigned', 'In Progress', 'On Hold', 'Escalated', 'Completed'], all: 'All Status' }],
      columns: [{ key: 'id', label: 'Task ID' }, { key: 'name', label: 'Task Name' }, { key: 'room', label: 'Room Number' }, { key: 'assignedTo', label: 'Assigned Staff', render: r => esc(r.assignedTo || '—') }, { key: 'priority', label: 'Priority', render: r => badge(r.priority) }, { key: 'status', label: 'Status', render: r => badge(r.status) }, { key: 'due', label: 'Due Time', render: r => UI.fmtDate(r.due) },
        { label: 'Actions', render: r => act('View', 'view', r.id) + (r.status !== 'Completed' ? act('Update Status', 'status', r.id) + act('Escalate', 'esc', r.id, 'btn-danger-outline') : '') }],
      onAction: (a, id, r) => { if (a === 'view') Nav.go('task-details', { id }); else if (a === 'status') Sup.statusModal(r, dt.refresh); else Sup.escalateModal(r, dt.refresh); }
    });
    if (p.q) { dt.state.q = p.q; el.querySelector('.dt-q').value = p.q; dt.refresh(); }
  });

  /* ---------- US027 Task Details ---------- */
  Nav.register('task-details', 'Task Details', FS, (el, p) => {
    const t = taskById(p.id);
    if (!t) { el.innerHTML = pageHeader('Task Details') + UI.alert('Task not found. Choose one from Task Monitoring.', 'warning') + UI.go('Go to Task Monitoring', 'task-monitoring', '', 'btn-primary'); return; }
    el.innerHTML = pageHeader(`Task ${t.id} – ${t.name}`, 'Task details, history and actions', UI.go('Back', 'task-monitoring')) + UI.flow(['Generated', 'Assigned', 'In Progress', 'Completed', 'Room Inspection'], ['Unassigned', 'Escalated'].includes(t.status) ? 0 : t.status === 'Assigned' || t.status === 'On Hold' ? 1 : t.status === 'In Progress' ? 2 : 4) +
      '<div class="grid-2">' + panel('Details', UI.kv({ 'Task ID': t.id, 'Task Name': esc(t.name), Category: t.category, Room: t.room, Priority: badge(t.priority), Status: badge(t.status), 'Assigned To': esc(t.assignedTo || 'Not assigned'), Source: t.source, Due: UI.fmtDate(t.due), Created: UI.fmtDate(t.created), Description: esc(t.description) })) +
      panel('History', `<ul class="timeline">${(t.history || []).slice().reverse().map(h => `<li>${esc(h.text)}<small>${esc(h.time)}</small></li>`).join('')}</ul>`) + '</div>' +
      panel('Actions', `<div class="row">${t.status !== 'Completed' ? '<button class="btn btn-primary" id="st">Update Status</button><button class="btn btn-outline" id="cp">Mark Complete</button><button class="btn btn-danger-outline" id="es">Escalate</button>' : ''}
        ${t.assignedTo ? UI.go('Reassign', 'task-reassignment', 'id=' + t.id) : UI.go('Find Staff', 'staff-recommendation', 'id=' + t.id, 'btn-gold')}${t.status === 'Completed' ? UI.go('Room Inspection', 'room-inspection', `room=${t.room}&task=${t.id}`, 'btn-primary') : ''}</div>`);
    const b = id => el.querySelector(id);
    if (b('#st')) { b('#st').onclick = () => Sup.statusModal(t, () => Nav.refresh()); b('#cp').onclick = () => Nav.go('task-completion', { id: t.id }); b('#es').onclick = () => Sup.escalateModal(t, () => Nav.refresh()); }
  });

  /* ---------- US029 Task Completion ---------- */
  Nav.register('task-completion', 'Task Completion', FS, (el, p) => {
    const t = taskById(p.id);
    if (!t || t.status === 'Completed') {
      el.innerHTML = pageHeader('Task Completion') + (t ? UI.alert(`Task ${t.id} is already completed.`, 'success') + UI.go('Proceed to Room Inspection', 'room-inspection', `room=${t.room}&task=${t.id}`, 'btn-primary') : UI.alert('Select a task from Task Monitoring to complete it.', 'warning') + UI.go('Go to Task Monitoring', 'task-monitoring', '', 'btn-primary'));
      return;
    }
    el.innerHTML = pageHeader(`Complete Task ${t.id}`, `${t.name} · Room ${t.room}`, UI.go('Back to details', 'task-details', 'id=' + t.id)) + UI.flow(['Status Update', 'Completion', 'Room Inspection'], 1) + '<div id="msg"></div>' + panel('Completion Checklist', '<div id="f"></div>');
    UI.form(el.querySelector('#f'), {
      submitText: 'Mark as Completed', cancelText: 'Cancel', onCancel: () => Nav.go('task-details', { id: t.id }), initial: { remarks: p.remarks || '' },
      fields: [{ name: 'checks', label: 'Checklist (all items required)', type: 'checkboxes', vertical: true, options: ['Task work finished', 'Area cleaned and tidy', 'Amenities / supplies replenished', 'No outstanding issues'], validate: v => (v.length < 4 ? 'Please tick every checklist item' : '') }, { name: 'remarks', label: 'Completion Remarks', type: 'textarea', optional: true }],
      onSubmit: v => {
        t.status = 'Completed'; t.deadlineState = 'Completed'; store.addHistory(t, 'Task completed' + (v.remarks ? ' – ' + v.remarks : ''));
        const e = E().find(x => x.name === t.assignedTo); if (e) e.tasksCompleted++;
        const room = store.rooms.find(r => r.number === t.room); const needInspect = t.category === 'Housekeeping' && room && room.status !== 'Occupied';
        if (needInspect) room.status = 'Inspection Pending';
        store.notify(`Task ${t.id} completed`); store.save(); Toast.success('Task completed successfully');
        el.querySelector('#f').innerHTML = '';
        el.querySelector('#msg').innerHTML = `<div class="alert alert-success">Task ${t.id} marked completed.${needInspect ? ` Room ${t.room} is now <b>Inspection Pending</b>.` : ''}<span class="spacer"></span>${UI.go('Proceed to Room Inspection', 'room-inspection', `room=${t.room}&task=${t.id}`, 'btn-primary btn-sm')}${UI.go('Back to Monitoring', 'task-monitoring', '', 'btn-outline btn-sm')}</div>`;
      }
    });
  });

  /* ---------- US030 Deadline Monitoring ---------- */
  Nav.register('deadline-monitoring', 'Deadline Monitoring', FS, el => {
    const open = () => T().filter(OPEN);
    el.innerHTML = pageHeader('Deadline Monitoring', 'Spot tasks that are about to breach their deadline') +
      kpis([{ label: 'On Track', value: open().filter(t => t.deadlineState === 'On Track').length, tone: 'success' }, { label: 'Due Soon', value: open().filter(t => t.deadlineState === 'Due Soon').length, tone: 'warning' }, { label: 'Overdue', value: open().filter(t => t.deadlineState === 'Overdue').length, tone: 'danger' }]) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: open, pageSize: 8, search: { placeholder: 'Search task', keys: ['id', 'name', 'room', 'assignedTo'] }, filters: [{ key: 'deadlineState', label: 'Deadline State', options: ['On Track', 'Due Soon', 'Overdue'], all: 'All' }],
      sortKey: 'deadlineState', sortDir: -1,
      columns: [{ key: 'id', label: 'Task ID' }, { key: 'name', label: 'Task' }, { key: 'room', label: 'Room' }, { key: 'assignedTo', label: 'Assigned', render: r => esc(r.assignedTo || '—') }, { key: 'due', label: 'Due', render: r => UI.fmtDate(r.due) }, { key: 'deadlineState', label: 'Deadline', render: r => badge(r.deadlineState) }, { label: 'Actions', render: r => act('Escalate', 'esc', r.id, 'btn-danger-outline') + UI.go('Details', 'task-details', 'id=' + r.id, 'btn-outline btn-sm') }],
      onAction: (a, id, r) => Sup.escalateModal(r, () => Nav.refresh())
    });
  });

  /* ---------- US031 Task Escalation ---------- */
  Nav.register('task-escalation', 'Task Escalation', FS, el => {
    el.innerHTML = pageHeader('Task Escalation', 'Raise an issue on a task that is stuck or at risk') + UI.flow(['Task Monitoring', 'Task Escalation', 'Priority Escalation', 'Task Reassignment'], 1) + '<div id="msg"></div>' + panel('Escalate a Task', '<div id="f"></div>') + panel('Escalation Log', '<div id="tbl"></div>');
    UI.form(el.querySelector('#f'), {
      submitText: 'Escalate', resetText: 'Reset',
      fields: [{ name: 'task', label: 'Task', type: 'select', options: taskOptions(OPEN) }, { name: 'issue', label: 'Issue', type: 'select', options: ['Delay', 'Staff Unavailable', 'Resource Shortage', 'Guest Complaint', 'Safety Concern'] }, { name: 'priority', label: 'Priority', type: 'select', options: PRIO }, { name: 'reason', label: 'Reason', type: 'textarea', rule: 'desc' }],
      onSubmit: (v, f) => {
        const t = taskById(v.task);
        store.escalations.unshift({ id: store.nextId('ESC', store.escalations, 3), taskId: t.id, issue: v.issue, reason: v.reason, priority: v.priority, date: store.stamp(), status: 'Open' });
        t.status = 'Escalated'; t.priority = v.priority; store.addHistory(t, `Escalated (${v.issue}) – priority ${v.priority}`); store.notify(`Task ${t.id} escalated`); store.save(); Toast.success('Task escalated successfully');
        el.querySelector('#msg').innerHTML = `<div class="alert alert-success">${t.id} escalated.<span class="spacer"></span>${UI.go('Open Priority Escalation', 'priority-escalation', '', 'btn-outline btn-sm')}${UI.go('Reassign', 'task-reassignment', 'id=' + t.id, 'btn-outline btn-sm')}</div>`; f.reset(); dt.refresh();
      }
    });
    const dt = UI.dataTable(el.querySelector('#tbl'), { rows: () => store.escalations, pageSize: 5, columns: [{ key: 'id', label: 'ID' }, { key: 'taskId', label: 'Task' }, { key: 'issue', label: 'Issue' }, { key: 'priority', label: 'Priority', render: r => badge(r.priority) }, { key: 'date', label: 'Raised', render: r => UI.fmtDate(r.date) }, { key: 'status', label: 'Status', render: r => badge(r.status) }] });
  });

  /* ---------- US032 Priority Escalation ---------- */
  Nav.register('priority-escalation', 'Priority Escalation', FS, el => {
    el.innerHTML = pageHeader('Priority Escalation', 'Raise priority of escalated tasks and push them to reassignment') + UI.flow(['Task Escalation', 'Priority Escalation', 'Task Reassignment'], 1) +
      kpis([{ label: 'Open Escalations', value: store.escalations.filter(e => e.status === 'Open').length, tone: 'danger' }, { label: 'Critical Tasks', value: T().filter(t => t.priority === 'Critical' && OPEN(t)).length, tone: 'warning' }]) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.escalations, pageSize: 8, search: { placeholder: 'Search task or issue', keys: ['taskId', 'issue', 'reason'] }, filters: [{ key: 'status', label: 'Status', options: ['Open', 'Resolved'], all: 'All' }],
      columns: [{ key: 'id', label: 'ID' }, { key: 'taskId', label: 'Task' }, { key: 'issue', label: 'Issue' }, { label: 'Task Priority', sort: false, render: r => badge((taskById(r.taskId) || { priority: r.priority }).priority) }, { key: 'status', label: 'Status', render: r => badge(r.status) },
        { label: 'Actions', render: r => (r.status === 'Open' ? act('Raise Priority', 'up', r.id, 'btn-danger-outline') + UI.go('Reassign', 'task-reassignment', 'id=' + r.taskId, 'btn-outline btn-sm') + act('Resolve', 'res', r.id, 'btn-success-outline') : '—') }],
      onAction: (a, id, r) => {
        const t = taskById(r.taskId);
        if (a === 'up') { const i = PRIO.indexOf(t.priority); if (i >= PRIO.length - 1) return Toast.warning('Already at the highest priority'); t.priority = PRIO[i + 1]; r.priority = t.priority; store.addHistory(t, 'Priority raised to ' + t.priority); store.save(); Toast.success('Priority escalated to ' + t.priority); }
        else { r.status = 'Resolved'; if (t.status === 'Escalated') { t.status = t.assignedTo ? 'In Progress' : 'Unassigned'; store.addHistory(t, 'Escalation resolved'); } store.save(); Toast.success('Escalation resolved'); }
        dt.refresh();
      }
    });
  });

  /* ---------- US033 Assignment Exclusions ---------- */
  Nav.register('assignment-exclusions', 'Assignment Exclusions', FS, el => {
    const reason = e => (e.status !== 'Active' ? 'Inactive employee' : e.attendance !== 'Present' ? e.attendance : e.availability === 'Unavailable' ? 'Marked unavailable' : !e.verified ? 'Competency not verified' : e.workload >= 80 ? 'Workload above limit' : '');
    const ex = () => E().filter(e => reason(e));
    el.innerHTML = pageHeader('Assignment Exclusion Dashboard', 'Employees the engine will skip, and why') + kpis([{ label: 'Excluded Staff', value: ex().length, tone: 'danger' }, { label: 'Eligible Staff', value: E().length - ex().length, tone: 'success' }]) + '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: ex, pageSize: 8, search: { placeholder: 'Search employee', keys: ['name'] }, filters: [{ key: 'why', label: 'Reason', options: ['Inactive employee', 'Absent', 'On Leave', 'Marked unavailable', 'Competency not verified', 'Workload above limit'], all: 'All Reasons', match: (r, v) => reason(r) === v }],
      columns: [{ key: 'name', label: 'Employee' }, { key: 'designation', label: 'Designation' }, { key: 'shift', label: 'Shift' }, { label: 'Exclusion Reason', sort: false, render: r => badge('Excluded') + ' ' + esc(reason(r)) }, { key: 'workload', label: 'Workload', render: r => r.workload + '%' }]
    });
  });

  /* ---------- US034 Task Reassignment ---------- */
  Nav.register('task-reassignment', 'Task Reassignment', FS, (el, p) => {
    el.innerHTML = pageHeader('Task Reassignment', 'Move a task to a different staff member') + UI.flow(['Task Escalation', 'Priority Escalation', 'Task Reassignment'], 2) + '<div id="msg"></div>' + panel('Reassign Task', '<div id="f"></div>');
    UI.form(el.querySelector('#f'), {
      submitText: 'Reassign', cancelText: 'Cancel', onCancel: () => Nav.go('task-monitoring'), initial: { task: p.id || '' },
      fields: [{ name: 'task', label: 'Task', type: 'select', options: taskOptions(t => OPEN(t) && t.assignedTo) }, { name: 'current', label: 'Currently Assigned To', readonly: true, optional: true }, { name: 'to', label: 'New Assignee', type: 'select', options: UI.staffOptions(e => e.status === 'Active' && e.attendance === 'Present') }, { name: 'reason', label: 'Reason', type: 'textarea', rule: 'desc' }],
      onChange: (n, v, f) => { if (n === 'task') f.setValue('current', (taskById(v) || {}).assignedTo || ''); },
      onSubmit: (v, f) => {
        const t = taskById(v.task);
        if (t.assignedTo === v.to) { f.showError('to', 'Select a different employee'); return; }
        const old = t.assignedTo; t.assignedTo = v.to; t.status = 'Assigned'; store.addHistory(t, `Reassigned from ${old} to ${v.to} – ${v.reason}`);
        store.assignments.push({ id: store.nextId('ASG', store.assignments, 3), taskId: t.id, employee: v.to, assignedOn: store.stamp() }); store.notify(`Task ${t.id} reassigned to ${v.to}`); store.save(); Toast.success('Task reassigned successfully');
        el.querySelector('#msg').innerHTML = `<div class="alert alert-success">${t.id} moved from ${esc(old)} to ${esc(v.to)}.<span class="spacer"></span>${UI.go('View Task', 'task-details', 'id=' + t.id, 'btn-outline btn-sm')}</div>`; f.reset();
      }
    });
    const f = el.querySelector('select[name="task"]'); if (p.id && f) { const c = el.querySelector('input[name="current"]'); c.value = (taskById(p.id) || {}).assignedTo || ''; }
  });

  /* ---------- US035 Room Inspection ---------- */
  const FIND = ['Damaged Bedsheet', 'Missing Towels', 'Missing Toiletries', 'Maintenance Issue'];
  function followUps(room, insp, findings) {
    const b = [];
    if (findings.includes('Damaged Bedsheet')) b.push(UI.go('Report Damaged Resource', 'damage-report', `room=${room}&insp=${insp}&item=Bed Sheets`, 'btn-outline btn-sm'));
    if (findings.includes('Missing Towels')) b.push(UI.go('Report Towel Shortage', 'resource-shortage', `room=${room}&insp=${insp}&item=Towels`, 'btn-outline btn-sm'));
    if (findings.includes('Missing Toiletries')) b.push(UI.go('Report Toiletry Shortage', 'resource-shortage', `room=${room}&insp=${insp}&item=Toiletries Kit`, 'btn-outline btn-sm'));
    if (findings.includes('Maintenance Issue')) b.push(UI.go('Report Maintenance Issue', 'maintenance-issue', `room=${room}&insp=${insp}`, 'btn-outline btn-sm'));
    return b.join(' ');
  }
  Nav.register('room-inspection', 'Room Inspection', FS, (el, p) => {
    const pendingFirst = store.rooms.slice().sort((a, b) => (b.status === 'Inspection Pending') - (a.status === 'Inspection Pending'));
    el.innerHTML = pageHeader('Room Inspection', 'Inspect rooms after cleaning and raise follow-up reports') + UI.flow(['Task Completion', 'Room Inspection', 'Damage / Shortage / Maintenance'], 1) + '<div id="msg"></div>' +
      '<div class="grid-2"><div>' + panel('Inspection Records', '<div id="tbl"></div>') + '</div><div>' + panel('Room Inspection Form', '<div id="f"></div>') + '</div></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.inspections, pageSize: 6, search: { label: 'Room Number', placeholder: 'Enter room no.', keys: ['room', 'id', 'date'] }, filters: [{ key: 'status', label: 'Status', options: ['Completed', 'Pending', 'Issues Found'], all: 'All' }],
      columns: [{ key: 'id', label: 'Inspection ID' }, { key: 'room', label: 'Room' }, { key: 'date', label: 'Date', render: r => UI.fmtDate(r.date) }, { key: 'status', label: 'Status', render: r => badge(r.status) }, { label: 'Actions', render: r => act('View', 'view', r.id) }],
      onAction: (a, id, r) => Modal.open({ title: 'Inspection ' + r.id, body: UI.kv({ Room: r.room, Date: UI.fmtDate(r.date), Status: badge(r.status), Findings: UI.chips(r.findings), Remarks: esc(r.remarks || '—') }) + (r.findings.length ? '<div class="mt"><b>Follow-up actions</b><div class="row mt">' + followUps(r.room, r.id, r.findings) + '</div></div>' : '') })
    });
    UI.form(el.querySelector('#f'), {
      cols: 1, submitText: 'Save Inspection', cancelText: 'Cancel', onCancel: () => Nav.go('task-monitoring'), initial: { room: p.room || '', date: store.today() },
      fields: [{ name: 'room', label: 'Room Number', type: 'select', options: pendingFirst.map(r => ({ value: r.number, label: `${r.number} · ${r.status}` })) }, { name: 'date', label: 'Inspection Date', type: 'date' }, { name: 'remarks', label: 'Remarks', type: 'textarea', optional: true }, { name: 'findings', label: 'Inspection Findings (tick any issues)', type: 'checkboxes', options: FIND, optional: true }],
      onSubmit: (v, f) => {
        const room = store.rooms.find(r => String(r.number) === String(v.room));
        const insp = { id: store.nextId('INSP', store.inspections, 3), room: room.number, date: v.date, status: v.findings.length ? 'Issues Found' : 'Completed', findings: v.findings, remarks: v.remarks, taskId: p.task || '' };
        store.inspections.unshift(insp);
        if (room.status === 'Inspection Pending' || room.status === 'Cleaning') room.status = v.findings.includes('Maintenance Issue') || v.findings.includes('Damaged Bedsheet') ? 'Maintenance' : 'Available';
        store.notify(`Room ${room.number} inspected – ${insp.status}`); store.save(); Toast.success('Inspection saved successfully');
        el.querySelector('#msg').innerHTML = v.findings.length ? `<div class="alert alert-warning">Inspection <b>${insp.id}</b> found issues in room ${room.number}. Raise follow-up reports:<span class="spacer"></span>${followUps(room.number, insp.id, v.findings)}</div>` : `<div class="alert alert-success">Inspection <b>${insp.id}</b> passed – room ${room.number} is ready (Available).</div>`;
        f.reset(); dt.refresh();
      }
    });
  });

  /* ---------- US036 Damaged Resource Reporting ---------- */
  const ITEMS = () => store.inventory.map(i => i.name);
  function reportPage(id, title, type, extraFlow) {
    Nav.register(id, title, FS, (el, p) => {
      el.innerHTML = pageHeader(title, extraFlow.sub, UI.go('Room Inspection', 'room-inspection')) + UI.flow(['Room Inspection', type, extraFlow.next], 1) + '<div id="msg"></div>' + panel('Report Details', '<div id="f"></div>') + panel('Recent ' + type + ' Reports', '<div id="tbl"></div>');
      const fields = [{ name: 'room', label: 'Room Number', type: 'select', options: UI.roomOptions() }];
      if (type === 'Maintenance Issue') fields.push({ name: 'item', label: 'Issue Category', type: 'select', options: ['Plumbing', 'Electrical', 'HVAC', 'Furniture', 'Lighting', 'Other'] }, { name: 'priority', label: 'Priority', type: 'select', options: ['Low', 'Medium', 'High'] });
      else fields.push({ name: 'item', label: type === 'Damage' ? 'Damaged Resource' : 'Resource Short', type: 'select', options: ITEMS() }, { name: 'qty', label: 'Quantity', type: 'number', rule: 'qty', min: 1 });
      fields.push({ name: 'desc', label: 'Description', type: 'textarea', rule: 'desc' });
      UI.form(el.querySelector('#f'), {
        submitText: 'Submit Report', resetText: 'Reset', initial: { room: p.room || '', item: p.item || '', priority: 'Medium' }, fields,
        onSubmit: (v, f) => {
          const rep = { id: store.nextId('RPT', store.reports, 3), type, room: +v.room, item: v.item, qty: +(v.qty || 1), desc: v.desc, date: store.today(), inspectionId: p.insp || '' };
          store.reports.unshift(rep); let extra = '';
          if (type === 'Shortage') {
            const r = store.rooms.find(x => String(x.number) === String(v.room));
            const rq = { id: store.nextId('REQ-RP-', store.replenishments, 4, 1000), type: 'Replenishment', item: v.item, qty: +v.qty, floor: r.floor, room: r.number, source: 'Room Inspection', requestedBy: 'Floor Supervisor', status: 'Pending', date: store.today(), reason: v.desc };
            store.replenishments.unshift(rq);
            extra = ` Replenishment request <b>${rq.id}</b> sent to the Inventory Manager.<span class="spacer"></span>${UI.go('View Inventory Requests', 'inventory-requests', '', 'btn-outline btn-sm')}`;
          }
          if (type === 'Maintenance Issue') {
            const mr = { id: store.nextId('MR-', store.maintenanceRequests, 4, 1001), room: +v.room, category: v.item, priority: v.priority, description: v.desc, assignedTo: 'Unassigned', status: 'Open', source: 'Room Inspection', created: store.today() };
            store.maintenanceRequests.unshift(mr); extra = ` Maintenance request <b>${mr.id}</b> created – visible on the Control Room maintenance dashboard.`;
          }
          if (type === 'Damage') extra = `<span class="spacer"></span>${UI.go('Report Shortage for Replacement', 'resource-shortage', `room=${v.room}&item=${encodeURIComponent(v.item)}`, 'btn-outline btn-sm')}`;
          store.notify(`${type} reported for room ${v.room}`); store.save(); Toast.success(type === 'Shortage' ? 'Request submitted successfully' : 'Report submitted successfully');
          el.querySelector('#msg').innerHTML = `<div class="alert alert-success">Report <b>${rep.id}</b> submitted.${extra}</div>`; f.reset(); dt.refresh();
        }
      });
      const dt = UI.dataTable(el.querySelector('#tbl'), { rows: () => store.reports.filter(r => r.type === type), pageSize: 5, columns: [{ key: 'id', label: 'Report' }, { key: 'room', label: 'Room' }, { key: 'item', label: 'Item' }, { key: 'qty', label: 'Qty' }, { key: 'date', label: 'Date', render: r => UI.fmtDate(r.date) }, { key: 'desc', label: 'Description' }] });
    });
  }
  reportPage('damage-report', 'Damaged Resource Reporting', 'Damage', { sub: 'Report damaged linen, furniture or equipment found during inspection', next: 'Replacement' });
  reportPage('resource-shortage', 'Resource Shortage Reporting', 'Shortage', { sub: 'Report missing items – this raises a replenishment request for the Inventory Manager', next: 'Replenishment Request' });
  reportPage('maintenance-issue', 'Maintenance Issue Reporting', 'Maintenance Issue', { sub: 'Raise a maintenance request from a room inspection', next: 'Maintenance Dashboard' });

  /* ---------- Inventory Requests (supervisor view of replenishment requests) ---------- */
  Nav.register('inventory-requests', 'Inventory Requests', FS, el => {
    el.innerHTML = pageHeader('Inventory Requests', 'Requests raised from your floors and their status', '<button class="btn btn-primary" id="new">+ New Request</button>') + UI.flow(['Resource Shortage', 'Replenishment Request', 'Resource Allocation', 'Fulfillment Task'], 1) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.replenishments, pageSize: 8, search: { label: 'Request ID / Resource', placeholder: 'Search request', keys: ['id', 'item'] }, filters: [{ key: 'status', label: 'Status', options: ['Pending', 'Accepted', 'Rejected', 'Fulfilled'], all: 'All Status' }, { key: 'item', label: 'Resource', options: ITEMS(), all: 'All Resources' }],
      columns: [{ key: 'id', label: 'Request ID' }, { key: 'item', label: 'Resource Name' }, { key: 'qty', label: 'Quantity' }, { key: 'floor', label: 'Floor' }, { key: 'date', label: 'Request Date', render: r => UI.fmtDate(r.date) }, { key: 'status', label: 'Status', render: r => badge(r.status) }, { label: 'Actions', render: r => act('View', 'view', r.id) }],
      onAction: (a, id, r) => Modal.open({ title: 'Request ' + r.id, body: UI.kv({ Type: r.type, Resource: r.item, Quantity: r.qty, Floor: r.floor, Source: r.source, Status: badge(r.status), Reason: esc(r.reason) }) })
    });
    el.querySelector('#new').onclick = () => Modal.form({
      title: 'New Inventory Request', submitText: 'Submit',
      fields: [{ name: 'item', label: 'Resource Name', type: 'select', options: ITEMS() }, { name: 'qty', label: 'Quantity Required', type: 'number', rule: 'qty', min: 1 }, { name: 'floor', label: 'Floor', type: 'select', options: [1, 2, 3, 4, 5] }, { name: 'reason', label: 'Reason', type: 'textarea', rule: 'desc' }],
      onSubmit: v => {
        const n = parseInt(store.nextId('', store.replenishments, 0, 1000), 10);
        store.replenishments.unshift({ id: 'REQ-RP-' + n, type: 'Replenishment', item: v.item, qty: +v.qty, floor: +v.floor, room: '', source: 'Manual', requestedBy: 'Floor Supervisor', status: 'Pending', date: store.today(), reason: v.reason });
        store.notify('New inventory request for ' + v.item); store.save(); Toast.success('Request submitted successfully'); dt.refresh();
      }
    });
  });
})();
