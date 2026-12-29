
import {
  Search,
  Bell,
  ChevronDown,
  Command,
} from 'lucide-react'

import '../../styles/topbar.css'

function Topbar() {
  return (
    <header className="topbar">
      <div className="topbar-search">
        <Search size={18} />

        <input
          type="text"
          placeholder="Search APIs, documentation..."
        />

        <div className="search-shortcut">
          <Command size={12} />
          <span>K</span>
        </div>
      </div>

      <div className="topbar-actions">
        <button className="topbar-icon-button" aria-label="Notifications">
          <Bell size={19} />
          <span className="notification-dot"></span>
        </button>

        <div className="topbar-divider"></div>

        <button className="topbar-user">
          <div className="topbar-avatar">YG</div>

          <div className="topbar-user-info">
            <strong>Developer</strong>
            <span>Personal Workspace</span>
          </div>

          <ChevronDown size={16} />
        </button>
      </div>
    </header>
  )
}

export default Topbar
