import http from '@/common/http'

export default {
  register: (nombre, email, password, tipo = 'CLIENTE') =>
    http.post('/account/register', { nombre, email, password, tipo }),

  login: (email, password) =>
    http.post('/account/authenticate', { email, password }),

  getMe: () => http.get('/account/me'),

  updateMe: (data) => http.put('/account/me', data),
  changePassword: (oldPassword, newPassword) =>
    http.put('/account/me/password', { oldPassword, newPassword }),

  deleteAccount: () => http.delete('/account/me'),

  forgotPassword: (email) => http.post('/account/forgot-password', { email }),
  
  resetPassword: (token, newPassword) => http.post('/account/reset-password', { token, newPassword }),

  // Admin
  getAllUsers: () => http.get('/account/users'),
  toggleActive: (id, activo) => http.patch(`/account/users/${id}/active?activo=${activo}`)
}
