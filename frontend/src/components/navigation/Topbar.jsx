import { useState } from 'react'
import { Search, Bell, ChevronDown } from 'lucide-react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import '../../styles/topbar.css'
import '../../styles/auth.css'

export default function Topbar() {
  const navigate = useNavigate()
  const { user, logout } = useAuth()
  const [open, setOpen] = useState(false)
  const search = (e) => {
    e.preventDefault()
    const q = new FormData(e.currentTarget).get('q').trim()
    if (q) navigate(`/explore?q=${encodeURIComponent(q)}`)
  }

  return (
    <header className="topbar">
      {user.role === 'ADMIN' ? <span /> : (
        <form className="topbar-search" onSubmit={search}>
          <Search size={18} />
          <input name="q" placeholder="Search APIs..." aria-label="Search APIs" />
        </form>
      )}
      <div className="topbar-actions">
        <button type="button" className="topbar-bell" aria-label="Notifications"><Bell size={19} /><i /></button>
        <div className="user-menu">
          <button type="button" className="topbar-user" onClick={() => setOpen(!open)} aria-expanded={open}>
            <b>{user.name.charAt(0).toUpperCase()}</b><span>{user.name}</span><ChevronDown size={15} />
          </button>
          {open && (
            <div className="user-menu-panel">
              <div>{user.email}</div>
              <div>Role: {user.role}</div>
              <button type="button" className="auth-submit" onClick={logout}>Logout</button>
            </div>
          )}
        </div>
      </div>
    </header>
  )
}
