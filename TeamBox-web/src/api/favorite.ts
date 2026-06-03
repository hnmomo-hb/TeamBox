import request from '@/utils/request'

export function addFavorite(resourceId: number) { return request.post(`/favorites/${resourceId}`) }
export function removeFavorite(resourceId: number) { return request.delete(`/favorites/${resourceId}`) }
export function getFavoriteStatus(resourceId: number): Promise<boolean> {
  return request.get(`/favorites/${resourceId}/status`).then(r => r.data.data.isFavorited)
}
export function getMyFavorites() { return request.get('/favorites').then(r => r.data.data) }
