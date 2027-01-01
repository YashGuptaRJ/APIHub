import { useCallback, useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { api } from '../../context/AuthContext'
import RazorpayCheckout from '../../components/payment/RazorpayCheckout'
import PaymentStatus from '../../components/payment/PaymentStatus'
import '../../styles/payment.css'

const money = (value, currency = 'INR') =>
  new Intl.NumberFormat('en-IN', { style: 'currency', currency }).format(value)
const date = (value) => (value ? new Date(value).toLocaleDateString('en-IN', { dateStyle: 'medium' }) : '—')

export default function PaymentCheckout() {
  const [params, setParams] = useSearchParams()
  const subscriptionId = params.get('subscription')
  const invoiceId = params.get('invoice')
  const [data, setData] = useState({ subscriptions: [], invoices: [], history: [] })
  const [loading, setLoading] = useState(true)
  const [working, setWorking] = useState(false)
  const [error, setError] = useState('')
  const [version, setVersion] = useState(0)
  const refresh = useCallback(() => setVersion((v) => v + 1), [])

  useEffect(() => {
    let active = true
    const load = async () => {
      try {
        const [subs, invoices, history] = await Promise.all([
          api.get('/api/subscriptions'),
          subscriptionId ? api.get(`/api/invoices/my/${subscriptionId}`) : { data: [] },
          invoiceId ? api.get(`/api/payments/history/${invoiceId}`) : { data: [] },
        ])
        if (!active) return
        setData({ subscriptions: subs.data, invoices: invoices.data, history: history.data, subscriptionId, invoiceId })
        setError('')
      } catch {
        if (active) setError('Could not load billing details.')
      } finally {
        if (active) setLoading(false)
      }
    }
    load()
    return () => { active = false }
  }, [subscriptionId, invoiceId, version])

  const subscription = data.subscriptions.find((s) => String(s.subscriptionId) === subscriptionId)
  // Ignore lists that still belong to the previous selection while the new one loads
  const invoicesReady = data.subscriptionId === subscriptionId
  const invoices = invoicesReady ? data.invoices : []
  const history = data.invoiceId === invoiceId ? data.history : []
  const invoice = invoices.find((i) => String(i.id) === invoiceId)

  async function generate() {
    setWorking(true)
    setError('')
    try {
      const res = await api.post(`/api/invoices/generate/${subscriptionId}`)
      setParams({ subscription: subscriptionId, invoice: res.data.id })
    } catch (e) {
      setError(e.response?.status === 409 ? e.response.data : 'Could not generate the invoice.')
    } finally {
      setWorking(false)
    }
  }

  if (loading) return <div className="pay-page"><p>Loading…</p></div>

  return (
    <div className="pay-page">
      <h1>Checkout</h1>
      {error && <div className="pay-error" role="alert">{error} <button onClick={refresh}>Reload</button></div>}

      <div className="pay-card">
        <label>Subscription
          <select value={subscriptionId ?? ''} onChange={(e) => setParams(e.target.value ? { subscription: e.target.value } : {})}>
            <option value="">Select a subscription</option>
            {data.subscriptions.map((s) => (
              <option key={s.subscriptionId} value={s.subscriptionId}>{s.apiName} · {s.planName} (#{s.subscriptionId})</option>
            ))}
          </select>
        </label>
        {!error && data.subscriptions.length === 0 && <p>You have no subscriptions yet.</p>}
        {subscription && (
          <>
            <label>Invoice
              <select value={invoiceId ?? ''} onChange={(e) => setParams({ subscription: subscriptionId, ...(e.target.value && { invoice: e.target.value }) })}>
                <option value="">Select an invoice</option>
                {invoices.map((i) => (
                  <option key={i.id} value={i.id}>{i.invoiceNumber} · {money(i.totalAmount, i.currency)} · {i.status}</option>
                ))}
              </select>
            </label>
            {invoicesReady && invoices.length === 0 && subscription.status !== 'CANCELLED' && (
              <button className="pay-button" onClick={generate} disabled={working}>{working ? 'Generating…' : 'Generate invoice'}</button>
            )}
          </>
        )}
      </div>

      {subscription && invoice && (
        <div className="pay-card">
          <dl>
            <dt>API</dt><dd>{subscription.apiName}</dd>
            <dt>Plan</dt><dd>{subscription.planName} ({subscription.status})</dd>
            <dt>Invoice ID</dt><dd>{invoice.id} · {invoice.invoiceNumber}</dd>
            <dt>Billing period</dt><dd>{date(invoice.billingPeriodStart)} – {date(invoice.billingPeriodEnd)}</dd>
            <dt>Plan price</dt><dd>{money(invoice.planPrice, invoice.currency)}</dd>
            <dt>Extra usage</dt><dd>{money(invoice.extraCharge, invoice.currency)}</dd>
            <dt>Currency</dt><dd>{invoice.currency}</dd>
          </dl>
          <div className="pay-total"><span>Total</span><strong>{money(invoice.totalAmount, invoice.currency)}</strong></div>
          {invoice.status === 'PAID'
            ? (
              <PaymentStatus status="success" message={`Paid on ${date(invoice.paidAt)}`}>
                <Link to="/subscriptions">My Subscriptions</Link>
                <Link to="/keys">API Keys</Link>
              </PaymentStatus>
            )
            : subscription.status === 'CANCELLED'
              ? <p>This subscription is cancelled, so payment is not available.</p>
              : <RazorpayCheckout key={invoice.id} invoice={invoice} onPaid={refresh} />}
        </div>
      )}

      {invoice && history.length > 0 && (
        <div className="pay-card">
          <h3>Payment history</h3>
          {history.map((p) => (
            <div className="pay-row" key={p.id}>
              <span>{p.paymentReference.slice(0, 12)}</span><span>{money(p.amount, p.currency)}</span><b>{p.status}</b>
            </div>
          ))}
        </div>
      )}
    </div>
  )
}
