/* controlroom.js – Control Room Supervisor: US046 energy entry, US047 monitoring, US048 maintenance requests + tracking */
(function () {
  const { esc, badge, act, pageHeader, panel, kpis } = UI;
  const CR = ['controlroom'];
  const ER = () => store.energyReadings, MR = () => store.maintenanceRequests;
  const latest = () => { const m = {}; ER().slice().reverse().forEach(r => { m[r.room] = r; }); return Object.values(m); };
  const thrFor = floor => ({ 1: 350, 2: 400, 3: 450, 4: 400, 5: 450 }[floor] || 400);
  const MCATS = ['Plumbing', 'Electrical', 'HVAC', 'Furniture', 'Lighting', 'Other'];

  Dashboards.controlroom = el => {
    const above = latest().filter(r => r.status !== 'Normal').length;
    el.innerHTML = pageHeader('Control Room Dashboard', 'Energy and maintenance at a glance') +
      kpis([{ label: 'Total Rooms Monitored', value: store.rooms.length, icon: 'building', go: 'energy-monitoring' }, { label: 'Rooms Above Threshold', value: above, tone: 'danger', icon: 'zap', go: 'energy-monitoring' }, { label: 'Open Maintenance Requests', value: MR().filter(m => m.status !== 'Resolved').length, tone: 'warning', icon: 'wrench', go: 'maintenance-tracking' }, { label: 'Weekly Consumption', value: ER().reduce((a, b) => a + b.reading, 0).toLocaleString() + ' kWh', tone: 'info', icon: 'chart' }]) +
      UI.flow(['Energy Reading', 'Consumption Monitoring', 'Threshold Alert', 'Maintenance Request'], 2) +
      '<div class="grid-2">' + panel('Recent Maintenance Requests', `<table class="mini-table"><thead><tr><th>Request ID</th><th>Room</th><th>Issue</th><th>Status</th></tr></thead><tbody>${MR().slice(0, 6).map(m => `<tr><td>${esc(m.id)}</td><td>${m.room}</td><td>${esc(m.category)}</td><td>${badge(m.status)}</td></tr>`).join('')}</tbody></table>`, UI.go('Tracking', 'maintenance-tracking', '', 'btn-outline btn-sm')) +
      panel('Recent Consumption Entries', `<table class="mini-table"><thead><tr><th>Room</th><th>Date</th><th>Consumption</th><th>Status</th></tr></thead><tbody>${ER().slice(0, 6).map(r => `<tr><td>${r.room}</td><td>${UI.fmtDate(r.date)}</td><td>${r.reading} kWh</td><td>${badge(r.status)}</td></tr>`).join('')}</tbody></table>`, UI.go('Monitor', 'energy-monitoring', '', 'btn-outline btn-sm')) + '</div>';
  };

  /* ---------- US046 Energy Consumption Entry ---------- */
  Nav.register('energy-entry', 'Energy Entry', CR, el => {
    el.innerHTML = pageHeader('Energy Consumption Entry', 'Record the current meter reading for a room') + '<div id="msg"></div>' + panel('New Reading', '<div id="f"></div>') + panel('Recent Entries', '<div id="tbl"></div>');
    const api = UI.form(el.querySelector('#f'), {
      submitText: 'Submit', resetText: 'Clear', initial: { date: store.today() },
      fields: [{ name: 'room', label: 'Room Number', type: 'select', options: UI.roomOptions() }, { name: 'floor', label: 'Floor Number', readonly: true, placeholder: 'Auto-filled from room' }, { name: 'date', label: 'Reading Date', type: 'date' },
        { name: 'reading', label: 'Current Reading (kWh)', type: 'number', rule: 'qty', min: 1, step: '0.1' }, { name: 'remarks', label: 'Remarks (optional)', type: 'textarea', optional: true }],
      onChange: (n, v, f) => { if (n === 'room') { const r = store.rooms.find(x => String(x.number) === String(v)); f.setValue('floor', r ? r.floor : ''); f.showError('floor', ''); } },
      onSubmit: (v, f) => {
        const room = store.rooms.find(r => String(r.number) === String(v.room)), thr = thrFor(room.floor);
        const rec = { id: store.nextId('ENR', ER(), 3), room: room.number, floor: room.floor, date: v.date, reading: +v.reading, threshold: thr, status: store.energyStatus(+v.reading, thr), remarks: v.remarks };
        ER().unshift(rec); if (rec.status !== 'Normal') store.notify(`Energy ${rec.status.toLowerCase()} in room ${room.number}: ${rec.reading} kWh (limit ${thr})`); store.save(); Toast.success('Reading saved successfully');
        el.querySelector('#msg').innerHTML = rec.status === 'Normal' ? `<div class="alert alert-success">Reading saved for room ${room.number}: ${rec.reading} kWh (threshold ${thr}).</div>`
          : `<div class="alert alert-${rec.status === 'Critical' ? 'error' : 'warning'}"><b>${rec.status}</b> – room ${room.number} used ${rec.reading} kWh, above the ${thr} kWh threshold.<span class="spacer"></span>${UI.go('Create Maintenance Request', 'maintenance-requests', `room=${room.number}&category=Electrical&priority=${rec.status === 'Critical' ? 'High' : 'Medium'}&src=Energy Alert&reading=${rec.reading}`, 'btn-primary btn-sm')}</div>`;
        f.reset(); f.setValue('date', store.today()); dt.refresh();
      }
    });
    const dt = UI.dataTable(el.querySelector('#tbl'), { rows: () => ER().slice(0, 6), pageSize: 6, columns: [{ key: 'room', label: 'Room' }, { key: 'floor', label: 'Floor' }, { key: 'date', label: 'Date', render: r => UI.fmtDate(r.date) }, { key: 'reading', label: 'Consumption', render: r => r.reading + ' kWh' }, { key: 'threshold', label: 'Threshold' }, { key: 'status', label: 'Status', render: r => badge(r.status) }] });
  });

  /* ---------- US047 Energy Monitoring Dashboard ---------- */
  Nav.register('energy-monitoring', 'Consumption Monitoring', CR, el => {
    const L = latest, c = s => L().filter(r => r.status === s).length;
    const alerts = L().filter(r => r.status !== 'Normal');
    el.innerHTML = pageHeader('Energy Consumption Monitoring', 'Latest reading per room against its threshold') +
      kpis([{ label: 'Normal Rooms', value: c('Normal'), tone: 'success' }, { label: 'Warning Rooms', value: c('Warning'), tone: 'warning' }, { label: 'Critical Rooms', value: c('Critical'), tone: 'danger' }]) +
      (alerts.length ? panel('Threshold Alerts', alerts.map(r => `<div class="threshold-alert ${r.status === 'Warning' ? 'warn' : ''}"><span>${badge(r.status)} Room <b>${r.room}</b> (floor ${r.floor}) – ${r.reading} kWh vs ${r.threshold} kWh threshold</span>${UI.go('Create Maintenance Request', 'maintenance-requests', `room=${r.room}&category=Electrical&priority=${r.status === 'Critical' ? 'High' : 'Medium'}&src=Energy Alert&reading=${r.reading}`, 'btn-outline btn-sm')}</div>`).join('')) : '') + '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: L, idKey: 'room', pageSize: 8, search: { label: 'Search Room', placeholder: 'Enter room number', keys: ['room'] },
      filters: [{ key: 'floor', label: 'Filter by Floor', options: [1, 2, 3, 4, 5].map(f => ({ value: f, label: 'Floor ' + f })), all: 'All Floors' }, { key: 'status', label: 'Filter by Status', options: ['Normal', 'Warning', 'Critical'], all: 'All' }],
      columns: [{ key: 'room', label: 'Room No' }, { key: 'floor', label: 'Floor' }, { key: 'reading', label: 'Consumption (kWh)' }, { key: 'threshold', label: 'Threshold (kWh)' }, { key: 'status', label: 'Status', render: r => badge(r.status) }, { label: 'Action', render: r => act('View Details', 'view', r.room) + (r.status !== 'Normal' ? UI.go('Maintenance Request', 'maintenance-requests', `room=${r.room}&category=Electrical&priority=High&src=Energy Alert&reading=${r.reading}`, 'btn-danger-outline btn-sm') : '') }],
      onAction: (a, id, r) => Modal.open({ title: 'Room ' + r.room + ' – Consumption', size: 'sm', body: UI.kv({ Floor: r.floor, 'Latest Reading': r.reading + ' kWh', Threshold: r.threshold + ' kWh', Status: badge(r.status), Date: UI.fmtDate(r.date), Remarks: esc(r.remarks || '—') }) + '<h4 class="mt mb">History</h4>' + UI.bars(ER().filter(x => x.room === r.room).slice(0, 5).map(x => ({ label: UI.fmtDate(x.date), value: x.reading, tone: x.status === 'Normal' ? 'success' : x.status === 'Warning' ? 'warning' : 'danger' }))) })
    });
  });

  /* ---------- US048 Maintenance Requests (create) ---------- */
  Nav.register('maintenance-requests', 'Maintenance Requests', CR, (el, p) => {
    el.innerHTML = pageHeader('Create Maintenance Request', 'Raise a maintenance job – it appears on the dashboard and in tracking') + UI.flow(['Energy Reading', 'Threshold Alert', 'Maintenance Request', 'Maintenance Dashboard'], 2) +
      (p.src ? UI.alert(`Pre-filled from <b>${esc(p.src)}</b> for room ${esc(p.room)}${p.reading ? ` (reading ${esc(p.reading)} kWh)` : ''}.`, 'info') : '') + panel('Maintenance Request', '<div id="f"></div>');
    UI.form(el.querySelector('#f'), {
      cols: 1, submitText: 'Create Request', cancelText: 'Cancel', onCancel: () => Nav.go('dashboard'),
      initial: { room: p.room || '', category: p.category || '', priority: p.priority || '', description: p.src ? `High energy consumption detected${p.reading ? ' (' + p.reading + ' kWh)' : ''} – inspect electrical load and appliances.` : '' },
      fields: [{ name: 'room', label: 'Room Number', type: 'select', options: UI.roomOptions() }, { name: 'category', label: 'Issue Category', type: 'select', options: MCATS }, { name: 'priority', label: 'Priority', type: 'select', options: ['Low', 'Medium', 'High'] }, { name: 'description', label: 'Description', type: 'textarea', rule: 'desc', placeholder: 'Enter issue description' }],
      onSubmit: v => {
        const m = { id: store.nextId('MR-', MR(), 4, 1001), room: +v.room, category: v.category, priority: v.priority, description: v.description, assignedTo: 'Unassigned', status: 'Open', source: p.src || 'Manual', created: store.today() };
        MR().unshift(m); store.notify(`Maintenance request ${m.id} created for room ${v.room}`); store.save(); Toast.success('Request submitted successfully'); Nav.go('maintenance-tracking', { q: m.id });
      }
    });
  });

  /* ---------- Maintenance Tracking ---------- */
  Nav.register('maintenance-tracking', 'Maintenance Tracking', CR, (el, p) => {
    el.innerHTML = pageHeader('Maintenance Tracking', 'Assign technicians and update job status', UI.go('+ New Request', 'maintenance-requests', '', 'btn-primary')) +
      kpis([{ label: 'Open', value: MR().filter(m => m.status === 'Open').length, tone: 'warning' }, { label: 'In Progress', value: MR().filter(m => m.status === 'In Progress').length, tone: 'info' }, { label: 'Resolved', value: MR().filter(m => m.status === 'Resolved').length, tone: 'success' }]) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: MR, pageSize: 8, search: { label: 'Search', placeholder: 'Enter request ID or room no.', keys: ['id', 'room', 'category'] },
      filters: [{ key: 'status', label: 'Filter by Status', options: ['Open', 'In Progress', 'Resolved'], all: 'All' }, { key: 'source', label: 'Source', options: ['Manual', 'Energy Alert', 'Room Inspection'], all: 'All Sources' }],
      columns: [{ key: 'id', label: 'Request ID' }, { key: 'room', label: 'Room' }, { key: 'category', label: 'Issue' }, { key: 'priority', label: 'Priority', render: r => badge(r.priority) }, { key: 'assignedTo', label: 'Assigned To' }, { key: 'source', label: 'Source' }, { key: 'status', label: 'Status', render: r => badge(r.status) }, { label: 'Action', render: r => act('View Details', 'view', r.id) + (r.status !== 'Resolved' ? act('Update', 'upd', r.id, 'btn-primary') : '') }],
      onAction: (a, id, r) => {
        if (a === 'view') return Modal.open({ title: 'Request ' + r.id, body: UI.kv({ Room: r.room, Issue: r.category, Priority: badge(r.priority), 'Assigned To': esc(r.assignedTo), Source: r.source, Status: badge(r.status), Created: UI.fmtDate(r.created), Description: esc(r.description) }) });
        Modal.form({
          title: 'Update ' + r.id, initial: { assignedTo: r.assignedTo === 'Unassigned' ? '' : r.assignedTo, status: r.status },
          fields: [{ name: 'assignedTo', label: 'Assign Technician', type: 'select', options: ['Ravi K.', 'Sana T.', 'Imran S.'] }, { name: 'status', label: 'Status', type: 'select', options: ['Open', 'In Progress', 'Resolved'] }], submitText: 'Update',
          onSubmit: v => { r.assignedTo = v.assignedTo; r.status = v.status; store.notify(`${r.id} is now ${v.status}`); store.save(); Toast.success('Status updated successfully'); dt.refresh(); }
        });
      }
    });
    if (p.q) { dt.state.q = p.q; el.querySelector('.dt-q').value = p.q; dt.refresh(); }
  });
})();
