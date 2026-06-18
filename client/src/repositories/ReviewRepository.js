import http from '@/common/http'

export default {
  getAll: () => http.get('/reviews/all'),
  getByProfessional: (perfilId) => http.get(`/reviews/professional/${perfilId}`),
  create: (servicioId, puntuacion, comentario) =>
    http.post('/reviews', { servicioId, puntuacion, comentario }),
  reply: (id, respuesta) => http.patch(`/reviews/${id}/reply`, { respuesta }),
  delete: (id) => http.delete(`/reviews/${id}`)
}
