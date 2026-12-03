/* header.js – top bar with brand, help links, notifications and user menu */
const Header = (function () {
  let seen = 0;
  function render(session) {
        const notes = store.notifications.slice(0, 8);
    const unread = Math.max(0, store.notifications.length - seen);
    return `
    <header class="app-header">
      <div class="hdr-left">
        <button class="menu-btn" id="menuBtn" aria-label="Open menu">${Icon.svg('menu', 22)}</button>
        <a class="hdr-brand" href="#/dashboard">${Icon.logo(28)}<span>OptiServe</span></a>
      </div>
      <div class="hdr-right">
        <div class="hdr-links"><a href="#" data-help="help">Help</a><span class="sep"></span><a href="#" data-help="support">Contact Support</a></div>
        <div class="dropdown">
          <button class="icon-btn" id="bellBtn" aria-label="Notifications">${Icon.svg('bell', 20)}${unread ? `<span class="count">${Math.min(unread, 9)}</span>` : ''}</button>
          <div class="dd-menu" id="bellMenu" style="min-width:300px"><div class="dd-head"><b>Notifications</b>Latest activity across modules</div>
            <div class="notif-list">${notes.map(n => `<div class="notif-item">${UI.esc(n.msg)}<small>${UI.esc(n.time)}</small></div>`).join('') || '<div class="notif-item">No notifications</div>'}</div></div>
        </div>
        <div class="dropdown">
          <button class="user-btn" id="userBtn" aria-label="Account menu" title="${UI.esc(session.label)}"><span class="avatar">${Icon.svg('user', 18)}</span>${Icon.svg('chevronDown', 16)}</button>
          <div class="dd-menu" id="userMenu"><div class="dd-head"><b>${UI.esc(session.name)}</b>${UI.esc(session.label)} · ${UI.esc(session.username)}</div>
            <button class="dd-item" data-go="dashboard">${Icon.svg('home', 16)}My Dashboard</button>
            <button class="dd-item" id="resetData">${Icon.svg('refresh', 16)}Reset Demo Data</button>
            <button class="dd-item" id="logoutBtn">${Icon.svg('logout', 16)}Logout</button></div>
        </div>
      </div>
    </header>`;
  }
  function bind(root) {
    const toggle = (btn, menu) => btn.addEventListener('click', e => {
      e.stopPropagation();
      root.querySelectorAll('.dd-menu').forEach(m => { if (m !== menu) m.classList.remove('open'); });
      menu.classList.toggle('open');
      if (menu.id === 'bellMenu') { seen = store.notifications.length; const c = btn.querySelector('.count'); if (c) c.remove(); }
    });
    toggle(root.querySelector('#bellBtn'), root.querySelector('#bellMenu'));
    toggle(root.querySelector('#userBtn'), root.querySelector('#userMenu'));
    root.querySelector('#logoutBtn').onclick = () => { Auth.logout(); location.hash = '#/login'; Nav.render(); Toast.show('Logged out successfully', 'info'); };
    root.querySelector('#resetData').onclick = () => Modal.confirm({
      title: 'Reset demo data', message: 'This restores all sample data and clears your changes. Continue?', danger: true, confirmText: 'Reset',
      onConfirm: () => { store.reset(); location.reload(); }
    });
    root.querySelector('#menuBtn').onclick = () => document.body.classList.toggle('sidebar-open');
    const ov = root.querySelector('#sbOverlay'); if (ov) ov.onclick = () => document.body.classList.remove('sidebar-open');
    root.querySelectorAll('[data-help]').forEach(a => a.addEventListener('click', e => {
      e.preventDefault();
      Modal.open({ title: a.dataset.help === 'help' ? 'Help' : 'Contact Support', size: 'sm', body: a.dataset.help === 'help'
        ? '<p>Use the sidebar to open your role\'s modules. Every table supports search, filters, sorting and pagination.</p><p class="muted">This is the Sprint 1 frontend prototype.</p>'
        : '<p>Email: support@optiserve.example<br>Phone: 1800-000-0000</p><p class="muted">Prototype contact details.</p>' });
    }));
  }
  document.addEventListener('click', () => document.querySelectorAll('.dd-menu.open').forEach(m => m.classList.remove('open')));
  return { render, bind };
})();
