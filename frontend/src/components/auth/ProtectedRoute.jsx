import { Navigate } from 'react-router-dom'
import { useAuth, homeFor } from '../../context/AuthContext'
import '../../styles/auth.css'

export default function ProtectedRoute({ roles, children }) {
  const { user, loading, offline } = useAuth()

  if (loading) return <div className="auth-page"><div className="auth-spinner" aria-label="Loading" /></div>
  if (!user && offline) {
    return (
      <div className="auth-page">
        <div className="auth-card">
          <p>Could not reach the server.</p>
          <button className="auth-submit" onClick={() => window.location.reload()}>Retry</button>
        </div>
      </div>
    )
  }
  if (!user) return <Navigate to="/login" replace />
  if (!roles.includes(user.role)) return <Navigate to={homeFor(user.role)} replace />
  return children
}
