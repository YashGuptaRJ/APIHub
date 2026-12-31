import { useState } from 'react'
import { KeyRound, Plus, Copy, Check, Eye, EyeOff, Search, ShieldCheck, Activity, Ban } from 'lucide-react'
import './my-api-keys.css'

// Sample data until the API key backend is connected
const initialKeys = [
  { id: 1, name: 'Weather API', key: 'ah_live_7xK9mP2qR8vL4nT6', status: 'ACTIVE', createdAt: 'Dec 24, 2026', lastUsed: '2 minutes ago', requests: 12450 },
  { id: 2, name: 'Payment API', key: 'ah_live_9bN3wQ5sJ2kF8xM1', status: 'ACTIVE', createdAt: 'Dec 22, 2026', lastUsed: '1 hour ago', requests: 8320 },
  { id: 3, name: 'News API', key: 'ah_test_4dH7pL2zX9cV5mK3', status: 'INACTIVE', createdAt: 'Dec 18, 2026', lastUsed: 'Dec 20, 2026', requests: 2180 },
]
const filters = { ALL: 'All keys', ACTIVE: 'Active', INACTIVE: 'Inactive' }

export default function MyApiKeys() {
  const [keys, setKeys] = useState(initialKeys)
  const [search, setSearch] = useState('')
  const [filter, setFilter] = useState('ALL')
  const [visible, setVisible] = useState(null)
  const [copied, setCopied] = useState(null)
  const [confirming, setConfirming] = useState(null)
  const [notice, setNotice] = useState('')

  const shown = keys.filter((k) =>
    (filter === 'ALL' || k.status === filter) && k.name.toLowerCase().includes(search.trim().toLowerCase()))

  const stats = [
    ['Total API keys', keys.length, KeyRound],
    ['Active keys', keys.filter((k) => k.status === 'ACTIVE').length, ShieldCheck],
    ['Total requests', keys.reduce((t, k) => t + k.requests, 0).toLocaleString('en-IN'), Activity],
  ]

  async function copy(item) {
    try {
      await navigator.clipboard.writeText(item.key)
      setCopied(item.id)
      setTimeout(() => setCopied((id) => (id === item.id ? null : id)), 2000)
    } catch {
      setNotice('Could not copy. Reveal the key and copy it manually.')
    }
  }

  function deactivate(id) {
    if (confirming !== id) return setConfirming(id)
    setKeys((list) => list.map((k) => (k.id === id ? { ...k, status: 'INACTIVE' } : k)))
    setConfirming(null)
    setNotice('Deactivated on this screen only. The server is not connected yet.')
  }

  return (
    <div className="keys">
      <header className="keys-row">
        <div>
          <h1>My <span>API Keys</span></h1>
          <p>Manage your API credentials. Showing sample data.</p>
        </div>
        <button className="keys-primary" onClick={() => setNotice('Key generation is not connected to the backend yet.')}>
          <Plus size={16} /> Generate new key
        </button>
      </header>

      {notice && <div className="keys-notice" role="status">{notice}</div>}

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
          <input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Search API keys..." aria-label="Search API keys" />
        </label>
      </div>

      {shown.map((item) => {
        const open = visible === item.id
        return (
          <article className="keys-card" key={item.id}>
            <div className="keys-row">
              <h3><KeyRound size={17} /> {item.name}</h3>
              <span className={`keys-status ${item.status.toLowerCase()}`}>{item.status}</span>
            </div>
            <div className="keys-value">
              <code>{open ? item.key : `${item.key.slice(0, 8)}${'•'.repeat(16)}`}</code>
              <button onClick={() => setVisible(open ? null : item.id)} aria-label={open ? 'Hide key' : 'Reveal key'}>
                {open ? <EyeOff size={17} /> : <Eye size={17} />}
              </button>
              <button onClick={() => copy(item)} aria-label="Copy key">
                {copied === item.id ? <Check size={17} /> : <Copy size={17} />}
              </button>
            </div>
            <div className="keys-row">
              <p>Created {item.createdAt} · Last used {item.lastUsed} · {item.requests.toLocaleString('en-IN')} requests</p>
              {item.status === 'ACTIVE' && (
                <button className="keys-danger" onClick={() => deactivate(item.id)}>
                  <Ban size={14} /> {confirming === item.id ? 'Confirm deactivate' : 'Deactivate'}
                </button>
              )}
            </div>
          </article>
        )
      })}

      {shown.length === 0 && <div className="keys-card keys-empty">No API keys found. Try a different search or filter.</div>}

      <div className="keys-card keys-tip">
        <ShieldCheck size={20} />
        <p>Never share your API keys publicly or put them in client-side code.</p>
      </div>
    </div>
  )
}