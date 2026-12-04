/* inventory.js – Inventory Manager: Dashboard, Inventory Overview (location filter), Low Stock Alerts
   (Create Replenishment: Default / Customize), Request [Replenishment Tracking | Fulfillment Tracking | Orders].
   Internal requests (Floor Supervisor / Staff Manager) are separate from external vendor orders. */
(function () {
  const { esc, badge, act, pageHeader, panel, kpis } = UI;
  const IM = ['inventorymanager'];
  const ROADMAP = ['Created', 'Vendor Assigned', 'Processing', 'Delivered'];
  const item = id => store.inventory.find(i => i.id === id);
  const vendorFor = it => store.vendors.find(v => v.sector === it.category);
  const openOrder = it => store.orders.find(o => o.itemId === it.id && ['Unassigned', 'Pending'].includes(o.status));
  const shortage = it => Math.max(0, it.threshold - it.qty);
  const me = () => Auth.session().name;
  const stamp = () => store.stamp();

  /* ---------- Dashboard ---------- */
  Dashboards.inventorymanager = el => {
    const low = store.inventory.filter(store.lowStock), pend = store.requests.filter(r => r.status === 'Pending'), openO = store.orders.filter(o => ['Unassigned', 'Pending'].includes(o.status));
    const deliveries = store.tasks.filter(t => t.source === 'Inventory Delivery' && Shared.open(t));
    el.innerHTML = pageHeader('Inventory Manager Dashboard', 'Central store, internal requests and vendor orders') +
      kpis([
        { label: 'Items Tracked', value: store.inventory.length, icon: 'package', go: 'hotel-inventory' },
        { label: 'Low Stock Alerts', value: low.length, icon: 'alert', tone: low.length ? 'danger' : '', go: 'low-stock' },
        { label: 'Pending Requests', value: pend.length, icon: 'inbox', tone: 'warning', go: 'requests', params: 'tab=replenishment' },
        { label: 'Deliveries in Progress', value: deliveries.length, icon: 'truck', tone: 'info', go: 'requests', params: 'tab=fulfillment' },
        { label: 'Open Vendor Orders', value: openO.length, icon: 'cart', tone: 'gold', go: 'requests', params: 'tab=orders' }
      ]) +
      '<div class="grid-2"><div>' +
      panel('Low Stock – needs replenishment', `<table class="mini-table"><thead><tr><th>Item</th><th>Stock</th><th>Min</th><th>Priority</th><th></th></tr></thead><tbody>${low.slice(0, 6).map(i => `<tr><td>${esc(i.name)}</td><td>${i.qty}</td><td>${i.threshold}</td><td>${badge(store.alertPriority(i))}</td><td>${openOrder(i) ? '<span class="muted">Order in progress</span>' : ''}</td></tr>`).join('') || '<tr><td colspan="5" class="muted">No low stock</td></tr>'}</tbody></table>`, UI.go('View all', 'low-stock', '', 'btn-outline btn-sm')) +
      '</div><div>' +
      panel('Pending Internal Requests', `<table class="mini-table"><thead><tr><th>ID</th><th>Item</th><th>Qty</th><th>Floor</th><th>By</th></tr></thead><tbody>${pend.slice(0, 6).map(r => `<tr><td>${esc(r.id)}</td><td>${esc(r.item)}</td><td>${r.qty}</td><td>${r.floor}</td><td>${esc(r.requestedBy)}</td></tr>`).join('') || '<tr><td colspan="5" class="muted">No pending requests</td></tr>'}</tbody></table>`, UI.go('Review', 'requests', 'tab=replenishment', 'btn-outline btn-sm')) +
      '</div></div>' +
      panel('Quick Actions', `<div class="quick-actions">${UI.go('Inventory Overview', 'hotel-inventory')}${UI.go('Low Stock Alerts', 'low-stock')}${UI.go('Requests', 'requests')}${UI.go('Analytics', 'inventory-analytics')}</div>`);
  };

  /* ---------- Inventory Overview ---------- */
  Nav.register('hotel-inventory', 'Inventory Overview', IM, (el, p) => {
    const loc = p.loc || 'Central';
    const fl = loc === 'Central' ? null : Number(loc.replace(/\D/g, ''));
    el.innerHTML = pageHeader('Inventory Overview', fl ? `Stock held on floor ${fl} (par level = target per floor)` : 'Central store stock against minimum thresholds') +
      `<div class="toolbar" style="margin-bottom:14px"><div class="tf"><label>Location</label><select id="loc">${UI.options(['Central', 'Floor 1', 'Floor 2', 'Floor 3', 'Floor 4', 'Floor 5'], loc)}</select></div></div><div id="tbl"></div>`;
    el.querySelector('#loc').onchange = e => Nav.go('hotel-inventory', { loc: e.target.value });
    const rows = () => store.inventory.map(i => Object.assign({}, i, { stock: fl ? i.floors[fl] || 0 : i.qty, min: fl ? i.floorPar : i.threshold }));
    UI.dataTable(el.querySelector('#tbl'), {
      rows, pageSize: 10, search: { placeholder: 'Search item', keys: ['name', 'id', 'category'] },
      filters: [{ key: 'category', label: 'Category', options: store.vendors.map(v => v.sector), all: 'All Categories' }, { key: 'state', label: 'Status', options: ['OK', 'Below Minimum'], all: 'All', match: (r, v) => (r.stock < r.min ? 'Below Minimum' : 'OK') === v }],
      columns: [{ key: 'id', label: 'ID' }, { key: 'name', label: 'Item' }, { key: 'category', label: 'Category' }, { key: 'stock', label: fl ? 'Floor Stock' : 'Central Stock', render: r => `${r.stock} ${esc(r.unit)}` },
        { key: 'min', label: fl ? 'Par Level' : 'Min Threshold' }, { label: 'Level', sort: false, render: r => UI.progress(Math.round(r.stock / Math.max(1, r.min) * 50), 101, 101) },
        { label: 'Status', sort: false, render: r => badge(fl ? (r.stock < r.min ? 'Below Par' : 'Available') : store.invStatus(r)) }]
        .concat(fl ? [] : [{ label: 'Across Floors', sort: false, render: r => [1, 2, 3, 4, 5].reduce((a, f) => a + (r.floors[f] || 0), 0) }])
    });
  });

  /* ---------- Create Replenishment (Default / Customize) ---------- */
  function createReplenishment(it, done) {
    const v = vendorFor(it), def = Math.max(1, shortage(it));
    const m = Modal.form({
      title: 'Create Replenishment – ' + it.name, submitText: 'Create Order',
      intro: `<div class="grid-2" style="margin-bottom:6px"><div>${UI.kv({ 'Current Stock': `${it.qty} ${esc(it.unit)}`, 'Min Threshold': it.threshold, Shortage: shortage(it) })}</div><div>${UI.kv({ 'Default Qty': def, 'Auto Vendor': esc(v ? v.name : 'Unassigned'), Sector: esc(it.category) })}</div></div>`,
      initial: { type: 'Default', qty: def, vendor: v ? v.id : 'none' },
      fields: [
        { name: 'type', label: 'Replenishment Type', type: 'radio', options: [{ value: 'Default', label: 'Default – shortage qty, vendor auto-picked by sector' }, { value: 'Customize', label: 'Customize – choose qty and vendor' }], full: true },
        { name: 'qty', label: 'Order Quantity', type: 'number', min: 1 },
        { name: 'vendor', label: 'Vendor', type: 'select', options: store.vendors.map(x => ({ value: x.id, label: `${x.name} (${x.sector})` })).concat([{ value: 'none', label: 'Leave Unassigned' }]) }
      ],
      onChange: (n, val, f) => {
        if (n !== 'type') return;
        const lock = val === 'Default';
        if (lock) { f.setValue('qty', def); f.setValue('vendor', v ? v.id : 'none'); }
        f.form.querySelector('[name=qty]').readOnly = lock; f.form.querySelector('[name=vendor]').disabled = lock;
      },
      onSubmit: val => {
        const isDef = val.type === 'Default', qty = isDef ? def : +val.qty, vend = isDef ? v : store.vendors.find(x => x.id === val.vendor);
        const t = stamp(), tl = [{ step: 'Created', time: t, note: `${val.type} order by ${me()}` }];
        if (vend) tl.push({ step: 'Vendor Assigned', time: t, note: vend.name });
        const o = { id: store.nextId('PO-', store.orders), itemId: it.id, item: it.name, category: it.category, qty, unit: it.unit, type: val.type, vendorId: vend ? vend.id : '', vendor: vend ? vend.name : '', status: vend ? 'Pending' : 'Unassigned', stage: vend ? 1 : 0, receivedQty: 0, created: t, timeline: tl, by: me() };
        store.orders.unshift(o); store.save();
        Toast.success(`${o.id} created – ${o.status}${vend ? ' with ' + vend.name : ''}`);
        done && done();
      }
    });
    m.body.querySelector('[name=qty]').readOnly = true; m.body.querySelector('[name=vendor]').disabled = true;   // Default option is locked
  }

  /* ---------- Low Stock Alerts ---------- */
  Nav.register('low-stock', 'Low Stock Alerts', IM, el => {
    const low = () => store.inventory.filter(store.lowStock);
    const c = k => low().filter(i => store.alertPriority(i) === k).length;
    el.innerHTML = pageHeader('Low Stock Alerts', 'Central stock below the minimum threshold. Critical ≤ 50% of threshold, High ≤ 75%, otherwise Medium.') +
      kpis([{ label: 'Critical', value: c('Critical'), icon: 'alertCircle', tone: 'danger' }, { label: 'High', value: c('High'), icon: 'alert', tone: 'warning' }, { label: 'Medium', value: c('Medium'), icon: 'info', tone: 'info' }, { label: 'Orders in Progress', value: low().filter(openOrder).length, icon: 'truck', tone: 'gold' }]) + '<div id="tbl"></div>';
    UI.dataTable(el.querySelector('#tbl'), {
      rows: () => low().map(i => Object.assign({}, i, { shortage: shortage(i), prio: store.alertPriority(i) })), pageSize: 10, sortKey: 'shortage', sortDir: -1,
      search: { placeholder: 'Search item', keys: ['name', 'category'] },
      filters: [{ key: 'prio', label: 'Alert Priority', options: ['Critical', 'High', 'Medium'], all: 'All' }, { key: 'category', label: 'Category', options: store.vendors.map(v => v.sector), all: 'All Categories' }],
      columns: [{ key: 'name', label: 'Item' }, { key: 'category', label: 'Category' }, { key: 'qty', label: 'Current Stock', render: r => `${r.qty} ${esc(r.unit)}` }, { key: 'threshold', label: 'Min Threshold' },
        { key: 'shortage', label: 'Shortage' }, { key: 'prio', label: 'Alert Priority', render: r => badge(r.prio), sortValue: r => ['Medium', 'High', 'Critical'].indexOf(r.prio) },
        { label: 'Create Replenishment', sort: false, render: r => { const o = openOrder(r); return o ? `<a href="#/requests?tab=orders&q=${esc(o.id)}" class="badge b-info">Order in progress · ${esc(o.id)}</a>` : act('Create Replenishment', 'rep', r.id, 'btn-primary'); } }],
      onAction: (a, id) => createReplenishment(item(id), () => Nav.render())
    });
  });

  /* ---------- Request: Replenishment Tracking | Fulfillment Tracking | Orders ---------- */
  function acceptDialog(rq, done) {
    const it = item(rq.itemId);
    const m = Modal.form({
      title: 'Accept Request ' + rq.id, submitText: 'Accept & Create Delivery Task',
      intro: UI.kv({ Item: esc(rq.item), Requested: rq.qty, Floor: rq.floor, 'Requested By': `${esc(rq.requesterName)} (${esc(rq.requestedBy)})`, 'Central Stock': `${it.qty} ${esc(it.unit)}` }) + '<div id="stockMsg"></div>',
      initial: { mode: 'Requested', qty: rq.qty },
      fields: [
        { name: 'mode', label: 'Quantity to Send', type: 'radio', options: [{ value: 'Requested', label: `Requested quantity (${rq.qty})` }, { value: 'Custom', label: 'Customize quantity' }], full: true },
        { name: 'qty', label: 'Approved Quantity', type: 'number', min: 1 }
      ],
      onChange: (n, val, f) => { if (n === 'mode') { if (val === 'Requested') f.setValue('qty', rq.qty); f.form.querySelector('[name=qty]').readOnly = val === 'Requested'; } },
      onSubmit: v => {
        const qty = v.mode === 'Requested' ? rq.qty : +v.qty;
        if (qty > it.qty) {
          const box = m.body.querySelector('#stockMsg');
          box.innerHTML = `<div class="threshold-alert" style="margin-top:12px"><span>Insufficient central stock – only <b>${it.qty}</b> ${esc(it.unit)} available. Raise a vendor order first.</span><button type="button" class="btn btn-sm btn-primary" id="po">Create Vendor Order</button></div>`;
          box.querySelector('#po').onclick = () => { Modal.closeAll(); createReplenishment(it, () => Nav.go('requests', { tab: 'orders' })); };
          Toast.error('Not enough stock in the central store');
          return false;
        }
        it.qty -= qty;
        Object.assign(rq, { status: 'Accepted', approvedQty: qty, acceptedAt: stamp(), acceptedBy: me() });
        const { task, res } = Engine.create({ templateId: Engine.MAP.delivery, floor: rq.floor, source: 'Inventory Delivery', sourceRef: rq.id, by: me(), description: `Deliver ${qty} ${rq.item} to floor ${rq.floor} store` + (rq.room ? ` (room ${rq.room})` : '') });
        store.notify(`${rq.id} accepted – ${qty} ${rq.item} for floor ${rq.floor}. Delivery ${task.id} ${res.ok ? 'assigned to ' + res.staff.name : 'waiting for staff'}`, { roles: ['floorsupervisor', 'staffmanager', 'inventorymanager'], floors: [rq.floor] });
        if (store.lowStock(it)) store.notify(`Low stock alert: ${it.name} (${it.qty} left)`, { roles: ['inventorymanager', 'superadmin'] });
        store.save();
        Toast.success(`Accepted – delivery ${task.id} ${res.ok ? 'auto-assigned to ' + res.staff.name : 'waiting for staff'}`);
        done && done();
      }
    });
    m.body.querySelector('[name=qty]').readOnly = true;
  }
  function rejectDialog(rq, done) {
    Modal.form({
      title: 'Reject Request ' + rq.id, submitText: 'Reject', cols: 1,
      fields: [{ name: 'remarks', label: 'Reason for Rejection', type: 'textarea', rule: 'desc' }],
      onSubmit: v => { Object.assign(rq, { status: 'Rejected', remarks: v.remarks }); store.notify(`${rq.id} (${rq.item}) rejected by Inventory Manager`, { roles: ['floorsupervisor', 'staffmanager'], floors: [rq.floor] }); store.save(); Toast.success('Request rejected'); done && done(); }
    });
  }
  function orderView(o) {
    Modal.open({ title: `${o.id} · ${o.item}`, body: UI.flow(ROADMAP, o.status === 'Cancelled' ? -1 : o.stage + (o.stage === 3 ? 1 : 0)) +
      UI.kv({ Status: badge(o.status), Vendor: esc(o.vendor || 'Unassigned'), Ordered: `${o.qty} ${esc(o.unit)}`, Received: o.receivedQty, Type: o.type, 'Created By': esc(o.by) }) +
      `<h4 style="margin:16px 0 8px">Timeline</h4><ul class="timeline">${o.timeline.slice().reverse().map(s => `<li><b>${esc(s.step)}</b> – ${esc(s.note || '')}<small>${esc(s.time)}</small></li>`).join('')}</ul>` });
  }
  function orderAction(a, o, done) {
    const fin = msg => { store.save(); Toast.success(msg); done(); };
    if (a === 'view') return orderView(o);
    if (a === 'vendor') return Modal.form({
      title: 'Assign Vendor – ' + o.id, submitText: 'Assign', cols: 1, initial: { vendor: (vendorFor(item(o.itemId)) || {}).id },
      fields: [{ name: 'vendor', label: 'Vendor', type: 'select', options: store.vendors.map(x => ({ value: x.id, label: `${x.name} (${x.sector})` })) }],
      onSubmit: v => { const vd = store.vendors.find(x => x.id === v.vendor); Object.assign(o, { vendorId: vd.id, vendor: vd.name, status: 'Pending', stage: 1 }); o.timeline.push({ step: 'Vendor Assigned', time: stamp(), note: vd.name }); fin(`${o.id} assigned to ${vd.name}`); }
    });
    if (a === 'process') { o.stage = 2; o.timeline.push({ step: 'Processing', time: stamp(), note: 'Confirmed by vendor' }); return fin(`${o.id} is processing`); }
    if (a === 'receive') return Modal.form({
      title: 'Receive Delivery – ' + o.id, submitText: 'Receive & Add to Stock', cols: 1, initial: { qty: o.qty },
      intro: `<p class="muted" style="margin-top:0">Ordered <b>${o.qty} ${esc(o.unit)}</b>. Receiving less marks the order <b>Not Completed</b>.</p>`,
      fields: [{ name: 'qty', label: 'Quantity Received', type: 'number', min: 0, rule: 'text', validate: v => (+v < 0 || +v > o.qty ? `Enter 0 – ${o.qty}` : '') }],
      onSubmit: v => {
        const q = +v.qty, it = item(o.itemId);
        it.qty += q; Object.assign(o, { receivedQty: q, stage: 3, status: q >= o.qty ? 'Completed' : 'Not Completed', deliveredAt: stamp() });
        o.timeline.push({ step: 'Delivered', time: stamp(), note: `Received ${q} of ${o.qty}` });
        fin(`${q} ${it.unit} added to central stock – ${o.status}${store.lowStock(it) ? '' : ' · low stock alert cleared'}`);
      }
    });
    if (a === 'cancel') return Modal.confirm({ title: 'Cancel order', message: `Cancel <b>${esc(o.id)}</b> (${o.qty} ${esc(o.item)})?`, danger: true, confirmText: 'Cancel Order', onConfirm: () => { o.status = 'Cancelled'; o.timeline.push({ step: 'Cancelled', time: stamp(), note: 'Cancelled by ' + me() }); fin(o.id + ' cancelled'); } });
  }

  Nav.register('requests', 'Request', IM, (el, p) => {
    const tab = ['replenishment', 'fulfillment', 'orders'].includes(p.tab) ? p.tab : 'replenishment';
    el.innerHTML = pageHeader('Request', 'Internal replenishment from floors (Floor Supervisor / Staff Manager) and external vendor orders') +
      UI.tabsHtml([{ id: 'replenishment', label: 'Replenishment Tracking' }, { id: 'fulfillment', label: 'Fulfillment Tracking' }, { id: 'orders', label: 'Orders' }], tab) + '<div id="body"></div>';
    UI.bindTabs(el, t => Nav.go('requests', { tab: t }));
    const body = el.querySelector('#body'), again = () => Nav.render();
    if (tab === 'replenishment') {
      body.innerHTML = UI.flow(['Request Raised', 'Accepted (stock deducted)', 'Delivery Task Auto-Assigned', 'Delivered to Floor'], 1) + '<div id="tbl"></div>';
      UI.dataTable(body.querySelector('#tbl'), {
        rows: () => store.requests, pageSize: 10, search: { placeholder: 'Search request, item, requester', keys: ['id', 'item', 'requesterName'] },
        filters: [{ key: 'status', label: 'Status', options: ['Pending', 'Accepted', 'Delivered', 'Rejected'], all: 'All Status' }, { key: 'requestedBy', label: 'Requested By', options: ['Floor Supervisor', 'Staff Manager'], all: 'All' }, { key: 'floor', label: 'Floor', options: ['1', '2', '3', '4', '5'], all: 'All Floors' }],
        columns: [{ key: 'id', label: 'Request ID' }, { key: 'item', label: 'Item' }, { key: 'qty', label: 'Requested' }, { key: 'approvedQty', label: 'Approved', render: r => r.approvedQty || '—' }, { key: 'floor', label: 'Floor' },
          { key: 'requesterName', label: 'Requested By', render: r => `${esc(r.requesterName)}<div class="muted" style="font-size:12px">${esc(r.requestedBy)}${r.source !== 'Manual' ? ' · ' + esc(r.source) : ''}</div>` },
          { key: 'date', label: 'Date', render: r => UI.fmtDate(r.date) }, { key: 'status', label: 'Status', render: r => badge(r.status) },
          { label: 'Actions', sort: false, render: r => (r.status === 'Pending' ? `<div class="row" style="gap:6px;flex-wrap:nowrap">${act('Accept', 'acc', r.id, 'btn-primary')}${act('Reject', 'rej', r.id, 'btn-danger-outline')}</div>` : act('View', 'view', r.id)) }],
        onAction: (a, id, r) => {
          if (a === 'acc') return acceptDialog(r, again);
          if (a === 'rej') return rejectDialog(r, again);
          const t = store.tasks.find(x => x.source === 'Inventory Delivery' && x.sourceRef === r.id);
          Modal.open({ title: 'Request ' + r.id, body: UI.kv({ Item: esc(r.item), Requested: r.qty, Approved: r.approvedQty || '—', Floor: r.floor, Room: r.room || '—', 'Requested By': `${esc(r.requesterName)} (${esc(r.requestedBy)})`, Reason: esc(r.reason), Status: badge(r.status), Remarks: esc(r.remarks || '—'), 'Delivery Task': t ? `${esc(t.id)} · ${badge(t.status)} · ${esc(t.assignedTo || 'Waiting for staff')}` : '—' }) });
        }
      });
    } else if (tab === 'fulfillment') {
      const D = () => store.tasks.filter(t => t.source === 'Inventory Delivery');
      body.innerHTML = kpis([{ label: 'Deliveries', value: D().length, icon: 'truck' }, { label: 'Waiting for Staff', value: D().filter(t => t.status === 'Waiting').length, icon: 'hourglass', tone: 'warning' }, { label: 'In Transit', value: D().filter(t => ['Assigned', 'In Progress'].includes(t.status)).length, icon: 'refresh', tone: 'info' }, { label: 'Delivered', value: D().filter(t => t.status === 'Completed').length, icon: 'checkCircle', tone: 'success' }]) + '<div id="tbl"></div>';
      UI.dataTable(body.querySelector('#tbl'), {
        rows: () => D().map(t => { const r = store.requests.find(x => x.id === t.sourceRef) || {}; return Object.assign({}, t, { item: r.item, qty: r.approvedQty }); }), pageSize: 10,
        search: { placeholder: 'Search task, item, staff', keys: ['id', 'sourceRef', 'item', 'assignedTo'] }, filters: [{ key: 'status', label: 'Status', options: ['Waiting', 'Assigned', 'In Progress', 'Completed'], all: 'All Status' }],
        columns: [{ key: 'id', label: 'Task ID' }, { key: 'sourceRef', label: 'Request' }, { key: 'item', label: 'Item' }, { key: 'qty', label: 'Qty' }, { key: 'floor', label: 'To Floor' },
          { key: 'assignedTo', label: 'Delivered By (score)', render: Shared.assigneeCell }, { key: 'status', label: 'Status', render: Shared.statusCell }, { key: 'due', label: 'Deadline', render: Shared.dueCell }]
      });
    } else {
      const O = store.orders;
      body.innerHTML = kpis(['Unassigned', 'Pending', 'Completed', 'Not Completed', 'Cancelled'].map((s, i) => ({ label: s, value: O.filter(o => o.status === s).length, icon: ['user', 'hourglass', 'checkCircle', 'alert', 'xCircle'][i], tone: ['', 'warning', 'success', 'danger', ''][i] }))) + '<div id="tbl"></div>';
      const dt = UI.dataTable(body.querySelector('#tbl'), {
        rows: () => store.orders, pageSize: 10, search: { placeholder: 'Search order, item, vendor', keys: ['id', 'item', 'vendor'] },
        filters: [{ key: 'status', label: 'Status', options: ['Unassigned', 'Pending', 'Completed', 'Not Completed', 'Cancelled'], all: 'All Status' }, { key: 'type', label: 'Type', options: ['Default', 'Customize'], all: 'All Types' }],
        columns: [{ key: 'id', label: 'Order ID' }, { key: 'item', label: 'Item' }, { key: 'qty', label: 'Ordered', render: o => `${o.qty} ${esc(o.unit)}` }, { key: 'receivedQty', label: 'Received' }, { key: 'vendor', label: 'Vendor', render: o => esc(o.vendor || 'Unassigned') },
          { key: 'stage', label: 'Roadmap', render: o => (o.status === 'Cancelled' ? '<span class="muted">Cancelled</span>' : esc(ROADMAP[o.stage])) }, { key: 'status', label: 'Status', render: o => badge(o.status) },
          { label: 'Actions', sort: false, render: o => {
            const b = [act('View', 'view', o.id)];
            if (o.status === 'Unassigned') b.push(act('Assign Vendor', 'vendor', o.id, 'btn-primary'));
            if (o.status === 'Pending' && o.stage === 1) b.push(act('Mark Processing', 'process', o.id, 'btn-primary'));
            if (o.status === 'Pending' && o.stage === 2) b.push(act('Receive', 'receive', o.id, 'btn-primary'));
            if (['Unassigned', 'Pending'].includes(o.status)) b.push(act('Cancel', 'cancel', o.id, 'btn-danger-outline'));
            return `<div class="row" style="gap:6px;flex-wrap:nowrap">${b.join('')}</div>`;
          } }],
        onAction: (a, id, o) => orderAction(a, o, again)
      });
      if (p.q) { dt.state.q = p.q; body.querySelector('.dt-q').value = p.q; dt.refresh(); }
    }
  });
})();
