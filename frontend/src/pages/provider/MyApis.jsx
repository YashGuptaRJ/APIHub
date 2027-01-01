import { useEffect, useState } from 'react'
import { Link, useLocation } from 'react-router-dom'
import providerApiService from '../../services/providerApiService'
import Badge from '../../components/common/Badge'
import { date, money, errorMessage } from '../../utils/format'
import ApiForm from './ApiForm'
import '../../styles/subscriptions-billing.css'
import './provider.css'

const statusText = {
  PENDING: 'Waiting for admin review. You can still edit or delete it.',
  APPROVED: 'Live in the marketplace. Details can no longer be edited.',
  REJECTED: 'Not approved. No reason is recorded. You can publish a corrected version as a new API.',
}

export default function MyApis() {
  const { state } = useLocation()
  const [apis, setApis] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState(state?.notice ?? '')
  const [open, setOpen] = useState(null)
  const [editing, setEditing] = useState(null)
  const [confirming, setConfirming] = useState(null)
  const [busy, setBusy] = useState(false)
  const [version, setVersion] = useState(0)

  useEffect(() => {
    let active = true
    providerApiService.getMine()
      .then(({ data }) => {
        if (!active) return
        setApis([...data].sort((a, b) => b.id - a.id))
      })
      .catch((e) => active && setError(errorMessage(e, 'Could not load your APIs.')))
    return () => { active = false }
  }, [version])

  const reload = () => { setError(''); setVersion((v) => v + 1) }

  async function update(id, body) {
    await providerApiService.update(id, body)
    setEditing(null)
    setNotice('Changes saved.')
    reload()
  }

  async function remove(id) {
    if (confirming !== id) return setConfirming(id)
    setBusy(true)
    setNotice('')
    setError('')
    try {
      await providerApiService.remove(id)
      setNotice('API deleted.')
    } catch (e) {
      setError(errorMessage(e, 'Could not delete the API.'))
    } finally {
      setBusy(false)
      setConfirming(null)
      setVersion((v) => v + 1)
    }
  }

  return (
    <div className="sb">
      <header className="sb-row">
        <div>
          <h1>My <span>APIs</span></h1>
          <p>Track approval status and manage your submissions.</p>
        </div>
        <div className="pv-actions">
          <button className="sb-ghost" onClick={reload}>Refresh</button>
          <Link to="/provider/publish" className="sb-primary">Publish API</Link>
        </div>
      </header>

      {notice && <div className="pv-notice" role="status">{notice}</div>}
      {error && <div className="sb-error" role="alert">{error}</div>}
      {!apis && !error && <div className="sb-card sb-empty">Loading your APIs…</div>}
      {apis?.length === 0 && (
        <div className="sb-card sb-empty">
          <h3>No APIs yet</h3>
          <p>Publish your first API to send it for review.</p>
        </div>
      )}

      {apis?.map((item) => (
        <article className="sb-card" key={item.id}>
          <div className="sb-row">
            <h3>{item.name}</h3>
            <Badge status={item.status} />
          </div>
          <p>{item.category} · Submitted {date(item.createdAt)}</p>
          <p>{statusText[item.status]}</p>

          {editing === item.id ? (
            <ApiForm initial={item} submitLabel="Save changes" onSubmit={(body) => update(item.id, body)} onCancel={() => setEditing(null)} />
          ) : (
            <>
              {open === item.id && (
                <dl className="pv-details">
                  <dt>Description</dt><dd>{item.description}</dd>
                  <dt>Base URL</dt><dd>{item.baseUrl}</dd>
                  <dt>Listed price</dt><dd>{money(item.price)}</dd>
                </dl>
              )}
              <div className="pv-actions">
                <button className="sb-ghost" onClick={() => setOpen(open === item.id ? null : item.id)}>
                  {open === item.id ? 'Hide details' : 'View details'}
                </button>
                {item.status === 'PENDING' && (
                  <>
                    <button className="sb-ghost" onClick={() => setEditing(item.id)} disabled={busy}>Edit</button>
                    <button className="sb-danger" onClick={() => remove(item.id)} disabled={busy}>
                      {confirming === item.id ? 'Confirm delete' : 'Delete'}
                    </button>
                  </>
                )}
              </div>
            </>
          )}
        </article>
      ))}
    </div>
  )
}
