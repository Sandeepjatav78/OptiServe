/* header.js – top bar with brand, help links, notifications and user menu */
const Header = (function () {
  let seen = 0;
  function render(session) {
    const initials = session.label.split(' ').map(w => w[0]).slice(0, 2).join('');
    const notes = store.notifications.slice(0, 8);
    const unread = Math.max(0, store.notifications.length - seen);
    return `
    <header class="app-header">
      <div class="row" style="gap:0">
        <button class="menu-btn" id="menuBtn" aria-label="Toggle menu">☰</button>
        <div class="brand" data-go="dashboard"><span class="logo">O</span><div>OptiServe Hospitality<small>Right People + Right Resources + Right Time</small></div></div>
      </div>
      <div class="hdr-right">
        <div class="hdr-links"><a href="#" data-help="help">Help</a><a href="#" data-help="support">Contact Support</a></div>
        <div class="dropdown">
          <button class="bell" id="bellBtn" aria-label="Notifications">🔔${unread ? `<span class="count">${Math.min(unread, 9)}</span>` : ''}</button>
          <div class="dd-menu" id="bellMenu" style="min-width:300px"><div class="dd-head"><b>Notifications</b>Latest activity across modules</div>
            <div class="notif-list">${notes.map(n => `<div class="notif-item">${UI.esc(n.msg)}<small>${UI.esc(n.time)}</small></div>`).join('') || '<div class="notif-item">No notifications</div>'}</div></div>
        </div>
        <div class="dropdown">
          <button class="dd-btn" id="userBtn"><span class="avatar">${initials}</span>${UI.esc(session.label)} ▾</button>
          <div class="dd-menu" id="userMenu"><div class="dd-head"><b>${UI.esc(session.name)}</b>${UI.esc(session.label)} · ${UI.esc(session.username)}</div>
            <button class="dd-item" data-go="dashboard">🏠 My Dashboard</button>
            <button class="dd-item" id="resetData">♻ Reset Demo Data</button>
            <button class="dd-item" id="logoutBtn">⎋ Logout</button></div>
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
