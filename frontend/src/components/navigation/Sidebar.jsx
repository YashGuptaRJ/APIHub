import { House, LayoutGrid, CreditCard, KeyRound, BarChart3, Wallet, Star, Settings, CodeXml, Rocket, ArrowRight, Boxes, Upload } from 'lucide-react'
import { Link, NavLink } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext'
import '../../styles/sidebar.css'

const menu = [
  ['Dashboard', House, '/dashboard'],
  ['Browse APIs', LayoutGrid, '/explore'],
  ['My Subscriptions', CreditCard, '/subscriptions'],
  ['API Keys', KeyRound, '/keys'],
  ['Usage Analytics', BarChart3, '/dashboard#api-usage-overview', true],
  ['Billing & Payments', Wallet, '/billing'],
  ['Ratings & Reviews', Star],
  ['Settings', Settings],
]

const providerMenu = [
  ['My APIs', Boxes, '/provider/apis'],
  ['Publish API', Upload, '/provider/publish'],
]

export default function Sidebar() {
  const { user } = useAuth()
  const items = user.role === 'API_PROVIDER' ? [...menu, ...providerMenu] : menu
  return (
    <aside className="sidebar">
      <Link to="/" className="sidebar-brand"><CodeXml size={32} /> APIHub</Link>
      <nav>
        {items.map(([label, Icon, path, plain]) => {
          const content = <><Icon size={18} /><span>{label}</span></>
          if (!path) return <span key={label} className="sidebar-link disabled" title="Coming soon">{content}</span>
          const Item = plain ? Link : NavLink
          return <Item key={label} to={path} className="sidebar-link">{content}</Item>
        })}
      </nav>
      <div className="sidebar-promo">
        <Rocket size={28} />
        <h3>Explore More APIs</h3>
        <p>Discover powerful APIs for your next project.</p>
        <Link to="/explore">Browse Now <ArrowRight size={14} /></Link>
      </div>
    </aside>
  )
}
