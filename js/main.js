/* main.js – application boot */
window.addEventListener('hashchange', () => Nav.render());
document.addEventListener('DOMContentLoaded', () => Nav.render());
if (document.readyState !== 'loading') Nav.render();
