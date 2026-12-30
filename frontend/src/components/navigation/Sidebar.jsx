
import {
  LayoutDashboard,
  Compass,
  CreditCard,
  KeyRound,
  BarChart3,
  Star,
  Settings,
  Code2,
  Rocket,
  ArrowUpRight,
} from 'lucide-react'
import { NavLink } from 'react-router-dom'
import '../../styles/sidebar.css'

const menuItems = [
  {
    label: 'Dashboard',
    icon: LayoutDashboard,
    path: '/dashboard',
  },
  {
    label: 'Browse APIs',
    icon: Compass,
    path: '/explore',
  },
  {
    label: 'My Subscriptions',
    icon: CreditCard,
    path: '/subscriptions',
  },
  {
    label: 'API Keys',
    icon: KeyRound,
    path: '/keys',
  },
  {
    label: 'Usage Analytics',
    icon: BarChart3,
    path: '/dashboard#api-usage-overview',
  },
  {
    label: 'Billing & Payments',
    icon: CreditCard,
    path: '/subscriptions',
  },
  {
    label: 'Ratings & Reviews',
    icon: Star,
    path: '/explore',
  },
  {
    label: 'Settings',
    icon: Settings,
    path: '/dashboard',
  },
]

function Sidebar() {
  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <div className="sidebar-brand-icon">
          <Code2 size={23} strokeWidth={2.5} />
        </div>

        <div className="sidebar-brand-text">
          <h2>APIHub</h2>
        </div>
      </div>

      <nav className="sidebar-navigation">
        <p className="sidebar-section-label">MENU</p>

        <div className="sidebar-menu">
          {menuItems.map((item) => {
            const Icon = item.icon

            return (
              <NavLink
                key={item.label}
                to={item.path}
                end={item.path === '/dashboard'}
                className={({ isActive }) =>
                  `sidebar-link ${isActive ? 'active' : ''}`
                }
              >
                <Icon size={18} strokeWidth={1.9} />
                <span>{item.label}</span>
              </NavLink>
            )
          })}
        </div>
      </nav>

      <div className="sidebar-promo">
        <div className="sidebar-promo-icon">
          <Rocket size={20} />
        </div>

        <h3>Explore More APIs</h3>

        <p>
          Discover powerful APIs and expand what you can build.
        </p>

        <NavLink to="/explore" className="sidebar-promo-button">
          Browse Now
          <ArrowUpRight size={14} />
        </NavLink>
      </div>
    </aside>
  )
}

export default Sidebar
