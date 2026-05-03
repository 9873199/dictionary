import api from './index'

export const wordApi = {
  lookup(word) {
    return api.get(`/words/lookup/${encodeURIComponent(word)}`)
  },
  
  check(word) {
    return api.get(`/words/check/${encodeURIComponent(word)}`)
  }
}

export default wordApi
