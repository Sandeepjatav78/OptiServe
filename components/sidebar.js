/* sidebar.js – role-aware navy sidebar with the OptiServe logo. Menu items come from Nav.menu(role). */
const Sidebar = (function () {
  function render(role, activeId) {
    const items = Nav.menu(role).map(m => {
      if (m.group) return `<div class="sb-group">${UI.esc(m.group)}</div>`;
      const active = m.id === activeId || (m.also || []).includes(activeId);
      return `<a class="sb-item ${active ? 'active' : ''}" href="#/${m.id}"><span class="ic">${Icon.svg(m.icon || Icon.ROUTE[m.id] || 'chevronRight', 20)}</span><span>${UI.esc(m.label)}</span></a>`;
    }).join('');
    return `<aside class="sidebar" id="sidebar">
      <a class="sb-brand" href="#/dashboard">${Icon.logo(36)}<span>OptiServe</span></a>
      <nav class="sb-nav">${items}</nav>
      <div class="sb-foot">Sprint 1 · Frontend prototype</div>
    </aside><div class="sb-overlay" id="sbOverlay"></div>`;
  }
  return { render };
})();
