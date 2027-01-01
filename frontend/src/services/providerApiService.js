import { api } from '../context/AuthContext'

const providerApiService = {
  getMine: () => api.get('/api/apis/my-apis'),
  publish: (body) => api.post('/api/apis', body),
  update: (id, body) => api.put(`/api/apis/${id}`, body),
  remove: (id) => api.delete(`/api/apis/${id}`),
  getPending: () => api.get('/api/apis/pending'),
  approve: (id) => api.put(`/api/apis/${id}/approve`),
  reject: (id) => api.put(`/api/apis/${id}/reject`),
}

export default providerApiService
