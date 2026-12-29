
import api from './api'

const subscriptionService = {
  // Get logged-in user's subscriptions
  getMySubscriptions: () => api.get('/subscriptions'),

  // Subscribe to a plan
  createSubscription: (planId) =>
    api.post(`/subscriptions/${planId}`),

  // Cancel an active subscription
  cancelSubscription: (subscriptionId) =>
    api.put(`/subscriptions/${subscriptionId}/cancel`),
}

export default subscriptionService
