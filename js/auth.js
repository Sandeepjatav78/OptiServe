/* auth.js – login against store.users (one role per user) + sessionStorage session.
   Floor Supervisors carry their assigned floors; every page scopes data with Auth.floors(). */
const Auth = (function () {
  const KEY = 'optiserve_session';
  const ROLE_ID = { 'Super Admin': 'superadmin', 'Staff Manager': 'staffmanager', 'Receptionist': 'receptionist', 'Floor Supervisor': 'floorsupervisor', 'Inventory Manager': 'inventorymanager', 'Control Room Supervisor': 'controlroom' };
  const DEMO = ['superadmin', 'staffmanager', 'receptionist', 'floorsupervisor', 'floorsupervisor2', 'floorsupervisor3', 'inventorymanager', 'controlroom'];

  const userByName = u => store.users.find(x => x.username.toLowerCase() === String(u || '').trim().toLowerCase());
  function login(username, password) {
    const u = userByName(username);
    if (!u || u.password !== password) return { ok: false, error: 'Invalid username or password' };
    if (u.status !== 'Active') return { ok: false, error: 'This account is deactivated. Please contact the Super Admin.' };
    sessionStorage.setItem(KEY, JSON.stringify({ username: u.username, userId: u.id }));
    return { ok: true };
  }
  /** Session is rebuilt from the live user record, so role / floor edits by the Super Admin apply immediately. */
  function session() {
    let s; try { s = JSON.parse(sessionStorage.getItem(KEY)); } catch (e) { s = null; }
    if (!s) return null;
    const u = store.users.find(x => x.id === s.userId);
    if (!u || u.status !== 'Active') { sessionStorage.removeItem(KEY); return null; }
    return { username: u.username, userId: u.id, name: u.name, label: u.role, role: ROLE_ID[u.role], floors: (u.floors || []).slice().sort() };
  }
  const role = () => (session() || {}).role;
  const logout = () => sessionStorage.removeItem(KEY);
  /** Floors the current user is limited to (Floor Supervisor) – null means all floors. */
  const floors = () => { const s = session(); return s && s.role === 'floorsupervisor' ? s.floors : null; };
  const inScope = floor => { const f = floors(); return !f || f.includes(Number(floor)); };
  const floorLabel = list => (!list || !list.length ? 'No floors' : (list.length > 1 ? 'Floors ' : 'Floor ') + list.join(' & '));

  function renderLogin(el) {
    const demo = DEMO.map(userByName).filter(u => u && u.status === 'Active');
    el.innerHTML = `
      <div class="login-wrap">
        <div class="login-hero">
          <div class="login-brand">${Icon.logo(44)}<span>OptiServe</span></div>
          <h1>Right People.<br>Right Resources.<br>Right Time.</h1>
          <p class="tag">Every task is assigned automatically to the best staff member – by skill, floor, workload, shift time and room priority.</p>
          <ul>
            <li>${Icon.svg('cpu', 18)}Auto-assignment engine with Skill / TAT modes</li>
            <li>${Icon.svg('layers', 18)}Floor-wise supervision</li>
            <li>${Icon.svg('package', 18)}Inventory requests &amp; vendor orders</li>
            <li>${Icon.svg('zap', 18)}Energy monitoring &amp; maintenance</li>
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
            ${demo.map(u => `<button type="button" class="cred-btn" data-u="${u.username}"><span>${UI.esc(u.role)}${u.floors && u.floors.length ? ' · ' + floorLabel(u.floors) : ''}</span><span>${u.username}</span></button>`).join('')}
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
      Toast.show('Welcome, ' + session().name, 'success');
    });
  }
  return { login, session, role, logout, floors, inScope, floorLabel, renderLogin, ROLE_ID };
})();
