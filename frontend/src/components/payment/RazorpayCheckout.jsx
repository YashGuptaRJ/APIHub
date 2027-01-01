import { useRef, useState } from 'react'
import { api, useAuth } from '../../context/AuthContext'
import PaymentStatus from './PaymentStatus'

const SDK = 'https://checkout.razorpay.com/v1/checkout.js'

function loadSdk() {
  if (window.Razorpay) return Promise.resolve()
  return new Promise((resolve, reject) => {
    const script = document.createElement('script')
    script.src = SDK
    script.onload = resolve
    script.onerror = () => { script.remove(); reject(new Error('Could not load Razorpay.')) }
    document.body.appendChild(script)
  })
}

const errorText = (e) => (typeof e.response?.data === 'string' && e.response.data) || e.message

export default function RazorpayCheckout({ invoice, onPaid }) {
  const { user } = useAuth()
  const keyName = `rzp-key-${invoice.id}`      // idempotency key, reused on retry
  const resultName = `rzp-result-${invoice.id}` // unverified checkout response
  const [view, setView] = useState(() => ({ status: localStorage.getItem(resultName) ? 'pending' : 'idle' }))
  const [busy, setBusy] = useState(false)
  const lock = useRef(false)

  const release = (next) => { lock.current = false; setBusy(false); setView(next) }

  // Only the backend decides whether the payment succeeded
  async function verify() {
    const saved = JSON.parse(localStorage.getItem(resultName))
    lock.current = true
    setBusy(true)
    try {
      const { data } = await api.post(`/api/payments/verify/${saved.paymentId}`, null, { params: saved.params })
      if (data.status !== 'SUCCESS') return release({ status: 'pending' })
      localStorage.removeItem(resultName)
      localStorage.removeItem(keyName)
      release({ status: 'success' })
      onPaid()
    } catch (e) {
      if (e.response?.status === 400) {
        localStorage.removeItem(resultName)
        release({ status: 'failed', message: errorText(e) })
      } else {
        release({ status: 'pending', message: errorText(e) })
      }
      onPaid()
    }
  }

  async function pay() {
    if (lock.current) return
    lock.current = true
    setBusy(true)
    setView({ status: 'idle' })
    try {
      await loadSdk()
      let key = localStorage.getItem(keyName)
      if (!key) {
        key = crypto.randomUUID()
        localStorage.setItem(keyName, key)
      }
      const { data: payment } = await api.post(`/api/payments/initiate/${invoice.id}`, null, {
        headers: { 'Idempotency-Key': key },
      })
      if (payment.status !== 'INITIATED') {
        localStorage.removeItem(keyName)
        onPaid()
        return release({ status: 'failed', message: 'That attempt is closed. Please try again.' })
      }

      let failure = ''
      const checkout = new window.Razorpay({
        key: payment.razorpayKeyId, // public key ID from the backend
        order_id: payment.gatewayOrderId,
        amount: Math.round(Number(payment.amount) * 100),
        currency: payment.currency,
        name: 'APIHub',
        description: `Invoice ${invoice.invoiceNumber}`,
        prefill: { name: user.name, email: user.email },
        theme: { color: '#c5f946' },
        handler: (response) => {
          localStorage.setItem(resultName, JSON.stringify({ paymentId: payment.id, params: response }))
          setView({ status: 'idle' })
          verify()
        },
        modal: {
          ondismiss: () => {
            release(failure
              ? { status: 'failed', message: failure }
              : { status: 'idle', message: 'Payment window closed.' })
            onPaid() // reload status and history after a closed or failed attempt
          },
        },
      })
      checkout.on('payment.failed', (r) => { failure = r.error.description })
      checkout.open()
    } catch (e) {
      release({ status: 'failed', message: errorText(e) })
      onPaid()
    }
  }

  if (view.status === 'success') return <PaymentStatus status="success" />
  if (view.status === 'pending') {
    return (
      <PaymentStatus status="pending" message={view.message ?? 'Do not pay again. Check the status first.'}>
        <button className="pay-button" onClick={verify} disabled={busy}>{busy ? 'Checking…' : 'Check status'}</button>
      </PaymentStatus>
    )
  }

  const button = (
    <button className="pay-button" onClick={pay} disabled={busy}>
      {busy ? 'Processing…' : view.status === 'failed' ? 'Retry payment' : 'Pay Now'}
    </button>
  )
  if (view.status === 'failed') return <PaymentStatus status="failed" message={view.message}>{button}</PaymentStatus>
  return <>{view.message && <p>{view.message}</p>}{button}</>
}
