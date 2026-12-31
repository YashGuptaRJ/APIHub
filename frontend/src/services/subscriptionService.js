import { api } from '../context/AuthContext'

const subscriptionService = {
  getMySubscriptions: () => api.get('/api/subscriptions'),
  createSubscription: (planId) => api.post(`/api/subscriptions/${planId}`),
  cancelSubscription: (subscriptionId) => api.put(`/api/subscriptions/${subscriptionId}/cancel`),
}

export default subscriptionService
