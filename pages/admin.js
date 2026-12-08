/* admin.js – Super Admin: Dashboard (Unified Operations), User Management, Tasks (templates + settings).
   Assignments page lives in shared.js (also used by the Staff Manager). */
(function () {
  const { esc, badge, act, pageHeader, panel, kpis } = UI;
  const SA = ['superadmin'];
  const ROLES = () => store.roles.map(r => r.name);

  /* ---------- Dashboard = Unified Operations ---------- */
  Dashboards.superadmin = el => {
    const t = store.tasks, today = store.today();
    const openT = t.filter(Shared.open), waiting = t.filter(x => x.status === 'Waiting'), alerts = waiting.filter(Engine.isAlert);
    const autoToday = store.assignments.filter(a => a.time.startsWith(today));
    const onShift = store.employees.filter(e => Engine.staffState(e).onShift && e.attendance === 'Present' && e.status === 'Active');
    const low = store.inventory.filter(store.lowStock), m = Engine.MODES[Engine.mode()];
    el.innerHTML = pageHeader('Unified Operations Dashboard', `Hotel-wide view · ${m.label} mode`, UI.go('Assignments', 'assignments', '', 'btn-primary')) +
      kpis([
        { label: 'Users', value: store.users.filter(u => u.status === 'Active').length, sub: store.users.length + ' total', icon: 'users', go: 'users' },
        { label: 'Open Tasks', value: openT.length, icon: 'clipboard', tone: 'info', go: 'assignments' },
        { label: 'Auto-Assigned Today', value: autoToday.length, icon: 'cpu', tone: 'success', go: 'assignments' },
        { label: 'Waiting Queue', value: waiting.length, sub: alerts.length + ' alert(s)', icon: 'hourglass', tone: waiting.length ? 'warning' : '', go: 'assignments' },
        { label: 'Staff On Shift', value: onShift.length, icon: 'user', tone: 'gold', go: 'workforce-analytics' },
        { label: 'Low Stock Items', value: low.length, icon: 'package', tone: low.length ? 'danger' : '', go: 'inventory-analytics' }
      ]) +
      (alerts.length ? alerts.slice(0, 3).map(x => `<div class="threshold-alert"><span><b>${esc(x.id)} ${esc(x.name)}</b> (${esc(Shared.loc(x))}) unassigned for ${Engine.waitMins(x)} min – ${esc(x.waitingReason)}</span><a class="btn btn-sm btn-outline" href="#/task-details?id=${esc(x.id)}">View</a></div>`).join('') : '') +
      '<div class="grid-2"><div>' +
      panel('Floor-wise Open Tasks', UI.bars([1, 2, 3, 4, 5].map(f => ({ label: 'Floor ' + f, value: openT.filter(x => x.floor === f).length })))) +
      panel('Tasks by Status', UI.donut(['Waiting', 'Assigned', 'In Progress', 'Completed'].map(s => ({ label: s, value: t.filter(x => x.status === s).length })), 'Tasks')) +
      '</div><div>' +
      panel('Assignment Mode', `<p style="margin:0 0 12px"><span class="mode-pill">${Icon.svg('cpu', 14)}${esc(m.label)}</span></p>${Shared.weightsHtml(Engine.mode())}`, UI.go('Change', 'assignments', '', 'btn-outline btn-sm')) +
      panel('Recent Auto-Assignments', `<table class="mini-table"><thead><tr><th>Time</th><th>Task</th><th>Staff</th><th>Score</th></tr></thead><tbody>${store.assignments.slice(0, 6).map(a => `<tr><td>${esc(a.time.slice(11))}</td><td>${esc(a.taskId)} ${esc(a.task)}</td><td>${esc(a.employee)}</td><td>${a.score == null ? badge('Override') : a.score}</td></tr>`).join('') || '<tr><td colspan="4" class="muted">No assignments yet</td></tr>'}</tbody></table>`) +
      '</div></div>' +
      panel('Quick Actions', `<div class="quick-actions">${UI.go('User Management', 'users')}${UI.go('Tasks', 'task-setup')}${UI.go('Assignments', 'assignments')}${UI.go('Workforce Analytics', 'workforce-analytics')}${UI.go('Inventory Analytics', 'inventory-analytics')}</div>`);
  };

  /* ---------- User Management ---------- */
  const floorOpts = [1, 2, 3, 4, 5].map(f => ({ value: String(f), label: 'Floor ' + f }));
  function userForm(u) {
    const isFS = r => r === 'Floor Supervisor';
    const modal = Modal.form({
      title: u ? 'Edit User – ' + u.name : 'Add User', submitText: u ? 'Save Changes' : 'Create User',
      initial: u ? Object.assign({}, u, { floors: (u.floors || []).map(String) }) : { floors: [] },
      fields: [
        { name: 'name', label: 'Full Name', rule: 'name' }, { name: 'username', label: 'Username', validate: (v) => (!/^[a-z0-9._]{3,20}$/.test(v) ? '3–20 lowercase letters, digits, dot or underscore' : store.users.some(x => x.username === v && (!u || x.id !== u.id)) ? 'Username already exists' : '') },
        { name: 'email', label: 'Email', type: 'email', rule: 'email', validate: v => (store.users.some(x => x.email.toLowerCase() === v.toLowerCase() && (!u || x.id !== u.id)) ? 'Email already in use' : '') },
        { name: 'phone', label: 'Contact Number', type: 'tel', rule: 'phone' },
        { name: 'role', label: 'Role', type: 'select', options: ROLES().filter(r => r !== 'Super Admin' || (u && u.role === r)), hint: 'One role per user' },
        { name: 'floors', label: 'Assigned Floors (Floor Supervisor only, max 2)', type: 'checkboxes', options: floorOpts, optional: true,
          validate: (v, all) => (isFS(all.role) && (!v.length || v.length > 2) ? 'Select 1 or 2 floors' : '') }
      ].concat(u ? [] : [{ name: 'password', label: 'Temporary Password', type: 'password', rule: 'password' }]),
      onChange: (name, value, f) => {
        if (name !== 'role') return;
        const floors = f.form.querySelector('[data-field="floors"]');
        const showFloors = isFS(value);
        floors.classList.toggle('hidden', !showFloors);
        if (!showFloors) f.form.querySelectorAll('[name="floors"]').forEach(input => { input.checked = false; });
      },
      onSubmit: v => {
        if (isFS(v.role) && (!v.floors.length || v.floors.length > 2)) { Toast.error('Select 1 or 2 floors for a Floor Supervisor'); return false; }
        const floors = isFS(v.role) ? v.floors.map(Number).sort() : [];
        if (floors.length) {
          const clash = store.users.filter(x => x.status === 'Active' && x.role === 'Floor Supervisor' && (!u || x.id !== u.id) && x.floors.some(f => floors.includes(f)));
          if (clash.length) Toast.warning(`Note: ${clash.map(c => c.name).join(', ')} also supervises ${Auth.floorLabel(floors.filter(f => clash.some(c => c.floors.includes(f))))}. Deactivate them if this is a replacement.`);
        }
        if (u) Object.assign(u, { name: v.name, username: v.username, email: v.email, phone: v.phone, role: v.role, floors });
        else store.users.unshift({ id: store.nextId('USR', store.users, 3), username: v.username, name: v.name, email: v.email, phone: v.phone, role: v.role, floors, status: 'Active', password: v.password, created: store.today() });
        store.save(); Toast.success(u ? 'User updated' : 'User created'); Nav.render();
      }
    });
    modal.body.querySelector('[data-field="floors"]').classList.toggle('hidden', !isFS(u && u.role));
  }
  Nav.register('users', 'User Management', SA, el => {
    el.innerHTML = pageHeader('User Management', 'Create system users, assign one role each and control account access', '<button class="btn btn-primary" id="add">' + Icon.svg('plus', 16) + 'Add User</button>') +
      kpis([{ label: 'Total Users', value: store.users.length, icon: 'users' }, { label: 'Active', value: store.users.filter(u => u.status === 'Active').length, icon: 'checkCircle', tone: 'success' }, { label: 'Inactive', value: store.users.filter(u => u.status !== 'Active').length, icon: 'ban', tone: 'danger' }, { label: 'Floor Supervisors', value: store.users.filter(u => u.role === 'Floor Supervisor' && u.status === 'Active').length, icon: 'layers', tone: 'gold' }]) +
      '<div id="tbl"></div>';
    el.querySelector('#add').onclick = () => userForm();
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.users, pageSize: 10, search: { label: 'Name / Username / Email', placeholder: 'Search users', keys: ['name', 'username', 'email'] },
      filters: [{ key: 'role', label: 'Role', options: ROLES(), all: 'All Roles' }, { key: 'status', label: 'Status', options: ['Active', 'Inactive'], all: 'All Status' }],
      columns: [{ key: 'id', label: 'User ID' }, { key: 'name', label: 'Name' }, { key: 'username', label: 'Username' }, { key: 'email', label: 'Email' }, { key: 'role', label: 'Role' },
        { key: 'floors', label: 'Floors', render: u => (u.floors && u.floors.length ? esc(u.floors.join(', ')) : '<span class="muted">—</span>'), sort: false },
        { key: 'status', label: 'Status', render: u => badge(u.status) },
        { label: 'Actions', sort: false, render: u => `<div class="row" style="gap:6px;flex-wrap:nowrap">${act('Edit', 'edit', u.id)}${u.status === 'Active' ? act('Deactivate', 'deact', u.id, 'btn-danger-outline') : act('Activate', 'activate', u.id, 'btn-success-outline') + act('Delete', 'del', u.id, 'btn-danger')}</div>` }],
      onAction: (a, id, u) => {
        const me = Auth.session();
        if (a === 'edit') return userForm(u);
        if (a === 'deact') {
          if (u.id === me.userId) return Toast.error('You cannot deactivate your own account');
          return Modal.confirm({ title: 'Deactivate user', message: `Deactivate <b>${esc(u.name)}</b>? They will not be able to log in.`, danger: true, confirmText: 'Deactivate', onConfirm: () => { u.status = 'Inactive'; store.save(); Toast.success(u.name + ' deactivated'); Nav.render(); } });
        }
        if (a === 'activate') { u.status = 'Active'; store.save(); Toast.success(u.name + ' activated'); return Nav.render(); }
        if (a === 'del') Modal.confirm({ title: 'Delete user permanently', message: `Permanently delete <b>${esc(u.name)}</b>? This cannot be undone. Their name stays in task and request history.`, danger: true, confirmText: 'Delete', onConfirm: () => { store.users.splice(store.users.indexOf(u), 1); store.save(); Toast.success('User deleted'); Nav.render(); } });
      }
    });
  });

  /* ---------- Tasks: templates + settings ---------- */
  const SKILLS = ['Cleaning', 'Laundry', 'Room Setup', 'Guest Service', 'Electrical', 'HVAC', 'Plumbing', 'Maintenance'];
  const CATS = ['Housekeeping', 'Guest Service', 'Maintenance', 'Inventory'];
  function tplForm(t) {
    Modal.form({
      title: t ? 'Edit Template – ' + t.name : 'Add Task Template', submitText: t ? 'Save Changes' : 'Create Template', initial: t || { duration: 30 },
      fields: [
        { name: 'name', label: 'Template Name', rule: 'title', validate: v => (store.taskTemplates.some(x => x.name.toLowerCase() === v.toLowerCase() && (!t || x.id !== t.id)) ? 'A template with this name exists' : '') },
        { name: 'category', label: 'Category', type: 'select', options: CATS },
        { name: 'duration', label: 'Estimated Duration (min)', type: 'number', min: 5, max: 480, validate: v => (+v < 5 || +v > 480 ? 'Enter 5 – 480 minutes' : '') },
        { name: 'priority', label: 'Default Priority', type: 'select', options: Engine.PRIORITIES },
        { name: 'skills', label: 'Required Skills (staff with any of these as primary or secondary skill qualify)', type: 'checkboxes', options: SKILLS },
        { name: 'description', label: 'Description', type: 'textarea', rule: 'desc' }
      ],
      onSubmit: v => {
        const data = { name: v.name, category: v.category, duration: +v.duration, priority: v.priority, skills: v.skills, description: v.description, modifiedBy: Auth.session().name, modifiedDate: store.today() };
        if (t) Object.assign(t, data); else store.taskTemplates.push(Object.assign({ id: store.nextId('TPL', store.taskTemplates, 3), usedFor: '', system: false }, data));
        store.save(); Toast.success(t ? 'Template updated' : 'Template created'); Nav.render();
      }
    });
  }
  Nav.register('task-setup', 'Tasks', SA, el => {
    const c = store.config;
    el.innerHTML = pageHeader('Tasks', 'Task templates define what a task needs – the engine uses the required skills and duration to pick staff.', '<button class="btn btn-primary" id="add">' + Icon.svg('plus', 16) + 'Add Template</button>') +
      panel('Task Templates', '<div id="tbl"></div>') +
      '<div class="grid-2"><div>' + panel('Task Generation', '<div id="gen"></div>') + '</div><div>' + panel('Deadline (SLA) per Priority', '<div id="sla"></div>') + '</div></div>';
    el.querySelector('#add').onclick = () => tplForm();
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.taskTemplates, pageSize: 8, search: { placeholder: 'Search template', keys: ['name', 'category', t => t.skills.join(' ')] },
      filters: [{ key: 'category', label: 'Category', options: CATS, all: 'All Categories' }],
      columns: [{ key: 'id', label: 'ID' }, { key: 'name', label: 'Template', render: t => `<b>${esc(t.name)}</b>${t.usedFor ? `<div class="muted" style="font-size:12px">${esc(t.usedFor)}</div>` : ''}` }, { key: 'category', label: 'Category' },
        { key: 'skills', label: 'Required Skills', render: t => UI.chips(t.skills), sort: false }, { key: 'duration', label: 'Duration', render: t => t.duration + ' min' }, { key: 'priority', label: 'Default Priority', render: t => badge(t.priority) },
        { label: 'Actions', sort: false, render: t => `<div class="row" style="gap:6px;flex-wrap:nowrap">${act('Edit', 'edit', t.id)}${t.system ? '' : act('Delete', 'del', t.id, 'btn-danger-outline')}</div>` }],
      onAction: (a, id, t) => {
        if (a === 'edit') return tplForm(t);
        if (store.tasks.some(x => x.templateId === t.id && Shared.open(x))) return Toast.error('Template is used by open tasks and cannot be deleted');
        Modal.confirm({ title: 'Delete template', message: `Delete <b>${esc(t.name)}</b>?`, danger: true, confirmText: 'Delete', onConfirm: () => { store.taskTemplates.splice(store.taskTemplates.indexOf(t), 1); store.save(); Toast.success('Template deleted'); Nav.render(); } });
      }
    });
    UI.form(el.querySelector('#gen'), {
      cols: 1, submitText: 'Save', initial: { auto: c.autoGenerateOnCheckout },
      fields: [{ name: 'auto', label: 'Auto-generate a Room Cleaning task on guest check-out', type: 'radio', options: ['Enabled', 'Disabled'] }],
      onSubmit: v => { c.autoGenerateOnCheckout = v.auto; store.save(); Toast.success('Task generation setting saved'); }
    });
    UI.form(el.querySelector('#sla'), {
      submitText: 'Save SLA', initial: c.sla,
      fields: Engine.PRIORITIES.map(p => ({ name: p, label: p + ' (minutes)', type: 'number', min: 10, max: 1440, validate: v => (+v < 10 || +v > 1440 ? '10 – 1440 minutes' : '') })),
      onSubmit: v => {
        const n = Engine.PRIORITIES.map(p => +v[p]);
        if (n.some((x, i) => i && x > n[i - 1])) { Toast.error('Higher priority must have an equal or shorter deadline'); return; }
        Engine.PRIORITIES.forEach(p => { c.sla[p] = +v[p]; }); store.save(); Toast.success('SLA saved – applies to new tasks');
      }
    });
  });
})();
