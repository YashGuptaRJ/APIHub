import { NavLink, useParams } from 'react-router-dom'
import { CodeXml } from 'lucide-react'
import Topbar from '../../components/navigation/Topbar'
import ApiApprovals from './ApiApprovals'
import '../../styles/dashboard-layout.css'
import '../../styles/sidebar.css'

const sections = { overview: 'Overview', approvals: 'API Approvals', users: 'User Management', monitoring: 'Platform Monitoring' }

export default function AdminDashboard() {
  const { section = 'overview' } = useParams()
  return (
    <div className="dashboard-layout">
      <aside className="sidebar">
        <div className="sidebar-brand"><CodeXml size={32} /> APIHub</div>
        <nav>
          {Object.entries(sections).map(([key, label]) => (
            <NavLink key={key} to={key === 'overview' ? '/admin' : `/admin/${key}`} end className="sidebar-link">{label}</NavLink>
          ))}
        </nav>
      </aside>
      <div className="dashboard-main">
        <Topbar />
        <main className="dashboard-content">
          <h1>{sections[section] ?? 'Not found'}</h1>
          {section === 'approvals' ? <ApiApprovals /> : <p>This section is coming soon.</p>}
        </main>
      </div>
    </div>
  )
}
