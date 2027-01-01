import { api } from '../context/AuthContext'

// AuthContext's axios instance attaches the JWT. Keys are never written to browser storage.
const apiKeyService = {
  getKeys: (subscriptionId) => api.get(`/api/keys/${subscriptionId}`),
  generateKey: (subscriptionId) => api.post(`/api/keys/generate/${subscriptionId}`),
  deactivateKey: (apiKeyId) => api.put(`/api/keys/${apiKeyId}/deactivate`),
  getUsageHistory: (apiKeyId) => api.get(`/api/usage/${apiKeyId}`),
}

export default apiKeyService
