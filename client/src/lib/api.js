const rawBase = (import.meta.env.VITE_API_URL || '').trim().replace(/\/+$/, '');
const isLocalHost =
  typeof window !== 'undefined' &&
  (window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1');
const defaultProdBase = isLocalHost ? '/api' : 'https://instatax-api.onrender.com/api';
const API_BASE = rawBase ? (rawBase.endsWith('/api') ? rawBase : `${rawBase}/api`) : defaultProdBase;

async function request(path, options = {}) {
  const token = localStorage.getItem('instatax_token');
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...(options.headers || {}),
  };

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.error || `Request failed (${res.status})`);
  }
  return data;
}

export const api = {
  health: () => request('/health'),

  getServices: (params = {}) => {
    const qs = new URLSearchParams();
    if (params.category) qs.set('category', params.category);
    if (params.q) qs.set('q', params.q);
    const suffix = qs.toString() ? `?${qs.toString()}` : '';
    return request(`/services${suffix}`);
  },

  getServiceBySlug: (slug) => request(`/services/${encodeURIComponent(slug)}`),

  submitQuote: (payload) =>
    request('/quotes', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  getApplications: () => request('/applications'),

  trackApplication: (referenceId) =>
    request(`/applications/track/${encodeURIComponent(referenceId)}`),

  createApplication: (payload) =>
    request('/applications', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  uploadApplicationDocument: (referenceId, docId, fileName) =>
    request(`/applications/${encodeURIComponent(referenceId)}/documents/${encodeURIComponent(docId)}`, {
      method: 'PATCH',
      body: JSON.stringify({ fileName }),
    }),

  subscribeNewsletter: (email) =>
    request('/newsletter', {
      method: 'POST',
      body: JSON.stringify({ email }),
    }),

  login: (email, password) =>
    request('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),

  sendOtp: (phone, countryCode = '+91') =>
    request('/auth/send-otp', {
      method: 'POST',
      body: JSON.stringify({ phone, countryCode }),
    }),

  verifyOtp: (phone, otp) =>
    request('/auth/verify-otp', {
      method: 'POST',
      body: JSON.stringify({ phone, otp }),
    }),

  verifyFirebasePhone: (idToken) =>
    request('/auth/firebase-phone', {
      method: 'POST',
      body: JSON.stringify({ idToken }),
    }),

  completeOtpProfile: (payload) =>
    request('/auth/complete-otp-profile', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),

  updateProfile: (payload) =>
    request('/auth/profile', {
      method: 'PATCH',
      body: JSON.stringify(payload),
    }),

  getPurchases: () => request('/auth/purchases'),

  getMe: () => request('/auth/me'),

  // Admin APIs (JWT + admin role required)
  adminOverview: () => request('/admin/overview'),
  adminQuotes: () => request('/admin/quotes'),
  adminUpdateQuote: (id, status) =>
    request(`/admin/quotes/${encodeURIComponent(id)}`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    }),
  adminApplications: () => request('/admin/applications'),
  adminUpdateApplication: (referenceId, payload) =>
    request(`/admin/applications/${encodeURIComponent(referenceId)}`, {
      method: 'PATCH',
      body: JSON.stringify(payload),
    }),
  adminServices: () => request('/admin/services'),
  adminUpdateService: (slug, payload) =>
    request(`/admin/services/${encodeURIComponent(slug)}`, {
      method: 'PATCH',
      body: JSON.stringify(payload),
    }),
  adminUsers: () => request('/admin/users'),
};

