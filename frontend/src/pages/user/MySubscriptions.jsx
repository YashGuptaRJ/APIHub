import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import {
  CreditCard, CheckCircle2, Clock, XCircle,
  RefreshCw, ArrowRight, AlertCircle, Receipt
} from 'lucide-react'
import subscriptionService from '../../services/subscriptionService'
import invoiceService from '../../services/invoiceService'
import { useAuth } from '../../context/AuthContext'
import Badge from '../../components/common/Badge'
import { date, money, errorMessage } from '../../utils/format'
import '../../styles/subscriptions-billing.css'

export default function MySubscriptions() {
  const { user } = useAuth()
  const [subs, setSubs] = useState([])
  const [invoices, setInvoices] = useState({})
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [generatingId, setGeneratingId] = useState(null)
  const [confirmingId, setConfirmingId] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [version, setVersion] = useState(0)
  const [refreshing, setRefreshing] = useState(false)
  const [updatedAt, setUpdatedAt] = useState(null)

  const canSubscribe = user?.role === 'USER'

  const reload = useCallback(() => {
    setRefreshing(true)
    setError('')
    setNotice('')
    setVersion((v) => v + 1)
  }, [])

  useEffect(() => {
    if (!canSubscribe) return

    let active = true

    async function load() {
      try {
        const { data } = await subscriptionService.getMySubscriptions()

        const invoiceResults = await Promise.all(
          data.map(async (s) => {
            const response = await invoiceService.getMyInvoices(s.subscriptionId)
            return [s.subscriptionId, response.data]
          })
        )

        if (!active) return

        setSubs(data)
        setInvoices(Object.fromEntries(invoiceResults))
        setUpdatedAt(new Date())
      } catch (e) {
        if (active) {
          setError(errorMessage(e, 'Unable to load subscriptions.'))
        }
      } finally {
        if (active) {
          setLoading(false)
          setRefreshing(false)
          setBusy(false)
          setGeneratingId(null)
        }
      }
    }

    load()

    return () => {
      active = false
    }
  }, [canSubscribe, version])

  async function generateInvoice(subscriptionId) {
    setBusy(true)
    setGeneratingId(subscriptionId)
    setError('')
    setNotice('')

    try {
      await invoiceService.generateInvoice(subscriptionId)
      setNotice('Invoice generated successfully.')
    } catch (e) {
      setError(errorMessage(e, 'Could not generate the invoice.'))
    } finally {
      setVersion((v) => v + 1) // reload after success or failure
    }
  }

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

  if (!canSubscribe) {
    return (
      <div className="sb">
        <div className="sb-card sb-empty">
          Subscriptions are currently available to consumer (USER) accounts only.
        </div>
      </div>
    )
  }

  const count = (...statuses) =>
    subs.filter((s) => statuses.includes(s.status)).length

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
          <p>
            View and manage your API plans.
            {updatedAt && ` Last updated ${updatedAt.toLocaleTimeString('en-IN')}.`}
          </p>
        </div>

        <button className="sb-ghost" onClick={reload} disabled={refreshing}>
          <RefreshCw size={15} />
          {refreshing ? 'Refreshing…' : 'Refresh'}
        </button>
      </header>

      {error && (
        <div className="sb-error" role="alert">
          <AlertCircle size={16} /> {error}
        </div>
      )}

      {notice && <p role="status">{notice}</p>}

      <section className="sb-stats">
        {stats.map(([label, value, Icon]) => (
          <article className="sb-card sb-stat" key={label}>
            <i><Icon size={19} /></i>
            <div>
              <p>{label}</p>
              <strong>{loading || (error && subs.length === 0) ? '—' : value}</strong>
            </div>
          </article>
        ))}
      </section>

      {loading ? (
        <div className="sb-card sb-empty">Loading subscriptions…</div>
      ) : subs.length === 0 ? (
        !error && (
          <div className="sb-card sb-empty">
            <h3>No subscriptions yet</h3>
            <Link to="/explore" className="sb-primary">
              Explore APIs <ArrowRight size={14} />
            </Link>
          </div>
        )
      ) : (
        <section className="sb-list">
          {subs.map((s) => {
            const subscriptionInvoices = invoices[s.subscriptionId] ?? []
            const pendingInvoice = subscriptionInvoices.find(
              (invoice) => invoice.status === 'PENDING'
            )
            const paidInvoice = subscriptionInvoices.find(
              (invoice) => invoice.status === 'PAID'
            )

            return (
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

                {s.status === 'PENDING' && (
                  <div className="sb-row">
                    <span />
                    {pendingInvoice ? (
                      <Link
                        className="sb-primary"
                        to={`/checkout?subscription=${s.subscriptionId}&invoice=${pendingInvoice.id}`}
                      >
                        <CreditCard size={15} /> Pay now
                      </Link>
                    ) : paidInvoice ? (
                      <span>Invoice already paid</span>
                    ) : (
                      <button
                        className="sb-primary"
                        disabled={busy}
                        onClick={() => generateInvoice(s.subscriptionId)}
                      >
                        <Receipt size={15} />
                        {generatingId === s.subscriptionId ? 'Generating…' : 'Generate invoice'}
                      </button>
                    )}
                  </div>
                )}

                {s.status === 'ACTIVE' && (
                  <div className="sb-row">
                    <span />
                    <button
                      className="sb-danger"
                      disabled={busy}
                      onClick={() =>
                        confirmingId === s.subscriptionId
                          ? cancel(s.subscriptionId)
                          : setConfirmingId(s.subscriptionId)
                      }
                    >
                      {confirmingId === s.subscriptionId
                        ? 'Confirm cancel'
                        : 'Cancel plan'}
                    </button>
                  </div>
                )}
              </article>
            )
          })}
        </section>
      )}
    </div>
  )
}
