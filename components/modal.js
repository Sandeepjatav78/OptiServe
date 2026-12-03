/* modal.js – reusable modal dialogs (generic, form and confirm) */
const Modal = (function () {
  let stack = [];
  function open(cfg) {
    const root = document.getElementById('modal-root');
    const ov = document.createElement('div');
    ov.className = 'modal-overlay';
    ov.innerHTML = `<div class="modal ${cfg.size || ''}" role="dialog" aria-modal="true"><div class="modal-head"><h3></h3><button class="modal-x" aria-label="Close">&times;</button></div><div class="modal-body"></div></div>`;
    ov.querySelector('h3').textContent = cfg.title || '';
    const body = ov.querySelector('.modal-body');
    if (cfg.body instanceof Node) body.appendChild(cfg.body); else body.innerHTML = cfg.body || '';
    const api = { el: ov, body, close };
    function close() { ov.remove(); stack = stack.filter(m => m !== api); if (cfg.onClose) cfg.onClose(); }
    ov.querySelector('.modal-x').addEventListener('click', close);
    root.appendChild(ov);
    stack.push(api);
    if (cfg.onMount) cfg.onMount(body, api);
    return api;
  }
  /** Modal with a validated UI.form inside. onSubmit(values) may return false to keep the modal open. */
  function form(cfg) {
    const m = open({ title: cfg.title, size: cfg.size });
    if (cfg.intro) m.body.insertAdjacentHTML('afterbegin', cfg.intro);
    const holder = document.createElement('div');
    m.body.appendChild(holder);
    UI.form(holder, {
      fields: cfg.fields, initial: cfg.initial, submitText: cfg.submitText || 'Save', cancelText: 'Cancel', cols: cfg.cols,
      onChange: cfg.onChange,
      onCancel: () => m.close(),
      onSubmit: (v, f) => { const r = cfg.onSubmit(v, f); if (r !== false) m.close(); }
    });
    return m;
  }
  function confirm(cfg) {
    const m = open({ title: cfg.title || 'Please confirm', size: 'sm' });
    m.body.innerHTML = `<p style="margin:0 0 18px">${cfg.message}</p><div class="form-actions right" style="display:flex;gap:10px;justify-content:flex-end"><button class="btn btn-outline" data-n>Cancel</button><button class="btn ${cfg.danger ? 'btn-danger' : 'btn-primary'}" data-y>${cfg.confirmText || 'Confirm'}</button></div>`;
    m.body.querySelector('[data-n]').onclick = m.close;
    m.body.querySelector('[data-y]').onclick = () => { m.close(); cfg.onConfirm(); };
    return m;
  }
  const closeAll = () => stack.slice().forEach(m => m.close());
  document.addEventListener('keydown', e => { if (e.key === 'Escape' && stack.length) stack[stack.length - 1].close(); });
  return { open, form, confirm, closeAll };
})();
