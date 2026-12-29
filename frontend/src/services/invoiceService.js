
import api from './api'

const invoiceService = {
  // Generate invoice for a subscription
  generateInvoice: (subscriptionId) =>
    api.post(`/invoices/generate/${subscriptionId}`),

  // Get invoice history for a subscription
  getMyInvoices: (subscriptionId) =>
    api.get(`/invoices/my/${subscriptionId}`),
}

export default invoiceService
