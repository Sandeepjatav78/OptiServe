/* =====================================================================
   store.js – the single global "frontend database" for OptiServe.
   All pages read/write this object. State is persisted to localStorage
   so refreshes keep your demo changes (use header menu > Reset Demo Data).
   Sprint 2: replace the arrays below with REST calls – page code only
   touches `store.<collection>` so the swap stays local to this file.

   Demo tasks are seeded as "specs" and assigned on first load by the
   Auto-Assignment Engine (engine.js), so every assignment you see was
   produced by the real algorithm against the current clock.
   ===================================================================== */
const store = (function () {
  const KEY = 'optiserve_store_v2';
  const DEMO_PASSWORD = 'OptiServe!26';
  const DEMO_USERNAMES = new Set(['superadmin', 'staffmanager', 'receptionist', 'floorsupervisor', 'floorsupervisor2', 'floorsupervisor3', 'inventorymanager', 'controlroom']);
  const DATA_KEYS = ['users', 'roles', 'employees', 'shifts', 'rooms', 'occupancy', 'tasks', 'assignments', 'taskTemplates',
    'inventory', 'vendors', 'orders', 'requests', 'serviceRequests', 'maintenanceRequests', 'energyReadings',
    'inspections', 'escalations', 'activities', 'notifications', 'config'];

  const pad = (n, l = 2) => String(n).padStart(l, '0');
  const ymd = d => d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
  const dayOff = n => { const d = new Date(); d.setDate(d.getDate() + n); return ymd(d); };
  const stamp = d => { d = d || new Date(); return ymd(d) + ' ' + pad(d.getHours()) + ':' + pad(d.getMinutes()); };
  const parse = s => { if (!s) return new Date(NaN); const m = String(s).match(/^(\d{4})-(\d{2})-(\d{2})(?:[ T](\d{2}):(\d{2}))?/); return m ? new Date(+m[1], +m[2] - 1, +m[3], +(m[4] || 0), +(m[5] || 0)) : new Date(s); };
  const minsAgo = n => stamp(new Date(Date.now() - n * 60000));

  function seed() {
    const d = {};
    const today = dayOff(0);

    /* ---------- Roles (one role per user) ---------- */
    d.roles = [
      { id: 'superadmin', name: 'Super Admin' }, { id: 'staffmanager', name: 'Staff Manager' }, { id: 'receptionist', name: 'Receptionist' },
      { id: 'floorsupervisor', name: 'Floor Supervisor' }, { id: 'inventorymanager', name: 'Inventory Manager' }, { id: 'controlroom', name: 'Control Room Supervisor' }
    ];

    /* ---------- Users (login accounts). Floor Supervisors own 1–2 floors ---------- */
    const U = [
      ['superadmin', 'Aarav Kapoor', 'Super Admin'], ['staffmanager', 'Nisha Bhatt', 'Staff Manager'], ['receptionist', 'Isha Malhotra', 'Receptionist'],
      ['floorsupervisor', 'Rahul Sharma', 'Floor Supervisor', [1, 2]], ['floorsupervisor2', 'Meera Iyer', 'Floor Supervisor', [3, 4]], ['floorsupervisor3', 'Arjun Reddy', 'Floor Supervisor', [5]],
      ['inventorymanager', 'Farhan Qureshi', 'Inventory Manager'], ['controlroom', 'Tara Menon', 'Control Room Supervisor'],
      ['kabir.sethi', 'Kabir Sethi', 'Receptionist'], ['vivek.bansal', 'Vivek Bansal', 'Floor Supervisor', [3, 4], 'Inactive'], ['tanya.rao', 'Tanya Rao', 'Receptionist', null, 'Inactive']
    ];
    d.users = U.map((u, i) => ({
      id: 'USR' + pad(i + 1, 3), username: u[0], name: u[1], email: u[1].toLowerCase().replace(' ', '.') + '@optiserve.com',
      phone: '97' + String(20000000 + i * 4517311).slice(0, 8), role: u[2], floors: u[3] || [], status: u[4] || 'Active', password: DEMO_PASSWORD, created: dayOff(-(40 - i * 3))
    }));

    /* ---------- Shifts ---------- */
    d.shifts = [
      { id: 'SHF001', name: 'Morning Shift', key: 'Morning', start: '06:00', end: '14:00' },
      { id: 'SHF002', name: 'Evening Shift', key: 'Evening', start: '14:00', end: '22:00' },
      { id: 'SHF003', name: 'Night Shift', key: 'Night', start: '22:00', end: '06:00' }
    ];

    /* ---------- Field staff (24 = 8 per shift) ---------- */
    const ROLES = [
      ['Housekeeping Attendant', ['Cleaning'], ['Laundry', 'Room Setup']], ['Housekeeping Attendant', ['Cleaning'], ['Laundry', 'Room Setup']],
      ['Housekeeping Attendant', ['Cleaning'], ['Laundry', 'Room Setup']], ['Laundry Attendant', ['Laundry'], ['Cleaning']],
      ['Room Attendant', ['Room Setup', 'Guest Service'], ['Cleaning']], ['Electrician', ['Electrical'], ['Maintenance']],
      ['HVAC Technician', ['HVAC'], ['Electrical']], ['Maintenance Technician', ['Plumbing', 'Maintenance'], ['HVAC']]
    ];
    const HOME = [1, 3, 5, 2, 4, 2, 4, 3];
    const names = ['Priya Singh', 'Amit Patil', 'Sneha Patel', 'Karan Mehta', 'Neha Verma', 'Raj Kumar', 'Anjali Desai', 'Vikram Rao',
      'Pooja Nair', 'Sanjay Gupta', 'Kavita Joshi', 'Rohit Malhotra', 'Divya Menon', 'Manish Tiwari', 'Sunita Yadav', 'Deepak Chawla',
      'Ritu Kapoor', 'Harish Bhat', 'Lata Pillai', 'Nikhil Jain', 'Farah Khan', 'Suresh Naidu', 'Geeta Das', 'Imran Shaikh'];
    const SHIFT_KEYS = ['Morning', 'Evening', 'Night'];
    const ATT = { 2: 'Absent', 10: 'On Leave', 19: 'Absent' };
    d.employees = names.map((n, i) => {
      const r = ROLES[i % 8], s = Math.floor(i / 8), home = HOME[(i % 8 + s) % 8];
      return {
        id: 'EMP' + pad(i + 1, 3), name: n, designation: r[0], email: n.toLowerCase().replace(' ', '.') + '@optiserve.com',
        phone: '98' + String(10000000 + i * 3718291).slice(0, 8), status: i === 17 ? 'Inactive' : 'Active', shift: SHIFT_KEYS[s],
        attendance: i === 17 ? 'Absent' : ATT[i] || 'Present', homeFloor: home, currentFloor: home,
        primarySkills: r[1].slice(), secondarySkills: r[2].slice(), attendancePct: 84 + ((i * 7) % 15),
        pastAssigned: 18 + ((i * 5) % 14), pastCompleted: 16 + ((i * 5) % 12), lastUpdated: today + ' ' + pad(6 + (i % 10)) + ':' + pad((i * 7) % 60)
      };
    });

    /* ---------- Rooms (50) + Occupancy ---------- */
    const guestNames = ['John Smith', 'Sarah Lee', 'Michael Brown', 'Emily Clark', 'David Wilson', 'Olivia Taylor', 'James Anderson', 'Sophia Martin', 'Daniel Thomas', 'Emma White',
      'Robert Harris', 'Ava Lewis', 'William Walker', 'Mia Hall', 'Joseph Young', 'Charlotte King', 'Thomas Wright', 'Amelia Scott', 'Henry Green', 'Grace Baker'];
    d.rooms = []; d.occupancy = [];
    let gi = 0;
    for (let f = 1; f <= 5; f++) for (let k = 1; k <= 10; k++) {
      const i = d.rooms.length, num = f * 100 + k;
      const room = { number: num, floor: f, type: k <= 5 ? 'Standard' : k <= 8 ? 'Deluxe' : 'Suite', status: i % 3 === 0 ? 'Occupied' : 'Available', guest: '' };
      if (room.status === 'Occupied') {
        const g = guestNames[gi % guestNames.length]; gi++;
        const nights = 2 + (gi % 4), inOff = -(gi % nights);
        room.guest = g;
        d.occupancy.push({ id: 'BK' + (1000 + d.occupancy.length + 1), guest: g, mobile: '98' + String(30000000 + gi * 2718281).slice(0, 8), room: num, roomType: room.type, idType: 'Aadhaar Card', idNumber: 'ID' + (100000 + gi * 137), checkIn: dayOff(inOff), nights, checkOut: dayOff(inOff + nights), status: 'Checked-In' });
      }
      d.rooms.push(room);
    }
    for (let j = 0; j < 8; j++) {
      const g = guestNames[j], room = d.rooms[(j * 4 + 1) % 50];
      d.occupancy.push({ id: 'BK' + (1000 + d.occupancy.length + 1), guest: g, mobile: '98' + String(30000000 + (j + 1) * 2718281).slice(0, 8), room: room.number, roomType: room.type, idType: 'Passport', idNumber: 'P' + (500000 + j * 311), checkIn: dayOff(-12 - j), nights: 2, checkOut: dayOff(-10 - j), status: 'Checked-Out' });
    }
    const R = n => d.rooms.find(r => r.number === n);
    const freeRoom = f => d.rooms.find(r => r.floor === f && r.status === 'Available');
    const gCount = {};
    const guestRoom = f => { const l = d.rooms.filter(r => r.floor === f && r.status === 'Occupied'); gCount[f] = (gCount[f] || 0) + 1; return l[gCount[f] % l.length]; };
    d.rooms.filter(r => [5, 8].includes(r.number % 100) && r.status === 'Available').forEach(r => { r.status = 'Inspection Pending'; });   // finished cleaning, awaiting inspection

    /* ---------- Task templates (Super Admin › Tasks) ---------- */
    const tpl = [
      ['Room Cleaning', 'Housekeeping', 30, 'Medium', ['Cleaning'], 'Check-out / cleaning requests'], ['Deep Cleaning', 'Housekeeping', 90, 'Low', ['Cleaning'], ''],
      ['Linen Change', 'Housekeeping', 20, 'Medium', ['Laundry', 'Cleaning'], ''], ['Laundry Pickup', 'Housekeeping', 20, 'Low', ['Laundry'], 'Service request: Laundry'],
      ['Amenity Delivery', 'Guest Service', 15, 'Medium', ['Room Setup', 'Guest Service'], 'Service requests: towels, pillows, minibar'], ['Guest Assistance', 'Guest Service', 20, 'Medium', ['Guest Service'], 'Service requests: room service, other'],
      ['VIP Room Setup', 'Guest Service', 45, 'High', ['Room Setup'], ''], ['HVAC Repair', 'Maintenance', 60, 'High', ['HVAC'], 'AC issues & HVAC maintenance requests'],
      ['Plumbing Repair', 'Maintenance', 60, 'High', ['Plumbing'], 'Plumbing requests'], ['Electrical Repair', 'Maintenance', 45, 'High', ['Electrical'], 'TV / electrical / lighting requests'],
      ['General Maintenance', 'Maintenance', 45, 'Medium', ['Maintenance'], 'Furniture & other maintenance requests'], ['Stock Delivery', 'Inventory', 20, 'Medium', ['Room Setup', 'Guest Service'], 'Inventory request deliveries'],
      ['Minibar Restock', 'Inventory', 15, 'Low', ['Room Setup'], '']
    ];
    d.taskTemplates = tpl.map((t, i) => ({ id: 'TPL' + pad(i + 1, 3), name: t[0], category: t[1], duration: t[2], priority: t[3], skills: t[4], usedFor: t[5], system: !!t[5], description: t[0] + ' – standard operating task.', modifiedBy: 'Aarav Kapoor', modifiedDate: dayOff(-(i * 2)) }));

    /* ---------- Service requests + maintenance requests + task specs ---------- */
    d.serviceRequests = []; d.maintenanceRequests = []; d.tasks = [];
    const spec = (templateId, room, ago, extra) => { const r = typeof room === 'number' ? R(room) : room; d.tasks.push(Object.assign({ templateId, room: r.number, floor: r.floor, created: minsAgo(ago) }, extra)); return d.tasks[d.tasks.length - 1]; };
    const sr = (cat, f, ago, pri, want) => {
      const r = guestRoom(f), id = 'SR' + pad(d.serviceRequests.length + 1, 3);
      d.serviceRequests.push({ id, room: r.number, floor: f, guest: r.guest, category: cat, priority: pri, description: cat + ' requested by guest in room ' + r.number + '.', created: minsAgo(ago) });
      spec(Engine_MAP.service[cat], r, ago, { priority: pri, source: 'Service Request', sourceRef: id, _want: want, description: cat + ' – guest ' + r.guest, by: 'Isha Malhotra' });
    };
    const mr = (cat, room, ago, pri, src, want) => {
      const r = R(room), id = 'MR-' + (1001 + d.maintenanceRequests.length);
      d.maintenanceRequests.push({ id, room, floor: r.floor, category: cat, priority: pri, description: cat + ' issue reported in room ' + room + ' – needs attention.', source: src, created: minsAgo(ago) });
      spec(Engine_MAP.maintenance[cat], r, ago, { priority: pri, source: 'Maintenance', sourceRef: id, _want: want, description: cat + ' issue – ' + src, by: 'Tara Menon' });
    };
    // earlier today – completed
    [[1, 300], [5, 260]].forEach(([f, ago]) => { const r = freeRoom(f); r.status = 'Inspection Pending'; spec('TPL001', r, ago, { source: 'Check-Out', _want: 'completed', by: 'Isha Malhotra' }); });
    sr('Extra Towels', 2, 280, 'Low', 'completed'); sr('Laundry', 3, 240, 'Low', 'completed');
    mr('Electrical', 310, 230, 'Medium', 'Energy Alert', 'completed'); mr('HVAC', 108, 200, 'Medium', 'Manual', 'completed');
    spec('TPL003', freeRoom(4), 190, { source: 'Manual', _want: 'completed', by: 'Meera Iyer' });
    mr('Plumbing', 306, 170, 'High', 'Room Inspection', 'completed');
    // open now
    [[1, 55, 'progress'], [2, 35, '']].forEach(([f, ago, w]) => { const r = freeRoom(f); r.status = 'Cleaning'; spec('TPL001', r, ago, { source: 'Check-Out', _want: w, by: 'Isha Malhotra' }); });
    mr('HVAC', 405, 45, 'High', 'Manual', 'progress'); mr('Plumbing', 109, 50, 'High', 'Manual', 'progress');
    sr('Plumbing Issue', 2, 40, 'High', ''); mr('Plumbing', 307, 30, 'Medium', 'Room Inspection', ''); mr('Plumbing', 502, 25, 'Medium', 'Energy Alert', '');
    sr('Extra Towels', 3, 20, 'Medium', ''); sr('TV Issue', 5, 15, 'Medium', ''); sr('Room Service', 2, 8, 'Low', '');
    spec('TPL007', 410, 10, { source: 'Manual', priority: 'High', by: 'Meera Iyer' });
    spec('TPL002', 105, 60, { source: 'Manual', _want: 'escalate', by: 'Rahul Sharma' });

    /* ---------- Vendors (external suppliers) ---------- */
    d.vendors = [
      { id: 'VEN01', name: 'Brightline Electronics', sector: 'Electronics', contact: 'Rohan Das', phone: '9811122233', leadDays: 3 },
      { id: 'VEN02', name: 'PureNest Toiletries', sector: 'Toiletries', contact: 'Asha Kulkarni', phone: '9822233344', leadDays: 2 },
      { id: 'VEN03', name: 'Heritage Furnishings', sector: 'Furniture & Equipment', contact: 'Mohit Arora', phone: '9833344455', leadDays: 7 },
      { id: 'VEN04', name: 'LinenCraft Textiles', sector: 'Linen', contact: 'Sara Thomas', phone: '9844455566', leadDays: 4 },
      { id: 'VEN05', name: 'SparkClean Supplies', sector: 'Cleaning Supplies', contact: 'Vinod Shetty', phone: '9855566677', leadDays: 2 }
    ];

    /* ---------- Inventory (central store + per-floor stock) ---------- */
    const inv = [
      ['Towels', 'Linen', 150, 50, 'Nos'], ['Bed Sheets', 'Linen', 25, 30, 'Nos'], ['Pillow Covers', 'Linen', 90, 40, 'Nos'], ['Blankets', 'Linen', 45, 20, 'Nos'], ['Bath Mats', 'Linen', 32, 15, 'Nos'],
      ['Toiletries Kit', 'Toiletries', 14, 30, 'Nos'], ['Hand Soap', 'Toiletries', 6, 20, 'Nos'], ['Shower Gel', 'Toiletries', 75, 20, 'Nos'], ['Shampoo', 'Toiletries', 60, 25, 'Nos'], ['Toilet Rolls', 'Toiletries', 12, 30, 'Nos'],
      ['Cleaning Liquid', 'Cleaning Supplies', 5, 20, 'Litres'], ['Floor Cleaner', 'Cleaning Supplies', 100, 40, 'Litres'], ['Trash Bags', 'Cleaning Supplies', 28, 50, 'Nos'], ['Glass Cleaner', 'Cleaning Supplies', 30, 15, 'Litres'],
      ['LED Bulbs', 'Electronics', 60, 20, 'Nos'], ['Batteries', 'Electronics', 15, 25, 'Nos'], ['TV Remote', 'Electronics', 12, 6, 'Nos'], ['Hair Dryer', 'Electronics', 3, 5, 'Nos'],
      ['Hangers', 'Furniture & Equipment', 140, 60, 'Nos'], ['AC Filter', 'Furniture & Equipment', 8, 10, 'Nos']
    ];
    d.inventory = inv.map((x, i) => {
      const floors = {}; for (let f = 1; f <= 5; f++) floors[f] = Math.max(0, Math.round(x[3] / 5 + ((f * 7 + i * 3) % 9) - 4));
      return { id: 'INV' + pad(i + 1, 3), name: x[0], category: x[1], qty: x[2], threshold: x[3], unit: x[4], floorPar: Math.max(2, Math.round(x[3] / 5)), floors, alertSince: dayOff(-(i % 6)) };
    });
    const I = n => d.inventory.find(i => i.name === n);
    const V = sector => d.vendors.find(v => v.sector === sector);

    /* ---------- External vendor orders ---------- */
    const order = (item, qty, type, vendor, status, stage, ago, received) => {
      const it = I(item), v = vendor ? V(it.category) : null, created = dayOff(-ago) + ' 10:15';
      const tl = [{ step: 'Request Created', time: created, note: type + ' request by Farhan Qureshi' }];
      if (v && stage >= 1) tl.push({ step: 'Vendor Assigned', time: dayOff(-ago) + ' 10:20', note: v.name });
      if (stage >= 2) tl.push({ step: 'Order Processing', time: dayOff(-ago + 1) + ' 09:00', note: 'Confirmed by vendor' });
      if (stage >= 3) tl.push({ step: status === 'Completed' ? 'Delivered' : 'Partially Delivered', time: dayOff(Math.min(0, -ago + 2)) + ' 12:30', note: `Received ${received} of ${qty}` });
      if (status === 'Cancelled') tl.push({ step: 'Cancelled', time: dayOff(-ago) + ' 16:00', note: 'Duplicate requirement' });
      return { id: 'PO-' + (1001 + d.orders.length), itemId: it.id, item, category: it.category, qty, unit: it.unit, type, vendorId: v ? v.id : '', vendor: v ? v.name : '', status, stage, receivedQty: received || 0, created, timeline: tl, by: 'Farhan Qureshi' };
    };
    d.orders = [];
    d.orders.push(order('Cleaning Liquid', 15, 'Default', true, 'Pending', 2, 1));
    d.orders.push(order('Toilet Rolls', 40, 'Customize', false, 'Unassigned', 0, 0));
    d.orders.push(order('Bath Mats', 20, 'Default', true, 'Completed', 3, 6, 20));
    d.orders.push(order('Batteries', 15, 'Customize', true, 'Not Completed', 3, 5, 10));
    d.orders.push(order('Hair Dryer', 4, 'Default', true, 'Cancelled', 1, 4));
    d.orders.push(order('Hand Soap', 14, 'Default', true, 'Pending', 1, 0));

    /* ---------- Internal inventory requests (Floor Supervisor / Staff Manager only) ---------- */
    const req = (item, qty, floor, by, name, status, ago, extra) => {
      const it = I(item), id = 'IR-' + (1001 + d.requests.length);
      d.requests.push(Object.assign({ id, itemId: it.id, item, category: it.category, qty, approvedQty: ['Accepted', 'Delivered'].includes(status) ? qty : 0, floor, room: '', source: 'Manual', requestedBy: by, requesterName: name,
        status, date: dayOff(-ago), reason: `${item} required for rooms on floor ${floor}.` }, extra || {}));
      return d.requests[d.requests.length - 1];
    };
    d.requests = [];
    req('Towels', 10, 2, 'Floor Supervisor', 'Rahul Sharma', 'Pending', 0);
    req('Toiletries Kit', 6, 4, 'Floor Supervisor', 'Meera Iyer', 'Pending', 0, { source: 'Room Inspection', room: 402 });
    const acc = req('Glass Cleaner', 5, 3, 'Floor Supervisor', 'Meera Iyer', 'Accepted', 0);
    req('Bed Sheets', 8, 5, 'Floor Supervisor', 'Arjun Reddy', 'Delivered', 1);
    req('Hangers', 12, 1, 'Staff Manager', 'Nisha Bhatt', 'Pending', 0, { reason: 'Extra hangers for long-stay guests on floor 1.' });
    req('Shampoo', 10, 2, 'Staff Manager', 'Nisha Bhatt', 'Pending', 1, { reason: 'Housekeeping trolley refill for floor 2.' });
    req('Blankets', 4, 1, 'Floor Supervisor', 'Rahul Sharma', 'Rejected', 2, { remarks: 'Floor already above par level.' });
    req('Trash Bags', 15, 5, 'Floor Supervisor', 'Arjun Reddy', 'Pending', 0);
    const fr = d.rooms.find(r => r.floor === 3 && r.status === 'Available');
    spec('TPL012', fr, 12, { source: 'Inventory Delivery', sourceRef: acc.id, by: 'Farhan Qureshi', description: `Deliver ${acc.qty} ${acc.item} to floor 3 store` });
    d.tasks[d.tasks.length - 1].room = ''; acc.room = '';

    /* ---------- Energy readings ---------- */
    const eRooms = [204, 310, 118, 402, 105, 505, 207, 309, 411, 503], eRead = [412, 520, 254, 298, 188, 463, 355, 398, 301, 480], eThr = [400, 450, 400, 400, 350, 450, 400, 400, 400, 450];
    d.energyReadings = eRooms.map((r, i) => ({
      id: 'ENR' + pad(i + 1, 3), room: r, floor: Math.floor(r / 100), date: dayOff(-(i % 5)), reading: eRead[i], threshold: eThr[i],
      status: eRead[i] > eThr[i] * 1.1 ? 'Critical' : eRead[i] > eThr[i] ? 'Warning' : 'Normal', remarks: ''
    }));

    /* ---------- Inspections, escalations, logs ---------- */
    d.inspections = [
      { id: 'INSP001', room: 101, floor: 1, date: dayOff(0), status: 'Completed', findings: [], remarks: 'Room ready for sale', by: 'Rahul Sharma', followUps: [] },
      { id: 'INSP002', room: 303, floor: 3, date: dayOff(-1), status: 'Completed', findings: [], remarks: '', by: 'Meera Iyer', followUps: [] },
      { id: 'INSP003', room: 402, floor: 4, date: dayOff(-1), status: 'Issues Found', findings: ['Missing Toiletries'], remarks: 'Toiletries kit missing', by: 'Meera Iyer', followUps: ['IR-1002'] }
    ];
    d.escalations = []; d.assignments = [];
    d.activities = [
      { time: '09:00', guest: 'John Smith', action: 'Check-In', room: 305 }, { time: '10:15', guest: 'Sarah Lee', action: 'Check-Out', room: 204 },
      { time: '11:30', guest: 'Michael Brown', action: 'Service Request', room: 412 }
    ];
    d.notifications = [
      { time: today + ' 06:00', msg: 'Morning shift started – waiting queue re-processed' },
      { time: today + ' 10:30', msg: 'Low stock alert: Cleaning Liquid', roles: ['inventorymanager', 'superadmin'] },
      { time: today + ' 11:10', msg: 'Energy threshold exceeded in room 310', roles: ['controlroom', 'superadmin'] }
    ];

    /* ---------- Config ---------- */
    d.config = { assignmentMode: 'skill', alertMinutes: 15, maxPending: 3, minBuffer: 15, autoGenerateOnCheckout: 'Enabled', sla: { Low: 240, Medium: 120, High: 60, Critical: 30 }, bootstrap: true };
    return d;
  }

  // template map is needed while seeding (engine.js loads after this file)
  const Engine_MAP = {
    service: { 'Extra Towels': 'TPL005', 'Extra Pillows': 'TPL005', 'Minibar Refill': 'TPL005', 'Toiletries Refill': 'TPL005', 'Cleaning': 'TPL001', 'Laundry': 'TPL004', 'Room Service': 'TPL006', 'AC Issue': 'TPL008', 'TV Issue': 'TPL010', 'Plumbing Issue': 'TPL009', 'Other': 'TPL006' },
    maintenance: { Plumbing: 'TPL009', Electrical: 'TPL010', Lighting: 'TPL010', HVAC: 'TPL008', Furniture: 'TPL011', Other: 'TPL011' }
  };

  function load() {
    try { const raw = localStorage.getItem(KEY); if (raw) return JSON.parse(raw); } catch (e) { /* ignore */ }
    return null;
  }

  const stored = load();
  const data = stored || seed();
  let migratedDemoPasswords = false;
  if (stored && Array.isArray(data.users)) data.users.forEach(u => {
    if (DEMO_USERNAMES.has(u.username) && u.password === '123') { u.password = DEMO_PASSWORD; migratedDemoPasswords = true; }
  });
  const api = {};
  let fresh = null;
  DATA_KEYS.forEach(k => { api[k] = data[k] !== undefined ? data[k] : (fresh = fresh || seed())[k]; });

  api.save = function () {
    try { const o = {}; DATA_KEYS.forEach(k => { o[k] = api[k]; }); localStorage.setItem(KEY, JSON.stringify(o)); } catch (e) { /* ignore */ }
  };
  if (migratedDemoPasswords) api.save();
  api.reset = function () { try { localStorage.removeItem(KEY); localStorage.removeItem('optiserve_store_v1'); } catch (e) { /* ignore */ } };
  api.nextId = function (prefix, arr, width, start) {
    const nums = arr.map(x => parseInt(String(x.id).replace(/\D/g, ''), 10)).filter(n => !isNaN(n));
    const n = nums.length ? Math.max.apply(null, nums) + 1 : (start || 1);
    return prefix + (width ? String(n).padStart(width, '0') : n);
  };
  api.stamp = stamp;
  api.parse = parse;
  /** notify(msg, {roles:[...], floors:[...]}) – roles/floors limit who sees it in the bell menu */
  api.notify = function (msg, opts) {
    api.notifications.unshift(Object.assign({ time: stamp(), msg }, opts || {}));
    api.notifications.length = Math.min(api.notifications.length, 40); api.save();
  };
  api.lowStock = it => it.qty < it.threshold;
  api.alertPriority = it => { const r = it.qty / it.threshold; return r <= 0.5 ? 'Critical' : r <= 0.75 ? 'High' : 'Medium'; };
  api.invStatus = it => (it.qty < it.threshold ? (it.qty <= it.threshold * 0.5 ? 'Critical' : 'Low Stock') : 'Available');
  api.energyStatus = (reading, thr) => (reading > thr * 1.1 ? 'Critical' : reading > thr ? 'Warning' : 'Normal');
  api.addHistory = (task, text) => { task.history = task.history || []; task.history.push({ time: stamp(), text }); };
  api.today = () => dayOff(0);
  api.dayOff = dayOff;
  return api;
})();
