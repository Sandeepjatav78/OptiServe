/* =====================================================================
   engine.js – OptiServe Auto-Assignment Engine (the core USP)
   Every task is assigned automatically to the best-scoring eligible staff.
   No staff lists or "Assign" buttons exist anywhere in the UI.

   1. Eligibility gates  : Active, Present, shift running, under workload
                            limit, has required skill, not excluded by an
                            escalation, enough shift buffer for the task.
   2. Five scores (0-100): Skill, Floor Proximity, Pending Workload,
                            Remaining Shift Buffer, Room Priority (urgency).
   3. Mode weights       : "Skill Priority" or "Turnaround Time Priority".
   4. Waiting queue      : re-run when a task is created, completed, a staff
                            is marked Present, or a shift starts. Alert to
                            the Staff Manager after N minutes (default 15).
   ===================================================================== */
const Engine = (function () {
  const PARAMS = [
    { key: 'skill', label: 'Primary & Secondary Skill' },
    { key: 'proximity', label: 'Floor Proximity' },
    { key: 'workload', label: 'Pending Workload' },
    { key: 'buffer', label: 'Remaining Shift Buffer' },
    { key: 'priority', label: 'Room Priority' }
  ];
  const MODES = {
    skill: { label: 'Skill Priority', short: 'Skill', desc: 'Best skill match first – the right person for the job, even if slightly further away or busier.',
      weights: { skill: 40, proximity: 15, workload: 15, buffer: 15, priority: 15 } },
    tat: { label: 'Turnaround Time Priority', short: 'TAT', desc: 'Fastest completion first – nearby, less-loaded staff with enough shift time win.',
      weights: { skill: 15, proximity: 25, workload: 25, buffer: 20, priority: 15 } }
  };
  const PRIO = { Low: 25, Medium: 50, High: 75, Critical: 100 };
  const ROOM_BONUS = { Standard: 0, Deluxe: 10, Suite: 20 };
  const PRIORITIES = ['Low', 'Medium', 'High', 'Critical'];
  const OPEN = ['Waiting', 'Assigned', 'In Progress'];

  // Which template a generated task uses
  const MAP = {
    checkout: 'TPL001', delivery: 'TPL012',
    service: { 'Extra Towels': 'TPL005', 'Extra Pillows': 'TPL005', 'Minibar Refill': 'TPL005', 'Toiletries Refill': 'TPL005', 'Cleaning': 'TPL001', 'Laundry': 'TPL004',
      'Room Service': 'TPL006', 'AC Issue': 'TPL008', 'TV Issue': 'TPL010', 'Plumbing Issue': 'TPL009', 'Other': 'TPL006' },
    maintenance: { Plumbing: 'TPL009', Electrical: 'TPL010', Lighting: 'TPL010', HVAC: 'TPL008', Furniture: 'TPL011', Other: 'TPL011' }
  };

  const cfg = () => store.config;
  const mode = () => (MODES[cfg().assignmentMode] ? cfg().assignmentMode : 'skill');
  const weights = () => MODES[mode()].weights;
  const now = () => new Date();
  const mins = (a, b) => Math.round((b - a) / 60000);
  const tpl = id => store.taskTemplates.find(t => t.id === id);
  const emp = id => store.employees.find(e => e.id === id);
  const roomOf = n => store.rooms.find(r => r.number === Number(n));
  const durationOf = t => t.duration || ((tpl(t.templateId) || {}).duration) || 30;

  /* ---------------- shifts ---------------- */
  function shiftWindow(key, at) {
    const s = store.shifts.find(x => x.key === key);
    if (!s) return null;
    at = at || now();
    const [sh, sm] = s.start.split(':').map(Number), [eh, em] = s.end.split(':').map(Number);
    const start = new Date(at); start.setHours(sh, sm, 0, 0);
    const end = new Date(at); end.setHours(eh, em, 0, 0);
    if (end <= start) {                       // overnight shift
      if (at >= start) end.setDate(end.getDate() + 1);
      else start.setDate(start.getDate() - 1);
    }
    return { start, end, on: at >= start && at < end, left: Math.max(0, mins(at, end)), shift: s };
  }

  /* ---------------- live staff state ---------------- */
  const openTasksOf = e => store.tasks.filter(t => t.staffId === e.id && (t.status === 'Assigned' || t.status === 'In Progress'))
    .sort((a, b) => String(a.assignedAt).localeCompare(String(b.assignedAt)));

  function staffState(e) {
    const w = shiftWindow(e.shift), open = openTasksOf(e);
    const pendingMin = open.reduce((a, t) => a + durationOf(t), 0);
    const floor = open.length ? open[open.length - 1].floor : (e.currentFloor || e.homeFloor);
    const st = { open, pending: open.length, pendingMin, floor, onShift: !!(w && w.on), shiftLeft: w && w.on ? w.left : 0, shiftLabel: w ? `${w.shift.start}–${w.shift.end}` : '—', assignable: false, reason: '' };
    if (e.status !== 'Active') { st.live = 'Inactive'; st.reason = 'Deactivated'; return st; }
    if (e.attendance !== 'Present') { st.live = e.attendance; st.reason = e.attendance; return st; }
    if (!st.onShift) { st.live = 'Off Shift'; st.reason = 'Off shift (' + st.shiftLabel + ')'; return st; }
    st.live = open.some(t => t.status === 'In Progress') ? 'Busy' : open.length ? 'Queued' : 'Free';
    if (open.length >= cfg().maxPending) { st.reason = `Workload limit (${cfg().maxPending} tasks)`; return st; }
    st.assignable = true;
    return st;
  }

  /* ---------------- scoring ---------------- */
  function roomPriority(t) {
    const r = t.room ? roomOf(t.room) : null;
    return Math.min(100, (PRIO[t.priority] || 50) + (r ? ROOM_BONUS[r.type] || 0 : 0));
  }
  const proximityScore = d => [100, 75, 50, 25, 25][Math.min(4, Math.abs(d))];

  /** Evaluate every employee for a task. Returns { ranked:[eligible sorted], excluded:[{emp,reason}] } */
  function evaluate(t) {
    const W = weights(), skills = (tpl(t.templateId) || {}).skills || t.skills || [], dur = durationOf(t), rp = roomPriority(t);
    const ranked = [], excluded = [];
    store.employees.forEach(e => {
      const s = staffState(e);
      const prim = skills.some(k => (e.primarySkills || []).includes(k)), sec = !prim && skills.some(k => (e.secondarySkills || []).includes(k));
      let reason = '';
      if (!prim && !sec) reason = 'No matching skill';
      else if (!s.assignable) reason = s.reason;
      else if ((t.excluded || []).includes(e.id)) reason = 'Excluded after escalation';
      const buffer = s.shiftLeft - s.pendingMin - dur;
      if (!reason && buffer < cfg().minBuffer) reason = `Shift ending (buffer ${Math.max(0, buffer)} min)`;
      if (reason) { excluded.push({ emp: e, reason, skillMatch: prim || sec }); return; }
      const sc = {
        skill: prim ? 100 : 60,
        proximity: proximityScore(s.floor - t.floor),
        workload: Math.max(0, 100 - 25 * s.pending),
        buffer: Math.round(Math.max(0, Math.min(100, (buffer - 15) / 105 * 100)))
      };
      sc.priority = Math.round(rp * ((sc.proximity + sc.workload) / 2) / 100);   // urgency: high-priority rooms favour faster staff
      const total = Math.round(PARAMS.reduce((a, p) => a + sc[p.key] * W[p.key], 0) / 100);
      ranked.push({ emp: e, scores: sc, total, pending: s.pending, floor: s.floor, buffer, match: prim ? 'Primary' : 'Secondary' });
    });
    ranked.sort((a, b) => b.total - a.total || a.pending - b.pending || b.scores.proximity - a.scores.proximity || a.emp.name.localeCompare(b.emp.name));
    return { ranked, excluded, rp };
  }

  function whyNone(ev) {
    const pool = ev.excluded.filter(x => x.skillMatch);
    if (!pool.length) return 'No staff with the required skill';
    const c = {};
    pool.forEach(x => { const k = x.reason.replace(/ \(.*\)$/, ''); c[k] = (c[k] || 0) + 1; });
    return 'No eligible staff – ' + Object.keys(c).map(k => `${c[k]} ${k.toLowerCase()}`).join(', ');
  }

  /* ---------------- assignment ---------------- */
  function logAssignment(t, e, type, score) {
    store.assignments.unshift({ id: store.nextId('ASG', store.assignments, 4), taskId: t.id, task: t.name, room: t.room, floor: t.floor, staffId: e.id, employee: e.name, score, type, mode: MODES[mode()].short, time: store.stamp() });
    if (store.assignments.length > 300) store.assignments.length = 300;
  }

  /** Assign a task to the best staff (or put it in the waiting queue). type: Auto | Queue | Escalation */
  function assign(t, type) {
    type = type || 'Auto';
    const ev = evaluate(t);
    const top = ev.ranked[0];
    if (!top) {
      const reason = whyNone(ev);
      const was = t.status;
      Object.assign(t, { status: 'Waiting', staffId: '', assignedTo: '', score: null, breakdown: null, waitingReason: reason });
      if (!t.waitingSince) t.waitingSince = store.stamp();
      if (was !== 'Waiting') store.addHistory(t, 'Added to waiting queue – ' + reason);
      return { ok: false, reason };
    }
    Object.assign(t, { status: 'Assigned', staffId: top.emp.id, assignedTo: top.emp.name, score: top.total, breakdown: top.scores, match: top.match, mode: MODES[mode()].short,
      assignedAt: store.stamp(), assignType: type, waitingSince: '', waitingReason: '', alerted: false });
    store.addHistory(t, `${type === 'Escalation' ? 'Re-assigned' : 'Auto-assigned'} to ${top.emp.name} – score ${top.total} (${MODES[mode()].short} mode${type === 'Queue' ? ', from waiting queue' : ''})`);
    logAssignment(t, top.emp, type, top.total);
    return { ok: true, staff: top.emp, score: top.total };
  }

  const queueOrder = (a, b) => roomPriority(b) - roomPriority(a) || String(a.created).localeCompare(String(b.created));
  function runQueue() {
    let n = 0;
    store.tasks.filter(t => t.status === 'Waiting').sort(queueOrder).forEach(t => { if (assign(t, 'Queue').ok) n++; });
    return n;
  }

  function checkAlerts() {
    const lim = cfg().alertMinutes;
    let n = 0;
    store.tasks.filter(t => t.status === 'Waiting' && !t.alerted && t.waitingSince).forEach(t => {
      if (mins(store.parse(t.waitingSince), now()) >= lim) {
        t.alerted = true; n++;
        store.notify(`Alert: ${t.id} ${t.name} (room ${t.room || 'floor ' + t.floor}) unassigned for over ${lim} min`, { roles: ['staffmanager', 'superadmin'] });
      }
    });
    return n;
  }
  const waitMins = t => (t.status === 'Waiting' && t.waitingSince ? mins(store.parse(t.waitingSince), now()) : 0);
  const isAlert = t => t.status === 'Waiting' && waitMins(t) >= cfg().alertMinutes;

  /** Called on every page render – processes the waiting queue (e.g. a shift just started) and raises alerts. */
  function tick() {
    const a = runQueue(), b = checkAlerts();
    if (a || b) store.save();
  }

  /* ---------------- task lifecycle ---------------- */
  function sla(p) { return (cfg().sla || {})[p] || 120; }
  function create(spec) {
    const tp = tpl(spec.templateId) || {};
    const r = spec.room ? roomOf(spec.room) : null;
    const created = spec.created || store.stamp();
    const priority = spec.priority || tp.priority || 'Medium';
    const t = {
      id: store.nextId('TSK', store.tasks, 3), templateId: spec.templateId, name: spec.name || tp.name, category: tp.category || 'General', duration: tp.duration || 30,
      room: r ? r.number : '', floor: r ? r.floor : Number(spec.floor), priority, source: spec.source || 'Manual', sourceRef: spec.sourceRef || '',
      description: spec.description || (tp.name + (r ? ' for room ' + r.number : ' for floor ' + spec.floor)), created, createdBy: spec.by || '',
      due: store.stamp(new Date(store.parse(created).getTime() + sla(priority) * 60000)),
      status: 'New', staffId: '', assignedTo: '', excluded: [], escalations: 0, history: []
    };
    store.addHistory(t, `Task created (${t.source}${spec.by ? ' by ' + spec.by : ''})`);
    store.tasks.unshift(t);
    const res = assign(t, 'Auto');
    return { task: t, res };
  }

  function start(t) {
    t.status = 'In Progress'; t.startedAt = store.stamp();
    const e = emp(t.staffId); if (e) e.currentFloor = t.floor;
    store.addHistory(t, 'Work started by ' + t.assignedTo + ' (marked by Floor Supervisor)');
  }

  function complete(t, remarks) {
    t.status = 'Completed'; t.completedAt = store.stamp(); t.startedAt = t.startedAt || t.completedAt;
    const e = emp(t.staffId); if (e) e.currentFloor = t.floor;
    store.addHistory(t, 'Completed by ' + t.assignedTo + (remarks ? ' – ' + remarks : ''));
    const r = t.room ? roomOf(t.room) : null;
    if (r && (t.source === 'Check-Out' || (t.category === 'Maintenance' && r.status === 'Maintenance'))) r.status = 'Inspection Pending';
    if (t.source === 'Inventory Delivery') {
      const rq = store.requests.find(x => x.id === t.sourceRef);
      if (rq) {
        rq.status = 'Delivered'; rq.deliveredAt = t.completedAt;
        const it = store.inventory.find(i => i.id === rq.itemId);
        if (it) it.floors[rq.floor] = (it.floors[rq.floor] || 0) + rq.approvedQty;
      }
    }
    runQueue();
  }

  /** Escalation: re-run the algorithm excluding everyone who already had the task. */
  function escalate(t, o) {
    const prev = t.assignedTo || '—';
    if (t.staffId && !t.excluded.includes(t.staffId)) t.excluded.push(t.staffId);
    if (o.priority && PRIORITIES.indexOf(o.priority) > PRIORITIES.indexOf(t.priority)) t.priority = o.priority;
    t.escalations = (t.escalations || 0) + 1; t.startedAt = '';
    store.addHistory(t, `Escalated by ${o.by || 'Floor Supervisor'} – ${o.issue}: ${o.reason}`);
    t.status = 'New'; t.staffId = ''; t.assignedTo = '';
    const res = assign(t, 'Escalation');
    const rec = { id: store.nextId('ESC', store.escalations, 3), taskId: t.id, task: t.name, room: t.room, floor: t.floor, issue: o.issue, reason: o.reason, priority: t.priority,
      from: prev, to: res.ok ? res.staff.name : '—', score: res.ok ? res.score : null, result: res.ok ? 'Re-assigned' : 'Waiting', by: o.by || 'Floor Supervisor', date: store.stamp() };
    store.escalations.unshift(rec);
    store.notify(`${t.id} escalated (${o.issue}) – ${res.ok ? 're-assigned to ' + res.staff.name : 'no eligible staff, added to waiting queue'}`, { roles: ['floorsupervisor', 'staffmanager'], floors: [t.floor] });
    return { rec, res };
  }

  /** Emergency manual override – Staff Manager only, reason mandatory. */
  function override(t, e, reason, by) {
    const prev = t.assignedTo;
    Object.assign(t, { status: 'Assigned', staffId: e.id, assignedTo: e.name, score: null, breakdown: null, assignedAt: store.stamp(), assignType: 'Override', override: true, waitingSince: '', waitingReason: '', alerted: false });
    store.addHistory(t, `Manual override by ${by || 'Staff Manager'}${prev ? ' (from ' + prev + ')' : ''} to ${e.name} – Reason: ${reason}`);
    logAssignment(t, e, 'Override', null);
    store.notify(`Emergency override: ${t.id} assigned to ${e.name} by ${by || 'Staff Manager'}`, { roles: ['staffmanager', 'superadmin', 'floorsupervisor'], floors: [t.floor] });
  }

  /** A staff member became unavailable (absent / on leave / deactivated): move their open tasks to someone else. */
  function release(e, why) {
    const moved = [];
    openTasksOf(e).forEach(t => {
      store.addHistory(t, `${e.name} is now ${why} – task re-run through the engine`);
      if (!t.excluded.includes(e.id)) t.excluded.push(e.id);
      t.status = 'New'; t.staffId = ''; t.assignedTo = ''; t.startedAt = '';
      const r = assign(t, 'Queue'); moved.push({ t, r });
    });
    return moved;
  }

  /* ---------------- helpers for pages ---------------- */
  const isOverdue = t => OPEN.includes(t.status) && t.due && store.parse(t.due) < now();
  const deadline = t => (t.status === 'Completed' ? 'Completed' : isOverdue(t) ? 'Overdue' : (store.parse(t.due) - now()) < 30 * 60000 ? 'Due Soon' : 'On Track');
  const breakdownHtml = t => {
    if (!t.breakdown) return `<p class="muted" style="margin:0">${t.assignType === 'Override' ? 'Assigned by emergency manual override – no engine score.' : 'Not scored yet.'}</p>`;
    const W = MODES[t.mode === 'TAT' ? 'tat' : 'skill'].weights;
    return `<table class="mini-table"><thead><tr><th>Parameter</th><th>Score</th><th>Weight</th><th>Points</th></tr></thead><tbody>${PARAMS.map(p => `<tr><td>${p.label}</td><td>${UI.scoreBar(t.breakdown[p.key])}</td><td>${W[p.key]}%</td><td><b>${Math.round(t.breakdown[p.key] * W[p.key] / 100)}</b></td></tr>`).join('')}<tr><td colspan="3"><b>Total (${t.mode} mode${t.match ? ', ' + t.match.toLowerCase() + ' skill match' : ''})</b></td><td><b>${t.score}</b></td></tr></tbody></table>`;
  };

  /* ---------------- first-run bootstrap of demo tasks ---------------- */
  function bootstrap() {
    const specs = store.tasks.slice().sort((a, b) => String(a.created).localeCompare(String(b.created)));
    store.tasks.length = 0;
    const add = (s, plusMin) => store.stamp(new Date(store.parse(s.created).getTime() + plusMin * 60000));
    specs.forEach(s => {
      const want = s._want; delete s._want;
      const sp = Object.assign({}, s);
      const { task: t } = create(sp);
      t.assignedAt = t.staffId ? add(t, 1) : t.assignedAt;
      if (t.status === 'Waiting') t.waitingSince = t.created;
      if (want === 'completed') {
        if (!t.staffId) {                                   // nobody on shift right now: credit an earlier-shift staff with the skill
          const skills = (tpl(t.templateId) || {}).skills || [];
          const e = store.employees.find(x => x.status === 'Active' && skills.some(k => x.primarySkills.includes(k)));
          if (e) Object.assign(t, { staffId: e.id, assignedTo: e.name, assignType: 'Auto', mode: 'Skill', score: 80 });
        }
        t.history = t.history.filter(h => !/waiting queue/.test(h.text));
        Object.assign(t, { status: 'Completed', startedAt: add(t, 5), completedAt: add(t, 5 + t.duration), waitingSince: '', alerted: false });
        store.addHistory(t, 'Completed by ' + t.assignedTo); t.history[t.history.length - 1].time = t.completedAt;
      } else if (want === 'progress' && t.status === 'Assigned') {
        t.status = 'In Progress'; t.startedAt = add(t, 4);
      } else if (want === 'escalate' && t.staffId) {
        escalate(t, { issue: 'Delay', reason: 'Staff stuck on another urgent job', by: 'Floor Supervisor' });
      }
    });
    store.tasks.sort((a, b) => String(b.created).localeCompare(String(a.created)));
    checkAlerts();
    delete store.config.bootstrap;
    store.save();
  }

  const api = { PARAMS, MODES, PRIORITIES, OPEN, MAP, mode, weights, evaluate, assign, runQueue, checkAlerts, tick, create, start, complete, escalate, override, release,
    staffState, shiftWindow, roomPriority, isOverdue, deadline, waitMins, isAlert, breakdownHtml, durationOf, queueOrder };
  if (store.config.bootstrap) bootstrap();
  return api;
})();
