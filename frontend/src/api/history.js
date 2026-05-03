import api from './index'

export const historyApi = {
  getHistory() {
    return api.get('/history')
  },
  
  addHistory(word) {
    return api.post(`/history/${encodeURIComponent(word)}`)
  },
  
  clearHistory() {
    return api.delete('/history')
  }
}

export default historyApi
