import http from '@/common/http'

export default {
  getAllServices: () => http.get('/services/all'),
  create: (profesionalId, descripcion, fechaPropuesta) =>
    http.post('/services', { profesionalId, descripcion, fechaPropuesta }),

  getMy: () => http.get('/services/my'),
  getForProfessional: () => http.get('/services/professional'),
  getById: (id) => http.get(`/services/${id}`),

  accept: (id) => http.patch(`/services/${id}/accept`),
  reject: (id) => http.patch(`/services/${id}/reject`),
  complete: (id, horasTrabajadas) => http.patch(`/services/${id}/complete`, { horasTrabajadas }),
  cancel: (id) => http.patch(`/services/${id}/cancel`),
  pay: (id) => http.patch(`/services/${id}/pay`),

  // AI search
  aiSearch: (query) => http.post('/ai/search', { query })
}
