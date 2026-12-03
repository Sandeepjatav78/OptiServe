/* auth.js – hard-coded credentials + sessionStorage role simulation (no real auth) */
const Auth = (function () {
  const KEY = 'optiserve_session';
  const CREDS = {
    superadmin: { password: '123', role: 'superadmin', label: 'Super Admin' },
    staffmanager: { password: '123', role: 'staffmanager', label: 'Staff Manager' },
    receptionist: { password: '123', role: 'receptionist', label: 'Receptionist' },
    floorsupervisor: { password: '123', role: 'floorsupervisor', label: 'Floor Supervisor' },
    inventorymanager: { password: '123', role: 'inventorymanager', label: 'Inventory Manager' },
    controlroom: { password: '123', role: 'controlroom', label: 'Control Room Supervisor' }
  };

  function login(username, password) {
    const u = String(username || '').trim().toLowerCase();
    const c = CREDS[u];
    if (!c || c.password !== password) return { ok: false, error: 'Invalid username or password' };
    const su = store.users.find(x => x.username === u);
    if (su && su.status === 'Inactive') return { ok: false, error: 'This account is deactivated. Please contact the Super Admin.' };
    sessionStorage.setItem(KEY, JSON.stringify({ username: u, role: c.role, label: c.label, name: su ? su.name : c.label }));
    return { ok: true };
  }
  const session = () => { try { return JSON.parse(sessionStorage.getItem(KEY)); } catch (e) { return null; } };
  const role = () => (session() || {}).role;
  const logout = () => sessionStorage.removeItem(KEY);

  function renderLogin(el) {
    el.innerHTML = `
      <div class="login-wrap">
        <div class="login-hero">
          <div class="login-brand">${Icon.logo(44)}<span>OptiServe</span></div>
          <h1>Right People.<br>Right Resources.<br>Right Time.</h1>
          <p class="tag">Smart hospitality operations for every shift, store room and kilowatt.</p>
          <ul>
            <li>${Icon.svg('users', 18)}Workforce optimization &amp; task assignment</li>
            <li>${Icon.svg('package', 18)}Inventory tracking &amp; replenishment</li>
            <li>${Icon.svg('zap', 18)}Energy monitoring &amp; maintenance</li>
            <li>${Icon.svg('chart', 18)}Unified operational analytics</li>
          </ul>
        </div>
        <div class="login-side"><div class="login-card">
          <div class="login-card-brand">${Icon.logo(40)}<span>OptiServe</span></div>
          <h2>Welcome back</h2><p class="muted" style="margin:0 0 18px">Sign in to your OptiServe workspace</p>
          <div id="loginMsg"></div>
          <form id="loginForm" class="form-grid cols-1" novalidate>
            <div class="field"><label class="lbl">Username<span class="req">*</span></label><input name="username" autocomplete="username" placeholder="Enter username"><div class="field-error"></div></div>
            <div class="field"><label class="lbl">Password<span class="req">*</span></label><input name="password" type="password" autocomplete="current-password" placeholder="Enter password"><div class="field-error"></div></div>
            <div class="form-actions"><button class="btn btn-primary" style="width:100%" type="submit">Sign In</button></div>
          </form>
          <div class="demo-creds"><h4>Demo credentials (password: 123)</h4>
            ${Object.keys(CREDS).map(k => `<button type="button" class="cred-btn" data-u="${k}"><span>${CREDS[k].label}</span><span>${k}</span></button>`).join('')}
          </div>
        </div></div>
      </div>`;
    const form = el.querySelector('#loginForm'), msg = el.querySelector('#loginMsg');
    el.querySelectorAll('.cred-btn').forEach(b => b.addEventListener('click', () => {
      form.elements.username.value = b.dataset.u; form.elements.password.value = '123';
    }));
    form.addEventListener('submit', e => {
      e.preventDefault();
      let ok = true;
      ['username', 'password'].forEach(n => {
        const f = form.elements[n], box = f.closest('.field'), err = Validation.validate('text', f.value, { label: n === 'username' ? 'Username' : 'Password' });
        box.classList.toggle('invalid', !!err); box.querySelector('.field-error').textContent = err; if (err) ok = false;
      });
      if (!ok) return;
      const r = login(form.elements.username.value, form.elements.password.value);
      if (!r.ok) { msg.innerHTML = '<div class="alert alert-error">' + r.error + '</div>'; return; }
      location.hash = '#/dashboard';
      Nav.render();
      Toast.show('Welcome, ' + session().label, 'success');
    });
  }
  return { login, session, role, logout, renderLogin, CREDS };
})();
