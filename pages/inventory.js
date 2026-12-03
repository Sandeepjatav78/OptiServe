/* inventory.js – Inventory Manager screens US039-US045 + dashboard, overview, low stock, history, requests */
(function () {
  const { esc, badge, act, pageHeader, panel, kpis } = UI;
  const IM = ['inventorymanager'];
  const INV = () => store.inventory;
  const withStatus = () => INV().map(i => Object.assign({}, i, { status: store.invStatus(i), shortage: Math.max(0, i.threshold - i.qty) }));
  const low = () => withStatus().filter(i => i.status !== 'Available');
  const CATS = ['Housekeeping', 'Maintenance', 'Guest Supplies', 'Electrical'];

  function createFulfillment(req) {
    if (store.fulfillmentTasks.some(f => f.requestId === req.id)) return null;
    const f = { id: store.nextId('FUL', store.fulfillmentTasks, 3), requestId: req.id, item: req.item, qty: req.qty, floor: req.floor, assignedTo: '', status: 'Pending', created: store.today() };
    store.fulfillmentTasks.unshift(f); return f;
  }

  Dashboards.inventorymanager = el => {
    const pend = store.replenishments.filter(r => r.status === 'Pending').length;
    el.innerHTML = pageHeader('Inventory Dashboard', 'Key metrics') +
      kpis([{ label: 'Total Inventory Items', value: INV().length, icon: 'package', go: 'hotel-inventory' }, { label: 'Low Stock Items', value: low().length, tone: 'warning', icon: 'alert', go: 'low-stock' }, { label: 'Pending Requests', value: pend, tone: 'info', icon: 'inbox', go: 'requests' },
        { label: 'Resources Allocated', value: store.allocations.length, tone: 'success', icon: 'upload', go: 'allocation-history' }, { label: 'Open Fulfillment Tasks', value: store.fulfillmentTasks.filter(f => f.status !== 'Delivered').length, tone: 'gold', icon: 'truck', go: 'fulfillment' }]) +
      UI.flow(['Room Inspection', 'Resource Shortage', 'Replenishment Request', 'Resource Allocation', 'Fulfillment Task'], 2) +
      '<div class="grid-2">' + panel('Low Stock Items', `<table class="mini-table"><thead><tr><th>Item</th><th>Available</th><th>Threshold</th><th>Status</th></tr></thead><tbody>${low().slice(0, 6).map(i => `<tr><td>${esc(i.name)}</td><td>${i.qty}</td><td>${i.threshold}</td><td>${badge(i.status)}</td></tr>`).join('')}</tbody></table>`, UI.go('View all', 'low-stock', '', 'btn-outline btn-sm')) +
      panel('Pending Requests', `<table class="mini-table"><thead><tr><th>Request</th><th>Item</th><th>Qty</th><th>Floor</th></tr></thead><tbody>${store.replenishments.filter(r => r.status === 'Pending').slice(0, 6).map(r => `<tr><td>${esc(r.id)}</td><td>${esc(r.item)}</td><td>${r.qty}</td><td>${r.floor}</td></tr>`).join('') || '<tr><td colspan="4">No pending requests</td></tr>'}</tbody></table>`, UI.go('Process', 'requests', '', 'btn-outline btn-sm')) + '</div>';
  };

  /* ---------- US041 Hotel Inventory Dashboard / overview ---------- */
  Nav.register('hotel-inventory', 'Inventory Overview', IM, el => {
    el.innerHTML = pageHeader('Hotel Inventory Dashboard', 'Central stock with threshold and status', '<button class="btn btn-primary" id="add">+ Add Item</button>') +
      kpis([{ label: 'Total Items', value: INV().length }, { label: 'Available', value: withStatus().filter(i => i.status === 'Available').length, tone: 'success' }, { label: 'Low Stock', value: withStatus().filter(i => i.status === 'Low Stock').length, tone: 'warning' }, { label: 'Critical', value: withStatus().filter(i => i.status === 'Critical').length, tone: 'danger' }]) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: withStatus, pageSize: 10, search: { label: 'Search Item', placeholder: 'Search by item name', keys: ['name', 'id'] },
      filters: [{ key: 'category', label: 'Category', options: CATS, all: 'All Categories' }, { key: 'status', label: 'Status', options: ['Available', 'Low Stock', 'Critical'], all: 'All Status' }],
      columns: [{ label: 'S. No.', render: (r, i) => i }, { key: 'name', label: 'Item Name' }, { key: 'category', label: 'Category' }, { key: 'qty', label: 'Available Qty' }, { key: 'threshold', label: 'Threshold Qty' }, { key: 'status', label: 'Status', render: r => badge(r.status) }, { key: 'unit', label: 'Unit' }, { label: 'Actions', render: r => act('Edit Stock', 'edit', r.id) }],
      onAction: (a, id) => itemModal(INV().find(i => i.id === id))
    });
    function itemModal(it) {
      Modal.form({
        title: it ? 'Edit Inventory Item' : 'Add Inventory Item', initial: it ? { name: it.name, category: it.category, qty: it.qty, threshold: it.threshold, unit: it.unit } : { unit: 'Nos' },
        fields: [{ name: 'name', label: 'Item Name', rule: 'title' }, { name: 'category', label: 'Category', type: 'select', options: CATS }, { name: 'qty', label: 'Available Quantity', type: 'number', rule: 'qty' }, { name: 'threshold', label: 'Threshold Quantity', type: 'number', rule: 'qty' }, { name: 'unit', label: 'Unit', type: 'select', options: ['Nos', 'Litres', 'Kg'] }],
        onSubmit: v => {
          if (it) Object.assign(it, { name: v.name, category: v.category, qty: +v.qty, threshold: +v.threshold, unit: v.unit });
          else INV().unshift({ id: store.nextId('INV', INV(), 3), name: v.name, category: v.category, qty: +v.qty, threshold: +v.threshold, unit: v.unit, alertSince: store.today() });
          store.save(); Toast.success('Inventory item saved successfully'); dt.refresh();
        }
      });
    }
    el.querySelector('#add').onclick = () => itemModal(null);
  });

  /* ---------- US039 Floor Inventory Dashboard ---------- */
  Nav.register('floor-inventory', 'Floor Inventory', IM, el => {
    const st = r => (r.qty < r.par * 0.5 ? 'Critical' : r.qty < r.par * 0.8 ? 'Low Stock' : 'Available');
    el.innerHTML = pageHeader('Floor Inventory Dashboard', 'Stock held on each floor against its par level') +
      kpis([1, 2, 3, 4, 5].map(f => ({ label: 'Floor ' + f + ' stock', value: store.floorInventory.filter(x => x.floor === f).reduce((a, b) => a + b.qty, 0), tone: store.floorInventory.some(x => x.floor === f && st(x) === 'Critical') ? 'danger' : 'success', sub: 'items in 4 categories' }))) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.floorInventory, pageSize: 10, search: { placeholder: 'Search item', keys: ['item'] },
      filters: [{ key: 'floor', label: 'Floor', options: [1, 2, 3, 4, 5].map(f => ({ value: f, label: 'Floor ' + f })), all: 'All Floors' }, { key: 'status', label: 'Status', options: ['Available', 'Low Stock', 'Critical'], all: 'All', match: (r, v) => st(r) === v }],
      columns: [{ label: 'S No', render: (r, i) => i }, { key: 'item', label: 'Item' }, { key: 'floor', label: 'Floor' }, { key: 'qty', label: 'On-floor Qty' }, { key: 'par', label: 'Par Level' }, { label: 'Status', sort: false, render: r => badge(st(r)) }, { key: 'lastSynced', label: 'Last Synced', render: r => UI.fmtDate(r.lastSynced) }, { label: 'Action', render: r => act('Request Replenishment', 'rep', r.id) }],
      onAction: (a, id, r) => Modal.form({
        title: `Replenish ${r.item} – Floor ${r.floor}`, initial: { qty: Math.max(1, r.par - r.qty) },
        fields: [{ name: 'qty', label: 'Quantity', type: 'number', rule: 'qty', min: 1 }, { name: 'reason', label: 'Reason', type: 'textarea', rule: 'desc', placeholder: 'Enter reason for replenishment' }], submitText: 'Submit',
        onSubmit: v => { store.replenishments.unshift({ id: 'REQ-RP-' + store.nextId('', store.replenishments, 0, 1000), type: 'Replenishment', item: r.item, qty: +v.qty, floor: r.floor, room: '', source: 'Manual', requestedBy: 'Inventory Manager', status: 'Pending', date: store.today(), reason: v.reason }); store.save(); Toast.success('Request submitted successfully'); }
      })
    });
  });

  /* ---------- US040 Hotel inventory synchronization view ---------- */
  Nav.register('inventory-sync', 'Hotel Inventory Sync', IM, el => {
    const rows = () => INV().filter(i => store.floorInventory.some(f => f.item === i.name)).map(i => {
      const fl = store.floorInventory.filter(f => f.item === i.name), sum = fl.reduce((a, b) => a + b.qty, 0);
      return { id: i.id, item: i.name, hotel: i.qty, floorTotal: sum, lastSynced: fl.map(f => f.lastSynced).sort().pop(), status: fl.some(f => f.lastSynced < store.today()) ? 'Pending Sync' : 'In Sync' };
    });
    el.innerHTML = pageHeader('Hotel Inventory Synchronization View', 'Compare central store stock with the sum of floor stock', '<button class="btn btn-primary" id="all">Sync All</button>') +
      kpis([{ label: 'Items Tracked', value: rows().length }, { label: 'In Sync', value: rows().filter(r => r.status === 'In Sync').length, tone: 'success' }, { label: 'Pending Sync', value: rows().filter(r => r.status === 'Pending Sync').length, tone: 'warning' }]) + '<div id="tbl"></div>';
    const sync = item => { store.floorInventory.filter(f => !item || f.item === item).forEach(f => { f.lastSynced = store.today(); }); store.save(); };
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows, pageSize: 8, search: { placeholder: 'Search item', keys: ['item'] }, filters: [{ key: 'status', label: 'Status', options: ['In Sync', 'Pending Sync'], all: 'All' }],
      columns: [{ key: 'item', label: 'Item' }, { key: 'hotel', label: 'Central Stock' }, { key: 'floorTotal', label: 'Sum of Floor Stock' }, { key: 'lastSynced', label: 'Last Synced', render: r => UI.fmtDate(r.lastSynced) }, { key: 'status', label: 'Status', render: r => badge(r.status) }, { label: 'Action', render: r => act('Sync Now', 'sync', r.item) }],
      idKey: 'item', onAction: (a, id) => { sync(id); Toast.success('Inventory synchronized successfully'); dt.refresh(); Nav.refresh(); }
    });
    el.querySelector('#all').onclick = () => { sync(); Toast.success('Inventory synchronized successfully'); Nav.refresh(); };
  });

  /* ---------- Low Stock Alerts ---------- */
  Nav.register('low-stock', 'Low Stock Alerts', IM, el => {
    el.innerHTML = pageHeader('Low Stock Alerts', 'Items at or below their threshold') + kpis([{ label: 'Alerts', value: low().length, tone: 'warning' }, { label: 'Critical', value: low().filter(i => i.status === 'Critical').length, tone: 'danger' }]) + '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: low, pageSize: 10, search: { placeholder: 'Search item', keys: ['name'] }, filters: [{ key: 'status', label: 'Status', options: ['Low Stock', 'Critical'], all: 'All' }, { key: 'category', label: 'Category', options: CATS, all: 'All' }],
      columns: [{ label: 'S. No.', render: (r, i) => i }, { key: 'name', label: 'Item Name' }, { key: 'category', label: 'Category' }, { key: 'qty', label: 'Current Stock' }, { key: 'threshold', label: 'Threshold' }, { key: 'shortage', label: 'Shortage Qty' }, { key: 'alertSince', label: 'Alert Since', render: r => UI.fmtDate(r.alertSince) }, { key: 'status', label: 'Status', render: r => badge(r.status) },
        { label: 'Action', render: r => act('Create Replenishment', 'rep', r.id) }],
      onAction: (a, id, r) => {
        store.replenishments.unshift({ id: 'REQ-RP-' + store.nextId('', store.replenishments, 0, 1000), type: 'Replenishment', item: r.name, qty: r.shortage, floor: 0, room: '', source: 'Low Stock Alert', requestedBy: 'Inventory Manager', status: 'Pending', date: store.today(), reason: 'Auto-created from low stock alert for ' + r.name + '.' });
        store.save(); Toast.success('Request submitted successfully');
      }
    });
  });

  /* ---------- US042 Resource Allocation ---------- */
  Nav.register('resource-allocation', 'Resource Allocation', IM, (el, p) => {
    el.innerHTML = pageHeader('Resource Allocation', 'Allocate hotel stock to a room – a fulfillment task is generated for delivery') + UI.flow(['Replenishment Request', 'Resource Allocation', 'Fulfillment Task'], 1) + '<div id="msg"></div>' + panel('Allocate Resource', '<div id="f"></div>') + panel('Latest Allocations', '<div id="tbl"></div>');
    UI.form(el.querySelector('#f'), {
      submitText: 'Allocate', resetText: 'Reset', initial: { item: p.item || '', qty: p.qty || '', room: p.room || '' },
      fields: [{ name: 'item', label: 'Resource', type: 'select', options: INV().map(i => ({ value: i.name, label: `${i.name} (${i.qty} ${i.unit} available)` })) }, { name: 'qty', label: 'Quantity', type: 'number', rule: 'qty', min: 1 }, { name: 'room', label: 'Allocate To Room', type: 'select', options: UI.roomOptions() }, { name: 'purpose', label: 'Purpose / Remarks', type: 'textarea', rule: 'desc' }],
      onSubmit: (v, f) => {
        const it = INV().find(i => i.name === v.item);
        if (+v.qty > it.qty) { f.showError('qty', `Only ${it.qty} ${it.unit} available in stock`); return; }
        const room = store.rooms.find(r => String(r.number) === String(v.room));
        it.qty -= +v.qty;
        const al = { id: 'AL-' + store.nextId('', store.allocations, 0, 1000), item: it.name, qty: +v.qty, room: room.number, floor: room.floor, date: store.stamp(), by: 'Inventory Manager', status: 'Allocated' }; store.allocations.unshift(al);
        const req = p.req ? store.replenishments.find(r => r.id === p.req) : null; if (req) req.status = 'Accepted';
        const ful = { id: store.nextId('FUL', store.fulfillmentTasks, 3), requestId: req ? req.id : al.id, item: it.name, qty: +v.qty, floor: room.floor, assignedTo: '', status: 'Pending', created: store.today() }; store.fulfillmentTasks.unshift(ful);
        store.notify(`${v.qty} ${it.name} allocated to room ${room.number}`); store.save(); Toast.success('Inventory allocated successfully');
        el.querySelector('#msg').innerHTML = `<div class="alert alert-success">Allocation <b>${al.id}</b> done. Fulfillment task <b>${ful.id}</b> created.<span class="spacer"></span>${UI.go('Track Fulfillment', 'fulfillment', '', 'btn-outline btn-sm')}</div>`; f.reset(); dt.refresh();
      }
    });
    const dt = UI.dataTable(el.querySelector('#tbl'), { rows: () => store.allocations.slice(0, 5), pageSize: 5, columns: [{ key: 'id', label: 'Allocation ID' }, { key: 'item', label: 'Resource' }, { key: 'qty', label: 'Qty' }, { key: 'room', label: 'Room' }, { key: 'date', label: 'Date', render: r => UI.fmtDate(r.date) }, { key: 'status', label: 'Status', render: r => badge(r.status) }] });
  });

  /* ---------- Allocation History ---------- */
  Nav.register('allocation-history', 'Allocation History', IM, el => {
    el.innerHTML = pageHeader('Resource Allocation History', 'Room / floor-wise asset tracking') + kpis([{ label: 'Total Allocations', value: store.allocations.length, icon: 'folder' }, { label: 'Rooms Allocated', value: new Set(store.allocations.map(a => a.room)).size, icon: 'door' }, { label: 'Total Units', value: store.allocations.reduce((a, b) => a + b.qty, 0), icon: 'package' }]) + '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.allocations, pageSize: 10, search: { label: 'Search Resource', placeholder: 'Resource, room or ID', keys: ['item', 'room', 'id'] },
      filters: [{ key: 'floor', label: 'Floor', options: [1, 2, 3, 4, 5].map(f => ({ value: f, label: 'Floor ' + f })), all: 'All Floors' }, { key: 'status', label: 'Status', options: ['Allocated', 'Reallocated', 'Returned'], all: 'All Status' }],
      columns: [{ label: 'S. No.', render: (r, i) => i }, { key: 'id', label: 'Allocation ID' }, { key: 'item', label: 'Resource' }, { key: 'qty', label: 'Qty' }, { key: 'room', label: 'Allocated To (Room)' }, { key: 'floor', label: 'Floor' }, { key: 'date', label: 'Allocation Date & Time', render: r => UI.fmtDate(r.date) }, { key: 'by', label: 'Allocated By' }, { key: 'status', label: 'Status', render: r => badge(r.status) }]
    });
  });

  /* ---------- Requests (all types) & US043 Replenishment ---------- */
  function requestsPage(id, title, initialType) {
    Nav.register(id, title, IM, el => {
      const R = () => store.replenishments, c = s => R().filter(r => r.status === s).length;
      el.innerHTML = pageHeader(title, 'View and process incoming inventory requests from different sources') + UI.flow(['Resource Shortage', 'Replenishment Request', 'Resource Allocation', 'Fulfillment Task'], 2) +
        kpis([{ label: 'Total Requests', value: R().length, icon: 'file' }, { label: 'Pending', value: c('Pending'), tone: 'warning', icon: 'hourglass' }, { label: 'Accepted', value: c('Accepted') + c('Fulfilled'), tone: 'success', icon: 'checkCircle' }, { label: 'Rejected', value: c('Rejected'), tone: 'danger', icon: 'xCircle' }]) + '<div id="tbl"></div>';
      const dt = UI.dataTable(el.querySelector('#tbl'), {
        rows: R, pageSize: 8, initialFilters: initialType ? { type: initialType } : {}, search: { label: 'Search', placeholder: 'Request ID, item or source', keys: ['id', 'item', 'source', 'requestedBy'] },
        filters: [{ key: 'type', label: 'Request Type', options: ['Resource Allocation', 'Replenishment', 'Inventory Transfer'], all: 'All Types' }, { key: 'source', label: 'Source', options: ['Room Inspection', 'Manual', 'Low Stock Alert'], all: 'All Sources' }, { key: 'status', label: 'Status', options: ['Pending', 'Accepted', 'Rejected', 'Fulfilled'], all: 'All Status' }],
        columns: [{ key: 'id', label: 'Request ID' }, { key: 'type', label: 'Type' }, { key: 'item', label: 'Item' }, { key: 'qty', label: 'Qty' }, { key: 'floor', label: 'Floor', render: r => r.floor || 'Central' }, { key: 'source', label: 'Source' }, { key: 'date', label: 'Requested', render: r => UI.fmtDate(r.date) }, { key: 'status', label: 'Status', render: r => badge(r.status) },
          { label: 'Actions', render: r => act('View', 'view', r.id) + (r.status === 'Pending' ? act('Accept', 'acc', r.id, 'btn-success-outline') + act('Reject', 'rej', r.id, 'btn-danger-outline') : '') + (r.status === 'Accepted' ? UI.go('Allocate', 'resource-allocation', `item=${encodeURIComponent(r.item)}&qty=${r.qty}&room=${r.room || ''}&req=${r.id}`, 'btn-outline btn-sm') : '') }],
        onAction: (a, id, r) => {
          if (a === 'view') return Modal.open({ title: 'Request ' + r.id, body: UI.kv({ Type: r.type, Item: r.item, Quantity: r.qty, Floor: r.floor || 'Central', Room: r.room || '—', 'Requested By': r.requestedBy, Source: r.source, Status: badge(r.status), Reason: esc(r.reason) }) });
          if (a === 'acc') { r.status = 'Accepted'; const f = createFulfillment(r); store.notify(`Request ${r.id} accepted`); store.save(); Toast.success('Request accepted – fulfillment task ' + (f ? f.id : '') + ' created'); }
          else { Modal.confirm({ title: 'Reject request', message: `Reject request <b>${esc(r.id)}</b>?`, danger: true, confirmText: 'Reject', onConfirm: () => { r.status = 'Rejected'; store.save(); Toast.success('Request rejected'); Nav.refresh(); } }); return; }
          Nav.refresh();
        }
      });
    });
  }
  requestsPage('requests', 'Requests', '');
  requestsPage('replenishment', 'Replenishment Requests', 'Replenishment');

  /* ---------- US044 Resource Fulfillment Dashboard ---------- */
  Nav.register('fulfillment', 'Fulfillment Tracking', IM, el => {
    const F = () => store.fulfillmentTasks, c = s => F().filter(f => f.status === s).length;
    el.innerHTML = pageHeader('Resource Fulfillment Dashboard', 'Track delivery of allocated and replenished resources') + kpis([{ label: 'Pending', value: c('Pending'), tone: 'warning' }, { label: 'In Progress', value: c('In Progress'), tone: 'info' }, { label: 'Delivered', value: c('Delivered'), tone: 'success' }]) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: F, pageSize: 8, search: { placeholder: 'Search task, item', keys: ['id', 'item', 'requestId', 'assignedTo'] }, filters: [{ key: 'status', label: 'Status', options: ['Pending', 'In Progress', 'Delivered'], all: 'All Status' }],
      columns: [{ key: 'id', label: 'Task' }, { key: 'requestId', label: 'Request' }, { key: 'item', label: 'Item' }, { key: 'qty', label: 'Qty' }, { key: 'floor', label: 'Floor', render: r => r.floor || 'Central' }, { key: 'assignedTo', label: 'Assigned To', render: r => esc(r.assignedTo || 'Not assigned') }, { key: 'status', label: 'Status', render: r => badge(r.status) },
        { label: 'Actions', render: r => (r.status === 'Pending' ? act('Start', 'start', r.id) : '') + (r.status === 'In Progress' ? act('Mark Delivered', 'done', r.id, 'btn-success-outline') : '') }],
      onAction: (a, id, r) => {
        if (a === 'start') { r.status = 'In Progress'; Toast.success('Status updated successfully'); }
        else { r.status = 'Delivered'; const rq = store.replenishments.find(x => x.id === r.requestId); if (rq) rq.status = 'Fulfilled'; Toast.success('Resource delivered successfully'); store.notify(`${r.item} delivered (${r.id})`); }
        store.save(); Nav.refresh();
      }
    });
  });

  /* ---------- US045 Assignment Integration View ---------- */
  Nav.register('assignment-integration', 'Assignment Integration', IM, el => {
    const staff = store.employees.filter(e => e.status === 'Active' && e.attendance === 'Present').sort((a, b) => b.scores.total - a.scores.total);
    el.innerHTML = pageHeader('Assignment Integration View', 'Fulfillment tasks are routed through the same Assignment Engine as housekeeping tasks (static demo ranking)') +
      UI.flow(['Fulfillment Task', 'Assignment Engine', 'Recommended Staff', 'Assigned'], 1) + '<div id="tbl"></div>';
    const dt = UI.dataTable(el.querySelector('#tbl'), {
      rows: () => store.fulfillmentTasks.filter(f => f.status !== 'Delivered'), pageSize: 8,
      columns: [{ key: 'id', label: 'Task' }, { key: 'item', label: 'Item' }, { key: 'qty', label: 'Qty' }, { key: 'floor', label: 'Floor', render: r => r.floor || 'Central' }, { label: 'Engine Recommendation', sort: false, render: r => `<b>${esc(staff[0] ? staff[0].name : '—')}</b> <span class="muted">(score ${staff[0] ? staff[0].scores.total : '-'})</span>` }, { key: 'assignedTo', label: 'Assigned To', render: r => esc(r.assignedTo || 'Not assigned') },
        { label: 'Actions', render: r => act('Assign Recommended', 'rec', r.id, 'btn-primary') + act('Choose Staff', 'pick', r.id) }],
      onAction: (a, id, r) => {
        if (a === 'rec') { r.assignedTo = staff[0].name; store.save(); Toast.success('Task assigned successfully'); dt.refresh(); return; }
        Modal.form({ title: 'Choose Staff – ' + r.id, initial: { staff: r.assignedTo }, fields: [{ name: 'staff', label: 'Staff Member', type: 'select', options: staff.map(e => ({ value: e.name, label: `${e.name} – score ${e.scores.total}` })) }], submitText: 'Assign', onSubmit: v => { r.assignedTo = v.staff; store.save(); Toast.success('Task assigned successfully'); dt.refresh(); } });
      }
    });
    el.insertAdjacentHTML('beforeend', panel('Staff Ranking (demo)', `<table class="mini-table"><thead><tr><th>Rank</th><th>Staff</th><th>Score</th></tr></thead><tbody>${staff.slice(0, 5).map((e, i) => `<tr><td>${i + 1}</td><td>${esc(e.name)}</td><td>${e.scores.total}</td></tr>`).join('')}</tbody></table>`));
  });
})();
