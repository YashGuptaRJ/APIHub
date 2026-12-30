
import {
  CreditCard,
  Receipt,
  Wallet,
  RefreshCw,
  CalendarDays,
  ArrowUpRight,
  Clock,
  CheckCircle2,
  XCircle,
  AlertCircle,
  FileText,
  ShieldCheck,
} from 'lucide-react'

import { useEffect, useState } from 'react'
import subscriptionService from '../../services/subscriptionService'
import invoiceService from '../../services/invoiceService'
import '../../styles/subscriptions-billing.css'

function formatDate(date) {
  if (!date) return '—'

  return new Date(date).toLocaleDateString('en-IN', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  })
}

function formatCurrency(amount, currency = 'INR') {
  return new Intl.NumberFormat('en-IN', {
    style: 'currency',
    currency,
    maximumFractionDigits: 2,
  }).format(amount || 0)
}

function StatusBadge({ status }) {
  const normalized = (status || 'UNKNOWN').toLowerCase()

  return (
    <span className={`billing-status ${normalized}`}>
      {normalized === 'active' || normalized === 'paid' ? (
        <CheckCircle2 size={13} />
      ) : normalized === 'cancelled' || normalized === 'failed' ? (
        <XCircle size={13} />
      ) : (
        <Clock size={13} />
      )}

      {status || 'Unknown'}
    </span>
  )
}

function SubscriptionsBilling() {
  const [subscriptions, setSubscriptions] = useState([])
  const [invoices, setInvoices] = useState([])
  const [selectedSubscription, setSelectedSubscription] = useState(null)

  const [activeTab, setActiveTab] = useState('subscriptions')
  const [loading, setLoading] = useState(true)
  const [invoiceLoading, setInvoiceLoading] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    loadSubscriptions()
  }, [])

  // Load subscriptions from backend
  async function loadSubscriptions() {
    try {
      setLoading(true)
      setError('')

      const response = await subscriptionService.getMySubscriptions()

      const data = Array.isArray(response.data)
        ? response.data
        : []

      setSubscriptions(data)

      if (data.length > 0) {
        setSelectedSubscription(data[0])
        await loadInvoices(data[0].subscriptionId)
      } else {
        setSelectedSubscription(null)
        setInvoices([])
      }
    } catch (err) {
      setError(
        err.response?.data?.message ||
        'Unable to load subscriptions. Please check your login session.'
      )
    } finally {
      setLoading(false)
    }
  }

  // Load invoices for selected subscription
  async function loadInvoices(subscriptionId) {
    try {
      setInvoiceLoading(true)

      const response = await invoiceService.getMyInvoices(subscriptionId)

      setInvoices(
        Array.isArray(response.data)
          ? response.data
          : []
      )
    } catch (err) {
      setInvoices([])

      setError(
        err.response?.data?.message ||
        'Unable to load invoice history.'
      )
    } finally {
      setInvoiceLoading(false)
    }
  }

  // Select subscription
  async function handleSubscriptionSelect(subscription) {
    setSelectedSubscription(subscription)
    await loadInvoices(subscription.subscriptionId)
  }

  // Summary calculations
  const activeSubscriptions = subscriptions.filter(
    (item) => item.status?.toUpperCase() === 'ACTIVE'
  )

  const pendingInvoices = invoices.filter(
    (item) => item.status?.toUpperCase() === 'PENDING'
  )

  const totalBilled = invoices.reduce(
    (total, invoice) => total + Number(invoice.totalAmount || 0),
    0
  )

  return (
    <main className="billing-page">

      {/* Header */}
      <header className="billing-header">
        <div>
          <div className="billing-eyebrow">ACCOUNT MANAGEMENT</div>

          <h1>Subscriptions & Billing</h1>

          <p>
            Manage your subscriptions, invoices and payments in one place.
          </p>
        </div>

        <button
          className="billing-refresh"
          onClick={loadSubscriptions}
          disabled={loading}
        >
          <RefreshCw size={16} />
          Refresh
        </button>
      </header>

      {/* Error */}
      {error && (
        <div className="billing-error">
          <AlertCircle size={17} />
          {error}
        </div>
      )}

      {/* Statistics */}
      <section className="billing-stats">

        <article className="billing-stat-card">
          <div className="billing-stat-icon blue">
            <CreditCard size={20} />
          </div>

          <div className="billing-stat-label">
            Total Subscriptions
          </div>

          <div className="billing-stat-value">
            {subscriptions.length}
          </div>

          <div className="billing-stat-note">
            All your subscriptions
          </div>
        </article>

        <article className="billing-stat-card">
          <div className="billing-stat-icon green">
            <CheckCircle2 size={20} />
          </div>

          <div className="billing-stat-label">
            Active Subscriptions
          </div>

          <div className="billing-stat-value">
            {activeSubscriptions.length}
          </div>

          <div className="billing-stat-note">
            Currently active
          </div>
        </article>

        <article className="billing-stat-card">
          <div className="billing-stat-icon purple">
            <Wallet size={20} />
          </div>

          <div className="billing-stat-label">
            Total Billed
          </div>

          <div className="billing-stat-value billing-money">
            {formatCurrency(totalBilled)}
          </div>

          <div className="billing-stat-note">
            Selected subscription invoices
          </div>
        </article>

        <article className="billing-stat-card">
          <div className="billing-stat-icon orange">
            <Receipt size={20} />
          </div>

          <div className="billing-stat-label">
            Pending Invoices
          </div>

          <div className="billing-stat-value">
            {pendingInvoices.length}
          </div>

          <div className="billing-stat-note">
            Awaiting payment
          </div>
        </article>

      </section>

      {/* Billing Workspace */}
      <section className="billing-workspace">

        <div className="billing-section-heading">
          <div>
            <h2>Billing workspace</h2>
            <p>View your subscription and billing activity.</p>
          </div>
        </div>

        {/* Tabs */}
        <div className="billing-tabs">

          <button
            className={activeTab === 'subscriptions' ? 'active' : ''}
            onClick={() => setActiveTab('subscriptions')}
          >
            <CreditCard size={16} />
            Subscriptions
          </button>

          <button
            className={activeTab === 'invoices' ? 'active' : ''}
            onClick={() => setActiveTab('invoices')}
          >
            <FileText size={16} />
            Invoices
          </button>

          <button
            className={activeTab === 'payments' ? 'active' : ''}
            onClick={() => setActiveTab('payments')}
          >
            <Wallet size={16} />
            Payments
          </button>

        </div>

        {/* Loading */}
        {loading ? (
          <div className="billing-empty">
            <RefreshCw className="billing-loader" size={25} />

            <h3>Loading billing information</h3>

            <p>Please wait while we fetch your data.</p>
          </div>

        ) : activeTab === 'subscriptions' ? (

          /* Subscriptions Tab */
          <div className="billing-content">

            {subscriptions.length === 0 ? (

              <div className="billing-empty">
                <CreditCard size={30} />

                <h3>No subscriptions yet</h3>

                <p>
                  Explore APIs and subscribe to a plan to get started.
                </p>

                <a href="/explore" className="billing-primary-link">
                  Explore APIs <ArrowUpRight size={16} />
                </a>
              </div>

            ) : (

              <div className="billing-subscription-list">

                {subscriptions.map((subscription) => (

                  <article
                    key={subscription.subscriptionId}
                    className={`billing-subscription-card ${
                      selectedSubscription?.subscriptionId === subscription.subscriptionId
                        ? 'selected'
                        : ''
                    }`}
                    onClick={() => handleSubscriptionSelect(subscription)}
                  >

                    <div className="billing-subscription-icon">
                      <CreditCard size={21} />
                    </div>

                    <div className="billing-subscription-info">

                      <h3>{subscription.apiName}</h3>

                      <p className="billing-plan-name">
                        {subscription.planName}
                      </p>

                      <p>
                        <CalendarDays size={14} />

                        {formatDate(subscription.startDate)} —{' '}
                        {formatDate(subscription.endDate)}
                      </p>

                      <div className="billing-plan-details">

                        <span>
                          {formatCurrency(subscription.planPrice)}
                        </span>

                        <span>
                          {subscription.requestLimit?.toLocaleString('en-IN')} requests
                        </span>

                        <span>
                          {subscription.durationDays} days
                        </span>

                      </div>

                      <p className="billing-extra-charge">
                        Extra usage:{' '}
                        {formatCurrency(
                          subscription.extraChargePerThousandRequests
                        )}{' '}
                        / 1,000 requests
                      </p>

                      <small>
                        Subscription #{subscription.subscriptionId}
                      </small>

                    </div>

                    <StatusBadge status={subscription.status} />

                    <ArrowUpRight
                      size={17}
                      className="billing-card-arrow"
                    />

                  </article>

                ))}

              </div>

            )}

          </div>

        ) : activeTab === 'invoices' ? (

          /* Invoices Tab */
          <div className="billing-content">

            {!selectedSubscription ? (

              <div className="billing-empty">
                <Receipt size={30} />

                <h3>No subscription selected</h3>

                <p>Subscribe to an API plan to view invoices.</p>
              </div>

            ) : invoiceLoading ? (

              <div className="billing-empty">
                <RefreshCw className="billing-loader" size={25} />
                <p>Loading invoices...</p>
              </div>

            ) : invoices.length === 0 ? (

              <div className="billing-empty">
                <Receipt size={30} />

                <h3>No invoices found</h3>

                <p>
                  Invoices for this subscription will appear here.
                </p>
              </div>

            ) : (

              <div className="billing-table-wrapper">

                <table className="billing-table">

                  <thead>
                    <tr>
                      <th>INVOICE</th>
                      <th>GENERATED</th>
                      <th>AMOUNT</th>
                      <th>STATUS</th>
                    </tr>
                  </thead>

                  <tbody>

                    {invoices.map((invoice) => (

                      <tr key={invoice.id}>

                        <td>
                          <strong>{invoice.invoiceNumber}</strong>
                        </td>

                        <td>
                          {formatDate(invoice.generatedAt)}
                        </td>

                        <td className="billing-amount">
                          {formatCurrency(
                            invoice.totalAmount,
                            invoice.currency
                          )}
                        </td>

                        <td>
                          <StatusBadge status={invoice.status} />
                        </td>

                      </tr>

                    ))}

                  </tbody>

                </table>

              </div>

            )}

          </div>

        ) : (

          /* Payments Tab */
          <div className="billing-content">

            {!selectedSubscription ? (

              <div className="billing-empty">
                <Wallet size={30} />

                <h3>No payment history</h3>

                <p>
                  Select a subscription to view its billing records.
                </p>
              </div>

            ) : invoices.length === 0 ? (

              <div className="billing-empty">
                <Wallet size={30} />

                <h3>No payments available</h3>

                <p>
                  Generate an invoice to begin the payment process.
                </p>
              </div>

            ) : (

              <div className="billing-table-wrapper">

                <table className="billing-table">

                  <thead>
                    <tr>
                      <th>INVOICE</th>
                      <th>AMOUNT</th>
                      <th>INVOICE STATUS</th>
                      <th>GENERATED</th>
                    </tr>
                  </thead>

                  <tbody>

                    {invoices.map((invoice) => (

                      <tr key={invoice.id}>

                        <td>
                          <strong>{invoice.invoiceNumber}</strong>
                        </td>

                        <td className="billing-amount">
                          {formatCurrency(
                            invoice.totalAmount,
                            invoice.currency
                          )}
                        </td>

                        <td>
                          <StatusBadge status={invoice.status} />
                        </td>

                        <td>
                          {formatDate(invoice.generatedAt)}
                        </td>

                      </tr>

                    ))}

                  </tbody>

                </table>

                <p className="billing-payment-note">
                  Payment transaction history will be shown here once
                  payment records are fetched.
                </p>

              </div>

            )}

          </div>

        )}

      </section>

      {/* Footer */}
      <footer className="billing-footer">
        <ShieldCheck size={16} />

        Your billing information is securely managed by APIHub.
      </footer>

    </main>
  )
}

export default SubscriptionsBilling
