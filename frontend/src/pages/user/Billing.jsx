import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Wallet, Receipt, CheckCircle2, CreditCard, RefreshCw, AlertCircle, ShieldCheck } from 'lucide-react'
import subscriptionService from '../../services/subscriptionService'
import invoiceService from '../../services/invoiceService'
import paymentService from '../../services/paymentService'
import { useAuth } from '../../context/AuthContext'
import Badge from '../../components/common/Badge'
import { date, money, errorMessage } from '../../utils/format'
import '../../styles/subscriptions-billing.css'

export default function Billing() {
  const { user } = useAuth()
  const [data, setData] = useState({ subs: [], invoices: [], payments: [] })
  const [loading, setLoading] = useState(true)
  const [failed, setFailed] = useState(false)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [version, setVersion] = useState(0)
  const [refreshing, setRefreshing] = useState(false)
  const [updatedAt, setUpdatedAt] = useState(null)
  const reload = useCallback(() => { setRefreshing(true); setError(''); setVersion((v) => v + 1) }, [])
  const canBill = user.role === 'USER'

  useEffect(() => {
    if (!canBill) return
    let active = true
    const load = async () => {
      try {
        const { data: subs } = await subscriptionService.getMySubscriptions()
        const invoiceLists = await Promise.all(subs.map(async (s) => {
          const res = await invoiceService.getMyInvoices(s.subscriptionId)
          return res.data.map((i) => ({ ...i, sub: s }))
        }))
        const invoices = invoiceLists.flat().sort((a, b) => b.id - a.id)
        const histories = await Promise.all(invoices.map(async (i) => {
          const res = await paymentService.getPaymentHistory(i.id)
          return res.data.map((p) => ({ ...p, invoiceNumber: i.invoiceNumber }))
        }))
        if (!active) return
        setData({ subs, invoices, payments: histories.flat().sort((a, b) => b.id - a.id) })
        setFailed(false)
        setUpdatedAt(new Date())
      } catch (e) {
        if (!active) return
        setFailed(true)
        setError(errorMessage(e, 'Unable to load billing records.'))
      } finally {
      if (active) {
  setLoading(false)
  setRefreshing(false)
}
      }
    }
    load()
    return () => { active = false }
  }, [canBill, version])

  async function generate(subscriptionId) {
    setBusy(true)
    setError('')
    try {
      await invoiceService.generateInvoice(subscriptionId)
    } catch (e) {
      setError(errorMessage(e, 'Could not generate the invoice.'))
    } finally {
      setVersion((v) => v + 1) // also picks up an invoice that already existed
      setBusy(false)
    }
  }

  if (!canBill) return <div className="sb"><div className="sb-card sb-empty">Billing is currently available to consumer (USER) accounts only.</div></div>

  const { subs, invoices, payments } = data
  const payable = invoices.filter((i) => i.status === 'PENDING' && i.sub.status !== 'CANCELLED')
  const uninvoiced = subs.filter((s) => s.status !== 'CANCELLED' && !invoices.some((i) => i.sub.subscriptionId === s.subscriptionId))
  const stats = [
    ['Amount due', money(payable.reduce((t, i) => t + Number(i.totalAmount), 0)), Wallet],
    ['Invoices to pay', payable.length, Receipt],
    ['Paid invoices', invoices.filter((i) => i.status === 'PAID').length, CheckCircle2],
    ['Successful payments', payments.filter((p) => p.status === 'SUCCESS').length, CreditCard],
  ]

  return (
    <div className="sb">
      <header className="sb-row">
        <div>
          <h1>Billing &amp; <span>Payments</span></h1>
         <p>Your invoices and payment history.{updatedAt && ` Last updated ${updatedAt.toLocaleTimeString('en-IN')}.`}</p>
        </div>
       <button className="sb-ghost" onClick={reload} disabled={refreshing}>
  <RefreshCw size={15} /> {refreshing ? 'Refreshing…' : 'Refresh'}
</button>
      </header>

      {error && <div className="sb-error" role="alert"><AlertCircle size={16} /> {error}</div>}

      {loading ? <div className="sb-card sb-empty">Loading billing information…</div> : failed ? (
        <div className="sb-card sb-empty">Billing records could not be loaded. Use Refresh to try again.</div>
      ) : (
        <>
          <section className="sb-stats">
            {stats.map(([label, value, Icon]) => (
              <article className="sb-card sb-stat" key={label}>
                <i><Icon size={19} /></i>
                <div><p>{label}</p><strong>{value}</strong></div>
              </article>
            ))}
          </section>

          {uninvoiced.length > 0 && (
            <article className="sb-card">
              <h3>Awaiting invoice</h3>
              {uninvoiced.map((s) => (
                <div className="sb-row" key={s.subscriptionId}>
                  <p>{s.apiName}: {s.planName} (#{s.subscriptionId})</p>
                  <button className="sb-primary" disabled={busy} onClick={() => generate(s.subscriptionId)}>Generate invoice</button>
                </div>
              ))}
            </article>
          )}

          <article className="sb-card">
            <h3>Invoices</h3>
            {invoices.length === 0 ? <p>No invoices yet.</p> : invoices.map((i) => (
              <div className="sb-line" key={i.id}>
                <div>
                  <strong>{i.invoiceNumber}</strong>
                  <small>{i.sub.apiName} · Issued {date(i.generatedAt)}</small>
                  <small>Period {date(i.billingPeriodStart)} – {date(i.billingPeriodEnd)}</small>
                </div>
                <b>{money(i.totalAmount, i.currency)}</b>
                <Badge status={i.status} />
                {payable.includes(i)
                  ? <Link className="sb-primary" to={`/checkout?subscription=${i.sub.subscriptionId}&invoice=${i.id}`}>Pay now</Link>
                  : <span />}
              </div>
            ))}
          </article>

          <article className="sb-card">
            <h3>Payment history</h3>
            {payments.length === 0 ? <p>No payments yet.</p> : payments.map((p) => (
              <div className="sb-line" key={p.id}>
                <div>
                  <strong>{p.paymentReference}</strong>
                  <small>{p.invoiceNumber} · {date(p.paidAt ?? p.createdAt)}</small>
                </div>
                <b>{money(p.amount, p.currency)}</b>
                <Badge status={p.status} />
                <span />
              </div>
            ))}
          </article>
        </>
      )}

      <footer className="sb-foot"><ShieldCheck size={15} /> Payments are verified on the APIHub server.</footer>
    </div>
  )
}
