/* receptionist.js – US007-US010 + dashboard, room status, guest history */
(function () {
  const { esc, badge, act, pageHeader, panel, kpis } = UI;
  const R = ['receptionist'];
  const hhmm = () => new Date().toTimeString().slice(0, 5);
  const activeBookings = () => store.occupancy.filter(b => b.status === 'Checked-In');
  const linked = sr => store.tasks.find(t => t.sourceRef === sr.id);
  const srStatus = sr => { const t = linked(sr); return t ? t.status : 'New'; };
  const srRows = () => store.serviceRequests.map(sr => { const t = linked(sr); return Object.assign({}, sr, { status: srStatus(sr), taskId: t ? t.id : '', assignedTo: t ? t.assignedTo : '' }); });
  /** Message shown after a task is generated: who the engine picked, or that it is waiting. */
  const assignedMsg = (t, res) => (res.ok ? `Task <b>${t.id}</b> was auto-assigned to <b>${esc(res.staff.name)}</b> (score ${res.score}).` : `Task <b>${t.id}</b> is <b>waiting for staff</b> – ${esc(res.reason)}. It will be assigned automatically.`);

  Dashboards.receptionist = el => {
    const today = store.today();
    const checkedInToday = store.occupancy.filter(b => b.checkIn === today && b.status === 'Checked-In').length + store.activities.filter(a => a.action === 'Check-In').length;
    const checkedOutToday = store.occupancy.filter(b => b.status === 'Checked-Out' && b.checkOut === today).length + 1;
    const pending = store.serviceRequests.filter(s => srStatus(s) !== 'Completed').length;
    el.innerHTML = pageHeader('Receptionist Dashboard', 'Front-desk overview') +
      kpis([{ label: 'Checked-In Today', value: checkedInToday, icon: 'login', tone: 'info', go: 'checkin' }, { label: 'Checked-Out Today', value: checkedOutToday, icon: 'door', go: 'checkout' },
        { label: 'Active Guests', value: activeBookings().length, icon: 'users', tone: 'success', go: 'guest-history' }, { label: 'Available Rooms', value: store.rooms.filter(r => r.status === 'Available').length, icon: 'bed', tone: 'success', go: 'room-status' },
        { label: 'Occupied Rooms', value: store.rooms.filter(r => r.status === 'Occupied').length, icon: 'key', tone: 'gold', go: 'room-status' }, { label: 'Pending Requests', value: pending, icon: 'wrench', tone: 'warning', go: 'service-requests' }]) +
      '<div class="grid-2"><div>' + panel('Quick Actions', `<div class="quick-actions">${UI.go('New Check-In', 'checkin')}${UI.go('New Check-Out', 'checkout')}${UI.go('Create Service Request', 'service-requests')}${UI.go('Search Guest', 'guest-history')}${UI.go('Generated Tasks', 'generated-tasks')}${UI.go('Room Status', 'room-status')}</div>`) +
      panel('Recent Activities', `<table class="mini-table"><thead><tr><th>Time</th><th>Guest Name</th><th>Action</th><th>Room No.</th></tr></thead><tbody>${store.activities.slice(0, 6).map(a => `<tr><td>${esc(a.time)}</td><td>${esc(a.guest)}</td><td>${esc(a.action)}</td><td>${esc(a.room)}</td></tr>`).join('')}</tbody></table>`) +
      '</div><div>' + panel('Recent Requests', `<table class="mini-table"><thead><tr><th>Request ID</th><th>Room No.</th><th>Type</th><th>Status</th></tr></thead><tbody>${srRows().slice(0, 7).map(s => `<tr><td>${esc(s.id)}</td><td>${esc(s.room)}</td><td>${esc(s.category)}</td><td>${badge(s.status)}</td></tr>`).join('')}</tbody></table>`, UI.go('View all', 'service-requests', '', 'btn-outline btn-sm')) + '</div></div>';
  };

  /* ---------- US007 Guest Check-In ---------- */
  const availRooms = type => store.rooms.filter(r => r.status === 'Available' && (!type || r.type === type)).map(r => ({ value: r.number, label: `${r.number} (Floor ${r.floor})` }));
  Nav.register('checkin', 'Guest Check-In', R, el => {
    el.innerHTML = pageHeader('Guest Check-In', 'Register an arriving guest and allocate an available room') + UI.flow(['Guest Check-In', 'Room Occupied', 'Occupancy Dashboard updates'], 0) + '<div id="msg"></div>' + panel('Guest Details', '<div id="f"></div>');
    const api = UI.form(el.querySelector('#f'), {
      submitText: 'Check-In', cancelText: 'Cancel', onCancel: () => api.reset(), initial: { checkIn: store.today() },
      fields: [
        { name: 'guest', label: 'Guest Name', rule: 'name' }, { name: 'roomType', label: 'Room Type', type: 'select', options: ['Standard', 'Deluxe', 'Suite'] },
        { name: 'mobile', label: 'Mobile Number', type: 'tel', rule: 'phone' }, { name: 'roomNumber', label: 'Room Number', type: 'select', options: availRooms(), placeholder: 'Select available room' },
        { name: 'idType', label: 'ID Proof Type', type: 'select', options: ['Aadhaar Card', 'Passport', 'Driving License', 'Voter ID'] }, { name: 'idNumber', label: 'ID Number', rule: 'alnum' },
        { name: 'checkIn', label: 'Check-In Date', type: 'date', min: store.today(), validate: v => (v < store.today() ? 'Check-In date cannot be in the past' : '') }, { name: 'nights', label: 'Duration (Nights)', type: 'select', options: Array.from({ length: 14 }, (_, i) => ({ value: i + 1, label: (i + 1) + (i ? ' nights' : ' night') })) }
      ],
      onChange: (n, v, f) => { if (n === 'roomType') f.setOptions('roomNumber', availRooms(v), '', 'Select available room'); },
      onSubmit: (v, f) => {
        const room = store.rooms.find(r => String(r.number) === String(v.roomNumber));
        if (!room || room.status !== 'Available') { f.showError('roomNumber', 'Selected room is no longer available'); return; }
        if (room.type !== v.roomType) { f.showError('roomNumber', 'Room does not match the selected room type'); return; }
        room.status = 'Occupied'; room.guest = v.guest;
        const b = { id: store.nextId('BK', store.occupancy, 4, 1001), guest: v.guest, mobile: v.mobile, room: room.number, roomType: room.type, idType: v.idType, idNumber: v.idNumber, checkIn: v.checkIn, nights: +v.nights, checkOut: UI.addDays(v.checkIn, +v.nights), status: 'Checked-In' };
        store.occupancy.unshift(b); store.activities.unshift({ time: hhmm(), guest: v.guest, action: 'Check-In', room: room.number });
        store.notify(`${v.guest} checked in to room ${room.number}`); store.save();
        Toast.success('Guest checked in successfully');
        el.querySelector('#msg').innerHTML = `<div class="alert alert-success"><b>${esc(v.guest)}</b> checked in to room <b>${room.number}</b> (Booking ${b.id}). Room occupancy has been updated.<span class="spacer"></span>${UI.go('View Room Status', 'room-status', 'q=' + room.number, 'btn-outline btn-sm')}</div>`;
        f.reset(); f.setValue('checkIn', store.today()); f.setOptions('roomNumber', availRooms(), '', 'Select available room');
      }
    });
  });

  /* ---------- US008 Guest Check-Out ---------- */
  Nav.register('checkout', 'Guest Check-Out', R, el => {
    el.innerHTML = pageHeader('Guest Check-Out', 'Verify and complete guest departure. A housekeeping task is generated automatically.') + UI.flow(['Guest Check-Out', 'Task Generated', 'Auto-Assigned', 'Completed', 'Room Inspection'], 0) +
      '<div id="msg"></div><div id="detail"></div>' + panel('In-house Guests', '<div id="tbl"></div>');
    const detail = el.querySelector('#detail'), msg = el.querySelector('#msg');
    function show(b) {
      msg.innerHTML = '';
      const today = store.today(), earliestCheckout = b.checkIn || today;
      detail.innerHTML = panel('Guest Details & Check-Out Verification', `<div class="grid-2"><div>${UI.kv({ 'Guest Name': esc(b.guest), 'Room Number': b.room, 'Booking ID': b.id, 'Check-In Date': UI.fmtDate(b.checkIn) })}
        <div class="field" id="checkoutDateField"><label class="lbl" for="checkoutDate">Check-Out Date<span class="req">*</span></label><input id="checkoutDate" type="date" value="${today}" min="${earliestCheckout}" max="${today}" autocomplete="off"><div class="field-error" id="checkoutDateError"></div></div></div>
        <div><h4 style="margin-bottom:8px">Check-Out Verification</h4><div class="check-group vertical">${['Room Vacated', 'Payment Completed', 'Keys Returned'].map(c => `<label class="chk"><input type="checkbox" class="vf"> ${c}</label>`).join('')}</div><div class="field-error" id="verr" style="display:none;color:var(--danger)">Complete all verification checks to proceed</div></div></div>
        <div class="form-actions mt"><button class="btn btn-primary" id="doOut">Check-Out</button><button class="btn btn-outline" id="cancelOut">Cancel</button></div>`);
      detail.scrollIntoView && detail.scrollIntoView({ behavior: 'smooth' });
      detail.querySelector('#cancelOut').onclick = () => { detail.innerHTML = ''; };
      detail.querySelector('#doOut').onclick = () => {
        const checkoutDate = detail.querySelector('#checkoutDate').value;
        const dateError = !checkoutDate ? 'Check-Out date is required' : checkoutDate < earliestCheckout ? 'Check-Out date cannot be before Check-In' : checkoutDate > store.today() ? 'Check-Out date cannot be in the future' : '';
        const dateField = detail.querySelector('#checkoutDateField');
        dateField.classList.toggle('invalid', !!dateError);
        detail.querySelector('#checkoutDateError').textContent = dateError;
        if (dateError) { detail.querySelector('#checkoutDate').focus(); return Toast.error('Please enter a valid check-out date'); }
        const all = Array.from(detail.querySelectorAll('.vf')).every(c => c.checked);
        detail.querySelector('#verr').style.display = all ? 'none' : 'block';
        if (!all) return Toast.error('Please complete all verification checks');
        b.status = 'Checked-Out'; b.checkOut = checkoutDate;
        const room = store.rooms.find(r => r.number === b.room); if (room) { room.status = 'Cleaning'; room.guest = ''; }
        let taskMsg = '';
        if (store.config.autoGenerateOnCheckout === 'Enabled') {
          const { task: t, res } = Engine.create({ templateId: Engine.MAP.checkout, room: b.room, source: 'Check-Out', sourceRef: b.id, by: Auth.session().name, description: 'Post check-out cleaning for room ' + b.room });
          taskMsg = ' ' + assignedMsg(t, res);
        }
        store.activities.unshift({ time: hhmm(), guest: b.guest, action: 'Check-Out', room: b.room }); store.notify(`${b.guest} checked out of room ${b.room}`); store.save();
        Toast.success('Guest checked out successfully'); detail.innerHTML = '';
        msg.innerHTML = `<div class="alert alert-success">${esc(b.guest)} checked out of room ${b.room}.${taskMsg}<span class="spacer"></span>${UI.go('View Generated Tasks', 'generated-tasks', '', 'btn-outline btn-sm')}</div>`;
        dt.refresh();
      };
    }
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: activeBookings, pageSize: 6, search: { label: 'Room / Guest / Booking', placeholder: 'Enter room no., guest name or booking ID', keys: ['room', 'guest', 'id'] },
      columns: [{ key: 'id', label: 'Booking ID' }, { key: 'guest', label: 'Guest Name' }, { key: 'room', label: 'Room' }, { key: 'checkIn', label: 'Check-In', render: r => UI.fmtDate(r.checkIn) }, { key: 'checkOut', label: 'Expected Check-Out', render: r => UI.fmtDate(r.checkOut) }, { label: 'Action', render: r => act('Select', 'sel', r.id, 'btn-primary') }],
      onAction: (a, id, r) => show(r)
    });
  });

  /* ---------- US009 Service request ---------- */
  Nav.register('service-requests', 'Service Requests', R, el => {
    el.innerHTML = pageHeader('Guest Service Requests', 'Log a request for an in-house guest. A task is generated and auto-assigned to the best staff member.') + '<div id="msg"></div>' + panel('Create Service Request', '<div id="f"></div>') + panel('Recent Requests', '<div id="tbl"></div>');
    const rooms = () => activeBookings().map(b => ({ value: b.room, label: `${b.room} – ${b.guest}` }));
    const api = UI.form(el.querySelector('#f'), {
      submitText: 'Submit Request', resetText: 'Reset',
      fields: [
        { name: 'room', label: 'Room Number', type: 'select', options: rooms(), placeholder: 'Select occupied room' }, { name: 'guest', label: 'Guest Name', readonly: true, placeholder: 'Auto-filled from room' },
        { name: 'category', label: 'Request Category', type: 'select', options: Object.keys(Engine.MAP.service) },
        { name: 'priority', label: 'Priority', type: 'select', options: Engine.PRIORITIES }, { name: 'description', label: 'Description', type: 'textarea', rule: 'desc' }
      ],
      onChange: (n, v, f) => { if (n === 'room') { const b = activeBookings().find(x => String(x.room) === String(v)); f.setValue('guest', b ? b.guest : ''); f.showError('guest', ''); } },
      onSubmit: (v, f) => {
        const room = store.rooms.find(r => r.number === +v.room);
        const sr = { id: store.nextId('SR', store.serviceRequests, 3), room: +v.room, floor: room.floor, guest: v.guest, category: v.category, priority: v.priority, description: v.description, created: store.stamp() };
        store.serviceRequests.unshift(sr);
        const { task: t, res } = Engine.create({ templateId: Engine.MAP.service[v.category], room: +v.room, priority: v.priority, source: 'Service Request', sourceRef: sr.id, by: Auth.session().name, description: v.category + ' – ' + v.description });
        store.activities.unshift({ time: hhmm(), guest: v.guest, action: 'Service Request', room: v.room }); store.notify(`Service request ${sr.id} raised for room ${v.room}`); store.save();
        Toast.success('Request submitted successfully');
        el.querySelector('#msg').innerHTML = `<div class="alert ${res.ok ? 'alert-success' : 'alert-warning'}">Request <b>${sr.id}</b> submitted. ${assignedMsg(t, res)}<span class="spacer"></span>${UI.go('View Generated Tasks', 'generated-tasks', '', 'btn-outline btn-sm')}</div>`;
        f.reset(); dt.refresh();
      }
    });
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: srRows, pageSize: 6, search: { placeholder: 'Search request', keys: ['id', 'room', 'category', 'guest', 'assignedTo'] },
      filters: [{ key: 'status', label: 'Status', options: ['Waiting', 'Assigned', 'In Progress', 'Completed'], all: 'All Status' }, { key: 'priority', label: 'Priority', options: Engine.PRIORITIES, all: 'All Priorities' }],
      columns: [{ key: 'id', label: 'Request ID' }, { key: 'room', label: 'Room' }, { key: 'guest', label: 'Guest' }, { key: 'category', label: 'Category' }, { key: 'priority', label: 'Priority', render: r => badge(r.priority) },
        { key: 'taskId', label: 'Task' }, { key: 'assignedTo', label: 'Assigned To', render: r => esc(r.assignedTo || (r.status === 'Waiting' ? 'Waiting for staff' : '—')) }, { key: 'status', label: 'Status', render: r => badge(r.status) }]
    });
  });

  /* ---------- US010 Generated Tasks Dashboard ---------- */
  Nav.register('generated-tasks', 'Generated Tasks', R, el => {
    const gen = () => store.tasks.filter(t => ['Check-Out', 'Service Request'].includes(t.source));
    el.innerHTML = pageHeader('Generated Tasks Dashboard', 'Tasks created from check-outs and guest service requests – each one is auto-assigned by the engine') +
      kpis([{ label: 'Total Generated', value: gen().length, icon: 'file' }, { label: 'Waiting for Staff', value: gen().filter(t => t.status === 'Waiting').length, tone: 'warning', icon: 'hourglass' }, { label: 'In Progress', value: gen().filter(t => ['Assigned', 'In Progress'].includes(t.status)).length, tone: 'info', icon: 'refresh' }, { label: 'Completed', value: gen().filter(t => t.status === 'Completed').length, tone: 'success', icon: 'checkCircle' }]) + '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: gen, pageSize: 8, search: { placeholder: 'Search task, room', keys: ['id', 'name', 'room', 'assignedTo'] },
      filters: [{ key: 'source', label: 'Source', options: ['Check-Out', 'Service Request'], all: 'All Sources' }, { key: 'status', label: 'Status', options: ['Waiting', 'Assigned', 'In Progress', 'Completed'], all: 'All Status' }],
      columns: [{ key: 'id', label: 'Task ID' }, { key: 'name', label: 'Task' }, { key: 'room', label: 'Room' }, { key: 'source', label: 'Source' }, { key: 'priority', label: 'Priority', render: r => badge(r.priority) }, { key: 'status', label: 'Status', render: r => badge(r.status) }, { key: 'assignedTo', label: 'Assigned To', render: r => esc(r.assignedTo || 'Waiting for staff') }, { key: 'created', label: 'Created', render: r => UI.fmtDate(r.created) }]
    });
  });

  /* ---------- Room status / occupancy ---------- */
  Nav.register('room-status', 'Room Status', R, (el, p) => {
    const cnt = s => store.rooms.filter(r => r.status === s).length;
    el.innerHTML = pageHeader('Room Status & Occupancy', 'Live room occupancy – updates instantly on check-in / check-out') +
      kpis([{ label: 'Available', value: cnt('Available'), tone: 'success' }, { label: 'Occupied', value: cnt('Occupied'), tone: 'info' }, { label: 'Cleaning', value: cnt('Cleaning'), tone: 'warning' }, { label: 'Maintenance', value: cnt('Maintenance'), tone: 'danger' }, { label: 'Inspection Pending', value: cnt('Inspection Pending'), tone: 'gold' }]) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.rooms, idKey: 'number', pageSize: 10, search: { label: 'Room Number', placeholder: 'Enter room number', keys: ['number', 'guest'] },
      filters: [{ key: 'status', label: 'Status', options: ['Available', 'Occupied', 'Cleaning', 'Maintenance', 'Inspection Pending'], all: 'All Status' }, { key: 'type', label: 'Room Type', options: ['Standard', 'Deluxe', 'Suite'], all: 'All Types' }],
      columns: [{ key: 'number', label: 'Room No.' }, { key: 'floor', label: 'Floor' }, { key: 'type', label: 'Room Type' }, { key: 'status', label: 'Current Status', render: r => badge(r.status) }, { key: 'guest', label: 'Guest', render: r => esc(r.guest || '—') }, { label: 'Action', render: r => act('View', 'view', r.number) }],
      onAction: (a, id, r) => {
        const b = store.occupancy.find(x => x.room === r.number && x.status === 'Checked-In');
        Modal.open({ title: 'Room ' + r.number, size: 'sm', body: UI.kv({ 'Room Type': r.type, Floor: r.floor, Status: badge(r.status), Guest: esc(r.guest || '—'), 'Booking ID': b ? b.id : '—', 'Check-Out': b ? UI.fmtDate(b.checkOut) : '—' }) });
      }
    });
    if (p.q) { dt.state.q = p.q; el.querySelector('.dt-q').value = p.q; dt.refresh(); }
  });

  /* ---------- Guest history ---------- */
  Nav.register('guest-history', 'Guest History', R, el => {
    el.innerHTML = pageHeader('Guest History', 'All current and past stays') + '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.occupancy, pageSize: 10, search: { label: 'Guest / Mobile / Room', placeholder: 'Enter guest name, mobile or room', keys: ['guest', 'mobile', 'room'] },
      filters: [{ key: 'status', label: 'Stay Status', options: ['Checked-In', 'Checked-Out'], all: 'All' }],
      columns: [{ key: 'guest', label: 'Guest Name' }, { key: 'mobile', label: 'Mobile' }, { key: 'room', label: 'Room No.' }, { key: 'checkIn', label: 'Check-In Date', render: r => UI.fmtDate(r.checkIn) }, { key: 'checkOut', label: 'Check-Out Date', render: r => UI.fmtDate(r.checkOut) }, { key: 'status', label: 'Status', render: r => badge(r.status) },
        { label: 'Previous Visits', sort: false, render: r => store.occupancy.filter(x => x.guest === r.guest).length - 1 }]
    });
  });
})();
