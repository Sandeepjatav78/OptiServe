/* staffmanager.js – US011-US018, US049 (+ dashboard) */
(function () {
  const { esc, badge, act, pageHeader, panel, kpis } = UI;
  const SM = ['staffmanager'], SM_SA = ['staffmanager', 'superadmin'];
  const SKILLS = ['Cleaning', 'Inspection', 'Plumbing', 'Electrical', 'HVAC', 'Laundry', 'Guest Service', 'Room Setup', 'Maintenance'];
  const DESIGS = ['Floor Supervisor', 'Housekeeping Attendant', 'Attendant', 'Technician', 'Electrician', 'Plumber', 'HVAC Technician', 'Receptionist', 'Inventory Clerk'];
  const E = () => store.employees;
  const activeTasks = e => store.tasks.filter(t => t.assignedTo === e.name && t.status !== 'Completed').length;
  const stamp = () => store.stamp();

  Dashboards.staffmanager = el => {
    const c = k => E().filter(e => e.attendance === k).length;
    el.innerHTML = pageHeader('Staff Manager Dashboard', 'Workforce overview') +
      kpis([{ label: 'Total Staff', value: E().length, icon: 'users', go: 'employees' }, { label: 'Present Today', value: c('Present'), tone: 'success', icon: 'checkCircle', go: 'attendance' }, { label: 'Absent Today', value: c('Absent'), tone: 'danger', icon: 'xCircle', go: 'attendance' },
        { label: 'On Leave', value: c('On Leave'), tone: 'warning', icon: 'sun', go: 'attendance' }, { label: 'Unverified Skills', value: E().filter(e => !e.verified).length, tone: 'gold', icon: 'search', go: 'competency-verification' }]) +
      '<div class="grid-2">' + panel('Staff by Shift', UI.bars(['Morning', 'Evening', 'Night'].map(s => ({ label: s, value: E().filter(e => e.shift === s).length })))) +
      panel('Quick Actions', `<div class="quick-actions">${UI.go('Add Staff', 'employees')}${UI.go('Mark Attendance', 'attendance')}${UI.go('Assign Shifts', 'shifts')}${UI.go('Workload', 'workload-evaluation')}</div>`) + '</div>';
  };

  /* ---------- US011 Employee Management ---------- */
  function empModal(emp, done) {
    Modal.form({
      title: emp ? 'Edit Staff' : 'Add Staff', size: 'lg', initial: emp ? { name: emp.name, email: emp.email, designation: emp.designation, phone: emp.phone, status: emp.status } : { status: 'Active' },
      fields: [
        { name: 'name', label: 'Employee Name', rule: 'name' }, { name: 'email', label: 'Email', type: 'email', rule: 'email', validate: v => (E().some(e => e.email.toLowerCase() === v.toLowerCase() && (!emp || e.id !== emp.id)) ? 'Email already exists' : '') },
        { name: 'designation', label: 'Designation', type: 'select', options: DESIGNATIONS() }, { name: 'phone', label: 'Contact Number', type: 'tel', rule: 'phone', placeholder: 'Enter 10 digit contact number' },
        { name: 'status', label: 'Status', type: 'select', options: ['Active', 'Inactive'] }
      ],
      onSubmit: v => {
        if (emp) { Object.assign(emp, { name: v.name, email: v.email, designation: v.designation, phone: v.phone, status: v.status, lastUpdated: stamp() }); Toast.success('Employee updated successfully'); }
        else {
          const sc = { competency: 65, availability: 95, attendance: 100, workload: 100, shift: 80, total: 85 };
          E().unshift({ id: store.nextId('EMP', E(), 3), name: v.name, email: v.email, designation: v.designation, phone: v.phone, status: v.status, shift: 'Morning', attendance: 'Present', availability: 'Available', primarySkills: [], secondarySkills: [], tasksAssigned: 0, tasksCompleted: 0, attendancePct: 100, rating: 'A', workload: 0, verified: false, availabilityValidated: false, lastUpdated: stamp(), scores: sc });
          Toast.success('Employee added successfully'); store.notify('New employee ' + v.name + ' added');
        }
        store.save(); done();
      }
    });
  }
  const DESIGNATIONS = () => Array.from(new Set(DESIGS.concat(E().map(e => e.designation))));

  Nav.register('employees', 'Employee Management', SM, el => {
    el.innerHTML = pageHeader('Employee Management', 'Add and manage hotel staff', '<button class="btn btn-primary" id="add">+ Add Staff</button>') + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: E, pageSize: 8, search: { label: 'Employee Name', placeholder: 'Search by employee name', keys: ['name', 'phone', 'email'] },
      filters: [{ key: 'status', label: 'Status', options: ['Active', 'Inactive'], all: 'All Status' }, { key: 'designation', label: 'Designation', options: DESIGNATIONS(), all: 'All Designations' }],
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'Employee Name' }, { key: 'designation', label: 'Designation' }, { key: 'phone', label: 'Contact Number' }, { key: 'status', label: 'Status', render: r => badge(r.status) },
        { label: 'Actions', render: r => act('Edit', 'edit', r.id) + act(r.status === 'Active' ? 'Deactivate' : 'Activate', 'tog', r.id, r.status === 'Active' ? 'btn-danger-outline' : 'btn-success-outline') }],
      onAction: (a, id, r) => { if (a === 'edit') empModal(r, dt.refresh); else { r.status = r.status === 'Active' ? 'Inactive' : 'Active'; store.save(); Toast.success('Status updated successfully'); dt.refresh(); } }
    });
    el.querySelector('#add').onclick = () => empModal(null, dt.refresh);
  });

  /* ---------- US012 / US013 Competencies ---------- */
  Nav.register('competencies', 'Competencies', SM, el => {
    let tab = 'primary';
    el.innerHTML = pageHeader('Competency Management', 'Assign primary and secondary skills to employees (used by the assignment engine)') + UI.tabsHtml([{ id: 'primary', label: 'Primary Competencies' }, { id: 'secondary', label: 'Secondary Competencies' }], tab) + '<div id="tbl"></div>';
    let dt;
    function draw() {
      const key = tab === 'primary' ? 'primarySkills' : 'secondarySkills';
      dt = UI.dataTable(el.querySelector('#tbl'), {
        rows: E, pageSize: 8, search: { placeholder: 'Search employee or skill', keys: ['name', e => e[key].join(' ')] }, filters: [{ key: 'designation', label: 'Designation', options: DESIGNATIONS(), all: 'All' }],
        columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'Employee' }, { key: 'designation', label: 'Designation' }, { label: (tab === 'primary' ? 'Primary' : 'Secondary') + ' Skills', sort: false, render: r => UI.chips(r[key], tab === 'secondary') }, { label: 'Actions', render: r => act('Edit Skills', 'edit', r.id) }],
        onAction: (a, id, r) => Modal.form({
          title: `${tab === 'primary' ? 'Primary' : 'Secondary'} Competencies – ${r.name}`, initial: { skills: r[key] }, submitText: 'Save',
          fields: [{ name: 'skills', label: 'Skills', type: 'checkboxes', options: SKILLS, optional: tab === 'secondary' }],
          onSubmit: v => { r[key] = v.skills; if (tab === 'primary') r.secondarySkills = r.secondarySkills.filter(s => !v.skills.includes(s)); r.verified = false; r.lastUpdated = stamp(); store.save(); Toast.success('Competencies saved successfully'); dt.refresh(); }
        })
      });
    }
    draw();
    UI.bindTabs(el, t => { tab = t; draw(); });
  });

  /* ---------- US014 Shift Scheduling ---------- */
  Nav.register('shifts', 'Shift Schedule', SM, el => {
    el.innerHTML = pageHeader('Shift Schedule', 'Define shifts and assign staff', '<button class="btn btn-outline" id="assign">Assign Staff</button><button class="btn btn-primary" id="add">+ Add Shift</button>') + '<div id="tbl"></div>' + panel('Staff by Shift', '<div id="roster"></div>');
    const roster = () => { el.querySelector('#roster').innerHTML = UI.bars(store.shifts.map(s => ({ label: s.name, value: E().filter(e => e.shift === s.key).length }))); };
    roster();
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.shifts, pageSize: 8, search: { label: 'Shift Name', placeholder: 'Search shift', keys: ['name'] }, filters: [{ key: 'status', label: 'Status', options: ['Active', 'Inactive'], all: 'All Status' }],
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'Shift Name' }, { key: 'start', label: 'Start Time' }, { key: 'end', label: 'End Time' }, { label: 'Assigned Staff', sort: false, render: r => E().filter(e => e.shift === r.key).length + ' Staff' }, { key: 'status', label: 'Status', render: r => badge(r.status) },
        { label: 'Actions', render: r => act('Edit', 'edit', r.id) + act(r.status === 'Active' ? 'Deactivate' : 'Activate', 'tog', r.id) }],
      onAction: (a, id, r) => { if (a === 'tog') { r.status = r.status === 'Active' ? 'Inactive' : 'Active'; store.save(); Toast.success('Shift status updated'); dt.refresh(); } else shiftModal(r); }
    });
    function shiftModal(s) {
      Modal.form({
        title: s ? 'Edit Shift' : 'Add Shift', initial: s || { status: 'Active' },
        fields: [{ name: 'name', label: 'Shift Name', rule: 'title' }, { name: 'start', label: 'Start Time', type: 'time', rule: 'time' }, { name: 'end', label: 'End Time', type: 'time', rule: 'time' }, { name: 'status', label: 'Status', type: 'select', options: ['Active', 'Inactive'] }],
        onSubmit: v => {
          if (s) Object.assign(s, { name: v.name, start: v.start, end: v.end, status: v.status });
          else store.shifts.push({ id: store.nextId('SHF', store.shifts, 3), name: v.name, key: v.name.replace(/ Shift$/i, ''), start: v.start, end: v.end, status: v.status });
          store.save(); Toast.success('Shift saved successfully'); dt.refresh(); roster();
        }
      });
    }
    el.querySelector('#add').onclick = () => shiftModal(null);
    el.querySelector('#assign').onclick = () => Modal.form({
      title: 'Assign Staff to Shift', submitText: 'Assign',
      fields: [{ name: 'shift', label: 'Shift', type: 'select', options: store.shifts.filter(s => s.status === 'Active').map(s => ({ value: s.key, label: s.name })) }, { name: 'staff', label: 'Staff Members', type: 'checkboxes', vertical: true, options: E().filter(e => e.status === 'Active').map(e => ({ value: e.id, label: `${e.name} (currently ${e.shift})` })) }],
      onSubmit: v => { v.staff.forEach(id => { const e = E().find(x => x.id === id); e.shift = v.shift; e.lastUpdated = stamp(); }); store.save(); Toast.success(v.staff.length + ' staff assigned successfully'); dt.refresh(); roster(); }
    });
  });

  /* ---------- US015 Attendance & Availability ---------- */
  function attModal(emp, done) {
    Modal.form({
      title: emp ? 'Update Attendance – ' + emp.name : 'Mark Attendance', initial: emp ? { employee: emp.id, attendance: emp.attendance, availability: emp.availability, date: store.today() } : { date: store.today() },
      fields: [{ name: 'employee', label: 'Employee', type: 'select', options: E().map(e => ({ value: e.id, label: e.name })), disabled: !!emp }, { name: 'date', label: 'Date', type: 'date' },
        { name: 'attendance', label: 'Attendance Status', type: 'select', options: ['Present', 'Absent', 'On Leave'] }, { name: 'availability', label: 'Availability Status', type: 'select', options: ['Available', 'Occupied', 'Unavailable'] }],
      onSubmit: v => {
        const e = E().find(x => x.id === (emp ? emp.id : v.employee));
        e.attendance = v.attendance; e.availability = v.attendance === 'Present' ? v.availability : 'Unavailable'; e.lastUpdated = v.date + ' ' + new Date().toTimeString().slice(0, 5);
        store.save(); store.notify(`${e.name} marked ${v.attendance}`); Toast.success('Attendance saved successfully'); done();
      }
    });
  }
  Nav.register('attendance', 'Attendance & Availability', SM, el => {
    const c = k => E().filter(e => e.attendance === k).length;
    el.innerHTML = pageHeader('Attendance & Availability', 'Daily attendance and availability of staff', '<button class="btn btn-primary" id="mark">+ Mark Attendance</button>') + '<div id="kp"></div><div id="tbl"></div>';
    const kp = () => { el.querySelector('#kp').innerHTML = kpis([{ label: 'Total Staff', value: E().length }, { label: 'Present Today', value: c('Present'), tone: 'success' }, { label: 'Absent Today', value: c('Absent'), tone: 'danger' }, { label: 'On Leave', value: c('On Leave'), tone: 'warning' }, { label: 'Unavailable', value: E().filter(e => e.availability === 'Unavailable').length, tone: 'gold' }]); };
    kp();
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: E, pageSize: 10, search: { label: 'Employee Name', placeholder: 'Search by employee name', keys: ['name'] },
      filters: [{ key: 'availability', label: 'Availability Status', options: ['Available', 'Occupied', 'Unavailable'], all: 'All Status' }, { key: 'attendance', label: 'Attendance', options: ['Present', 'Absent', 'On Leave'], all: 'All' }, { key: 'lastUpdated', label: 'Date', options: [store.today()], all: 'All Dates', match: (r, v) => String(r.lastUpdated).startsWith(v) }],
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'Employee Name' }, { key: 'designation', label: 'Designation' }, { key: 'shift', label: 'Shift Type' }, { key: 'attendance', label: 'Attendance', render: r => badge(r.attendance) }, { key: 'availability', label: 'Availability', render: r => badge(r.availability) }, { key: 'lastUpdated', label: 'Last Updated', render: r => UI.fmtDate(r.lastUpdated) }, { label: 'Actions', render: r => act('Edit', 'edit', r.id) }],
      onAction: (a, id, r) => attModal(r, () => { dt.refresh(); kp(); })
    });
    el.querySelector('#mark').onclick = () => attModal(null, () => { dt.refresh(); kp(); });
  });

  /* ---------- US016 Competency Verification ---------- */
  Nav.register('competency-verification', 'Competency Verification', SM, el => {
    el.innerHTML = pageHeader('Competency Verification', 'Verify that declared skills are certified before staff become assignable') + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: E, pageSize: 8, search: { placeholder: 'Search employee', keys: ['name', 'designation'] }, filters: [{ key: 'verified', label: 'Verification', options: [{ value: 'true', label: 'Verified' }, { value: 'false', label: 'Pending' }], all: 'All' }],
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'Employee' }, { label: 'Primary Skills', sort: false, render: r => UI.chips(r.primarySkills) }, { label: 'Secondary Skills', sort: false, render: r => UI.chips(r.secondarySkills, true) },
        { key: 'verified', label: 'Verification', render: r => badge(r.verified ? 'Verified' : 'Pending') }, { label: 'Actions', render: r => act(r.verified ? 'Revoke' : 'Verify', 'v', r.id, r.verified ? 'btn-danger-outline' : 'btn-success-outline') }],
      onAction: (a, id, r) => { if (!r.verified && !r.primarySkills.length) return Toast.error('Add at least one primary competency before verifying'); r.verified = !r.verified; store.save(); Toast.success(r.verified ? 'Competencies verified successfully' : 'Verification revoked'); dt.refresh(); }
    });
  });

  /* ---------- US017 Availability Validation ---------- */
  Nav.register('availability-validation', 'Availability Validation', SM, el => {
    const eligible = e => e.attendance === 'Present' && e.availability !== 'Unavailable' && e.status === 'Active';
    el.innerHTML = pageHeader('Availability Validation', 'Validate shift, attendance and availability before staff are offered to the assignment engine') +
      kpis([{ label: 'Eligible Staff', value: E().filter(eligible).length, tone: 'success' }, { label: 'Excluded Staff', value: E().filter(e => !eligible(e)).length, tone: 'danger' }, { label: 'Validated', value: E().filter(e => e.availabilityValidated).length, tone: 'info' }]) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: E, pageSize: 8, search: { placeholder: 'Search employee', keys: ['name'] }, filters: [{ key: 'shift', label: 'Shift', options: ['Morning', 'Evening', 'Night'], all: 'All Shifts' }],
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'Employee' }, { key: 'shift', label: 'Shift' }, { key: 'attendance', label: 'Attendance', render: r => badge(r.attendance) }, { key: 'availability', label: 'Availability', render: r => badge(r.availability) },
        { label: 'Assignable', sort: false, render: r => badge(eligible(r) ? 'Eligible' : 'Excluded') }, { key: 'availabilityValidated', label: 'Validation', render: r => badge(r.availabilityValidated ? 'Valid' : 'Pending') }, { label: 'Actions', render: r => act(r.availabilityValidated ? 'Re-validate' : 'Validate', 'v', r.id) }],
      onAction: (a, id, r) => { r.availabilityValidated = true; r.lastUpdated = stamp(); store.save(); Toast.success('Availability validated successfully'); dt.refresh(); }
    });
  });

  /* ---------- US018 Workload Evaluation ---------- */
  Nav.register('workload-evaluation', 'Workload Evaluation', SM, el => {
    const band = w => (w >= 80 ? 'Overloaded' : w >= 50 ? 'Balanced' : 'Light');
    el.innerHTML = pageHeader('Workload Evaluation', 'Current workload of each employee (demo figures)') +
      kpis([{ label: 'Light', value: E().filter(e => band(e.workload) === 'Light').length, tone: 'success' }, { label: 'Balanced', value: E().filter(e => band(e.workload) === 'Balanced').length, tone: 'info' }, { label: 'Overloaded', value: E().filter(e => band(e.workload) === 'Overloaded').length, tone: 'danger' }]) + '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: E, pageSize: 8, search: { placeholder: 'Search employee', keys: ['name'] }, filters: [{ key: 'workload', label: 'Workload Band', options: ['Light', 'Balanced', 'Overloaded'], all: 'All', match: (r, v) => band(r.workload) === v }],
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'Employee' }, { key: 'designation', label: 'Designation' }, { label: 'Active Tasks', sort: false, render: r => activeTasks(r) }, { key: 'workload', label: 'Workload', render: r => `<div class="row" style="flex-wrap:nowrap">${UI.progress(r.workload)}<b>${r.workload}%</b></div>` }, { label: 'Band', sort: false, render: r => `<span class="badge b-${band(r.workload) === 'Overloaded' ? 'danger' : band(r.workload) === 'Balanced' ? 'info' : 'success'}">${band(r.workload)}</span>` }]
    });
  });

  /* ---------- US049 Workforce Analytics ---------- */
  Nav.register('workforce-analytics', 'Workforce Analytics', SM_SA, el => {
    const avg = Math.round(E().reduce((a, e) => a + e.attendancePct, 0) / E().length);
    const done = E().reduce((a, e) => a + e.tasksCompleted, 0), asg = E().reduce((a, e) => a + e.tasksAssigned, 0);
    el.innerHTML = pageHeader('Workforce Analytics', 'Performance, attendance and availability trends') +
      kpis([{ label: 'Total Staff', value: E().length, icon: 'users' }, { label: 'Avg Attendance', value: avg + '%', tone: 'success', icon: 'calendar' }, { label: 'Tasks Assigned', value: asg, tone: 'info', icon: 'clipboard' }, { label: 'Tasks Completed', value: done, tone: 'success', icon: 'checkCircle' }, { label: 'Top Rated (A)', value: E().filter(e => e.rating === 'A').length, tone: 'gold', icon: 'star' }]) +
      '<div class="grid-2">' + panel('Availability Mix', UI.donut(['Available', 'Occupied', 'Unavailable'].map(s => ({ label: s, value: E().filter(e => e.availability === s).length })), 'Staff')) + panel('Tasks Completed by Staff (Top 6)', UI.bars(E().slice().sort((a, b) => b.tasksCompleted - a.tasksCompleted).slice(0, 6).map(e => ({ label: e.name, value: e.tasksCompleted, tone: 'success' })))) + '</div><div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: E, pageSize: 8, search: { label: 'Employee Name', placeholder: 'Search by employee name', keys: ['name'] },
      filters: [{ key: 'rating', label: 'Performance Rating', options: ['A', 'B'], all: 'All Ratings' }, { key: 'availability', label: 'Availability Status', options: ['Available', 'Occupied', 'Unavailable'], all: 'All Status' }],
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'Employee Name' }, { key: 'tasksAssigned', label: 'Tasks Assigned' }, { key: 'tasksCompleted', label: 'Tasks Completed' }, { key: 'attendancePct', label: 'Attendance %', render: r => r.attendancePct + '%' }, { key: 'rating', label: 'Rating' }, { key: 'availability', label: 'Availability', render: r => badge(r.availability) }, { label: 'Actions', render: r => act('View Performance', 'view', r.id) }],
      onAction: (a, id, r) => Modal.open({ title: 'Performance – ' + r.name, body: UI.kv({ Designation: esc(r.designation), Shift: r.shift, 'Tasks Assigned': r.tasksAssigned, 'Tasks Completed': r.tasksCompleted, 'Attendance': r.attendancePct + '%', Rating: r.rating }) + '<h4 class="mt mb">Completion rate</h4>' + UI.bars([{ label: 'Completion', value: Math.round(r.tasksCompleted / Math.max(1, r.tasksAssigned) * 100), tone: 'success' }, { label: 'Attendance', value: r.attendancePct, tone: 'info' }, { label: 'Workload', value: r.workload, tone: 'warning' }]) })
    });
  });
})();
