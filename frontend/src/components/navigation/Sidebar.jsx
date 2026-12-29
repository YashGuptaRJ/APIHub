
import {
  LayoutDashboard,
  Compass,
  BookOpen,
  KeyRound,
  CreditCard,
  BarChart3,
  Settings,
  ShieldCheck,
  Code2,
  ChevronLeft,
} from 'lucide-react'

import { NavLink } from 'react-router-dom'
import '../../styles/sidebar.css'

const menuItems = [
  { label: 'Overview', icon: LayoutDashboard, path: '/dashboard' },
  { label: 'Explore APIs', icon: Compass, path: '/explore' },
  { label: 'Documentation', icon: BookOpen, path: '/documentation' },
  { label: 'My API Keys', icon: KeyRound, path: '/keys' },
  { label: 'Subscriptions', icon: CreditCard, path: '/subscriptions' },
  { label: 'Analytics', icon: BarChart3, path: '/analytics' },
]

function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <div className="brand-icon">
          <Code2 size={23} />
        </div>

        <div className="brand-name">
          <h2>APIHub</h2>
          <span>DEVELOPER PLATFORM</span>
        </div>
      </div>

      <div className="sidebar-section">
        <span className="sidebar-label">WORKSPACE</span>

        <nav className="sidebar-menu">
          {menuItems.map((item) => {
            const Icon = item.icon

            return (
              <NavLink
                to={item.path}
                key={item.label}
                className={({ isActive }) =>
                  `sidebar-link ${isActive ? 'active' : ''}`
                }
              >
                <Icon size={19} strokeWidth={1.8} />
                <span>{item.label}</span>
              </NavLink>
            )
          })}
        </nav>
      </div>

      <div className="sidebar-bottom">
        <a href="#" className="sidebar-link">
          <Settings size={19} />
          <span>Settings</span>
        </a>

        <a href="#" className="sidebar-link">
          <ShieldCheck size={19} />
          <span>Security</span>
        </a>

        <div className="sidebar-profile">
          <div className="profile-avatar">YG</div>
          <div className="profile-info">
            <strong>Developer</strong>
            <span>Free Account</span>
          </div>
          <ChevronLeft size={17} className="profile-arrow" />
        </div>
      </div>
    </aside>
  )
}

export default Sidebar
