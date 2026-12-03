/* =====================================================================
   store.js – the single global "frontend database" for OptiServe.
   All pages read/write this object. State is persisted to localStorage
   so refreshes keep your demo changes (use header menu > Reset Demo Data).
   Sprint 2: replace the arrays below with REST calls – page code only
   touches `store.<collection>` so the swap stays local to this file.
   ===================================================================== */
const store = (function () {
  const KEY = 'optiserve_store_v1';
  const DATA_KEYS = ['users', 'roles', 'employees', 'competencies', 'shifts', 'rooms', 'occupancy', 'tasks', 'assignments',
    'inventory', 'floorInventory', 'replenishments', 'fulfillmentTasks', 'allocations', 'serviceRequests', 'maintenanceRequests',
    'energyReadings', 'taskTemplates', 'inspections', 'escalations', 'reports', 'activities', 'notifications', 'config'];

  const pad = (n, l = 2) => String(n).padStart(l, '0');
  const dayOff = n => { const d = new Date(); d.setDate(d.getDate() + n); return d.toISOString().slice(0, 10); };
  const hhmm = (h, m) => pad(h) + ':' + pad(m);

  function seed() {
    const d = {};
    const today = dayOff(0);

    /* ---------- Roles ---------- */
    d.roles = [
      { id: 'superadmin', name: 'Super Admin', permissions: ['Manage Users', 'Manage Roles', 'Task Templates', 'Assignment Rules', 'Reports', 'System Analytics'] },
      { id: 'staffmanager', name: 'Staff Manager', permissions: ['Employees', 'Competencies', 'Shift Scheduling', 'Attendance', 'Workforce Analytics'] },
      { id: 'receptionist', name: 'Receptionist', permissions: ['Guest Check-In', 'Guest Check-Out', 'Service Requests', 'Room Occupancy'] },
      { id: 'floorsupervisor', name: 'Floor Supervisor', permissions: ['Task Monitoring', 'Task Creation', 'Escalation', 'Reassignment', 'Room Inspection', 'Resource Reporting'] },
      { id: 'inventorymanager', name: 'Inventory Manager', permissions: ['Inventory Monitoring', 'Resource Allocation', 'Replenishment', 'Fulfillment Tracking'] },
      { id: 'controlroom', name: 'Control Room Supervisor', permissions: ['Energy Monitoring', 'Energy Readings', 'Maintenance Requests'] }
    ];

    /* ---------- Employees (20) ---------- */
    const SKILLS = ['Cleaning', 'Inspection', 'Plumbing', 'Electrical', 'HVAC', 'Laundry', 'Guest Service', 'Room Setup', 'Maintenance'];
    const names = ['Rahul Sharma', 'Priya Singh', 'Amit Patil', 'Sneha Patel', 'Karan Mehta', 'Neha Verma', 'Raj Kumar', 'Anjali Desai', 'Vikram Rao', 'Pooja Nair',
      'Sanjay Gupta', 'Meera Iyer', 'Arjun Reddy', 'Kavita Joshi', 'Rohit Malhotra', 'Divya Menon', 'Manish Tiwari', 'Sunita Yadav', 'Deepak Chawla', 'Ritu Kapoor'];
    const fixed = [
      ['Floor Supervisor', 'Active', 'Present', 'Available', 10, 9, 95, 'A', 'Morning'],
      ['Technician', 'Active', 'Present', 'Occupied', 8, 8, 98, 'A', 'Evening'],
      ['Receptionist', 'Inactive', 'Absent', 'Unavailable', 6, 5, 89, 'B', 'Morning'],
      ['Attendant', 'Active', 'Present', 'Available', 7, 6, 92, 'A', 'Night'],
      ['Technician', 'Active', 'On Leave', 'Unavailable', 5, 4, 85, 'B', 'Morning']
    ];
    const desigCycle = ['Housekeeping Attendant', 'Technician', 'Attendant', 'Electrician', 'Floor Supervisor', 'Plumber', 'HVAC Technician', 'Housekeeping Attendant'];
    const primaryMap = {
      'Floor Supervisor': ['Inspection', 'Room Setup'], 'Technician': ['Maintenance', 'Electrical'], 'Receptionist': ['Guest Service'],
      'Attendant': ['Cleaning', 'Laundry'], 'Housekeeping Attendant': ['Cleaning', 'Room Setup'], 'Electrician': ['Electrical'],
      'Plumber': ['Plumbing'], 'HVAC Technician': ['HVAC']
    };
    const shiftNames = ['Morning', 'Evening', 'Night'];
    d.employees = names.map((n, i) => {
      const f = fixed[i];
      const designation = f ? f[0] : desigCycle[(i - 5) % desigCycle.length];
      const att = f ? f[2] : ['Present', 'Present', 'Present', 'Absent', 'On Leave'][i % 5];
      const avail = f ? f[3] : (att === 'Present' ? ['Available', 'Occupied', 'Available'][i % 3] : 'Unavailable');
      const assigned = f ? f[4] : 3 + (i % 6);
      const completed = f ? f[5] : assigned - (i % 3);
      const pct = f ? f[6] : 84 + ((i * 7) % 15);
      const workload = 20 + ((i * 13) % 70);
      const prim = primaryMap[designation];
      const sec = [SKILLS[(i + 2) % 9], SKILLS[(i + 5) % 9]].filter(s => !prim.includes(s));
      const sc = { competency: 70 + ((i * 7) % 30), availability: avail === 'Available' ? 95 : avail === 'Occupied' ? 60 : 10, attendance: pct, workload: 100 - workload, shift: 60 + ((i * 11) % 40) };
      sc.total = Math.round((sc.competency * 30 + sc.availability * 25 + sc.attendance * 15 + sc.workload * 20 + sc.shift * 10) / 100);
      return {
        id: 'EMP' + pad(i + 1, 3), name: n, designation, email: n.toLowerCase().replace(' ', '.') + '@optiserve.com',
        phone: '98' + String(10000000 + i * 3718291).slice(0, 8), status: f ? f[1] : (i % 9 === 8 ? 'Inactive' : 'Active'),
        shift: f ? f[8] : shiftNames[i % 3], attendance: att, availability: avail,
        primarySkills: prim.slice(), secondarySkills: sec, tasksAssigned: assigned, tasksCompleted: completed,
        attendancePct: pct, rating: pct >= 92 ? 'A' : 'B', workload, verified: i % 4 !== 3, availabilityValidated: i % 5 !== 4,
        lastUpdated: today + ' ' + hhmm(6 + (i % 12), (i * 7) % 60), scores: sc
      };
    });
    d.competencies = SKILLS.map((s, i) => ({ id: 'CMP' + pad(i + 1, 3), name: s, type: i < 5 ? 'Primary' : 'Secondary' }));

    /* ---------- Users (20) ---------- */
    const U = [['superadmin', 'Aarav Kapoor', 'Super Admin'], ['staffmanager', 'Nisha Bhatt', 'Staff Manager'], ['receptionist', 'Isha Malhotra', 'Receptionist'],
      ['floorsupervisor', 'Rahul Sharma', 'Floor Supervisor'], ['inventorymanager', 'Farhan Qureshi', 'Inventory Manager'], ['controlroom', 'Tara Menon', 'Control Room Supervisor']];
    const roleCycle = ['Receptionist', 'Floor Supervisor', 'Staff Manager', 'Inventory Manager', 'Control Room Supervisor'];
    for (let i = 1; i <= 14; i++) {
      const nm = d.employees[i].name;
      U.push([nm.toLowerCase().replace(' ', '.'), nm, roleCycle[i % 5]]);
    }
    d.users = U.map((u, i) => ({
      id: 'USR' + pad(i + 1, 3), username: u[0], name: u[1], email: u[1].toLowerCase().replace(' ', '.') + '@optiserve.com',
      phone: '97' + String(20000000 + i * 4517311).slice(0, 8), role: u[2], roles: [u[2]], status: i % 8 === 7 ? 'Inactive' : 'Active'
    }));

    /* ---------- Shifts ---------- */
    d.shifts = [
      { id: 'SHF001', name: 'Morning Shift', key: 'Morning', start: '06:00', end: '14:00', status: 'Active' },
      { id: 'SHF002', name: 'Evening Shift', key: 'Evening', start: '14:00', end: '22:00', status: 'Active' },
      { id: 'SHF003', name: 'Night Shift', key: 'Night', start: '22:00', end: '06:00', status: 'Active' },
      { id: 'SHF004', name: 'Weekend Shift', key: 'Weekend', start: '06:00', end: '14:00', status: 'Active' }
    ];

    /* ---------- Rooms (50) + Occupancy / bookings ---------- */
    const guestNames = ['John Smith', 'Sarah Lee', 'Michael Brown', 'Emily Clark', 'David Wilson', 'Olivia Taylor', 'James Anderson', 'Sophia Martin', 'Daniel Thomas', 'Emma White',
      'Robert Harris', 'Ava Lewis', 'William Walker', 'Mia Hall', 'Joseph Young', 'Charlotte King', 'Thomas Wright', 'Amelia Scott', 'Henry Green', 'Grace Baker'];
    d.rooms = []; d.occupancy = [];
    let gi = 0;
    for (let f = 1; f <= 5; f++) for (let k = 1; k <= 10; k++) {
      const i = d.rooms.length, num = f * 100 + k;
      let status = 'Available';
      if (i % 3 === 0) status = 'Occupied'; else if (i % 11 === 5) status = 'Cleaning'; else if (i % 17 === 4) status = 'Maintenance';
      const room = { number: num, floor: f, type: k <= 5 ? 'Standard' : k <= 8 ? 'Deluxe' : 'Suite', status, guest: '' };
      if (status === 'Occupied') {
        const g = guestNames[gi % guestNames.length]; gi++;
        const nights = 2 + (gi % 4), inOff = -(gi % nights);
        room.guest = g;
        d.occupancy.push({ id: 'BK' + (1000 + d.occupancy.length + 1), guest: g, mobile: '98' + String(30000000 + gi * 2718281).slice(0, 8), room: num, roomType: room.type, idType: 'Aadhaar Card', idNumber: 'ID' + (100000 + gi * 137), checkIn: dayOff(inOff), nights, checkOut: dayOff(inOff + nights), status: 'Checked-In' });
      }
      d.rooms.push(room);
    }
    // past stays for guest history
    for (let j = 0; j < 8; j++) {
      const g = guestNames[j], room = d.rooms[(j * 4 + 1) % 50];
      d.occupancy.push({ id: 'BK' + (1000 + d.occupancy.length + 1), guest: g, mobile: '98' + String(30000000 + (j + 1) * 2718281).slice(0, 8), room: room.number, roomType: room.type, idType: 'Passport', idNumber: 'P' + (500000 + j * 311), checkIn: dayOff(-12 - j), nights: 2, checkOut: dayOff(-10 - j), status: 'Checked-Out' });
    }

    /* ---------- Tasks (20) ---------- */
    const tNames = ['Room Cleaning', 'Deep Cleaning', 'Maintenance Check', 'VIP Room Setup', 'Linen Change', 'Minibar Restock', 'AC Servicing', 'Bathroom Sanitization', 'Towel Delivery', 'Window Cleaning'];
    const tCat = ['Housekeeping', 'Housekeeping', 'Maintenance', 'Guest Service', 'Housekeeping', 'Inventory', 'Maintenance', 'Housekeeping', 'Guest Service', 'Housekeeping'];
    const tStat = ['In Progress', 'Assigned', 'On Hold', 'Assigned', 'Completed', 'Unassigned', 'In Progress', 'Escalated', 'Unassigned', 'Completed'];
    const prios = ['High', 'Medium', 'Low', 'High', 'Medium', 'Low', 'High', 'Critical', 'Medium', 'Low'];
    const dState = ['On Track', 'Due Soon', 'Overdue'];
    d.tasks = []; d.assignments = [];
    for (let i = 0; i < 20; i++) {
      const status = tStat[i % 10];
      const room = d.rooms[(i * 7 + 2) % 50].number;
      const assignedTo = status === 'Unassigned' ? '' : d.employees[(i * 3 + 1) % 20].name;
      const t = {
        id: 'TSK' + pad(i + 1, 3), name: tNames[i % 10], category: tCat[i % 10], room, priority: prios[i % 10], status, assignedTo,
        due: today + ' ' + hhmm(10 + (i % 8), i % 2 ? 30 : 0), created: today + ' ' + hhmm(8 + (i % 6), 5 + i), source: i % 4 === 0 ? 'Check-Out' : i % 4 === 1 ? 'Service Request' : 'Manual',
        description: tNames[i % 10] + ' for room ' + room + '.', deadlineState: status === 'Completed' ? 'Completed' : dState[i % 3],
        history: [{ time: today + ' ' + hhmm(8, 5 + i), text: 'Task created' }]
      };
      if (assignedTo) t.history.push({ time: today + ' ' + hhmm(8, 20 + i), text: 'Assigned to ' + assignedTo });
      d.tasks.push(t);
      if (assignedTo) d.assignments.push({ id: 'ASG' + pad(d.assignments.length + 1, 3), taskId: t.id, employee: assignedTo, assignedOn: t.created });
    }

    /* ---------- Inventory (20) + floor inventory ---------- */
    const inv = [['Towels', 'Housekeeping', 150, 50, 'Nos'], ['Bed Sheets', 'Housekeeping', 25, 30, 'Nos'], ['Cleaning Liquid', 'Maintenance', 5, 20, 'Litres'], ['Room Amenities', 'Guest Supplies', 200, 50, 'Nos'],
      ['LED Bulbs', 'Electrical', 60, 20, 'Nos'], ['Toilet Rolls', 'Housekeeping', 12, 30, 'Nos'], ['AC Filter', 'Maintenance', 8, 10, 'Nos'], ['Floor Cleaner', 'Housekeeping', 100, 40, 'Litres'],
      ['Batteries', 'Electrical', 15, 25, 'Nos'], ['Shower Gel', 'Guest Supplies', 75, 20, 'Nos'], ['Hand Soap', 'Guest Supplies', 6, 20, 'Nos'], ['Trash Bags', 'Housekeeping', 28, 50, 'Nos'],
      ['Pillow Covers', 'Housekeeping', 90, 40, 'Nos'], ['Blankets', 'Housekeeping', 45, 20, 'Nos'], ['Bath Mats', 'Housekeeping', 30, 15, 'Nos'], ['Toiletries Kit', 'Guest Supplies', 14, 30, 'Nos'],
      ['Coffee Pods', 'Guest Supplies', 220, 80, 'Nos'], ['Mineral Water', 'Guest Supplies', 300, 100, 'Nos'], ['Light Switch', 'Electrical', 10, 5, 'Nos'], ['Hangers', 'Housekeeping', 140, 60, 'Nos']];
    d.inventory = inv.map((x, i) => ({ id: 'INV' + pad(i + 1, 3), name: x[0], category: x[1], qty: x[2], threshold: x[3], unit: x[4], alertSince: dayOff(-(i % 6)) }));
    d.floorInventory = [];
    ['Towels', 'Bed Sheets', 'Toiletries Kit', 'Cleaning Liquid'].forEach((item, ix) => {
      for (let f = 1; f <= 5; f++) d.floorInventory.push({ id: 'FLI' + pad(d.floorInventory.length + 1, 3), item, floor: f, qty: 8 + ((f * 5 + ix * 3) % 22), par: 20, unit: item === 'Cleaning Liquid' ? 'Litres' : 'Nos', lastSynced: dayOff(-(f % 3)) });
    });

    /* ---------- Requests / fulfillment / allocations ---------- */
    const rt = [['Resource Allocation', 'RA'], ['Replenishment', 'RP'], ['Inventory Transfer', 'IT']];
    const rItems = ['TV (Qty: 2)', 'Towels', 'Bed Sheets', 'Toiletries Kit', 'Cleaning Liquid', 'Hand Soap', 'Batteries', 'Shower Gel', 'Toilet Rolls', 'Blankets'];
    d.replenishments = [];
    for (let i = 0; i < 10; i++) {
      const [type, code] = rt[i % 3];
      d.replenishments.push({
        id: 'REQ-' + code + '-' + (1030 + i * 17), type, item: rItems[i].replace(/ \(Qty: \d+\)/, ''), qty: 5 + i * 2, floor: 1 + (i % 5), room: d.rooms[(i * 5) % 50].number,
        source: i % 2 ? 'Room Inspection' : 'Manual', requestedBy: 'Floor Supervisor', status: ['Pending', 'Pending', 'Accepted', 'Pending', 'Rejected', 'Pending', 'Fulfilled', 'Pending', 'Accepted', 'Pending'][i],
        date: dayOff(-(i % 5)), reason: 'Stock required for guest rooms on floor ' + (1 + (i % 5)) + '.'
      });
    }
    d.fulfillmentTasks = [];
    d.replenishments.filter(r => ['Accepted', 'Fulfilled'].includes(r.status)).forEach((r, i) => {
      d.fulfillmentTasks.push({ id: 'FUL' + pad(i + 1, 3), requestId: r.id, item: r.item, qty: r.qty, floor: r.floor, assignedTo: i ? d.employees[3].name : '', status: r.status === 'Fulfilled' ? 'Delivered' : 'Pending', created: r.date });
    });
    d.allocations = [];
    for (let i = 0; i < 10; i++) {
      const rm = d.rooms[(i * 6 + 3) % 50];
      d.allocations.push({ id: 'AL-' + (1048 - i * 11), item: inv[(i * 3) % 20][0], qty: 2 + (i % 5), room: rm.number, floor: rm.floor, date: dayOff(-(i % 7)) + ' ' + hhmm(9 + (i % 8), 10 + i * 4), by: 'Inventory Manager', status: ['Allocated', 'Allocated', 'Reallocated', 'Allocated', 'Returned'][i % 5] });
    }

    /* ---------- Service requests (10) ---------- */
    const srCat = ['Extra Towels', 'AC Issue', 'Cleaning', 'Room Service', 'Laundry', 'Extra Pillows', 'TV Issue', 'Wake-up Call', 'Minibar Refill', 'Late Checkout'];
    const srPri = ['Low', 'High', 'Medium', 'Medium', 'Low', 'Low', 'High', 'Low', 'Medium', 'Low'];
    const srStat = ['New', 'In Progress', 'Assigned', 'New', 'Resolved', 'New', 'In Progress', 'Resolved', 'Assigned', 'New'];
    const occRooms = d.occupancy.filter(b => b.status === 'Checked-In');
    d.serviceRequests = srCat.map((c, i) => {
      const b = occRooms[i % occRooms.length];
      return { id: 'SR' + pad(i + 1, 3), room: b.room, guest: b.guest, category: c, priority: srPri[i], description: c + ' requested by guest in room ' + b.room + '.', status: srStat[i], created: today + ' ' + hhmm(8 + i, 15) };
    });

    /* ---------- Maintenance requests (10) ---------- */
    const mCat = ['Plumbing', 'Electrical', 'HVAC', 'Furniture', 'Lighting', 'Plumbing', 'HVAC', 'Electrical', 'Furniture', 'Lighting'];
    const mRooms = [204, 310, 118, 402, 105, 301, 207, 410, 112, 505];
    const mAss = ['Ravi K.', 'Sana T.', 'Ravi K.', 'Unassigned', 'Sana T.', 'Ravi K.', 'Unassigned', 'Sana T.', 'Ravi K.', 'Unassigned'];
    const mStat = ['Open', 'In Progress', 'Resolved', 'Open', 'In Progress', 'Open', 'Resolved', 'In Progress', 'Resolved', 'Open'];
    d.maintenanceRequests = mCat.map((c, i) => ({
      id: 'MR-' + (1001 + i), room: mRooms[i], category: c, priority: ['High', 'Medium', 'Low', 'Medium', 'Low', 'High', 'Medium', 'High', 'Low', 'Medium'][i],
      description: c + ' issue reported in room ' + mRooms[i] + ' – needs inspection.', assignedTo: mAss[i], status: mStat[i], source: i % 3 === 1 ? 'Energy Alert' : i % 3 === 2 ? 'Room Inspection' : 'Manual', created: dayOff(-(i % 6))
    }));

    /* ---------- Energy readings (10) ---------- */
    const eRooms = [204, 310, 118, 402, 105, 505, 207, 309, 411, 503], eRead = [412, 520, 254, 298, 188, 463, 355, 398, 301, 480], eThr = [400, 450, 400, 400, 350, 450, 400, 400, 400, 450];
    d.energyReadings = eRooms.map((r, i) => ({
      id: 'ENR' + pad(i + 1, 3), room: r, floor: Math.floor(r / 100), date: dayOff(-(i % 5)), reading: eRead[i], threshold: eThr[i],
      status: eRead[i] > eThr[i] * 1.1 ? 'Critical' : eRead[i] > eThr[i] ? 'Warning' : 'Normal', remarks: ''
    }));

    /* ---------- Task templates (8) ---------- */
    const tpl = [['Room Cleaning', 'Housekeeping', 30, 'Medium', ['Cleaning', 'Inspection']], ['Deep Cleaning', 'Housekeeping', 90, 'Low', ['Cleaning']], ['Linen Change', 'Housekeeping', 20, 'Medium', ['Cleaning', 'Laundry']],
      ['VIP Room Setup', 'Guest Service', 45, 'High', ['Room Setup', 'Guest Service']], ['AC Servicing', 'Maintenance', 60, 'High', ['HVAC']], ['Plumbing Repair', 'Maintenance', 75, 'High', ['Plumbing']],
      ['Minibar Restock', 'Inventory', 15, 'Low', ['Room Setup']], ['Bulb Replacement', 'Maintenance', 15, 'Low', ['Electrical']]];
    d.taskTemplates = tpl.map((t, i) => ({ id: 'TPL' + pad(i + 1, 3), name: t[0], category: t[1], duration: t[2], priority: t[3], skills: t[4], status: i === 7 ? 'Inactive' : 'Active', description: t[0] + ' standard operating task.', modifiedBy: 'Admin', modifiedDate: dayOff(-(i * 3)) }));

    /* ---------- Inspections, escalations, reports, logs ---------- */
    d.inspections = [
      { id: 'INSP001', room: 101, date: dayOff(0), status: 'Completed', findings: [], remarks: 'All good', taskId: '' },
      { id: 'INSP002', room: 205, date: dayOff(0), status: 'Pending', findings: [], remarks: '', taskId: '' },
      { id: 'INSP003', room: 301, date: dayOff(-1), status: 'Completed', findings: [], remarks: '', taskId: '' },
      { id: 'INSP004', room: 402, date: dayOff(-1), status: 'Issues Found', findings: ['Missing Towels', 'Maintenance Issue'], remarks: 'Needs follow up', taskId: '' }
    ];
    d.escalations = [
      { id: 'ESC001', taskId: 'TSK008', issue: 'Delay', reason: 'Task is overdue and guest is waiting.', priority: 'Critical', date: today + ' 09:40', status: 'Open' },
      { id: 'ESC002', taskId: 'TSK003', issue: 'Staff Unavailable', reason: 'Assigned technician is on another job.', priority: 'High', date: today + ' 10:05', status: 'Open' }
    ];
    d.reports = [
      { id: 'RPT001', type: 'Damage', room: 402, item: 'Bedsheet', qty: 1, desc: 'Stained bedsheet beyond cleaning.', date: dayOff(-1), inspectionId: 'INSP004' },
      { id: 'RPT002', type: 'Shortage', room: 402, item: 'Towels', qty: 4, desc: 'Towels missing from the room.', date: dayOff(-1), inspectionId: 'INSP004' },
      { id: 'RPT003', type: 'Maintenance Issue', room: 402, item: 'Furniture', qty: 1, desc: 'Wardrobe door is loose.', date: dayOff(-1), inspectionId: 'INSP004' }
    ];
    d.activities = [
      { time: '09:00', guest: 'John Smith', action: 'Check-In', room: 305 }, { time: '10:15', guest: 'Sarah Lee', action: 'Check-Out', room: 204 },
      { time: '11:30', guest: 'Michael Brown', action: 'Service Request', room: 412 }
    ];
    d.notifications = [
      { time: today + ' 08:00', msg: 'Shift handover completed for the Morning shift' }, { time: today + ' 09:40', msg: 'Task TSK008 escalated to Critical' },
      { time: today + ' 10:30', msg: 'Low stock alert: Cleaning Liquid' }, { time: today + ' 11:10', msg: 'Energy threshold exceeded in room 310' }
    ];

    /* ---------- Config ---------- */
    d.config = {
      assignmentMode: 'primary',
      engine: { weights: { competency: 30, availability: 25, attendance: 15, workload: 20, shift: 10 }, autoAssign: 'Disabled', maxWorkload: 80 },
      taskConfig: { autoGenerateOnCheckout: 'Enabled', defaultPriority: 'Medium', sla: { Low: 240, Medium: 120, High: 60, Critical: 30 }, escalationAfter: 30 }
    };
    return d;
  }

  function load() {
    try { const raw = localStorage.getItem(KEY); if (raw) return JSON.parse(raw); } catch (e) { /* ignore */ }
    return null;
  }

  const data = load() || seed();
  const api = {};
  DATA_KEYS.forEach(k => { api[k] = data[k] || seed()[k]; });

  api.save = function () {
    try { const o = {}; DATA_KEYS.forEach(k => { o[k] = api[k]; }); localStorage.setItem(KEY, JSON.stringify(o)); } catch (e) { /* ignore */ }
  };
  api.reset = function () { try { localStorage.removeItem(KEY); } catch (e) { /* ignore */ } };
  api.nextId = function (prefix, arr, width, start) {
    const nums = arr.map(x => parseInt(String(x.id).replace(/\D/g, ''), 10)).filter(n => !isNaN(n));
    const n = nums.length ? Math.max.apply(null, nums) + 1 : (start || 1);
    return prefix + (width ? String(n).padStart(width, '0') : n);
  };
  api.stamp = function () { const n = new Date(); return n.toISOString().slice(0, 10) + ' ' + pad(n.getHours()) + ':' + pad(n.getMinutes()); };
  api.notify = function (msg) { api.notifications.unshift({ time: api.stamp(), msg }); api.notifications.length = Math.min(api.notifications.length, 30); api.save(); };
  api.invStatus = it => (it.qty <= it.threshold * 0.5 ? 'Critical' : it.qty < it.threshold ? 'Low Stock' : 'Available');
  api.energyStatus = (reading, thr) => (reading > thr * 1.1 ? 'Critical' : reading > thr ? 'Warning' : 'Normal');
  api.addHistory = (task, text) => { task.history = task.history || []; task.history.push({ time: api.stamp(), text }); };
  api.today = () => dayOff(0);
  api.dayOff = dayOff;
  return api;
})();
