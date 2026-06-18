import http from '@/common/http'

export default {
  getAll: (params = {}) => http.get('/professionals', { params }),
  getById: (id) => http.get(`/professionals/${id}`),
  getMyProfile: () => http.get('/professionals/me'),
  setupProfile: (data) => http.post('/professionals/me', data),
  searchByCategory: (categoriaId, lat, lng) =>
    http.get('/professionals', { params: { categoria: categoriaId, lat, lng } })
}
