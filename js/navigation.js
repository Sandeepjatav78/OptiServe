/* navigation.js – hash router, role-based menus, access-denied screen, breadcrumbs */
const Pages = {};      // id -> { title, roles, render(el, params) }
const Dashboards = {}; // role -> render(el)

const Nav = (function () {
  const MENUS = {
    superadmin: [
      { id: 'dashboard', label: 'Dashboard', icon: 'home' },
      { group: 'Administration' },
      { id: 'users', label: 'User Management', icon: 'users' },
      { id: 'task-setup', label: 'Tasks', icon: 'clipboard' },
      { id: 'assignments', label: 'Assignments', icon: 'cpu', also: ['task-details'] },
      { group: 'Analytics' },
      { id: 'workforce-analytics', label: 'Workforce Analytics', icon: 'trending' },
      { id: 'inventory-analytics', label: 'Inventory Analytics', icon: 'package' }
    ],
    staffmanager: [
      { id: 'dashboard', label: 'Dashboard', icon: 'home' },
      { group: 'Workforce' },
      { id: 'employees', label: 'Employee Management', icon: 'user' },
      { id: 'shifts', label: 'Shift Schedule', icon: 'clock' },
      { id: 'attendance', label: 'Attendance & Live Status', icon: 'calendarCheck' },
      { id: 'assignments', label: 'Assignments', icon: 'cpu', also: ['task-details'] },
      { group: 'Insights' },
      { id: 'workforce-analytics', label: 'Workforce Analytics', icon: 'trending' }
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
      { id: 'tasks', label: 'Tasks', icon: 'clipboard', also: ['task-details'] },
      { id: 'escalations', label: 'Escalations', icon: 'alertCircle' },
      { id: 'staff', label: 'Staff', icon: 'users' },
      { id: 'room-inspection', label: 'Room Inspection', icon: 'search' },
      { id: 'floor-inventory', label: 'Inventory', icon: 'package' }
    ],
    inventorymanager: [
      { id: 'dashboard', label: 'Dashboard', icon: 'home' },
      { id: 'hotel-inventory', label: 'Inventory Overview', icon: 'building' },
      { id: 'low-stock', label: 'Low Stock Alerts', icon: 'alert' },
      { id: 'requests', label: 'Request', icon: 'inbox' },
      { id: 'inventory-analytics', label: 'Analytics', icon: 'chart' }
    ],
    controlroom: [
      { id: 'dashboard', label: 'Dashboard', icon: 'home' },
      { id: 'energy-monitoring', label: 'Energy Monitoring', icon: 'zap' },
      { id: 'maintenance-tracking', label: 'Maintenance', icon: 'wrench' }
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
    try { Engine.tick(); } catch (err) { console.error(err); }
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
