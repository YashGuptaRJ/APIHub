import { useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router-dom'
import { CodeXml } from 'lucide-react'
import { useAuth, homeFor } from '../../context/AuthContext'
import '../../styles/auth.css'

export function AuthShell({ title, subtitle, children }) {
  return (
    <div className="auth-page">
      <Link to="/" className="auth-brand"><CodeXml size={30} /> APIHub</Link>
      <div className="auth-card">
        <h1>{title}</h1>
        <p>{subtitle}</p>
        {children}
      </div>
    </div>
  )
}

export function Field({ label, ...props }) {
  return <label className="auth-field">{label}<input required {...props} /></label>
}

export default function Login() {
  const { user, login } = useAuth()
  const { state } = useLocation()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  if (user) return <Navigate to={homeFor(user.role)} replace />

  async function submit(e) {
    e.preventDefault()
    const { email, password } = Object.fromEntries(new FormData(e.currentTarget))
    setError('')
    setBusy(true)
    try {
      await login(email.trim(), password)
    } catch (err) {
      const status = err.response?.status
      if (!err.response) setError(err.request ? 'Cannot reach the server.' : err.message)
      else if (status === 401) setError('Invalid email or password.')
      else setError('Sign in failed. Check your email and password, then try again.')
      setBusy(false)
    }
  }

  return (
    <AuthShell title="Welcome back" subtitle="Sign in to your APIHub account.">
      {state?.message && <div className="auth-success" role="status">{state.message}</div>}
      {error && <div className="auth-error" role="alert">{error}</div>}
      <form onSubmit={submit}>
        <Field label="Email" name="email" type="email" autoComplete="email" />
        <Field label="Password" name="password" type="password" autoComplete="current-password" />
        <button className="auth-submit" disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</button>
      </form>
      <p className="auth-links">New here? <Link to="/register">Create an account</Link> or <Link to="/register/provider">join as a provider</Link></p>
    </AuthShell>
  )
}
