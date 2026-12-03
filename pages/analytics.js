/* analytics.js – US050 Unified Operations Dashboard + Inventory Analytics (static / simple display only) */
(function () {
  const { esc, badge, pageHeader, panel, kpis } = UI;

  function unified(el) {
    const T = store.tasks, E = store.employees;
    const cnt = (arr, k, v) => arr.filter(x => x[k] === v).length;
    const occ = cnt(store.rooms, 'status', 'Occupied');
    el.innerHTML = pageHeader('Unified Operations Dashboard', 'Workforce, inventory, energy and maintenance in one view') +
      kpis([{ label: 'Occupancy', value: Math.round(occ / store.rooms.length * 100) + '%', sub: occ + ' of ' + store.rooms.length + ' rooms', tone: 'info', icon: 'building' },
        { label: 'Staff Present', value: cnt(E, 'attendance', 'Present') + '/' + E.length, tone: 'success', icon: 'users', go: 'workforce-analytics' },
        { label: 'Open Tasks', value: T.filter(t => t.status !== 'Completed').length, tone: 'warning', icon: 'clipboard' }, { label: 'Unassigned Tasks', value: cnt(T, 'status', 'Unassigned'), tone: 'danger', icon: 'target' },
        { label: 'Low Stock Items', value: store.inventory.filter(i => store.invStatus(i) !== 'Available').length, tone: 'warning', icon: 'package', go: 'inventory-analytics' },
        { label: 'Open Maintenance', value: store.maintenanceRequests.filter(m => m.status !== 'Resolved').length, tone: 'danger', icon: 'wrench' }, { label: 'Rooms Above Threshold', value: store.energyReadings.filter(r => r.status !== 'Normal').length, tone: 'gold', icon: 'zap' }]) +
      '<div class="grid-2">' + panel('Tasks by Status', UI.bars(['Unassigned', 'Assigned', 'In Progress', 'On Hold', 'Escalated', 'Completed'].map(s => ({ label: s, value: cnt(T, 'status', s), tone: { Unassigned: 'warning', Escalated: 'danger', Completed: 'success', 'In Progress': 'info' }[s] })))) +
      panel('Room Status', UI.donut(['Available', 'Occupied', 'Cleaning', 'Maintenance', 'Inspection Pending'].map(s => ({ label: s, value: cnt(store.rooms, 'status', s) })), 'Rooms')) +
      panel('Inventory Health', UI.donut(['Available', 'Low Stock', 'Critical'].map((s, i) => ({ label: s, value: store.inventory.filter(x => store.invStatus(x) === s).length, color: ['#3D6B53', '#C29A4B', '#5C1F2E'][i] })), 'Items')) +
      panel('Energy Status', UI.donut(['Normal', 'Warning', 'Critical'].map((s, i) => ({ label: s, value: cnt(store.energyReadings, 'status', s), color: ['#3D6B53', '#C29A4B', '#5C1F2E'][i] })), 'Readings')) + '</div>' +
      '<div class="grid-2">' + panel('Workforce Availability', UI.bars(['Available', 'Occupied', 'Unavailable'].map(s => ({ label: s, value: cnt(E, 'availability', s), tone: { Available: 'success', Occupied: 'info', Unavailable: 'danger' }[s] })))) +
      panel('Operational Alerts', store.notifications.slice(0, 6).map(n => `<div class="notif-item">${esc(n.msg)}<small>${esc(n.time)}</small></div>`).join('')) + '</div>' +
      panel('Recent Tasks', `<table class="mini-table"><thead><tr><th>Task</th><th>Room</th><th>Assigned</th><th>Priority</th><th>Status</th></tr></thead><tbody>${T.slice(0, 8).map(t => `<tr><td>${esc(t.id)} ${esc(t.name)}</td><td>${t.room}</td><td>${esc(t.assignedTo || '—')}</td><td>${badge(t.priority)}</td><td>${badge(t.status)}</td></tr>`).join('')}</tbody></table>`);
  }
  Dashboards.superadmin = unified;
  Nav.register('unified', 'Unified Operations', ['superadmin'], unified);

  Nav.register('inventory-analytics', 'Inventory Analytics', ['superadmin', 'inventorymanager'], el => {
    const cats = Array.from(new Set(store.inventory.map(i => i.category)));
    el.innerHTML = pageHeader('Inventory Analytics', 'Stock health, requests and fulfillment') +
      kpis([{ label: 'Items', value: store.inventory.length }, { label: 'Units in Stock', value: store.inventory.reduce((a, b) => a + b.qty, 0).toLocaleString(), tone: 'info' }, { label: 'Allocations', value: store.allocations.length, tone: 'success' }, { label: 'Requests Pending', value: store.replenishments.filter(r => r.status === 'Pending').length, tone: 'warning' }]) +
      '<div class="grid-2">' + panel('Stock by Category', UI.bars(cats.map(c => ({ label: c, value: store.inventory.filter(i => i.category === c).reduce((a, b) => a + b.qty, 0) })))) +
      panel('Request Status', UI.donut(['Pending', 'Accepted', 'Fulfilled', 'Rejected'].map(s => ({ label: s, value: store.replenishments.filter(r => r.status === s).length })), 'Requests')) +
      panel('Fulfillment', UI.bars(['Pending', 'In Progress', 'Delivered'].map(s => ({ label: s, value: store.fulfillmentTasks.filter(f => f.status === s).length, tone: s === 'Delivered' ? 'success' : s === 'Pending' ? 'warning' : 'info' })))) +
      panel('Most Allocated Resources', UI.bars(Object.entries(store.allocations.reduce((m, a) => { m[a.item] = (m[a.item] || 0) + a.qty; return m; }, {})).sort((a, b) => b[1] - a[1]).slice(0, 5).map(x => ({ label: x[0], value: x[1], tone: 'gold' })))) + '</div>';
  });
})();
