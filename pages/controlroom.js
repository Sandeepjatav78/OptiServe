/* controlroom.js – Control Room Supervisor: Dashboard, Energy Monitoring (entry + monitoring merged),
   Maintenance (requests + tracking merged; every request is auto-assigned by the engine). */
(function () {
  const { esc, badge, act, pageHeader, panel, kpis } = UI;
  const CR = ['controlroom'];
  const CATS = Object.keys(Engine.MAP.maintenance);
  const linked = m => store.tasks.find(t => t.source === 'Maintenance' && t.sourceRef === m.id);
  const rows = () => store.maintenanceRequests.map(m => { const t = linked(m); return Object.assign({}, m, { task: t, taskId: t ? t.id : '', status: t ? t.status : 'New', assignedTo: t ? t.assignedTo : '', score: t ? t.score : null }); });

  function raise(v, src) {
    const room = store.rooms.find(r => r.number === +v.room);
    const m = { id: 'MR-' + (1001 + store.maintenanceRequests.length), room: room.number, floor: room.floor, category: v.category, priority: v.priority, description: v.description, source: src || 'Manual', created: store.stamp() };
    store.maintenanceRequests.unshift(m);
    if (room.status === 'Available') room.status = 'Maintenance';
    const { task, res } = Engine.create({ templateId: Engine.MAP.maintenance[v.category], room: room.number, priority: v.priority, source: 'Maintenance', sourceRef: m.id, by: Auth.session().name, description: v.category + ' – ' + v.description });
    store.save();
    return { m, task, res };
  }
  const resultMsg = (m, t, res) => (res.ok ? `Request <b>${m.id}</b> created – task <b>${t.id}</b> auto-assigned to <b>${esc(res.staff.name)}</b> (score ${res.score}).` : `Request <b>${m.id}</b> created – task <b>${t.id}</b> is waiting for staff: ${esc(res.reason)}.`);

  Dashboards.controlroom = el => {
    const R = rows(), E = store.energyReadings;
    el.innerHTML = pageHeader('Control Room Dashboard', 'Energy consumption and maintenance at a glance') +
      kpis([
        { label: 'Readings Logged', value: E.length, icon: 'zap', go: 'energy-monitoring' }, { label: 'Critical Rooms', value: E.filter(r => r.status === 'Critical').length, icon: 'alertCircle', tone: 'danger', go: 'energy-monitoring' },
        { label: 'Warnings', value: E.filter(r => r.status === 'Warning').length, icon: 'alert', tone: 'warning', go: 'energy-monitoring' },
        { label: 'Open Maintenance', value: R.filter(r => r.status !== 'Completed').length, icon: 'wrench', tone: 'info', go: 'maintenance-tracking' },
        { label: 'Waiting for Staff', value: R.filter(r => r.status === 'Waiting').length, icon: 'hourglass', tone: 'warning', go: 'maintenance-tracking' },
        { label: 'Resolved', value: R.filter(r => r.status === 'Completed').length, icon: 'checkCircle', tone: 'success', go: 'maintenance-tracking' }
      ]) +
      E.filter(r => r.status === 'Critical').map(r => `<div class="threshold-alert"><span><b>Room ${r.room}</b> consumed ${r.reading} kWh – threshold ${r.threshold} kWh</span>${UI.go('Raise Maintenance', 'maintenance-tracking', 'room=' + r.room + '&src=Energy Alert', 'btn-sm btn-outline')}</div>`).join('') +
      '<div class="grid-2"><div>' + panel('Consumption by Floor (kWh)', UI.bars([1, 2, 3, 4, 5].map(f => ({ label: 'Floor ' + f, value: E.filter(r => r.floor === f).reduce((a, r) => a + r.reading, 0) })))) +
      '</div><div>' + panel('Maintenance by Status', UI.donut(['Waiting', 'Assigned', 'In Progress', 'Completed'].map(s => ({ label: s, value: R.filter(r => r.status === s).length })), 'Requests')) + '</div></div>' +
      panel('Quick Actions', `<div class="quick-actions">${UI.go('Log Energy Reading', 'energy-monitoring')}${UI.go('Raise Maintenance Request', 'maintenance-tracking')}</div>`);
  };

  /* ---------- Energy Monitoring (entry + monitoring) ---------- */
  Nav.register('energy-monitoring', 'Energy Monitoring', CR, el => {
    el.innerHTML = pageHeader('Energy Monitoring', 'Log room consumption and watch threshold breaches') + '<div id="msg"></div>' +
      panel('Log Energy Reading', '<div id="f"></div>') + panel('Consumption Readings', '<div id="tbl"></div>');
    UI.form(el.querySelector('#f'), {
      submitText: 'Save Reading', resetText: 'Reset', initial: { date: store.today(), threshold: 400 },
      fields: [
        { name: 'room', label: 'Room Number', type: 'select', options: UI.roomOptions() }, { name: 'date', label: 'Reading Date', type: 'date', max: store.today(), validate: v => (v > store.today() ? 'Date cannot be in the future' : '') },
        { name: 'reading', label: 'Consumption (kWh)', type: 'number', min: 1 }, { name: 'threshold', label: 'Threshold (kWh)', type: 'number', min: 1 },
        { name: 'remarks', label: 'Remarks', type: 'textarea', optional: true }
      ],
      onSubmit: (v, f) => {
        const room = store.rooms.find(r => r.number === +v.room), status = store.energyStatus(+v.reading, +v.threshold);
        store.energyReadings.unshift({ id: store.nextId('ENR', store.energyReadings, 3), room: room.number, floor: room.floor, date: v.date, reading: +v.reading, threshold: +v.threshold, status, remarks: v.remarks });
        if (status !== 'Normal') store.notify(`Energy ${status.toLowerCase()} in room ${room.number}: ${v.reading} kWh`, { roles: ['controlroom', 'superadmin'] });
        store.save(); Toast.success('Reading saved'); f.reset(); f.setValue('date', store.today()); f.setValue('threshold', 400); dt.refresh();
        el.querySelector('#msg').innerHTML = status === 'Normal' ? '' : `<div class="threshold-alert ${status === 'Warning' ? 'warn' : ''}"><span><b>${status}:</b> room ${room.number} is above its threshold.</span>${UI.go('Raise Maintenance', 'maintenance-tracking', 'room=' + room.number + '&src=Energy Alert', 'btn-sm btn-outline')}</div>`;
      }
    });
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.energyReadings, pageSize: 8, search: { placeholder: 'Search room', keys: ['room'] },
      filters: [{ key: 'status', label: 'Status', options: ['Normal', 'Warning', 'Critical'], all: 'All Status' }, { key: 'floor', label: 'Floor', options: ['1', '2', '3', '4', '5'], all: 'All Floors' }],
      columns: [{ key: 'room', label: 'Room' }, { key: 'floor', label: 'Floor' }, { key: 'date', label: 'Date', render: r => UI.fmtDate(r.date) }, { key: 'reading', label: 'Reading (kWh)' }, { key: 'threshold', label: 'Threshold' },
        { key: 'usage', label: 'Usage', sort: false, render: r => UI.progress(Math.round(r.reading / r.threshold * 100), 90, 100) }, { key: 'status', label: 'Status', render: r => badge(r.status) },
        { label: 'Action', sort: false, render: r => (r.status === 'Normal' ? '<span class="muted">—</span>' : `<button class="btn btn-sm btn-outline" data-go="maintenance-tracking" data-params="room=${r.room}&src=Energy Alert">Raise Maintenance</button>`) }]
    });
  });

  /* ---------- Maintenance (requests + tracking) ---------- */
  Nav.register('maintenance-tracking', 'Maintenance', CR, (el, p) => {
    el.innerHTML = pageHeader('Maintenance', 'Raise a request – the engine assigns the right technician by skill (no manual picking)') + '<div id="msg"></div>' +
      panel('Raise Maintenance Request', '<div id="f"></div>') + panel('Maintenance Tracking', '<div id="tbl"></div>');
    const src = p.src || 'Manual';
    UI.form(el.querySelector('#f'), {
      submitText: 'Submit & Auto-Assign', resetText: 'Reset', initial: { room: p.room || '', category: p.src === 'Energy Alert' ? 'Electrical' : '' },
      fields: [
        { name: 'room', label: 'Room Number', type: 'select', options: UI.roomOptions() }, { name: 'category', label: 'Issue Category', type: 'select', options: CATS, hint: 'Decides the required skill (Plumbing, Electrical, HVAC, Maintenance)' },
        { name: 'priority', label: 'Priority', type: 'select', options: Engine.PRIORITIES }, { name: 'description', label: 'Description', type: 'textarea', rule: 'desc' }
      ],
      onSubmit: (v, f) => {
        const { m, task, res } = raise(v, src);
        Toast[res.ok ? 'success' : 'warning'](res.ok ? `Assigned to ${res.staff.name}` : 'Waiting for staff');
        el.querySelector('#msg').innerHTML = `<div class="alert ${res.ok ? 'alert-success' : 'alert-warning'}">${resultMsg(m, task, res)}</div>`;
        f.reset(); dt.refresh();
      }
    });
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows, pageSize: 8, search: { placeholder: 'Search request, room, technician', keys: ['id', 'room', 'category', 'assignedTo'] },
      filters: [{ key: 'status', label: 'Status', options: ['Waiting', 'Assigned', 'In Progress', 'Completed'], all: 'All Status' }, { key: 'category', label: 'Category', options: CATS, all: 'All Categories' }],
      columns: [{ key: 'id', label: 'Request ID' }, { key: 'room', label: 'Room' }, { key: 'category', label: 'Category' }, { key: 'priority', label: 'Priority', render: r => badge(r.priority) }, { key: 'source', label: 'Source' },
        { key: 'assignedTo', label: 'Technician (score)', render: r => (r.task ? Shared.assigneeCell(r.task) : '—') }, { key: 'status', label: 'Status', render: r => (r.task ? Shared.statusCell(r.task) : badge(r.status)) },
        { key: 'created', label: 'Raised', render: r => esc(r.created) }, { label: 'Action', sort: false, render: r => act('View', 'view', r.id) }],
      onAction: (a, id, r) => {
        const t = r.task;
        Modal.open({ title: r.id + ' · ' + r.category, body: UI.kv({ Room: r.room, Floor: r.floor, Priority: badge(r.priority), Source: esc(r.source), Description: esc(r.description), Task: t ? esc(t.id) : '—', Status: t ? Shared.statusCell(t) : '—', Technician: t ? Shared.assigneeCell(t) : '—', 'Waiting Reason': t && t.waitingReason ? esc(t.waitingReason) : '—' }) +
          (t ? '<h4 style="margin:16px 0 8px">Engine Score Breakdown</h4>' + Engine.breakdownHtml(t) + `<h4 style="margin:16px 0 8px">History</h4><ul class="timeline">${t.history.slice().reverse().map(h => `<li>${esc(h.text)}<small>${esc(h.time)}</small></li>`).join('')}</ul>` : '') });
      }
    });
  });
})();
