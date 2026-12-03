/* navigation.js – hash router, role-based menus, access-denied screen, breadcrumbs */
const Pages = {};      // id -> { title, roles, render(el, params) }
const Dashboards = {}; // role -> render(el)

const Nav = (function () {
  const MENUS = {
    superadmin: [
      { id: 'dashboard', label: 'Dashboard', icon: '🏠' },
      { group: 'Administration' },
      { id: 'users', label: 'User Management', icon: '👥' },
      { id: 'roles', label: 'Roles & Permissions', icon: '🛡️' },
      { id: 'account-status', label: 'Account Status', icon: '🔐' },
      { group: 'Configuration' },
      { id: 'templates', label: 'Task Templates', icon: '📋' },
      { id: 'task-config', label: 'Task Configuration', icon: '⚙️' },
      { id: 'engine', label: 'Assignment Engine', icon: '🧠' },
      { id: 'assignment-mode', label: 'Assignment Mode', icon: '🔀' },
      { group: 'Reports & Analytics' },
      { id: 'unified', label: 'Unified Operations', icon: '📊' },
      { id: 'workforce-analytics', label: 'Workforce Analytics', icon: '📈' },
      { id: 'inventory-analytics', label: 'Inventory Analytics', icon: '📦' }
    ],
    staffmanager: [
      { id: 'dashboard', label: 'Dashboard', icon: '🏠' },
      { group: 'Workforce' },
      { id: 'employees', label: 'Employee Management', icon: '👤' },
      { id: 'competencies', label: 'Competencies', icon: '🎓' },
      { id: 'shifts', label: 'Shift Schedule', icon: '🕒' },
      { id: 'attendance', label: 'Attendance & Availability', icon: '✅' },
      { group: 'Validation' },
      { id: 'competency-verification', label: 'Competency Verification', icon: '🔎' },
      { id: 'availability-validation', label: 'Availability Validation', icon: '📅' },
      { id: 'workload-evaluation', label: 'Workload Evaluation', icon: '⚖️' },
      { group: 'Insights' },
      { id: 'workforce-analytics', label: 'Workforce Analytics', icon: '📈' },
      { id: 'assignment-mode', label: 'Engine Settings', icon: '🔀' }
    ],
    receptionist: [
      { id: 'dashboard', label: 'Dashboard', icon: '🏠' },
      { id: 'checkin', label: 'Guest Check-In', icon: '🛎️' },
      { id: 'checkout', label: 'Guest Check-Out', icon: '🚪' },
      { id: 'service-requests', label: 'Service Requests', icon: '🔧' },
      { id: 'generated-tasks', label: 'Generated Tasks', icon: '📝' },
      { id: 'room-status', label: 'Room Status', icon: '🛏️' },
      { id: 'guest-history', label: 'Guest History', icon: '🕘' }
    ],
    floorsupervisor: [
      { id: 'dashboard', label: 'Dashboard', icon: '🏠' },
      { group: 'Tasks' },
      { id: 'task-monitoring', label: 'Task Monitoring', icon: '📋', also: ['task-details', 'task-completion'] },
      { id: 'task-creation', label: 'Task Creation', icon: '➕' },
      { id: 'task-assignment', label: 'Task Assignment', icon: '🎯', also: ['staff-recommendation'] },
      { id: 'deadline-monitoring', label: 'Deadline Monitoring', icon: '⏰' },
      { id: 'task-escalation', label: 'Task Escalation', icon: '🚨' },
      { id: 'priority-escalation', label: 'Priority Escalation', icon: '⬆️' },
      { id: 'task-reassignment', label: 'Task Reassignment', icon: '🔁' },
      { group: 'Staff' },
      { id: 'shift-availability', label: 'Shift Availability', icon: '🕒' },
      { id: 'shift-guardrail', label: 'Shift-End Guardrail', icon: '🛑' },
      { id: 'assignment-exclusions', label: 'Assignment Exclusions', icon: '🚫' },
      { group: 'Rooms & Resources' },
      { id: 'room-inspection', label: 'Room Inspection', icon: '🔍', also: ['damage-report', 'resource-shortage', 'maintenance-issue'] },
      { id: 'inventory-requests', label: 'Inventory Requests', icon: '📦' }
    ],
    inventorymanager: [
      { id: 'dashboard', label: 'Dashboard', icon: '🏠' },
      { group: 'Inventory' },
      { id: 'hotel-inventory', label: 'Inventory Overview', icon: '🏨' },
      { id: 'floor-inventory', label: 'Floor Inventory', icon: '🏢' },
      { id: 'inventory-sync', label: 'Hotel Inventory Sync', icon: '🔄' },
      { id: 'low-stock', label: 'Low Stock Alerts', icon: '⚠️' },
      { group: 'Allocation & Requests' },
      { id: 'resource-allocation', label: 'Resource Allocation', icon: '📤' },
      { id: 'allocation-history', label: 'Allocation History', icon: '🗂️' },
      { id: 'requests', label: 'Requests', icon: '📥' },
      { id: 'replenishment', label: 'Replenishment', icon: '🛒' },
      { id: 'fulfillment', label: 'Fulfillment Tracking', icon: '🚚' },
      { id: 'assignment-integration', label: 'Assignment Integration', icon: '🔗' },
      { id: 'inventory-analytics', label: 'Inventory Analytics', icon: '📊' }
    ],
    controlroom: [
      { id: 'dashboard', label: 'Dashboard', icon: '🏠' },
      { id: 'energy-entry', label: 'Energy Entry', icon: '⚡' },
      { id: 'energy-monitoring', label: 'Consumption Monitoring', icon: '📉' },
      { id: 'maintenance-requests', label: 'Maintenance Requests', icon: '🛠️' },
      { id: 'maintenance-tracking', label: 'Maintenance Tracking', icon: '🧰' }
    ]
  };

  function register(id, title, roles, render) { Pages[id] = { title, roles, render }; }
  const menu = role => MENUS[role] || [];

  function parse() {
    const h = (location.hash || '').replace(/^#\/?/, '');
    const [id, qs] = h.split('?');
    const params = {};
    (qs || '').split('&').filter(Boolean).forEach(p => { const [k, v] = p.split('='); params[decodeURIComponent(k)] = decodeURIComponent(v || ''); });
    return { id: id || '', params };
  }
  function qs(obj) { return Object.keys(obj || {}).filter(k => obj[k] !== '' && obj[k] != null).map(k => encodeURIComponent(k) + '=' + encodeURIComponent(obj[k])).join('&'); }
  function go(id, params) {
    const q = typeof params === 'string' ? params : qs(params);
    const target = '#/' + id + (q ? '?' + q : '');
    if (location.hash === target) render(); else location.hash = target;
  }

  function render() {
    const app = document.getElementById('app');
    const s = Auth.session();
    const { id, params } = parse();
    document.body.classList.remove('sidebar-open');
    if (!s) {
      if (id !== 'login') { location.hash = '#/login'; return; }   // hashchange re-renders
      Auth.renderLogin(app); return;
    }
    const pid = id && id !== 'login' ? id : 'dashboard';
    const page = Pages[pid];
    const crumbTitle = page ? page.title : 'Not Found';
    app.innerHTML = `<div class="app-shell">${Header.render(s)}<div class="app-body">${Sidebar.render(s.role, pid)}
      <main class="main"><nav class="breadcrumbs"><a href="#/dashboard">Dashboard</a>${pid === 'dashboard' ? '' : ' › <b>' + UI.esc(crumbTitle) + '</b>'}</nav><div id="page"></div></main></div>${Footer.render()}</div>`;
    Header.bind(app);
    const el = app.querySelector('#page');
    window.scrollTo(0, 0);
    if (!page) { el.innerHTML = `<div class="denied"><div class="big">🧭</div><h1>PAGE NOT FOUND</h1><p class="muted">The page you requested does not exist.</p>${UI.go('Back to Dashboard', 'dashboard', '', 'btn-primary')}</div>`; return; }
    if (!page.roles.includes('*') && !page.roles.includes(s.role)) {
      el.innerHTML = `<div class="denied"><div class="big">⛔</div><h1>ACCESS DENIED</h1><p class="muted">Your role (<b>${UI.esc(s.label)}</b>) is not authorized to view <b>${UI.esc(page.title)}</b>.</p>${UI.go('Back to Dashboard', 'dashboard', '', 'btn-primary')}</div>`;
      return;
    }
    try { page.render(el, params); }
    catch (err) { console.error(err); el.innerHTML = UI.alert('Something went wrong rendering this page: ' + UI.esc(err.message), 'error'); }
  }

  // Dashboard page dispatches to the role dashboard
  register('dashboard', 'Dashboard', ['*'], (el) => {
    const r = Auth.role();
    (Dashboards[r] || (() => { el.innerHTML = 'No dashboard'; }))(el);
  });

  // Global delegated navigation: any element with data-go="route" (+ optional data-params="a=1&b=2")
  document.addEventListener('click', e => {
    const g = e.target.closest('[data-go]');
    if (g) { e.preventDefault(); Modal.closeAll(); go(g.dataset.go, g.dataset.params || ''); }
  });

  return { register, menu, go, render, parse, qs, refresh: render };
})();
