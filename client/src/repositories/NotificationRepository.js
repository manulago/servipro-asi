import http from '@/common/http'

export default {
  getAll() {
    return http.get('/notifications')
  },
  getUnread() {
    return http.get('/notifications/unread')
  },
  markAsRead(id) {
    return http.post(`/notifications/${id}/read`)
  },
  markAllAsRead() {
    return http.post('/notifications/read-all')
  }
}
