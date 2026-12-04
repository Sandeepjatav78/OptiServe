/* ui.js – reusable UI building blocks: KPI cards, badges, data tables (search/filter/sort/pagination),
   validated forms, charts and small helpers. Used by every page. */
const UI = (function () {
  const esc = s => String(s == null ? '' : s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

  const SC = {
    success: ['active', 'available', 'present', 'completed', 'delivered', 'resolved', 'normal', 'fulfilled', 'accepted', 'verified', 'valid', 'in sync', 'allocated', 'on track', 'enabled', 'safe', 'low', 'eligible', 'free', 'yes', 're-assigned', 'auto', 'assignable'],
    warning: ['pending', 'warning', 'low stock', 'on hold', 'due soon', 'near shift end', 'medium', 'pending sync', 'inspection pending', 'cleaning', 'reallocated', 'on leave', 'returned', 'open', 'unverified', 'waiting', 'queued', 'not completed', 'processing', 'queue', 'alert', 'below par'],
    danger: ['inactive', 'absent', 'critical', 'rejected', 'overdue', 'unavailable', 'high', 'escalated', 'blocked', 'invalid', 'issues found', 'maintenance', 'excluded', 'disabled', 'cancelled', 'no', 'not assignable', 'override'],
    info: ['in progress', 'assigned', 'new', 'occupied', 'unassigned', 'checked-in', 'checked-out', 'busy', 'escalation', 'off shift']
  };
  const badge = s => {
    const k = String(s == null ? '' : s).toLowerCase();
    const tone = Object.keys(SC).find(t => SC[t].includes(k)) || 'neutral';
    return `<span class="badge b-${tone}">${esc(s)}</span>`;
  };
  const optObj = o => (o !== null && typeof o === 'object' ? o : { value: o, label: o });
  const options = (list, sel, placeholder) => (placeholder ? `<option value="">${esc(placeholder)}</option>` : '') +
    list.map(o => { o = optObj(o); return `<option value="${esc(o.value)}"${String(o.value) === String(sel) ? ' selected' : ''}>${esc(o.label)}</option>`; }).join('');
  const act = (label, a, id, cls) => `<button type="button" class="btn btn-sm ${cls || 'btn-outline'}" data-act="${a}" data-id="${esc(id)}">${esc(label)}</button>`;
  const go = (label, route, params, cls) => `<button type="button" class="btn ${cls || 'btn-outline'}" data-go="${route}"${params ? ` data-params="${esc(params)}"` : ''}>${esc(label)}</button>`;
  const today = () => store.today();
  const addDays = (iso, n) => { const d = new Date(iso + 'T00:00:00'); d.setDate(d.getDate() + n); return d.toISOString().slice(0, 10); };
  const fmtDate = s => {
    if (!s) return '';
    const d = new Date(String(s).slice(0, 10) + 'T00:00:00');
    if (isNaN(d)) return s;
    return d.toLocaleDateString('en-GB', { day: '2-digit', month: 'short', year: 'numeric' }) + (String(s).length > 10 ? ' ' + String(s).slice(11, 16) : '');
  };
  const chips = (arr, alt) => (arr || []).map(s => `<span class="chip ${alt ? 'alt' : ''}">${esc(s)}</span>`).join('') || '<span class="muted">—</span>';

  const kpis = items => `<div class="kpi-grid">${items.map(k => `<div class="kpi ${k.tone ? 'tone-' + k.tone : ''}"${k.go ? ` data-go="${k.go}"${k.params ? ` data-params="${esc(k.params)}"` : ''}` : ''}>
      <span class="k-icon">${Icon.svg(k.icon || (k.go && Icon.ROUTE[k.go]) || 'chart', 24)}</span><div class="k-text"><div class="k-label">${esc(k.label)}</div><div class="k-value">${esc(k.value)}</div>${k.sub ? `<div class="k-sub">${esc(k.sub)}</div>` : ''}</div></div>`).join('')}</div>`;

  // Breadcrumb under the page title: "Dashboard > Current Page" (set by the router before each render)
  let crumb = '', crumbUsed = false;
  const setCrumb = c => { crumb = c; crumbUsed = false; };
  const crumbs = () => {
    if (crumbUsed || !crumb) return '';
    crumbUsed = true;
    return `<nav class="breadcrumbs"><a href="#/dashboard">Dashboard</a>${Icon.svg('chevronRight', 14)}<span>${esc(crumb)}</span></nav>`;
  };
  const pageHeader = (title, sub, actions) => `<div class="page-head"><div class="ph-text"><h1>${esc(title)}</h1>${crumbs()}${sub ? `<p class="sub">${esc(sub)}</p>` : ''}</div><div class="page-actions">${actions || ''}</div></div>`;
  const panel = (title, body, actions) => `<section class="panel"><div class="panel-head"><h3>${title}</h3><div class="panel-actions">${actions || ''}</div></div><div class="panel-body">${body}</div></section>`;

  // After a page renders: give quick-action and back buttons their minimal icons
  const decorate = root => {
    root.querySelectorAll('.quick-actions [data-go]').forEach(b => { if (!b.querySelector('svg')) b.insertAdjacentHTML('afterbegin', Icon.route(b.dataset.go, 18)); });
    root.querySelectorAll('.page-actions [data-go]').forEach(b => { if (/^back|^room inspection$/i.test(b.textContent.trim()) && !b.querySelector('svg')) b.insertAdjacentHTML('afterbegin', Icon.svg('arrowLeft', 16)); });
  };
  const alert = (msg, type) => `<div class="alert alert-${type || 'info'}">${msg}</div>`;
  const kv = obj => `<dl class="kv">${Object.keys(obj).map(k => `<dt>${esc(k)}</dt><dd>${obj[k] == null || obj[k] === '' ? '—' : obj[k]}</dd>`).join('')}</dl>`;

  const bars = items => {
    const max = Math.max.apply(null, items.map(i => i.value).concat([1]));
    return items.map(i => `<div class="bar-row"><span>${esc(i.label)}</span><div class="bar-track"><div class="bar-fill ${i.tone || ''}" style="width:${Math.round(i.value / max * 100)}%"></div></div><span class="bar-val">${esc(i.value)}</span></div>`).join('');
  };
  const PAL = ['#1B2A3D', '#5C1F2E', '#C9B88F', '#4F7A64', '#8A6B4A', '#7C8798', '#A8566A'];
  const donut = (items, label) => {
    const total = items.reduce((a, b) => a + b.value, 0) || 1;
    let acc = 0;
    const seg = items.map((it, i) => { const s = acc / total * 100; acc += it.value; return `${it.color || PAL[i % PAL.length]} ${s}% ${acc / total * 100}%`; }).join(',');
    return `<div class="donut-wrap"><div class="donut" style="background:conic-gradient(${seg})"><div class="donut-hole"><b>${total}</b><small>${esc(label || 'Total')}</small></div></div>
      <div class="legend">${items.map((it, i) => `<div><i style="background:${it.color || PAL[i % PAL.length]}"></i>${esc(it.label)} <b>${it.value}</b></div>`).join('')}</div></div>`;
  };
  const progress = (pct, warnAt, badAt) => `<div class="progress ${pct >= (badAt || 85) ? 'bad' : pct >= (warnAt || 65) ? 'warn' : ''}"><i style="width:${Math.min(100, pct)}%"></i></div>`;
  const scoreBar = v => `<div class="score ${v >= 80 ? '' : v >= 60 ? 'mid' : 'low'}"><div class="mini"><i style="width:${v}%"></i></div><b>${v}</b></div>`;
  const flow = (steps, current) => `<div class="flow">${steps.map((s, i) => `<span class="step ${i < current ? 'done' : i === current ? 'current' : ''}">${esc(s)}</span>${i < steps.length - 1 ? '<span class="arrow">' + Icon.svg('chevronRight', 14) + '</span>' : ''}`).join('')}</div>`;
  const tabsHtml = (tabs, active) => `<div class="tabs">${tabs.map(t => `<button type="button" class="tab ${t.id === active ? 'active' : ''}" data-tab="${esc(t.id)}">${esc(t.label)}</button>`).join('')}</div>`;
  const bindTabs = (el, cb) => el.addEventListener('click', e => { const t = e.target.closest('.tab[data-tab]'); if (t) { el.querySelectorAll('.tab').forEach(x => x.classList.toggle('active', x === t)); cb(t.dataset.tab); } });

  /* ------------------------------------------------------------------
     dataTable(el, cfg)
     cfg: rows():[], columns:[{key,label,render(row,index),sort:false}], search:{label,placeholder,keys[]},
          filters:[{key,label,options,all,match(row,val)}], pageSize, idKey, onAction(act,id,row), initialFilters:{key:val}
     returns { refresh(), state }
     ------------------------------------------------------------------ */
  function dataTable(el, cfg) {
    const st = { q: '', f: Object.assign({}, cfg.initialFilters || {}), sk: cfg.sortKey || null, sd: cfg.sortDir || 1, page: 1 };
    const ps = cfg.pageSize || 10, idKey = cfg.idKey || 'id', cols = cfg.columns, filters = cfg.filters || [];
    el.classList.add('dt');
    const hasToolbar = cfg.search || filters.length;
    el.innerHTML = (hasToolbar ? `<div class="toolbar">
      ${cfg.search ? `<div class="tf"><label>${esc(cfg.search.label || 'Search')}</label><div class="input-icon">${Icon.svg('search', 17)}<input type="search" class="dt-q" placeholder="${esc(cfg.search.placeholder || 'Search...')}"></div></div>` : ''}
      ${filters.map((f, i) => `<div class="tf"><label>${esc(f.label)}</label><select class="dt-f" data-i="${i}"><option value="">${esc(f.all || 'All')}</option>${options(f.options, st.f[f.key])}</select></div>`).join('')}
      <div class="tf tf-btn"><button type="button" class="btn btn-outline dt-clear">Clear</button><button type="button" class="btn btn-primary dt-search">Search</button></div></div>` : '') + '<div class="dt-body"></div>';
    const bodyEl = el.querySelector('.dt-body');

    function filtered() {
      let rows = cfg.rows().slice();
      if (st.q && cfg.search) {
        const q = st.q.toLowerCase();
        rows = rows.filter(r => cfg.search.keys.some(k => String(typeof k === 'function' ? k(r) : r[k] == null ? '' : r[k]).toLowerCase().includes(q)));
      }
      filters.forEach(f => {
        const v = st.f[f.key];
        if (v) rows = rows.filter(r => (f.match ? f.match(r, v) : String(r[f.key]) === v));
      });
      if (st.sk) {
        const col = cols.find(c => c.key === st.sk);
        rows.sort((a, b) => {
          const va = col && col.sortValue ? col.sortValue(a) : a[st.sk], vb = col && col.sortValue ? col.sortValue(b) : b[st.sk];
          if (typeof va === 'number' && typeof vb === 'number') return (va - vb) * st.sd;
          return String(va == null ? '' : va).localeCompare(String(vb == null ? '' : vb), undefined, { numeric: true }) * st.sd;
        });
      }
      return rows;
    }
    function body() {
      const rows = filtered(), total = rows.length, pages = Math.max(1, Math.ceil(total / ps));
      if (st.page > pages) st.page = pages;
      const start = (st.page - 1) * ps, slice = rows.slice(start, start + ps);
      const head = cols.map(c => {
        const sortable = c.sort !== false && c.key;
        return `<th${sortable ? ` class="sortable ${st.sk === c.key ? (st.sd > 0 ? 'asc' : 'desc') : ''}" data-sort="${c.key}"` : ''}>${esc(c.label)}</th>`;
      }).join('');
      const trs = slice.length ? slice.map((r, i) => `<tr>${cols.map(c => `<td>${c.render ? c.render(r, start + i + 1) : esc(r[c.key])}</td>`).join('')}</tr>`).join('')
        : `<tr><td class="empty" colspan="${cols.length}">No records found</td></tr>`;
      let pgBtns = '';
      const from = Math.max(1, Math.min(st.page - 2, pages - 4)), to = Math.min(pages, from + 4);
      for (let p = from; p <= to; p++) pgBtns += `<button type="button" data-page="${p}" class="${p === st.page ? 'active' : ''}">${p}</button>`;
      bodyEl.innerHTML = `<div class="table-wrap"><table class="tbl"><thead><tr>${head}</tr></thead><tbody>${trs}</tbody></table></div>
        <div class="pager"><span>${total ? `Showing ${start + 1} to ${Math.min(start + ps, total)} of ${total} entries` : 'Showing 0 entries'}</span>
        <div class="pages"><button type="button" data-page="${st.page - 1}" ${st.page <= 1 ? 'disabled' : ''}>Previous</button>${pgBtns}<button type="button" data-page="${st.page + 1}" ${st.page >= pages ? 'disabled' : ''}>Next</button></div></div>`;
    }
    el.addEventListener('click', e => {
      const th = e.target.closest('th[data-sort]');
      if (th) { const k = th.dataset.sort; st.sd = st.sk === k ? -st.sd : 1; st.sk = k; body(); return; }
      const pg = e.target.closest('[data-page]');
      if (pg && !pg.disabled) { st.page = +pg.dataset.page; body(); return; }
      const a = e.target.closest('[data-act]');
      if (a && cfg.onAction) {
        const id = a.dataset.id, row = cfg.rows().find(r => String(r[idKey]) === id);
        cfg.onAction(a.dataset.act, id, row);
      }
    });
    const q = el.querySelector('.dt-q');
    if (q) q.addEventListener('input', () => { st.q = q.value.trim(); st.page = 1; body(); });
    el.querySelectorAll('.dt-f').forEach(s => s.addEventListener('change', () => { st.f[filters[+s.dataset.i].key] = s.value; st.page = 1; body(); }));
    const sb = el.querySelector('.dt-search'); if (sb) sb.onclick = () => { st.page = 1; body(); };
    const cb = el.querySelector('.dt-clear');
    if (cb) cb.onclick = () => { st.q = ''; st.f = {}; st.page = 1; if (q) q.value = ''; el.querySelectorAll('.dt-f').forEach(s => { s.value = ''; }); body(); };
    body();
    return { refresh: body, state: st };
  }

  /* ------------------------------------------------------------------
     form(el, cfg) – validated form builder
     fields:[{name,label,type,options,rule,optional,placeholder,readonly,full,hint,validate(v,all),min,max,step}]
     types: text|email|tel|number|date|time|password|select|textarea|checkboxes|radio
     cfg: initial, submitText, cancelText, resetText, cols, onSubmit(values,api), onCancel, onReset, onChange(name,value,api)
     ------------------------------------------------------------------ */
  let formSeq = 0;
  function form(el, cfg) {
    const uid = 'f' + (++formSeq), init = cfg.initial || {}, fields = cfg.fields;
    const fieldHtml = f => {
      const id = `${uid}_${f.name}`, v = init[f.name] == null ? '' : init[f.name], type = f.type || 'text';
      const req = !f.optional, label = `<label class="lbl" for="${id}">${esc(f.label)}${req ? '<span class="req">*</span>' : ''}</label>`;
      let ctl;
      if (type === 'select') ctl = `<select id="${id}" name="${f.name}"${f.disabled ? ' disabled' : ''}>${options(f.options || [], v, f.placeholder || 'Select ' + f.label)}</select>`;
      else if (type === 'textarea') ctl = `<textarea id="${id}" name="${f.name}" placeholder="${esc(f.placeholder || 'Enter ' + f.label.toLowerCase())}"${f.readonly ? ' readonly' : ''}>${esc(v)}</textarea>`;
      else if (type === 'checkboxes') {
        const sel = Array.isArray(v) ? v : [];
        ctl = `<div class="check-group ${f.vertical ? 'vertical' : ''}" id="${id}">${(f.options || []).map(o => { o = optObj(o); return `<label class="chk"><input type="checkbox" name="${f.name}" value="${esc(o.value)}"${sel.includes(o.value) ? ' checked' : ''}> ${esc(o.label)}</label>`; }).join('')}</div>`;
      } else if (type === 'radio') {
        ctl = `<div class="check-group ${f.vertical ? 'vertical' : ''}" id="${id}">${(f.options || []).map(o => { o = optObj(o); return `<label class="chk"><input type="radio" name="${f.name}" value="${esc(o.value)}"${String(v) === String(o.value) ? ' checked' : ''}> ${esc(o.label)}</label>`; }).join('')}</div>`;
      } else {
        ctl = `<input id="${id}" name="${f.name}" type="${type}" value="${esc(v)}" placeholder="${esc(f.placeholder || 'Enter ' + f.label.toLowerCase())}"${f.readonly ? ' readonly' : ''}${f.min != null ? ` min="${f.min}"` : ''}${f.max != null ? ` max="${f.max}"` : ''}${f.step ? ` step="${f.step}"` : ''} autocomplete="off">`;
      }
      return `<div class="field ${f.full || type === 'textarea' || type === 'checkboxes' ? 'full' : ''}" data-field="${f.name}">${label}${ctl}${f.hint ? `<div class="hint">${esc(f.hint)}</div>` : ''}<div class="field-error"></div></div>`;
    };
    el.innerHTML = `<form class="form-grid ${cfg.cols === 1 ? 'cols-1' : ''}" novalidate>${fields.map(fieldHtml).join('')}
      <div class="form-actions ${cfg.actionsRight ? 'right' : ''}"><button type="submit" class="btn btn-primary">${esc(cfg.submitText || 'Submit')}</button>
      ${cfg.resetText ? `<button type="button" class="btn btn-outline" data-reset>${esc(cfg.resetText)}</button>` : ''}
      ${cfg.onCancel || cfg.cancelText ? `<button type="button" class="btn btn-outline" data-cancel>${esc(cfg.cancelText || 'Cancel')}</button>` : ''}</div></form>`;
    const formEl = el.querySelector('form');

    // NB: form.elements['item'] returns the HTMLCollection.item() method, so look controls up by selector
    const ctl = n => formEl.querySelector(`[name="${n}"]`);
    const getVal = f => {
      const type = f.type || 'text';
      if (type === 'checkboxes') return Array.from(formEl.querySelectorAll(`input[name="${f.name}"]:checked`)).map(i => i.value);
      if (type === 'radio') { const c = formEl.querySelector(`input[name="${f.name}"]:checked`); return c ? c.value : ''; }
      const c = ctl(f.name);
      return c ? (type === 'textarea' || type === 'password' ? c.value : c.value.trim()) : '';
    };
    const values = () => { const o = {}; fields.forEach(f => { o[f.name] = getVal(f); }); return o; };
    const showErr = (name, msg) => {
      const box = formEl.querySelector(`[data-field="${name}"]`); if (!box) return;
      box.classList.toggle('invalid', !!msg); box.querySelector('.field-error').textContent = msg || '';
    };
    const check = f => {
      const type = f.type || 'text', v = getVal(f);
      const rule = f.rule || (type === 'select' || type === 'radio' ? 'select' : type === 'checkboxes' ? 'minOne' : type === 'textarea' ? 'text' : type === 'date' ? 'date' : type === 'number' ? 'qty' : 'text');
      let msg = Validation.validate(rule, v, { required: !f.optional, label: f.label });
      if (!msg && f.validate && !(f.optional && Validation.isEmpty(v))) msg = f.validate(v, values()) || '';
      showErr(f.name, msg);
      return msg;
    };
    const api = {
      form: formEl, values,
      setValue: (n, v) => { const c = ctl(n); if (c) c.value = v; },
      setOptions: (n, opts, sel, placeholder) => { const c = ctl(n); if (c) c.innerHTML = options(opts, sel, placeholder || 'Select ' + (fields.find(f => f.name === n) || { label: '' }).label); },
      showError: showErr,
      reset: () => { formEl.reset(); fields.forEach(f => showErr(f.name, '')); if (cfg.onReset) cfg.onReset(api); }
    };
    formEl.addEventListener('focusout', e => { const n = e.target.name, f = fields.find(x => x.name === n); if (f && e.target.tagName !== 'BUTTON') check(f); });
    formEl.addEventListener('change', e => {
      const n = e.target.name, f = fields.find(x => x.name === n); if (!f) return;
      check(f); if (cfg.onChange) cfg.onChange(n, getVal(f), api);
    });
    formEl.addEventListener('submit', e => {
      e.preventDefault();
      const bad = fields.filter(f => check(f));
      if (bad.length) { const first = formEl.querySelector('.field.invalid input,.field.invalid select,.field.invalid textarea'); if (first) first.focus(); Toast.error('Please fix the highlighted errors'); return; }
      cfg.onSubmit(values(), api);
    });
    const rs = formEl.querySelector('[data-reset]'); if (rs) rs.onclick = api.reset;
    const cn = formEl.querySelector('[data-cancel]'); if (cn) cn.onclick = () => (cfg.onCancel ? cfg.onCancel() : api.reset());
    return api;
  }

  /* helpers for common option lists */
  const roomOptions = (filterFn) => store.rooms.filter(filterFn || (() => true)).map(r => ({ value: r.number, label: `${r.number} · ${r.type} · ${r.status}` }));
  const staffOptions = (filterFn) => store.employees.filter(filterFn || (e => e.status === 'Active')).map(e => ({ value: e.name, label: `${e.name} (${e.designation})` }));
  const param = (p, k) => (p && p[k] != null ? p[k] : '');

  return { setCrumb, decorate, esc, badge, options, act, go, today, addDays, fmtDate, chips, kpis, pageHeader, panel, alert, kv, bars, donut, progress, scoreBar, flow, tabsHtml, bindTabs, dataTable, form, roomOptions, staffOptions, param };
})();
