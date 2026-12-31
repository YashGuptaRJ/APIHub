import { useEffect } from 'react'
import { Link, useLocation } from 'react-router-dom'
import { CodeXml, ArrowRight } from 'lucide-react'
import Documentation from '../user/Documentation'
import { homeFor, useAuth } from '../../context/AuthContext'
import '../../styles/landing-page.css'
import '../../styles/public-docs.css'

export default function PublicDocs() {
  const { user } = useAuth()
  const { hash } = useLocation()

  // open the right section for links like /docs#authentication
  useEffect(() => {
    if (hash) document.getElementById(hash.slice(1))?.scrollIntoView()
    else window.scrollTo(0, 0)
  }, [hash])

  return (
    <div className="pd">
      <div className="ah-clouds" />
      <header className="pd-header">
        <Link className="pd-logo" to="/"><CodeXml size={26} /> APIHub</Link>
        <nav>
          <Link to="/">Home</Link>
          <Link to="/explore">Explore APIs</Link>
          {!user && <Link to="/login">Login</Link>}
          <Link className="pd-btn" to={user ? homeFor(user.role) : '/register'}>
            {user ? 'Dashboard' : 'Sign up'} <ArrowRight size={15} />
          </Link>
        </nav>
      </header>
      <main className="pd-main"><Documentation /></main>
    </div>
  )
}
