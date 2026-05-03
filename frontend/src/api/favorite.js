import api from './index'

export const favoriteApi = {
  getFavorites() {
    return api.get('/favorites')
  },
  
  check(word) {
    return api.get(`/favorites/check/${encodeURIComponent(word)}`)
  },
  
  addFavorite(word) {
    return api.post(`/favorites/${encodeURIComponent(word)}`)
  },
  
  removeFavorite(word) {
    return api.delete(`/favorites/${encodeURIComponent(word)}`)
  },
  
  clearFavorites() {
    return api.delete('/favorites')
  }
}

export default favoriteApi
