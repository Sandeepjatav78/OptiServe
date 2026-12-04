/* analytics.js – Workforce Analytics (Super Admin, Staff Manager) and Inventory Analytics (Super Admin, Inventory Manager) */
(function () {
  const { esc, badge, pageHeader, panel, kpis } = UI;
  const avg = a => (a.length ? Math.round(a.reduce((x, y) => x + y, 0) / a.length) : 0);
  const minsBetween = (a, b) => Math.max(0, Math.round((store.parse(b) - store.parse(a)) / 60000));

  Nav.register('workforce-analytics', 'Workforce Analytics', ['superadmin', 'staffmanager'], el => {
    const T = store.tasks, done = T.filter(t => t.status === 'Completed' && t.completedAt);
    const onTime = done.filter(t => store.parse(t.completedAt) <= store.parse(t.due));
    const tat = avg(done.map(t => minsBetween(t.created, t.completedAt)));
    const scored = store.assignments.filter(a => a.score != null);
    const E = store.employees.filter(e => e.status === 'Active');
    const perStaff = E.map(e => {
      const mine = T.filter(t => t.staffId === e.id), comp = mine.filter(t => t.status === 'Completed');
      return { id: e.id, name: e.name, designation: e.designation, shift: e.shift, today: mine.length, completed: comp.length, open: mine.filter(Shared.open).length,
        avgScore: avg(store.assignments.filter(a => a.staffId === e.id && a.score != null).map(a => a.score)), attendancePct: e.attendancePct, rate: Math.round((e.pastCompleted + comp.length) / Math.max(1, e.pastAssigned + mine.length) * 100) };
    });
    const byType = ['Auto', 'Queue', 'Escalation', 'Override'].map(k => ({ label: k, value: store.assignments.filter(a => a.type === k).length }));
    el.innerHTML = pageHeader('Workforce Analytics', 'How the engine and the team are performing today') +
      kpis([
        { label: 'Tasks Today', value: T.length, icon: 'clipboard' }, { label: 'Completed', value: done.length, icon: 'checkCircle', tone: 'success' },
        { label: 'On-Time Rate', value: (done.length ? Math.round(onTime.length / done.length * 100) : 0) + '%', icon: 'clock', tone: 'info' },
        { label: 'Avg Turnaround', value: tat + ' min', icon: 'hourglass', tone: 'gold' }, { label: 'Avg Engine Score', value: avg(scored.map(a => a.score)), icon: 'cpu' },
        { label: 'Escalations', value: store.escalations.length, icon: 'alertCircle', tone: store.escalations.length ? 'danger' : '' }
      ]) +
      '<div class="grid-2"><div>' +
      panel('Assignments by Type', UI.donut(byType, 'Assignments')) +
      panel('Tasks by Category', UI.bars(['Housekeeping', 'Guest Service', 'Maintenance', 'Inventory'].map(c => ({ label: c, value: T.filter(t => t.category === c).length })))) +
      '</div><div>' +
      panel('Workload by Shift (open tasks)', UI.bars(store.shifts.map(s => ({ label: s.name, value: T.filter(t => Shared.open(t) && (store.employees.find(e => e.id === t.staffId) || {}).shift === s.key).length })))) +
      panel('Attendance (active staff)', UI.donut(['Present', 'Absent', 'On Leave'].map(k => ({ label: k, value: E.filter(e => e.attendance === k).length })), 'Staff')) +
      '</div></div>' + panel('Staff Performance', '<div id="tbl"></div>');
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => perStaff, pageSize: 8, sortKey: 'today', sortDir: -1, search: { placeholder: 'Search staff', keys: ['name', 'designation'] },
      filters: [{ key: 'shift', label: 'Shift', options: store.shifts.map(s => s.key), all: 'All Shifts' }],
      columns: [{ key: 'name', label: 'Staff' }, { key: 'designation', label: 'Designation' }, { key: 'shift', label: 'Shift' }, { key: 'today', label: 'Assigned Today' }, { key: 'open', label: 'Open' }, { key: 'completed', label: 'Completed' },
        { key: 'avgScore', label: 'Avg Score', render: r => (r.avgScore ? UI.scoreBar(r.avgScore) : '—') }, { key: 'rate', label: 'Completion Rate', render: r => r.rate + '%' }, { key: 'attendancePct', label: 'Attendance', render: r => r.attendancePct + '%' }]
    });
  });

  Nav.register('inventory-analytics', 'Inventory Analytics', ['superadmin', 'inventorymanager'], el => {
    const I = store.inventory, low = I.filter(store.lowStock), O = store.orders, R = store.requests;
    const cats = Array.from(new Set(I.map(i => i.category)));
    const floorTotal = f => I.reduce((a, i) => a + (i.floors[f] || 0), 0);
    el.innerHTML = pageHeader('Inventory Analytics', 'Stock health, vendor orders and internal replenishment') +
      kpis([
        { label: 'Items Tracked', value: I.length, icon: 'package' }, { label: 'Low Stock', value: low.length, icon: 'alert', tone: low.length ? 'danger' : '' },
        { label: 'Critical', value: low.filter(i => store.alertPriority(i) === 'Critical').length, icon: 'alertCircle', tone: 'danger' },
        { label: 'Open Vendor Orders', value: O.filter(o => ['Unassigned', 'Pending'].includes(o.status)).length, icon: 'truck', tone: 'info' },
        { label: 'Pending Requests', value: R.filter(r => r.status === 'Pending').length, icon: 'inbox', tone: 'warning' },
        { label: 'Delivered Requests', value: R.filter(r => r.status === 'Delivered').length, icon: 'checkCircle', tone: 'success' }
      ]) +
      '<div class="grid-2"><div>' +
      panel('Central Stock by Category', UI.bars(cats.map(c => ({ label: c, value: I.filter(i => i.category === c).reduce((a, i) => a + i.qty, 0) })))) +
      panel('Vendor Orders by Status', UI.donut(['Unassigned', 'Pending', 'Completed', 'Not Completed', 'Cancelled'].map(s => ({ label: s, value: O.filter(o => o.status === s).length })), 'Orders')) +
      '</div><div>' +
      panel('Floor Stock (all items)', UI.bars([1, 2, 3, 4, 5].map(f => ({ label: 'Floor ' + f, value: floorTotal(f) })))) +
      panel('Internal Requests by Status', UI.donut(['Pending', 'Accepted', 'Delivered', 'Rejected'].map(s => ({ label: s, value: R.filter(r => r.status === s).length })), 'Requests')) +
      '</div></div>' +
      panel('Low Stock Items', `<table class="mini-table"><thead><tr><th>Item</th><th>Category</th><th>Stock</th><th>Threshold</th><th>Priority</th></tr></thead><tbody>${low.map(i => `<tr><td>${esc(i.name)}</td><td>${esc(i.category)}</td><td>${i.qty} ${esc(i.unit)}</td><td>${i.threshold}</td><td>${badge(store.alertPriority(i))}</td></tr>`).join('') || '<tr><td colspan="5" class="muted">All items above threshold</td></tr>'}</tbody></table>`);
  });
})();
