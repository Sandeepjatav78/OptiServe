/* main.js – application boot */
window.addEventListener('hashchange', () => { Modal.closeAll(); Nav.render(); });
document.addEventListener('DOMContentLoaded', () => Nav.render());
if (document.readyState !== 'loading') Nav.render();
