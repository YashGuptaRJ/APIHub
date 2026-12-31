import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { api, useAuth, homeFor } from '../../context/AuthContext'
import { AuthShell, Field } from './Login'

export default function Register({ provider = false }) {
  const { user } = useAuth()
  const navigate = useNavigate()
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  if (user) return <Navigate to={homeFor(user.role)} replace />

  async function submit(e) {
    e.preventDefault()
    const { name, email, password, confirm } = Object.fromEntries(new FormData(e.currentTarget))
    if (!name.trim()) return setError('Enter your name.')
    if (password.length < 8) return setError('Password must be at least 8 characters.')
    if (password !== confirm) return setError('Passwords do not match.')
    setError('')
    setBusy(true)
    try {
      const url = provider ? '/api/auth/register/provider' : '/api/auth/register'
      const { data } = await api.post(url, { name: name.trim(), email: email.trim(), password })
      navigate('/login', { state: { message: data } })
    } catch (err) {
      if (!err.response) setError('Cannot reach the server.')
      else if (err.response.status === 409) setError(err.response.data)
      else setError('Registration failed. This email may already be registered.')
      setBusy(false)
    }
  }

  return (
    <AuthShell
      title={provider ? 'Become an API provider' : 'Create your account'}
      subtitle={provider ? 'Publish and manage your APIs.' : 'Discover and use APIs.'}
    >
      <div className="auth-tabs">
        <Link to="/register" className={provider ? '' : 'active'}>Developer</Link>
        <Link to="/register/provider" className={provider ? 'active' : ''}>Provider</Link>
      </div>
      {error && <div className="auth-error" role="alert">{error}</div>}
      <form onSubmit={submit}>
        <Field label="Name" name="name" maxLength={100} autoComplete="name" />
        <Field label="Email" name="email" type="email" maxLength={150} autoComplete="email" />
        <Field label="Password" name="password" type="password" autoComplete="new-password" />
        <Field label="Confirm password" name="confirm" type="password" autoComplete="new-password" />
        <button className="auth-submit" disabled={busy}>{busy ? 'Creating account…' : 'Create account'}</button>
      </form>
      <p className="auth-links">Already registered? <Link to="/login">Sign in</Link></p>
    </AuthShell>
  )
}
