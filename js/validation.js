/* validation.js – shared form validation rules (name, email, phone, qty, date, desc ...) */
const Validation = (function () {
  const empty = v => v == null || String(v).trim() === '';
  const rules = {
    text: (v, o) => (empty(v) ? (o.label || 'This field') + ' is required' : ''),
    title: (v, o) => (empty(v) ? (o.label || 'This field') + ' is required' : String(v).trim().length < 3 ? 'Minimum 3 characters required' : ''),
    name: v => {
      if (empty(v)) return 'Name is required';
      v = String(v).trim();
      if (!/^[A-Za-z ]+$/.test(v)) return 'Only alphabets and spaces are allowed';
      if (v.length < 3) return 'Minimum 3 characters required';
      return '';
    },
    email: v => (empty(v) ? 'Email is required' : /^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(String(v).trim()) ? '' : 'Enter a valid email address'),
    phone: v => (empty(v) ? 'Contact number is required' : /^[6-9]\d{9}$/.test(String(v).trim()) ? '' : 'Contact number must be 10 digits and start with 6–9'),
    qty: (v, o) => {
      if (empty(v)) return (o.label || 'Quantity') + ' is required';
      const n = Number(v);
      if (isNaN(n)) return 'Enter a valid number';
      return n > 0 ? '' : (o.label || 'Quantity') + ' must be greater than zero';
    },
    date: v => {
      if (empty(v)) return 'Date is required';
      return /^\d{4}-\d{2}-\d{2}/.test(v) && !isNaN(Date.parse(v)) ? '' : 'Enter a valid date';
    },
    time: v => (empty(v) ? 'Time is required' : /^\d{2}:\d{2}$/.test(v) ? '' : 'Enter a valid time'),
    desc: v => (empty(v) ? 'Description is required' : String(v).trim().length < 10 ? 'Description must be at least 10 characters' : ''),
    password: v => (empty(v) ? 'Password is required' : String(v).length < 6 ? 'Minimum 6 characters required' : ''),
    select: (v, o) => (empty(v) ? 'Please select ' + (o.label ? o.label.toLowerCase() : 'an option') : ''),
    minOne: (v, o) => (!v || !v.length ? 'Select at least one option' : ''),
    alnum: v => (empty(v) ? 'This field is required' : /^[A-Za-z0-9\-]{5,20}$/.test(String(v).trim()) ? '' : 'Enter 5–20 letters/digits')
  };

  /** validate(rule, value, {required,label}) -> '' | message */
  function validate(rule, value, opts) {
    opts = opts || {};
    const isEmpty = Array.isArray(value) ? !value.length : empty(value);
    if (isEmpty && opts.required === false) return '';
    const fn = rules[rule] || rules.text;
    return fn(value, opts);
  }
  return { validate, rules, isEmpty: empty };
})();
