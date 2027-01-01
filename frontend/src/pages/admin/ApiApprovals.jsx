import { useEffect, useState } from 'react'
import providerApiService from '../../services/providerApiService'
import { date, money, errorMessage } from '../../utils/format'
import '../../styles/subscriptions-billing.css'
import '../provider/provider.css'

export default function ApiApprovals() {
  const [apis, setApis] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [busy, setBusy] = useState(false)
  const [version, setVersion] = useState(0)

  useEffect(() => {
    let active = true
    providerApiService.getPending()
      .then(({ data }) => active && setApis(data))
      .catch((e) => active && setError(errorMessage(e, 'Could not load pending APIs.')))
    return () => { active = false }
  }, [version])

  async function review(item, action) {
    setBusy(true)
    setError('')
    setNotice('')
    try {
      await providerApiService[action](item.id)
      setNotice(`${item.name} ${action === 'approve' ? 'approved' : 'rejected'}.`)
    } catch (e) {
      setError(errorMessage(e, 'Could not update the API.'))
    } finally {
      setBusy(false)
      setVersion((v) => v + 1)
    }
  }

  return (
    <div className="sb">
      {notice && <div className="pv-notice" role="status">{notice}</div>}
      {error && <div className="sb-error" role="alert">{error} <button className="sb-ghost" onClick={() => { setError(''); setVersion((v) => v + 1) }}>Retry</button></div>}
      {!apis && !error && <div className="sb-card sb-empty">Loading pending APIs…</div>}
      {apis?.length === 0 && <div className="sb-card sb-empty">No APIs are waiting for review.</div>}
      {apis?.map((item) => (
        <article className="sb-card" key={item.id}>
          <h3>{item.name}</h3>
          <p>{item.category} · Submitted {date(item.createdAt)}</p>
          <dl className="pv-details">
            <dt>Description</dt><dd>{item.description}</dd>
            <dt>Base URL</dt><dd>{item.baseUrl}</dd>
            <dt>Listed price</dt><dd>{money(item.price)}</dd>
          </dl>
          <div className="pv-actions">
            <button className="sb-primary" disabled={busy} onClick={() => review(item, 'approve')}>Approve</button>
            <button className="sb-danger" disabled={busy} onClick={() => review(item, 'reject')}>Reject</button>
          </div>
        </article>
      ))}
    </div>
  )
}
