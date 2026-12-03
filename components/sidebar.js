/* sidebar.js – role-aware sidebar. Menu items come from Nav.menu(role). */
const Sidebar = (function () {
  function render(role, activeId) {
    const items = Nav.menu(role).map(m => {
      if (m.group) return `<div class="sb-group">${UI.esc(m.group)}</div>`;
      const active = m.id === activeId || (m.also || []).includes(activeId);
      return `<a class="sb-item ${active ? 'active' : ''}" href="#/${m.id}"><span class="ic">${m.icon || '•'}</span>${UI.esc(m.label)}</a>`;
    }).join('');
    return `<aside class="sidebar">${items}<div class="sb-foot">Sprint 1 · Frontend prototype<br>Data stored locally in your browser</div></aside>`;
  }
  return { render };
})();
