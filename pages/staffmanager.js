/* staffmanager.js – Staff Manager: Dashboard, Employee Management (with skills + home floor),
   Shift Schedule, Attendance & Live Status. Assignments page lives in shared.js. */
(function () {
  const { esc, badge, act, pageHeader, panel, kpis } = UI;
  const SM = ['staffmanager'];
  const SKILLS = ['Cleaning', 'Laundry', 'Room Setup', 'Guest Service', 'Electrical', 'HVAC', 'Plumbing', 'Maintenance'];
  const DESIG = ['Housekeeping Attendant', 'Laundry Attendant', 'Room Attendant', 'Electrician', 'HVAC Technician', 'Maintenance Technician'];
  const shiftKeys = () => store.shifts.map(s => s.key);
  const shiftName = k => (store.shifts.find(s => s.key === k) || {}).name || k;

  /* ---------- Dashboard ---------- */
  Dashboards.staffmanager = el => {
    const E = store.employees.filter(e => e.status === 'Active'), st = E.map(e => ({ e, s: Engine.staffState(e) }));
    const waiting = store.tasks.filter(t => t.status === 'Waiting'), alerts = waiting.filter(Engine.isAlert), m = Engine.MODES[Engine.mode()];
    const onShift = st.filter(x => x.s.onShift);
    el.innerHTML = pageHeader('Staff Manager Dashboard', `Workforce readiness for the auto-assignment engine · ${m.label} mode`) +
      kpis([
        { label: 'Active Staff', value: E.length, icon: 'users', go: 'employees' },
        { label: 'Present', value: E.filter(e => e.attendance === 'Present').length, icon: 'checkCircle', tone: 'success', go: 'attendance' },
        { label: 'Absent / On Leave', value: E.filter(e => e.attendance !== 'Present').length, icon: 'ban', tone: 'danger', go: 'attendance' },
        { label: 'Free Now', value: st.filter(x => x.s.live === 'Free').length, sub: onShift.length + ' on shift', icon: 'user', tone: 'info', go: 'attendance' },
        { label: 'Waiting Tasks', value: waiting.length, icon: 'hourglass', tone: waiting.length ? 'warning' : '', go: 'assignments' },
        { label: 'Unassigned Alerts', value: alerts.length, icon: 'alert', tone: alerts.length ? 'danger' : '', go: 'assignments', params: 'alerts=1' }
      ]) +
      (alerts.length ? alerts.map(t => `<div class="threshold-alert"><span><b>${esc(t.id)} ${esc(t.name)}</b> (${esc(Shared.loc(t))}) unassigned for ${Engine.waitMins(t)} min – ${esc(t.waitingReason)}</span><a class="btn btn-sm btn-outline" href="#/task-details?id=${esc(t.id)}">Review</a></div>`).join('') : '') +
      '<div class="grid-2"><div>' +
      panel('Current Shift – Live Status', UI.donut(['Free', 'Queued', 'Busy'].map(k => ({ label: k, value: onShift.filter(x => x.s.live === k).length })).concat([{ label: 'Absent / Leave', value: onShift.filter(x => ['Absent', 'On Leave'].includes(x.s.live)).length }]), 'On shift')) +
      panel('Staff per Shift', UI.bars(store.shifts.map(s => ({ label: s.name, value: E.filter(e => e.shift === s.key).length })))) +
      '</div><div>' +
      panel('Assignment Mode', `<p style="margin:0 0 12px"><span class="mode-pill">${Icon.svg('cpu', 14)}${esc(m.label)}</span></p>${Shared.weightsHtml(Engine.mode())}`, UI.go('Change', 'assignments', '', 'btn-outline btn-sm')) +
      panel('Quick Actions', `<div class="quick-actions">${UI.go('Mark Attendance', 'attendance')}${UI.go('Add Employee', 'employees', 'add=1')}${UI.go('Shift Schedule', 'shifts')}${UI.go('Assignments', 'assignments')}${UI.go('Workforce Analytics', 'workforce-analytics')}</div>`) +
      '</div></div>';
  };

  /* ---------- Employee Management (Competencies merged) ---------- */
  function empForm(e) {
    Modal.form({
      title: e ? 'Edit Employee – ' + e.name : 'Add Employee', submitText: e ? 'Save Changes' : 'Add Employee', initial: e || { secondarySkills: [] },
      fields: [
        { name: 'name', label: 'Full Name', rule: 'name' }, { name: 'designation', label: 'Designation', type: 'select', options: DESIG },
        { name: 'email', label: 'Email', type: 'email', rule: 'email', validate: v => (store.employees.some(x => x.email.toLowerCase() === v.toLowerCase() && (!e || x.id !== e.id)) ? 'Email already in use' : '') },
        { name: 'phone', label: 'Contact Number', type: 'tel', rule: 'phone' },
        { name: 'shift', label: 'Shift', type: 'select', options: store.shifts.map(s => ({ value: s.key, label: `${s.name} (${s.start}–${s.end})` })) },
        { name: 'homeFloor', label: 'Home Floor', type: 'select', options: [1, 2, 3, 4, 5].map(f => ({ value: f, label: 'Floor ' + f })), hint: 'Used for floor-proximity scoring' },
        { name: 'primarySkills', label: 'Primary Skills (score 100)', type: 'checkboxes', options: SKILLS },
        { name: 'secondarySkills', label: 'Secondary Skills (score 60)', type: 'checkboxes', options: SKILLS, optional: true, validate: (v, all) => (v.some(s => all.primarySkills.includes(s)) ? 'A skill cannot be both primary and secondary' : '') }
      ],
      onSubmit: v => {
        if (v.secondarySkills.some(s => v.primarySkills.includes(s))) { Toast.error('A skill cannot be both primary and secondary'); return false; }
        const data = { name: v.name, designation: v.designation, email: v.email, phone: v.phone, shift: v.shift, homeFloor: +v.homeFloor, primarySkills: v.primarySkills, secondarySkills: v.secondarySkills, lastUpdated: store.stamp() };
        if (e) Object.assign(e, data);
        else store.employees.push(Object.assign({ id: store.nextId('EMP', store.employees, 3), status: 'Active', attendance: 'Present', currentFloor: +v.homeFloor, attendancePct: 100, pastAssigned: 0, pastCompleted: 0 }, data));
        const n = Engine.runQueue(); store.save();
        Toast.success((e ? 'Employee updated' : 'Employee added') + (n ? ` – ${n} waiting task(s) auto-assigned` : '')); Nav.go('employees');
      }
    });
  }
  Nav.register('employees', 'Employee Management', SM, (el, p) => {
    el.innerHTML = pageHeader('Employee Management', 'Field staff profiles, skills and home floor – everything the engine needs to score them', '<button class="btn btn-primary" id="add">' + Icon.svg('plus', 16) + 'Add Employee</button>') + '<div id="tbl"></div>';
    el.querySelector('#add').onclick = () => empForm();
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.employees, pageSize: 10, search: { label: 'Name / ID / Skill', placeholder: 'Search employees', keys: ['name', 'id', 'designation', e => e.primarySkills.join(' '), e => e.secondarySkills.join(' ')] },
      filters: [{ key: 'shift', label: 'Shift', options: shiftKeys(), all: 'All Shifts' }, { key: 'designation', label: 'Designation', options: DESIG, all: 'All Designations' }, { key: 'status', label: 'Status', options: ['Active', 'Inactive'], all: 'All Status' }],
      columns: [{ key: 'id', label: 'ID' }, { key: 'name', label: 'Name' }, { key: 'designation', label: 'Designation' }, { key: 'shift', label: 'Shift' }, { key: 'homeFloor', label: 'Home Floor' },
        { key: 'primarySkills', label: 'Primary Skills', render: e => UI.chips(e.primarySkills), sort: false }, { key: 'secondarySkills', label: 'Secondary Skills', render: e => UI.chips(e.secondarySkills, true), sort: false },
        { key: 'status', label: 'Status', render: e => badge(e.status) },
        { label: 'Actions', sort: false, render: e => `<div class="row" style="gap:6px;flex-wrap:nowrap">${act('Edit', 'edit', e.id)}${e.status === 'Active' ? act('Deactivate', 'deact', e.id, 'btn-danger-outline') : act('Activate', 'activate', e.id, 'btn-success-outline') + act('Delete', 'del', e.id, 'btn-danger')}</div>` }],
      onAction: (a, id, e) => {
        if (a === 'edit') return empForm(e);
        if (a === 'deact') return Modal.confirm({ title: 'Deactivate employee', message: `Deactivate <b>${esc(e.name)}</b>? ${Engine.staffState(e).pending ? 'Their open tasks will be re-run through the engine.' : ''}`, danger: true, confirmText: 'Deactivate', onConfirm: () => {
          e.status = 'Inactive'; const moved = Engine.release(e, 'deactivated'); store.save(); Toast.success(e.name + ' deactivated' + (moved.length ? ` – ${moved.length} task(s) re-assigned` : '')); Nav.render();
        } });
        if (a === 'activate') { e.status = 'Active'; const n = Engine.runQueue(); store.save(); Toast.success(e.name + ' activated' + (n ? ` – ${n} waiting task(s) assigned` : '')); return Nav.render(); }
        if (a === 'del') Modal.confirm({ title: 'Delete employee permanently', message: `Permanently delete <b>${esc(e.name)}</b>? Their name stays in task history.`, danger: true, confirmText: 'Delete', onConfirm: () => { store.employees.splice(store.employees.indexOf(e), 1); store.save(); Toast.success('Employee deleted'); Nav.render(); } });
      }
    });
    if (p.add) empForm();
  });

  /* ---------- Shift Schedule ---------- */
  function shiftForm(s) {
    Modal.form({
      title: s ? 'Edit Shift – ' + s.name : 'Add Shift', submitText: s ? 'Save Changes' : 'Create Shift', initial: s || {},
      fields: [
        { name: 'name', label: 'Shift Name', rule: 'title', validate: v => (store.shifts.some(x => x.name.toLowerCase() === v.toLowerCase() && (!s || x.id !== s.id)) ? 'Shift name exists' : '') },
        { name: 'start', label: 'Start Time', type: 'time', rule: 'time' }, { name: 'end', label: 'End Time', type: 'time', rule: 'time', validate: (v, all) => (v === all.start ? 'End time must differ from start time' : '') }
      ],
      onSubmit: v => {
        if (s) Object.assign(s, { name: v.name, start: v.start, end: v.end });
        else store.shifts.push({ id: store.nextId('SHF', store.shifts, 3), name: v.name, key: v.name.replace(/\s*shift$/i, '').trim(), start: v.start, end: v.end });
        const n = Engine.runQueue(); store.save(); Toast.success((s ? 'Shift updated' : 'Shift created') + (n ? ` – ${n} waiting task(s) assigned` : '')); Nav.render();
      }
    });
  }
  function assignStaff(s) {
    const opts = store.employees.filter(e => e.status === 'Active' && e.shift !== s.key).map(e => ({ value: e.id, label: `${e.name} – ${e.designation} (now ${e.shift})` }));
    if (!opts.length) return Toast.info('All active staff are already on this shift');
    Modal.form({
      title: 'Assign Staff to ' + s.name, submitText: 'Assign to Shift', cols: 1,
      fields: [{ name: 'staff', label: 'Staff Members', type: 'checkboxes', options: opts, vertical: true }],
      onSubmit: v => { v.staff.forEach(id => { const e = store.employees.find(x => x.id === id); e.shift = s.key; e.lastUpdated = store.stamp(); }); const n = Engine.runQueue(); store.save(); Toast.success(`${v.staff.length} staff moved to ${s.name}` + (n ? ` – ${n} waiting task(s) assigned` : '')); Nav.render(); }
    });
  }
  Nav.register('shifts', 'Shift Schedule', SM, el => {
    el.innerHTML = pageHeader('Shift Schedule', 'Shift timings drive the "on shift" check and the remaining shift buffer score', '<button class="btn btn-primary" id="add">' + Icon.svg('plus', 16) + 'Add Shift</button>') +
      '<div id="tbl"></div>' + panel('Staff by Shift', '<div id="staff"></div>');
    el.querySelector('#add').onclick = () => shiftForm();
    const count = s => store.employees.filter(e => e.shift === s.key && e.status === 'Active').length;
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.shifts, pageSize: 6,
      columns: [{ key: 'id', label: 'ID' }, { key: 'name', label: 'Shift' }, { key: 'start', label: 'Start' }, { key: 'end', label: 'End' },
        { label: 'Running Now', sort: false, render: s => badge(Engine.shiftWindow(s.key).on ? 'Yes' : 'No') }, { label: 'Staff', sort: false, render: count },
        { label: 'Actions', sort: false, render: s => `<div class="row" style="gap:6px;flex-wrap:nowrap">${act('Assign Staff', 'assign', s.id, 'btn-primary')}${act('Edit', 'edit', s.id)}${act('Delete', 'del', s.id, 'btn-danger-outline')}</div>` }],
      onAction: (a, id, s) => {
        if (a === 'assign') return assignStaff(s);
        if (a === 'edit') return shiftForm(s);
        if (store.employees.some(e => e.shift === s.key)) return Toast.error(`Move the ${store.employees.filter(e => e.shift === s.key).length} staff off ${s.name} before deleting it`);
        Modal.confirm({ title: 'Delete shift', message: `Delete <b>${esc(s.name)}</b>?`, danger: true, confirmText: 'Delete', onConfirm: () => { store.shifts.splice(store.shifts.indexOf(s), 1); store.save(); Toast.success('Shift deleted'); Nav.render(); } });
      }
    });
    UI.dataTable(el.querySelector('#staff'), {
      rows: () => store.employees.filter(e => e.status === 'Active'), pageSize: 8, search: { placeholder: 'Search staff', keys: ['name', 'designation'] },
      filters: [{ key: 'shift', label: 'Shift', options: shiftKeys(), all: 'All Shifts' }],
      columns: [{ key: 'name', label: 'Name' }, { key: 'designation', label: 'Designation' }, { key: 'shift', label: 'Shift', render: e => esc(shiftName(e.shift)) }, { key: 'attendance', label: 'Attendance', render: e => badge(e.attendance) }]
    });
  });

  /* ---------- Attendance & Live Status ---------- */
  Nav.register('attendance', 'Attendance & Live Status', SM, el => {
    const E = () => store.employees.filter(e => e.status === 'Active');
    const st = E().map(Engine.staffState);
    el.innerHTML = pageHeader('Attendance & Live Status', 'Mark attendance – everything else is live from the engine. Marking someone Present immediately re-runs the waiting queue.') +
      kpis([{ label: 'Present', value: E().filter(e => e.attendance === 'Present').length, icon: 'checkCircle', tone: 'success' }, { label: 'Absent', value: E().filter(e => e.attendance === 'Absent').length, icon: 'xCircle', tone: 'danger' },
        { label: 'On Leave', value: E().filter(e => e.attendance === 'On Leave').length, icon: 'calendar', tone: 'warning' }, { label: 'Assignable Now', value: st.filter(s => s.assignable).length, icon: 'cpu', tone: 'info' }]) +
      '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => E().map(e => Object.assign({ _s: Engine.staffState(e) }, e)), pageSize: 10, search: { placeholder: 'Search staff', keys: ['name', 'id', 'designation'] },
      filters: [{ key: 'shift', label: 'Shift', options: shiftKeys(), all: 'All Shifts' }, { key: 'attendance', label: 'Attendance', options: ['Present', 'Absent', 'On Leave'], all: 'All' },
        { key: 'live', label: 'Live Status', options: ['Free', 'Queued', 'Busy', 'Off Shift', 'Absent', 'On Leave'], all: 'Any', match: (r, v) => r._s.live === v }],
      columns: [{ key: 'name', label: 'Staff', render: r => `<b>${esc(r.name)}</b><div class="muted" style="font-size:12px">${esc(r.designation)}</div>` }, { key: 'shift', label: 'Shift' },
        { key: 'attendance', label: 'Attendance', sort: false, render: r => `<select class="att" data-id="${r.id}" aria-label="Attendance for ${esc(r.name)}" style="min-width:120px">${UI.options(['Present', 'Absent', 'On Leave'], r.attendance)}</select>` },
        { label: 'Live Status', render: r => badge(r._s.live), sortValue: r => r._s.live }, { label: 'Current Floor', render: r => r._s.floor, sortValue: r => r._s.floor },
        { label: 'Pending Tasks', render: r => r._s.pending, sortValue: r => r._s.pending }, { label: 'Shift Time Left', render: r => (r._s.onShift ? `${Math.floor(r._s.shiftLeft / 60)}h ${r._s.shiftLeft % 60}m` : '—'), sortValue: r => r._s.shiftLeft },
        { label: 'Assignable', render: r => (r._s.assignable ? badge('Yes') : `${badge('No')} <span class="muted" style="font-size:12px">${esc(r._s.reason)}</span>`), sortValue: r => (r._s.assignable ? 0 : 1) }]
    });
    el.addEventListener('change', ev => {
      const s = ev.target.closest('select.att'); if (!s) return;
      const e = store.employees.find(x => x.id === s.dataset.id), was = e.attendance;
      e.attendance = s.value; e.lastUpdated = store.stamp();
      let msg = `${e.name} marked ${s.value}`;
      if (s.value === 'Present') { const n = Engine.runQueue(); if (n) msg += ` – ${n} waiting task(s) auto-assigned`; }
      else if (was === 'Present') { const moved = Engine.release(e, s.value.toLowerCase()); if (moved.length) msg += ` – ${moved.length} open task(s) re-run through the engine`; }
      store.save(); Toast.success(msg); Nav.render();
    });
  });
})();
