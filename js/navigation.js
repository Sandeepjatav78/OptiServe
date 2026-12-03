/* navigation.js – hash router, role-based menus, access-denied screen, breadcrumbs */
const Pages = {};      // id -> { title, roles, render(el, params) }
const Dashboards = {}; // role -> render(el)

const Nav = (function () {
  const MENUS = {
    superadmin: [
      { id: 'dashboard', label: 'Dashboard', icon: 'home' },
      { group: 'Administration' },
      { id: 'users', label: 'User Management', icon: 'users' },
      { id: 'roles', label: 'Roles & Permissions', icon: 'shield' },
      { id: 'account-status', label: 'Account Status', icon: 'lock' },
      { group: 'Configuration' },
      { id: 'templates', label: 'Task Templates', icon: 'clipboard' },
      { id: 'task-config', label: 'Task Configuration', icon: 'sliders' },
      { id: 'engine', label: 'Assignment Engine', icon: 'cpu' },
      { id: 'assignment-mode', label: 'Assignment Mode', icon: 'shuffle' },
      { group: 'Reports & Analytics' },
      { id: 'unified', label: 'Unified Operations', icon: 'chart' },
      { id: 'workforce-analytics', label: 'Workforce Analytics', icon: 'trending' },
      { id: 'inventory-analytics', label: 'Inventory Analytics', icon: 'package' }
    ],
    staffmanager: [
      { id: 'dashboard', label: 'Dashboard', icon: 'home' },
      { group: 'Workforce' },
      { id: 'employees', label: 'Employee Management', icon: 'user' },
      { id: 'competencies', label: 'Competencies', icon: 'graduation' },
      { id: 'shifts', label: 'Shift Schedule', icon: 'clock' },
      { id: 'attendance', label: 'Attendance & Availability', icon: 'checkCircle' },
      { group: 'Validation' },
      { id: 'competency-verification', label: 'Competency Verification', icon: 'search' },
      { id: 'availability-validation', label: 'Availability Validation', icon: 'calendar' },
      { id: 'workload-evaluation', label: 'Workload Evaluation', icon: 'scale' },
      { group: 'Insights' },
      { id: 'workforce-analytics', label: 'Workforce Analytics', icon: 'trending' },
      { id: 'assignment-mode', label: 'Engine Settings', icon: 'shuffle' }
    ],
    receptionist: [
      { id: 'dashboard', label: 'Dashboard', icon: 'home' },
      { id: 'checkin', label: 'Guest Check-In', icon: 'login' },
      { id: 'checkout', label: 'Guest Check-Out', icon: 'door' },
      { id: 'service-requests', label: 'Service Requests', icon: 'wrench' },
      { id: 'generated-tasks', label: 'Generated Tasks', icon: 'file' },
      { id: 'room-status', label: 'Room Status', icon: 'bed' },
      { id: 'guest-history', label: 'Guest History', icon: 'history' }
    ],
    floorsupervisor: [
      { id: 'dashboard', label: 'Dashboard', icon: 'home' },
      { group: 'Tasks' },
      { id: 'task-monitoring', label: 'Task Monitoring', icon: 'clipboard', also: ['task-details', 'task-completion'] },
      { id: 'task-creation', label: 'Task Creation', icon: 'plusCircle' },
      { id: 'task-assignment', label: 'Task Assignment', icon: 'target', also: ['staff-recommendation'] },
      { id: 'deadline-monitoring', label: 'Deadline Monitoring', icon: 'alarm' },
      { id: 'task-escalation', label: 'Task Escalation', icon: 'alertCircle' },
      { id: 'priority-escalation', label: 'Priority Escalation', icon: 'arrowUp' },
      { id: 'task-reassignment', label: 'Task Reassignment', icon: 'repeat' },
      { group: 'Staff' },
      { id: 'shift-availability', label: 'Shift Availability', icon: 'clock' },
      { id: 'shift-guardrail', label: 'Shift-End Guardrail', icon: 'stop' },
      { id: 'assignment-exclusions', label: 'Assignment Exclusions', icon: 'ban' },
      { group: 'Rooms & Resources' },
      { id: 'room-inspection', label: 'Room Inspection', icon: 'search', also: ['damage-report', 'resource-shortage', 'maintenance-issue'] },
      { id: 'inventory-requests', label: 'Inventory Requests', icon: 'package' }
    ],
    inventorymanager: [
      { id: 'dashboard', label: 'Dashboard', icon: 'home' },
      { group: 'Inventory' },
      { id: 'hotel-inventory', label: 'Inventory Overview', icon: 'building' },
      { id: 'floor-inventory', label: 'Floor Inventory', icon: 'layers' },
      { id: 'inventory-sync', label: 'Hotel Inventory Sync', icon: 'refresh' },
      { id: 'low-stock', label: 'Low Stock Alerts', icon: 'alert' },
      { group: 'Allocation & Requests' },
      { id: 'resource-allocation', label: 'Resource Allocation', icon: 'upload' },
      { id: 'allocation-history', label: 'Allocation History', icon: 'folder' },
      { id: 'requests', label: 'Requests', icon: 'inbox' },
      { id: 'replenishment', label: 'Replenishment', icon: 'cart' },
      { id: 'fulfillment', label: 'Fulfillment Tracking', icon: 'truck' },
      { id: 'assignment-integration', label: 'Assignment Integration', icon: 'link' },
      { id: 'inventory-analytics', label: 'Inventory Analytics', icon: 'chart' }
    ],
    controlroom: [
      { id: 'dashboard', label: 'Dashboard', icon: 'home' },
      { id: 'energy-entry', label: 'Energy Entry', icon: 'zap' },
      { id: 'energy-monitoring', label: 'Consumption Monitoring', icon: 'trendingDown' },
      { id: 'maintenance-requests', label: 'Maintenance Requests', icon: 'wrench' },
      { id: 'maintenance-tracking', label: 'Maintenance Tracking', icon: 'briefcase' }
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
    UI.setCrumb(pid === 'dashboard' ? '' : crumbTitle);
    app.innerHTML = `<div class="app-shell">${Sidebar.render(s.role, pid)}<div class="app-main">${Header.render(s)}
      <main class="main"><div id="page"></div></main>${Footer.render()}</div></div>`;
    Header.bind(app);
    const el = app.querySelector('#page');
    window.scrollTo(0, 0);
    if (!page) { el.innerHTML = `<div class="denied"><div class="big">${Icon.svg('compass', 44)}</div><h1>Page not found</h1><p class="muted">The page you requested does not exist.</p>${UI.go('Back to Dashboard', 'dashboard', '', 'btn-primary')}</div>`; return; }
    if (!page.roles.includes('*') && !page.roles.includes(s.role)) {
      el.innerHTML = `<div class="denied"><div class="big">${Icon.svg('lock', 44)}</div><h1>Access denied</h1><p class="muted">Your role (<b>${UI.esc(s.label)}</b>) is not authorized to view <b>${UI.esc(page.title)}</b>.</p>${UI.go('Back to Dashboard', 'dashboard', '', 'btn-primary')}</div>`;
      return;
    }
    try { page.render(el, params); UI.decorate(el); }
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
