import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { CreditCard, CheckCircle2, Clock, XCircle, RefreshCw, ArrowRight, AlertCircle } from 'lucide-react'
import subscriptionService from '../../services/subscriptionService'
import { useAuth } from '../../context/AuthContext'
import Badge from '../../components/common/Badge'
import { date, money, errorMessage } from '../../utils/format'
import '../../styles/subscriptions-billing.css'

export default function MySubscriptions() {
  const { user } = useAuth()
  const [subs, setSubs] = useState([])
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [confirmingId, setConfirmingId] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [version, setVersion] = useState(0)
  const [refreshing, setRefreshing] = useState(false)
  const [updatedAt, setUpdatedAt] = useState(null)
  const reload = useCallback(() => { setRefreshing(true); setError(''); setNotice(''); setVersion((v) => v + 1) }, [])
  const canSubscribe = user.role === 'USER'

  useEffect(() => {
    if (!canSubscribe) return
    let active = true
    subscriptionService.getMySubscriptions()
     .then(({ data }) => {
  if (!active) return
  setSubs(data)
  setUpdatedAt(new Date())
})
      .catch((e) => active && setError(errorMessage(e, 'Unable to load subscriptions.')))
      
   .finally(() => {
  if (!active) return
  setLoading(false)
  setRefreshing(false)
})
  }, [canSubscribe, version])

  async function cancel(id) {
    setBusy(true)
    setError('')
    setNotice('')
    try {
      await subscriptionService.cancelSubscription(id)
      setNotice('Subscription cancelled.')
      setVersion((v) => v + 1)
    } catch (e) {
      setError(errorMessage(e, 'Could not cancel the subscription.'))
    } finally {
      setBusy(false)
      setConfirmingId(null)
    }
  }

  if (!canSubscribe) return <div className="sb"><div className="sb-card sb-empty">Subscriptions are currently available to consumer (USER) accounts only.</div></div>

  const count = (...statuses) => subs.filter((s) => statuses.includes(s.status)).length
  const stats = [
    ['Subscriptions', subs.length, CreditCard],
    ['Active', count('ACTIVE'), CheckCircle2],
    ['Pending', count('PENDING'), Clock],
    ['Cancelled or expired', count('CANCELLED', 'EXPIRED'), XCircle],
  ]

  return (
    <div className="sb">
      <header className="sb-row">
        <div>
          <h1>My <span>Subscriptions</span></h1>
         <p>View and manage your API plans.{updatedAt && ` Last updated ${updatedAt.toLocaleTimeString('en-IN')}.`}</p>
        </div>
       <button className="sb-ghost" onClick={reload} disabled={refreshing}>
  <RefreshCw size={15} /> {refreshing ? 'Refreshing…' : 'Refresh'}
</button>
      </header>

      {error && <div className="sb-error" role="alert"><AlertCircle size={16} /> {error}</div>}
      {notice && <p role="status">{notice}</p>}

      <section className="sb-stats">
        {stats.map(([label, value, Icon]) => (
          <article className="sb-card sb-stat" key={label}>
            <i><Icon size={19} /></i>
            <div><p>{label}</p><strong>{loading ? '—' : value}</strong></div>
          </article>
        ))}
      </section>

      {loading ? <div className="sb-card sb-empty">Loading subscriptions…</div> : subs.length === 0 ? (!error && (
        <div className="sb-card sb-empty">
          <h3>No subscriptions yet</h3>
          <Link to="/explore" className="sb-primary">Explore APIs <ArrowRight size={14} /></Link>
        </div>
      )) : (
        <section className="sb-list">
          {subs.map((s) => (
            <article className="sb-card" key={s.subscriptionId}>
              <div className="sb-row">
                <h3>{s.apiName}: {s.planName}</h3>
                <Badge status={s.status} />
              </div>
              <div className="sb-facts">
                <div><p>Subscription ID</p><strong>{s.subscriptionId}</strong></div>
                <div><p>Start date</p><strong>{date(s.startDate)}</strong></div>
                <div><p>Expiry date</p><strong>{date(s.endDate)}</strong></div>
                <div><p>Plan price</p><strong>{money(s.planPrice)}</strong></div>
                <div><p>Request limit</p><strong>{s.requestLimit?.toLocaleString('en-IN') ?? '—'}</strong></div>
                <div><p>Duration</p><strong>{s.durationDays} days</strong></div>
                <div><p>Extra per 1,000</p><strong>{money(s.extraChargePerThousandRequests)}</strong></div>
              </div>
              {s.status === 'ACTIVE' && (
                <div className="sb-row">
                  <span />
                  <button className="sb-danger" disabled={busy}
                    onClick={() => (confirmingId === s.subscriptionId ? cancel(s.subscriptionId) : setConfirmingId(s.subscriptionId))}>
                    {confirmingId === s.subscriptionId ? 'Confirm cancel' : 'Cancel plan'}
                  </button>
                </div>
              )}
            </article>
          ))}
        </section>
      )}
    </div>
  )
}
