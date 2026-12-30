
import { Search, Bell, ChevronDown } from 'lucide-react'
import '../../styles/topbar.css'

function Topbar() {
  return (
    <header className="topbar">
      <div className="topbar-search">
        <Search size={17} />

        <input
          type="text"
          placeholder="Search APIs..."
          aria-label="Search APIs"
        />
      </div>

      <div className="topbar-actions">
        <button
          className="topbar-icon-button"
          aria-label="Notifications"
          type="button"
        >
          <Bell size={18} />
          <span className="notification-dot" />
        </button>

        <div className="topbar-divider" />

        <button className="topbar-user" type="button">
          <div className="topbar-avatar">YG</div>

          <span className="topbar-user-name">Yash Gupta</span>

          <ChevronDown size={15} />
        </button>
      </div>
    </header>
  )
}

export default Topbar
