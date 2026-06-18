import http from '@/common/http'

export default {
  getAll: () => http.get('/categories'),
  getById: (id) => http.get(`/categories/${id}`)
}
