
import { useState } from 'react'
import {
  KeyRound,
  Plus,
  Copy,
  Check,
  Eye,
  EyeOff,
  Search,
  ShieldCheck,
  Clock,
  MoreVertical,
  Ban,
  Activity,
} from 'lucide-react'

import './my-api-keys.css'

const initialKeys = [
  {
    id: 1,
    name: 'Weather API',
    key: 'ah_live_7xK9mP2qR8vL4nT6',
    status: 'ACTIVE',
    createdAt: 'Dec 24, 2026',
    lastUsed: '2 minutes ago',
    requests: '12,450',
  },
  {
    id: 2,
    name: 'Payment API',
    key: 'ah_live_9bN3wQ5sJ2kF8xM1',
    status: 'ACTIVE',
    createdAt: 'Dec 22, 2026',
    lastUsed: '1 hour ago',
    requests: '8,320',
  },
  {
    id: 3,
    name: 'News API',
    key: 'ah_test_4dH7pL2zX9cV5mK3',
    status: 'INACTIVE',
    createdAt: 'Dec 18, 2026',
    lastUsed: 'Dec 20, 2026',
    requests: '2,180',
  },
]

function MyApiKeys() {
  const [apiKeys, setApiKeys] = useState(initialKeys)
  const [search, setSearch] = useState('')
  const [filter, setFilter] = useState('ALL')
  const [visibleKeys, setVisibleKeys] = useState([])
  const [copiedId, setCopiedId] = useState(null)

  const filteredKeys = apiKeys.filter((item) => {
    const matchesSearch = item.name
      .toLowerCase()
      .includes(search.toLowerCase())

    const matchesFilter =
      filter === 'ALL' || item.status === filter

    return matchesSearch && matchesFilter
  })

  const activeCount = apiKeys.filter(
    (item) => item.status === 'ACTIVE'
  ).length

  const toggleVisibility = (id) => {
    setVisibleKeys((prev) =>
      prev.includes(id)
        ? prev.filter((keyId) => keyId !== id)
        : [...prev, id]
    )
  }

  const copyKey = async (item) => {
    try {
      await navigator.clipboard.writeText(item.key)
      setCopiedId(item.id)

      setTimeout(() => {
        setCopiedId(null)
      }, 2000)
    } catch {
      alert('Unable to copy API key. Please copy it manually.')
    }
  }

  const revokeKey = (id) => {
    const confirmed = window.confirm(
      'Are you sure you want to deactivate this API key?'
    )

    if (!confirmed) return

    setApiKeys((prev) =>
      prev.map((item) =>
        item.id === id
          ? { ...item, status: 'INACTIVE' }
          : item
      )
    )
  }

  return (
    <div className="api-keys-page">

      {/* Page Header */}

      <div className="api-keys-header">
        <div>
          <div className="api-keys-eyebrow">
            <KeyRound size={15} />
            DEVELOPER SECURITY
          </div>

          <h1>My API Keys</h1>

          <p>
            Manage your API credentials and monitor their
            access across your applications.
          </p>
        </div>

        <button
          className="generate-key-button"
          onClick={() =>
            alert('API key generation will be connected to the backend next.')
          }
        >
          <Plus size={18} />
          Generate New Key
        </button>
      </div>

      {/* Statistics */}

      <div className="api-key-stats">

        <div className="api-key-stat-card">
          <div className="api-key-stat-icon blue">
            <KeyRound size={20} />
          </div>

          <div>
            <span>Total API Keys</span>
            <h3>{apiKeys.length.toString().padStart(2, '0')}</h3>
          </div>
        </div>

        <div className="api-key-stat-card">
          <div className="api-key-stat-icon green">
            <ShieldCheck size={20} />
          </div>

          <div>
            <span>Active Keys</span>
            <h3>{activeCount.toString().padStart(2, '0')}</h3>
          </div>
        </div>

        <div className="api-key-stat-card">
          <div className="api-key-stat-icon cyan">
            <Activity size={20} />
          </div>

          <div>
            <span>Total Requests</span>
            <h3>22,950</h3>
          </div>
        </div>

      </div>

      {/* API Keys Section */}

      <div className="api-keys-section">

        <div className="api-keys-section-header">
          <div>
            <h2>Your Credentials</h2>
            <p>Manage and monitor your generated API keys.</p>
          </div>

          <div className="api-keys-search">
            <Search size={17} />

            <input
              type="text"
              placeholder="Search API keys..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </div>
        </div>

        {/* Filters */}

        <div className="api-key-filters">
          {['ALL', 'ACTIVE', 'INACTIVE'].map((item) => (
            <button
              key={item}
              className={filter === item ? 'selected' : ''}
              onClick={() => setFilter(item)}
            >
              {item === 'ALL' ? 'All Keys' :
                item === 'ACTIVE' ? 'Active' : 'Inactive'}
            </button>
          ))}
        </div>

        {/* Key Cards */}

        <div className="api-key-list">

          {filteredKeys.map((item) => {
            const isVisible = visibleKeys.includes(item.id)
            const isCopied = copiedId === item.id

            return (
              <div className="api-key-card" key={item.id}>

                <div className="api-key-card-top">

                  <div className="api-key-name">
                    <div className="api-key-card-icon">
                      <KeyRound size={19} />
                    </div>

                    <div>
                      <h3>{item.name}</h3>
                      <span>API Access Credential</span>
                    </div>
                  </div>

                  <div className="api-key-card-actions">
                    <span
                      className={`api-key-status ${
                        item.status.toLowerCase()
                      }`}
                    >
                      <span className="status-dot" />
                      {item.status}
                    </span>

                    {item.status === 'ACTIVE' && (
                      <button
                        className="api-key-more"
                        title="Deactivate API key"
                        onClick={() => revokeKey(item.id)}
                      >
                        <MoreVertical size={19} />
                      </button>
                    )}
                  </div>

                </div>

                <div className="api-key-value-box">

                  <code>
                    {isVisible
                      ? item.key
                      : '•'.repeat(item.key.length)}
                  </code>

                  <div className="api-key-value-actions">

                    <button
                      title={isVisible ? 'Hide key' : 'Reveal key'}
                      onClick={() => toggleVisibility(item.id)}
                    >
                      {isVisible
                        ? <EyeOff size={17} />
                        : <Eye size={17} />}
                    </button>

                    <button
                      title="Copy API key"
                      onClick={() => copyKey(item)}
                    >
                      {isCopied
                        ? <Check size={17} />
                        : <Copy size={17} />}
                    </button>

                  </div>

                </div>

                <div className="api-key-card-footer">

                  <div>
                    <Clock size={14} />
                    <span>Created: {item.createdAt}</span>
                  </div>

                  <div>
                    <Activity size={14} />
                    <span>Last used: {item.lastUsed}</span>
                  </div>

                  <div>
                    <span className="request-count">
                      {item.requests} requests
                    </span>
                  </div>

                </div>

              </div>
            )
          })}

          {filteredKeys.length === 0 && (
            <div className="api-key-empty">
              <KeyRound size={32} />
              <h3>No API keys found</h3>
              <p>Try changing your search or filter.</p>
            </div>
          )}

        </div>

      </div>

      {/* Security Notice */}

      <div className="api-key-security-note">
        <div className="security-note-icon">
          <ShieldCheck size={21} />
        </div>

        <div>
          <h3>Keep your API keys secure</h3>
          <p>
            Never share your API keys publicly or expose them
            in client-side code. Store credentials securely.
          </p>
        </div>
      </div>

    </div>
  )
}

export default MyApiKeys
