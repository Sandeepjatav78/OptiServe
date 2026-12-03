/* toast.js – reusable toast notifications */
const Toast = (function () {
  const icons = { success: 'checkCircle', error: 'xCircle', info: 'info', warning: 'alert' };
  function show(msg, type) {
    type = type || 'success';
    const root = document.getElementById('toast-root');
    if (!root) return;
    const t = document.createElement('div');
    t.className = 'toast ' + type;
    t.innerHTML = '<span class="t-ic">' + Icon.svg(icons[type] || 'info', 18) + '</span><span></span>';
    t.lastChild.textContent = msg;
    root.appendChild(t);
    setTimeout(() => { t.classList.add('out'); setTimeout(() => t.remove(), 320); }, 3600);
  }
  return { show, success: m => show(m, 'success'), error: m => show(m, 'error'), info: m => show(m, 'info'), warning: m => show(m, 'warning') };
})();
