import { api } from '../context/AuthContext'

const paymentService = {
  // Initiate payment for an invoice
  initiatePayment: (invoiceId, idempotencyKey) =>
    api.post(
      `/api/payments/initiate/${invoiceId}`,
      {},
      {
        headers: {
          'Idempotency-Key': idempotencyKey,
        },
      }
    ),

  // Get payment history
  getPaymentHistory: (invoiceId) =>
    api.get(`/api/payments/history/${invoiceId}`),

  // Verify Razorpay payment
  verifyPayment: (paymentId, paymentDetails) =>
    api.post(`/api/payments/verify/${paymentId}`, null, {
      params: {
        razorpay_order_id: paymentDetails.razorpay_order_id,
        razorpay_payment_id: paymentDetails.razorpay_payment_id,
        razorpay_signature: paymentDetails.razorpay_signature,
      },
    }),
}

export default paymentService

