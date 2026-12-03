/* admin.js – Super Admin screens: US002-US006, US019, US020 (+ shared assignment mode page) */
(function () {
  const { esc, badge, act, pageHeader, panel, kpis } = UI;
  const roleNames = () => store.roles.map(r => r.name);

  /* ---------- US002 User Management (+ create / edit modal) ---------- */
  function userModal(user, done) {
    const editing = !!user;
    Modal.form({
      title: editing ? 'Edit User' : 'Create New User', size: 'lg', submitText: editing ? 'Update' : 'Save',
      initial: user ? { name: user.name, email: user.email, phone: user.phone, role: user.role, status: user.status } : { status: 'Active' },
      fields: [
        { name: 'name', label: 'Full Name', rule: 'name' },
        { name: 'role', label: 'Role', type: 'select', options: roleNames() },
        { name: 'email', label: 'Email Address', type: 'email', rule: 'email', validate: v => (store.users.some(u => u.email.toLowerCase() === v.toLowerCase() && (!user || u.id !== user.id)) ? 'Email already exists' : '') },
        { name: 'status', label: 'Status', type: 'select', options: ['Active', 'Inactive'] },
        { name: 'phone', label: 'Mobile Number', type: 'tel', rule: 'phone', placeholder: 'Enter 10 digit mobile number' },
        { name: 'password', label: editing ? 'New Password (optional)' : 'Temporary Password', type: 'password', rule: 'password', optional: editing }
      ],
      onSubmit: v => {
        if (editing) {
          Object.assign(user, { name: v.name, email: v.email, phone: v.phone, role: v.role, roles: [v.role], status: v.status });
          store.notify('User ' + user.name + ' updated'); Toast.success('User updated successfully');
        } else {
          store.users.unshift({ id: store.nextId('USR', store.users, 3), username: v.email.split('@')[0].toLowerCase(), name: v.name, email: v.email, phone: v.phone, role: v.role, roles: [v.role], status: v.status });
          store.notify('User ' + v.name + ' created'); Toast.success('User created successfully');
        }
        store.save(); done();
      }
    });
  }

  /* ---------- US004 account status modal ---------- */
  function statusModal(user, done) {
    const active = user.status === 'Active';
    const m = Modal.open({ title: 'Update User Status', size: 'sm' });
    m.body.innerHTML = UI.kv({ 'User Name': esc(user.name), 'Current Status': badge(user.status) }) + '<div id="sf" class="mt"></div>';
    UI.form(m.body.querySelector('#sf'), {
      cols: 1, submitText: 'Update', onCancel: m.close,
      fields: [{ name: 'action', label: 'Action', type: 'radio', vertical: true, options: [{ value: 'toggle', label: active ? 'Deactivate Account (Block login access)' : 'Activate Account (Restore login access)' }] }],
      onSubmit: () => {
        user.status = active ? 'Inactive' : 'Active'; store.notify(`Account ${user.name} ${active ? 'deactivated' : 'activated'}`); store.save();
        Toast.success('Account ' + (active ? 'deactivated' : 'activated') + ' successfully'); m.close(); done();
      }
    });
  }

  Nav.register('users', 'User Management', ['superadmin'], el => {
    el.innerHTML = pageHeader('User Management', 'Create, edit and manage system users', '<button class="btn btn-primary" id="addUser">+ Add User</button>') + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.users, pageSize: 8, search: { placeholder: 'Search by name, email, number', keys: ['name', 'email', 'phone', 'username'] },
      filters: [{ key: 'role', label: 'Role', options: roleNames(), all: 'All Roles' }, { key: 'status', label: 'Status', options: ['Active', 'Inactive'], all: 'All Status' }],
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'Name' }, { key: 'email', label: 'Email' }, { key: 'phone', label: 'Number' }, { key: 'role', label: 'Role' },
        { key: 'status', label: 'Status', render: r => badge(r.status) },
        { label: 'Actions', render: r => act('Edit', 'edit', r.id) + act(r.status === 'Active' ? 'Deactivate' : 'Activate', 'status', r.id, r.status === 'Active' ? 'btn-danger-outline' : 'btn-success-outline') }],
      onAction: (a, id, r) => (a === 'edit' ? userModal(r, dt.refresh) : statusModal(r, dt.refresh))
    });
    el.querySelector('#addUser').onclick = () => userModal(null, dt.refresh);
  });

  Nav.register('account-status', 'Account Status', ['superadmin'], el => {
    el.innerHTML = pageHeader('Account Status Management', 'Activate or deactivate user accounts. Deactivated users cannot log in.') +
      kpis([{ label: 'Active Accounts', value: store.users.filter(u => u.status === 'Active').length, tone: 'success', icon: 'checkCircle' }, { label: 'Inactive Accounts', value: store.users.filter(u => u.status === 'Inactive').length, tone: 'danger', icon: 'ban' }]) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.users, pageSize: 8, search: { placeholder: 'Search user', keys: ['name', 'email', 'username'] }, filters: [{ key: 'status', label: 'Status', options: ['Active', 'Inactive'], all: 'All Status' }],
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'User Name' }, { key: 'username', label: 'Username' }, { key: 'role', label: 'Role' }, { key: 'status', label: 'Current Status', render: r => badge(r.status) },
        { label: 'Actions', render: r => act('Update Status', 'status', r.id) }],
      onAction: (a, id, r) => statusModal(r, () => Nav.refresh())
    });
  });

  /* ---------- US003 Roles & Permission Management ---------- */
  Nav.register('roles', 'Roles & Permissions', ['superadmin'], el => {
    el.innerHTML = pageHeader('Roles & Permission Management', 'Assign one or more roles to users') + '<div id="tbl"></div>' +
      panel('Role Permission Matrix', '<div class="table-wrap"><table class="tbl"><thead><tr><th>Role</th><th>Permissions</th><th>Users</th></tr></thead><tbody>' +
        store.roles.map(r => `<tr><td><b>${esc(r.name)}</b></td><td>${UI.chips(r.permissions)}</td><td>${store.users.filter(u => (u.roles || [u.role]).includes(r.name)).length}</td></tr>`).join('') + '</tbody></table></div>');
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.users, pageSize: 6, search: { placeholder: 'Search user', keys: ['name', 'email'] },
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'User' }, { key: 'email', label: 'Email' }, { label: 'Assigned Roles', sort: false, render: r => UI.chips(r.roles || [r.role], true) }, { label: 'Actions', render: r => act('Assign Roles', 'assign', r.id) }],
      onAction: (a, id, u) => Modal.form({
        title: 'Assign Roles & Permission', submitText: 'Assign', initial: { name: u.name, email: u.email, roles: u.roles || [u.role] },
        fields: [{ name: 'name', label: 'User Name', readonly: true }, { name: 'email', label: 'Email Address', readonly: true, optional: true }, { name: 'roles', label: 'Select Roles', type: 'checkboxes', vertical: true, options: roleNames() }],
        onSubmit: v => { u.roles = v.roles; u.role = v.roles[0]; store.notify('Roles updated for ' + u.name); store.save(); Toast.success('Roles assigned successfully'); Nav.refresh(); }
      })
    });
  });

  /* ---------- US005 / US006 Task Templates ---------- */
  function templateModal(t, done) {
    Modal.form({
      title: t ? 'Edit Task Template' : 'Create New Task Template', size: 'lg', submitText: 'Save',
      initial: t ? { name: t.name, category: t.category, duration: t.duration, priority: t.priority, skills: t.skills.join(', '), status: t.status, description: t.description } : { status: 'Active' },
      fields: [
        { name: 'name', label: 'Template Name', rule: 'title' }, { name: 'category', label: 'Category', type: 'select', options: ['Housekeeping', 'Maintenance', 'Guest Service', 'Inventory'] },
        { name: 'duration', label: 'Estimated Duration (min)', type: 'number', rule: 'qty', min: 1 }, { name: 'priority', label: 'Priority Level', type: 'select', options: ['Low', 'Medium', 'High', 'Critical'] },
        { name: 'skills', label: 'Skills Required', hint: 'Enter skills separated by commas.' }, { name: 'status', label: 'Status', type: 'select', options: ['Active', 'Inactive'] },
        { name: 'description', label: 'Description', type: 'textarea', rule: 'desc' }
      ],
      onSubmit: v => {
        const o = { name: v.name, category: v.category, duration: +v.duration, priority: v.priority, skills: v.skills.split(',').map(s => s.trim()).filter(Boolean), status: v.status, description: v.description, modifiedBy: 'Admin', modifiedDate: store.today() };
        if (t) Object.assign(t, o); else store.taskTemplates.unshift(Object.assign({ id: store.nextId('TPL', store.taskTemplates, 3) }, o));
        store.save(); store.notify('Task template "' + v.name + '" saved'); Toast.success('Task template saved successfully'); done();
      }
    });
  }
  Nav.register('templates', 'Task Templates', ['superadmin'], el => {
    el.innerHTML = pageHeader('Task Template Management', 'Standard operating tasks used by the assignment engine', '<button class="btn btn-primary" id="addT">+ Add Task Template</button>') + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.taskTemplates, pageSize: 8, search: { label: 'Search / Skills', placeholder: 'Template name or skill', keys: ['name', r => r.skills.join(' ')] },
      filters: [{ key: 'category', label: 'Category', options: ['Housekeeping', 'Maintenance', 'Guest Service', 'Inventory'], all: 'All Categories' }, { key: 'status', label: 'Status', options: ['Active', 'Inactive'], all: 'All Status' }],
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'name', label: 'Template Name' }, { key: 'category', label: 'Category' }, { key: 'duration', label: 'Duration' }, { label: 'Skills Required', sort: false, render: r => UI.chips(r.skills) },
        { key: 'status', label: 'Status', render: r => badge(r.status) }, { key: 'modifiedBy', label: 'Last Modified By' }, { key: 'modifiedDate', label: 'Last Modified', render: r => UI.fmtDate(r.modifiedDate) },
        { label: 'Actions', render: r => act('Edit', 'edit', r.id) + act('Delete', 'del', r.id, 'btn-danger-outline') }],
      onAction: (a, id, r) => (a === 'edit' ? templateModal(r, dt.refresh) : Modal.confirm({ title: 'Delete template', message: `Delete template <b>${esc(r.name)}</b>?`, danger: true, confirmText: 'Delete', onConfirm: () => { store.taskTemplates.splice(store.taskTemplates.indexOf(r), 1); store.save(); Toast.success('Template deleted successfully'); dt.refresh(); } }))
    });
    el.querySelector('#addT').onclick = () => templateModal(null, dt.refresh);
  });

  /* ---------- Task Configuration ---------- */
  Nav.register('task-config', 'Task Configuration', ['superadmin'], el => {
    const c = store.config.taskConfig;
    el.innerHTML = pageHeader('Task Configuration', 'Defaults used when tasks are generated or created') + UI.flow(['Guest Check-Out', 'Generated Task', 'Task Assignment', 'Monitoring', 'Completion'], 1) + panel('Task Defaults', '<div id="f"></div>');
    UI.form(el.querySelector('#f'), {
      submitText: 'Save Configuration', resetText: 'Reset',
      initial: { auto: c.autoGenerateOnCheckout, prio: c.defaultPriority, Low: c.sla.Low, Medium: c.sla.Medium, High: c.sla.High, Critical: c.sla.Critical, esc: c.escalationAfter },
      fields: [
        { name: 'auto', label: 'Auto-generate housekeeping task on check-out', type: 'select', options: ['Enabled', 'Disabled'] }, { name: 'prio', label: 'Default Priority', type: 'select', options: ['Low', 'Medium', 'High', 'Critical'] },
        { name: 'Low', label: 'SLA – Low (minutes)', type: 'number', rule: 'qty' }, { name: 'Medium', label: 'SLA – Medium (minutes)', type: 'number', rule: 'qty' },
        { name: 'High', label: 'SLA – High (minutes)', type: 'number', rule: 'qty' }, { name: 'Critical', label: 'SLA – Critical (minutes)', type: 'number', rule: 'qty' },
        { name: 'esc', label: 'Auto-escalate overdue tasks after (minutes)', type: 'number', rule: 'qty' }
      ],
      onSubmit: v => { Object.assign(c, { autoGenerateOnCheckout: v.auto, defaultPriority: v.prio, sla: { Low: +v.Low, Medium: +v.Medium, High: +v.High, Critical: +v.Critical }, escalationAfter: +v.esc }); store.save(); Toast.success('Task configuration saved successfully'); }
    });
  });

  /* ---------- US019 Assignment Engine Configuration (visual only) ---------- */
  Nav.register('engine', 'Assignment Engine', ['superadmin'], el => {
    const e = store.config.engine, w = e.weights;
    const factors = [['competency', 'Competencies'], ['availability', 'Availability'], ['attendance', 'Attendance'], ['workload', 'Workload'], ['shift', 'Shift Availability']];
    el.innerHTML = pageHeader('Assignment Engine Configuration', 'Define how much each factor contributes to staff recommendations (visual configuration only in Sprint 1)') +
      UI.flow(['Task Created', 'Engine Evaluates Factors', 'Ranking Table', 'Supervisor Assigns'], 1) +
      panel('Factor Weights', `<div id="sl">${factors.map(f => `<div class="slider-row"><label><b>${f[1]}</b></label><input type="range" min="0" max="100" value="${w[f[0]]}" data-k="${f[0]}"><span class="val" id="v_${f[0]}">${w[f[0]]}%</span></div>`).join('')}</div>
        <div class="row mt"><b>Total:</b> <span id="tot" class="badge b-success">100%</span><span class="muted" id="totmsg">Weights must add up to 100%.</span></div>
        <div class="form-grid mt"><div class="field"><label class="lbl">Auto-assign tasks</label><select id="auto">${UI.options(['Enabled', 'Disabled'], e.autoAssign)}</select></div>
        <div class="field"><label class="lbl">Maximum workload %<span class="req">*</span></label><input id="maxw" type="number" value="${e.maxWorkload}"><div class="field-error" id="maxerr"></div></div></div>
        <div class="form-actions mt"><button class="btn btn-primary" id="save">Save Configuration</button><button class="btn btn-outline" id="rst">Reset</button></div>`);
    const sl = () => Array.from(el.querySelectorAll('#sl input'));
    const total = () => sl().reduce((a, i) => a + +i.value, 0);
    const upd = () => { const t = total(); sl().forEach(i => { el.querySelector('#v_' + i.dataset.k).textContent = i.value + '%'; }); const b = el.querySelector('#tot'); b.textContent = t + '%'; b.className = 'badge ' + (t === 100 ? 'b-success' : 'b-danger'); };
    sl().forEach(i => i.addEventListener('input', upd));
    el.querySelector('#rst').onclick = () => Nav.refresh();
    el.querySelector('#save').onclick = () => {
      const mw = +el.querySelector('#maxw').value, box = el.querySelector('#maxw').closest('.field');
      const bad = !(mw > 0 && mw <= 100); box.classList.toggle('invalid', bad); el.querySelector('#maxerr').textContent = bad ? 'Enter a value between 1 and 100' : '';
      if (bad) return Toast.error('Please fix the highlighted errors');
      if (total() !== 100) return Toast.error('Factor weights must total 100%');
      sl().forEach(i => { w[i.dataset.k] = +i.value; }); e.autoAssign = el.querySelector('#auto').value; e.maxWorkload = mw; store.save(); Toast.success('Engine configuration saved successfully');
    };
  });

  /* ---------- US020 Assignment Mode (also Staff Manager "Engine Settings") ---------- */
  Nav.register('assignment-mode', 'Assignment Mode Configuration', ['superadmin', 'staffmanager'], el => {
    const modes = [
      ['primary', 'Primary Skills Based Allocation', 'Prioritize assigning staff based on their primary skills and qualifications.', 'The system will prioritize employees with the selected skill criteria. If no suitable employee is available, secondary skills may be considered based on system rules.'],
      ['time', 'Time Based Allocation', 'Prioritize assignment based on shift timings, available hours, and workload capacity.', 'When enabled, the system will assign staff based on their availability, current workload, and expected completion speed considering shift schedules and working hours.']
    ];
    let sel = store.config.assignmentMode;
    el.innerHTML = pageHeader('Engine Settings', 'Assignment Mode Configuration – configure how the system automatically assigns staff to operational tasks') + '<div id="cards"></div><div class="form-actions"><button class="btn btn-primary" id="save">Save Changes</button><button class="btn btn-outline" id="cancel">Cancel</button></div>';
    const draw = () => { el.querySelector('#cards').innerHTML = modes.map(m => `<label class="radio-card ${sel === m[0] ? 'selected' : ''}"><div class="rc-title"><input type="radio" name="mode" value="${m[0]}" ${sel === m[0] ? 'checked' : ''}>${m[1]}</div><p>${m[2]}</p><div class="info">ⓘ ${m[3]}</div></label>`).join(''); };
    draw();
    el.querySelector('#cards').addEventListener('change', e => { sel = e.target.value; draw(); });
    el.querySelector('#cancel').onclick = () => { sel = store.config.assignmentMode; draw(); };
    el.querySelector('#save').onclick = () => { store.config.assignmentMode = sel; store.save(); store.notify('Assignment mode set to ' + (sel === 'primary' ? 'Primary Skills' : 'Time Based')); Toast.success('Assignment mode saved successfully'); };
  });
})();
