import { api } from '../context/AuthContext'

const invoiceService = {
  // Generate invoice for a subscription
  generateInvoice: (subscriptionId) =>
    api.post(`/api/invoices/generate/${subscriptionId}`),

  // Get invoice history for a subscription
  getMyInvoices: (subscriptionId) =>
    api.get(`/api/invoices/my/${subscriptionId}`),
}

export default invoiceService

