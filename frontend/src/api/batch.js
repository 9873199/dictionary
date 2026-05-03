import api from './index'

export const batchApi = {
  lookup(words) {
    return api.post('/batch/lookup', { words })
  },
  
  uploadFile(file) {
    const formData = new FormData()
    formData.append('file', file)
    return api.post('/batch/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  
  exportResults(results) {
    return api.post('/batch/export', results, {
      responseType: 'blob'
    })
  }
}

export default batchApi
