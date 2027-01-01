import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { KeyRound, Plus, Copy, Check, Eye, EyeOff, Search, ShieldCheck, Activity, Ban } from 'lucide-react'
import apiKeyService from '../../services/apiKeyService'
import subscriptionService from '../../services/subscriptionService'
import { date, errorMessage } from '../../utils/format'
import './my-api-keys.css'

const filters = { ALL: 'All keys', ACTIVE: 'Active', INACTIVE: 'Inactive' }
const number = (n) => n.toLocaleString('en-IN')
const mask = (key) => `APIHUB-${'•'.repeat(16)}${key.slice(-4)}`

// The backend has no "all my keys" endpoint, so fetch per subscription, then usage per key.
async function loadData() {
  const { data: subscriptions } = await subscriptionService.getMySubscriptions()
  const now = Date.now()

  const groups = await Promise.all(subscriptions.map(async (sub) => {
    const { data } = await apiKeyService.getKeys(sub.subscriptionId)
    const usable = sub.status === 'ACTIVE' && new Date(sub.endDate).getTime() > now
    return data.map((key) => ({ ...key, sub, usable }))
  }))

  const keys = await Promise.all(groups.flat().map(async (key) => {
    try {
      const { data: logs } = await apiKeyService.getUsageHistory(key.id)
      const lastUsed = logs.reduce((max, log) => Math.max(max, new Date(log.requestTime).getTime()), 0)
      return { ...key, requests: logs.length, lastUsed }
    } catch {
      return { ...key, requests: null, lastUsed: null } // unknown, not zero
    }
  }))

  keys.sort((a, b) => b.id - a.id)
  const eligible = subscriptions.filter((s) => s.status === 'ACTIVE' && new Date(s.endDate).getTime() > now)
  return { keys, eligible }
}

function usageText({ requests, lastUsed }) {
  if (requests === null) return 'Usage unavailable'
  const last = lastUsed ? new Date(lastUsed).toLocaleString('en-IN', { dateStyle: 'medium', timeStyle: 'short' }) : 'never'
  return `Last used: ${last} · ${number(requests)} requests`
}

export default function MyApiKeys() {
  const [data, setData] = useState(null)
  const [loadError, setLoadError] = useState('')
  const [version, setVersion] = useState(0) // bump to re-fetch
  const [search, setSearch] = useState('')
  const [filter, setFilter] = useState('ALL')
  const [visible, setVisible] = useState(null)
  const [copied, setCopied] = useState(null)
  const [confirming, setConfirming] = useState(null)
  const [picking, setPicking] = useState(false)
  const [selected, setSelected] = useState('')
  const [busy, setBusy] = useState(false)
  const [notice, setNotice] = useState('')

  useEffect(() => {
    let ignore = false
    loadData()
      .then((result) => {
        if (ignore) return
        setData(result)
        setLoadError('')
      })
      .catch((e) => {
        if (ignore) return
        setLoadError(e.response?.status === 403
          ? 'Your account role is not allowed to manage API keys.'
          : errorMessage(e, 'Could not load your API keys.'))
      })
    return () => { ignore = true }
  }, [version])

  const reload = () => setVersion((v) => v + 1)
  const keys = data?.keys ?? []
  const eligible = data?.eligible ?? []
  const term = search.trim().toLowerCase()
  const shown = keys.filter((k) =>
    (filter === 'ALL' || k.status === filter) && k.sub.apiName.toLowerCase().includes(term))

  const usageKnown = keys.every((k) => k.requests !== null)
  const stats = [
    ['Total API keys', data ? keys.length : '—', KeyRound],
    ['Active keys', data ? keys.filter((k) => k.status === 'ACTIVE').length : '—', ShieldCheck],
    ['Total requests', data && usageKnown ? number(keys.reduce((t, k) => t + k.requests, 0)) : '—', Activity],
  ]

  async function copy(item) {
    try {
      await navigator.clipboard.writeText(item.keyValue)
      setCopied(item.id)
      setTimeout(() => setCopied((id) => (id === item.id ? null : id)), 2000)
    } catch {
      setNotice('Could not copy. Reveal the key and copy it manually.')
    }
  }

  async function generate() {
    const subscriptionId = selected || eligible[0]?.subscriptionId
    if (!subscriptionId) return
    setBusy(true)
    setNotice('')
    try {
      await apiKeyService.generateKey(subscriptionId)
      setPicking(false)
      setFilter('ALL')
      setSearch('')
      setNotice('New key created. It is at the top of the list.')
      reload()
    } catch (e) {
      setNotice(errorMessage(e, 'Could not generate a key. Check that the subscription is still active.'))
    } finally {
      setBusy(false)
    }
  }

  async function deactivate(id) {
    if (confirming !== id) return setConfirming(id)
    setBusy(true)
    setNotice('')
    try {
      await apiKeyService.deactivateKey(id)
      setNotice('Key deactivated.')
    } catch (e) {
      setNotice(errorMessage(e, 'Could not deactivate the key.'))
    } finally {
      setConfirming(null)
      setBusy(false)
      reload()
    }
  }

  return (
    <div className="keys">
      <header className="keys-row">
        <div>
          <h1>My <span>API Keys</span></h1>
          <p>Manage your API credentials.</p>
        </div>
        <button className="keys-primary" disabled={!data} onClick={() => setPicking((open) => !open)}>
          <Plus size={16} /> Generate new key
        </button>
      </header>

      {picking && (
        <div className="keys-card">
          {eligible.length > 0 ? (
            <div className="keys-row">
              <select className="keys-select" value={selected} onChange={(e) => setSelected(e.target.value)} aria-label="Subscription">
                {eligible.map((s) => (
                  <option key={s.subscriptionId} value={s.subscriptionId}>
                    {s.apiName} · {s.planName} (#{s.subscriptionId}, until {date(s.endDate)})
                  </option>
                ))}
              </select>
              <button className="keys-primary" disabled={busy} onClick={generate}>
                {busy ? 'Working…' : 'Create key'}
              </button>
            </div>
          ) : (
            <p>You have no active subscription. <Link to="/explore">Browse APIs</Link> or check <Link to="/subscriptions">My Subscriptions</Link>.</p>
          )}
        </div>
      )}

      {notice && <div className="keys-notice" role="status">{notice}</div>}

      {loadError && (
        <div className="keys-card keys-empty" role="alert">
          {loadError}
          <button className="keys-primary keys-retry" onClick={reload}>Retry</button>
        </div>
      )}

      <section className="keys-stats">
        {stats.map(([label, value, Icon]) => (
          <article className="keys-card keys-stat" key={label}>
            <i><Icon size={19} /></i>
            <div><p>{label}</p><strong>{value}</strong></div>
          </article>
        ))}
      </section>

      <div className="keys-row">
        <div className="keys-filters">
          {Object.entries(filters).map(([value, label]) => (
            <button key={value} className={filter === value ? 'active' : ''} onClick={() => setFilter(value)}>{label}</button>
          ))}
        </div>
        <label className="keys-search">
          <Search size={16} />
          <input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search by API name..." aria-label="Search by API name" />
        </label>
      </div>

      {shown.map((item) => {
        const open = visible === item.id
        return (
          <article className="keys-card" key={item.id}>
            <div className="keys-row">
              <h3><KeyRound size={17} /> {item.sub.apiName}</h3>
              <span className={`keys-status ${item.status.toLowerCase()}`}>{item.status}</span>
            </div>
            <p>
              {item.sub.planName} plan · Subscription #{item.sub.subscriptionId} ({item.sub.status})
              {item.status === 'ACTIVE' && !item.usable && ' · This key will not work until you have an active, unexpired subscription.'}
            </p>
            <div className="keys-value">
              <code>{open ? item.keyValue : mask(item.keyValue)}</code>
              <button onClick={() => setVisible(open ? null : item.id)} aria-label={open ? 'Hide key' : 'Reveal key'}>
                {open ? <EyeOff size={17} /> : <Eye size={17} />}
              </button>
              <button onClick={() => copy(item)} aria-label="Copy key">
                {copied === item.id ? <Check size={17} /> : <Copy size={17} />}
              </button>
            </div>
            <div className="keys-row">
              <p>Created {date(item.createdAt)} · {usageText(item)}</p>
              {item.status === 'ACTIVE' && (
                <button className="keys-danger" disabled={busy} onClick={() => deactivate(item.id)}>
                  <Ban size={14} /> {confirming === item.id ? 'Confirm deactivate' : 'Deactivate'}
                </button>
              )}
            </div>
          </article>
        )
      })}

      {!data && !loadError && <div className="keys-card keys-empty">Loading your API keys…</div>}
      {data && shown.length === 0 && (
        <div className="keys-card keys-empty">
          {keys.length === 0 ? 'You have no API keys yet. Generate one from an active subscription.' : 'No API keys match this search or filter.'}
        </div>
      )}

      <div className="keys-card keys-tip">
        <ShieldCheck size={20} />
        <p>Never share your API keys publicly or put them in client-side code.</p>
      </div>
    </div>
  )
}
