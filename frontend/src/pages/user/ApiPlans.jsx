import { useEffect, useRef, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, useAuth } from '../../context/AuthContext'
import subscriptionService from '../../services/subscriptionService'
import invoiceService from '../../services/invoiceService'
import { money, errorMessage } from '../../utils/format'
import './explore-apis.css'

const findPending = (invoices) => invoices.find((i) => i.status === 'PENDING')

// Reuse the unpaid invoice if there is one, otherwise generate it
async function getPendingInvoice(subscriptionId) {
  const { data } = await invoiceService.getMyInvoices(subscriptionId)
  if (findPending(data)) return findPending(data)
  try {
    return (await invoiceService.generateInvoice(subscriptionId)).data
  } catch (e) {
    if (e.response?.status !== 409) throw e
    const again = findPending((await invoiceService.getMyInvoices(subscriptionId)).data)
    if (!again) throw e
    return again
  }
}

export default function ApiPlans() {
  const { apiId } = useParams()
  const { user } = useAuth()
  const navigate = useNavigate()
  const canBuy = user.role === 'USER'
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const [buying, setBuying] = useState(null)
  const [version, setVersion] = useState(0)
  const lock = useRef(false)

  useEffect(() => {
    let active = true
    async function load() {
      try {
        const [apis, subs] = await Promise.all([
          api.get('/api/apis'),
          canBuy ? subscriptionService.getMySubscriptions() : { data: [] },
        ])
        const selected = apis.data.find((a) => String(a.id) === apiId)
        const plans = selected ? (await api.get(`/api/apis/${apiId}/plans`)).data : []
        if (!active) return
        const mine = subs.data.filter((s) => String(s.apiId) === apiId)
        const now = Date.now()
        setData({
          apiId,
          selected,
          plans,
          activeSub: mine.find((s) => s.status === 'ACTIVE' && new Date(s.endDate).getTime() > now),
          pendingPlans: mine.filter((s) => s.status === 'PENDING').map((s) => s.planId),
        })
      } catch (e) {
        if (active) setError(errorMessage(e, 'Could not load plans.'))
      }
    }
    load()
    return () => { active = false }
  }, [apiId, canBuy, version])

  async function subscribe(planId) {
    if (lock.current) return
    lock.current = true
    setBuying(planId)
    setError('')
    try {
      const { data: subscription } = await subscriptionService.createSubscription(planId)
      const invoice = await getPendingInvoice(subscription.id)
      navigate(`/checkout?subscription=${subscription.id}&invoice=${invoice.id}`)
    } catch (e) {
      setError(errorMessage(e, 'Could not start the purchase. Please try again.'))
      setVersion((v) => v + 1)
    } finally {
      lock.current = false
      setBuying(null)
    }
  }

  const view = data?.apiId === apiId ? data : null

  return (
    <div className="marketplace">
      <div className="mp-row">
        <div>
          <h1>{view?.selected?.name ?? 'API'} <span>Plans</span></h1>
          <p>{view?.selected?.description ?? 'Choose a plan to subscribe.'}</p>
        </div>
        <Link to="/explore" className="mp-pill">Back to Browse APIs</Link>
      </div>

      {error && <div className="mp-card" role="alert"><p>{error}</p></div>}
      {!view && !error && <div className="mp-card mp-empty">Loading plans…</div>}
      {!view && error && <button className="mp-primary" onClick={() => { setError(''); setVersion((v) => v + 1) }}>Retry</button>}

      {view && !canBuy && <div className="mp-card"><p>Only consumer (USER) accounts can subscribe.</p></div>}
      {view?.activeSub && (
        <div className="mp-card">
          <p>You already have an active subscription to this API ({view.activeSub.planName}).</p>
          <Link to="/keys" className="mp-primary">Go to API Keys</Link>
        </div>
      )}

      {view && !view.selected && <div className="mp-card mp-empty">This API is not available.</div>}
      {view?.selected && view.plans.length === 0 && <div className="mp-card mp-empty">No plans are available for this API yet.</div>}

      <div className="mp-grid">
        {view?.plans.map((plan) => (
          <article className="mp-card" key={plan.id}>
            <h3>{plan.planName}</h3>
            <p><strong>{money(plan.price)}</strong> for {plan.durationDays} days</p>
            <p>{plan.requestLimit?.toLocaleString('en-IN') ?? '—'} requests included</p>
            <p>{money(plan.extraChargePerThousandRequests)} per extra 1,000 requests</p>
            {canBuy && (
              <button className="mp-primary" disabled={buying !== null || Boolean(view.activeSub)} onClick={() => subscribe(plan.id)}>
                {buying === plan.id ? 'Please wait…' : view.pendingPlans.includes(plan.id) ? 'Continue payment' : 'Subscribe now'}
              </button>
            )}
          </article>
        ))}
      </div>
    </div>
  )
}
