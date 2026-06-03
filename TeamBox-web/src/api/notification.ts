import request from '@/utils/request'

export function getNotifications() { return request.get('/notifications').then(r => r.data.data) }
export function getUnreadCount(): Promise<number> { return request.get('/notifications/unread-count').then(r => r.data.data.count) }
export function markAsRead(id: number) { return request.put(`/notifications/${id}/read`) }
