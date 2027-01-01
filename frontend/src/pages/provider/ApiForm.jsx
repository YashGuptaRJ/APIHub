import { useRef, useState } from 'react'
import { errorMessage } from '../../utils/format'

const empty = { name: '', description: '', baseUrl: '', category: '', price: '' }
const fields = [
  ['name', 'API name', 150, 'Weather Forecast API'],
  ['category', 'Category', 100, 'Weather'],
  ['baseUrl', 'Base URL', 255, 'https://api.example.com/v1'],
  ['price', 'Listed price (INR)', 12, '0'],
  ['description', 'Description', 500, 'What does your API do?'],
]

function validate(values) {
  const errors = {}
  for (const [key, label] of fields) {
    if (!String(values[key]).trim()) errors[key] = `${label} is required.`
  }
  if (!errors.baseUrl) {
    try {
      const url = new URL(values.baseUrl.trim())
      if (!['http:', 'https:'].includes(url.protocol) || url.username || url.search || url.hash) throw new Error()
    } catch {
      errors.baseUrl = 'Enter an http or https URL without a query string.'
    }
  }
  if (!errors.price && !(Number(values.price) >= 0)) errors.price = 'Enter a number that is 0 or more.'
  return errors
}

export default function ApiForm({ initial, submitLabel, onSubmit, onCancel }) {
  const [values, setValues] = useState(() => (initial
    ? Object.fromEntries(Object.keys(empty).map((k) => [k, initial[k] ?? '']))
    : empty))
  const [errors, setErrors] = useState({})
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const lock = useRef(false)

  async function submit(event) {
    event.preventDefault()
    if (lock.current) return
    const found = validate(values)
    setErrors(found)
    setError('')
    if (Object.keys(found).length) return
    lock.current = true
    setBusy(true)
    try {
      await onSubmit({ ...values, price: Number(values.price) })
    } catch (e) {
      setError(errorMessage(e, 'Could not save the API. Please try again.'))
    } finally {
      lock.current = false
      setBusy(false)
    }
  }

  return (
    <form className="pv-form" onSubmit={submit} noValidate>
      {error && <div className="sb-error" role="alert">{error}</div>}
      {fields.map(([key, label, max, placeholder]) => {
        const Field = key === 'description' ? 'textarea' : 'input'
        return (
          <label key={key} className={key === 'description' || key === 'baseUrl' ? 'pv-wide' : ''}>
            {label}
            <Field
              value={values[key]}
              maxLength={max}
              placeholder={placeholder}
              rows={key === 'description' ? 4 : undefined}
              inputMode={key === 'price' ? 'decimal' : undefined}
              aria-invalid={Boolean(errors[key])}
              onChange={(e) => setValues((v) => ({ ...v, [key]: e.target.value }))}
            />
            {errors[key] && <span className="pv-field-error">{errors[key]}</span>}
          </label>
        )
      })}
      <div className="pv-actions pv-wide">
        <button type="submit" className="sb-primary" disabled={busy}>{busy ? 'Saving…' : submitLabel}</button>
        {onCancel && <button type="button" className="sb-ghost" onClick={onCancel} disabled={busy}>Cancel</button>}
      </div>
    </form>
  )
}
