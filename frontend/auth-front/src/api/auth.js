const API_BASE = import.meta.env.VITE_API_URL || ''

async function request(path, options = {}) {
  const token = localStorage.getItem('token')
  const headers = {
    'Content-Type': 'application/json',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...options.headers,
  }

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers })
  const data = await res.json()

  if (!res.ok) {
    throw new Error(data.error || `HTTP ${res.status}`)
  }
  return data
}

export const authApi = {
  login: (email, password) =>
    request('/api/users/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    }),

  register: (pseudo, email, password) =>
    request('/api/users/register', {
      method: 'POST',
      body: JSON.stringify({ pseudo, email, password }),
    }),

  googleLogin: (idToken) =>
    request('/api/users/auth/google', {
      method: 'POST',
      body: JSON.stringify({ idToken }),
    }),

  verifyToken: () => request('/api/users/verify-token'),

  requestPasswordReset: (email) =>
    request('/api/password-reset/request', {
      method: 'POST',
      body: JSON.stringify({ email }),
    }),

  validateResetToken: (token) =>
    request(`/api/password-reset/validate/${token}`),

  resetPassword: (token, newPassword) =>
    request('/api/password-reset/reset', {
      method: 'POST',
      body: JSON.stringify({ token, newPassword }),
    }),

  webhook: (url) =>
    request('/api/webhook', {
      method: 'POST',
      body: JSON.stringify({ url }),
    }),
}
