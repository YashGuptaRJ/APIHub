import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { CodeXml, Code, Users, Briefcase, Rocket, GraduationCap, LayoutGrid, Search, ArrowRight, ChevronRight, ChevronDown, Sun } from 'lucide-react';
import { homeFor, useAuth } from '../../context/AuthContext';
import '../../styles/landing-page.css';

// [id, icon, title, what a click does, destination]
const ROLES = [
  ['PROVIDER', Code, 'API Provider', 'Register and publish your APIs', '/register/provider'],
  ['CONSUMER', Users, 'API Consumer', 'Create an account to use APIs', '/register'],
  ['BUSINESS', Briefcase, 'Business', 'See how plans and billing work', '/docs#subscriptions'],
  ['FOUNDER', Rocket, 'Startup Founder', 'Follow the getting started guide', '/docs#getting-started'],
  ['DEVELOPER', GraduationCap, 'Developer', 'Learn to call APIs with a key', '/docs#authentication'],
  ['OTHER', LayoutGrid, 'Other', 'Read what APIHub is', '/docs#introduction'],
];

export default function LandingPage() {
  const [theme, setTheme] = useState('dark');
  const { user } = useAuth();
  const [query, setQuery] = useState('');
  const navigate = useNavigate();
  const [status, setStatus] = useState('');

  // signed-in users skip the registration pages
  const open = (path) => navigate(user && path.startsWith('/register') ? homeFor(user.role) : path);

  function search(e) {
    e.preventDefault();
    if (!query.trim()) return setStatus('Type an API name to search.');
    navigate(`/explore?q=${encodeURIComponent(query.trim())}`);
  }

  return (
    <div className={`apihub ${theme}`}>
      <div className="ah-clouds" /><div className="ah-wave" />
      <header className="ah-header">
        <Link className="ah-logo" to="/"><CodeXml size="1.6em" /><span>APIHub</span></Link>
        <nav className="ah-nav">
          <details className="ah-menu">
            <summary>Explore APIs <ChevronDown size="1.2em" /></summary>
            <div>
              <Link to="/explore?q=Payments">Payments</Link>
              <Link to="/explore?q=Maps">Maps</Link>
              <Link to="/explore?q=AI">AI and data</Link>
            </div>
          </details>
          <Link to="/register/provider">For Providers</Link>
          <Link to="/docs#subscriptions">Pricing</Link>
          <Link to="/docs">Docs</Link>
          <Link to="/docs#introduction">About</Link>
        </nav>
        <div className="ah-actions">
          <button aria-label="Switch light or dark theme"
            onClick={() => setTheme(theme === 'dark' ? 'light' : 'dark')}><Sun size="1.6em" /></button>
          <Link className="ah-login" to="/login">Login</Link>
          <Link className="ah-btn" to="/dashboard">Get Started <ArrowRight size="1.2em" /></Link>
        </div>
      </header>

      <main className="ah-main">
        <h1>Let’s get you set up</h1>
        <p className="ah-sub">Tell us a little about yourself</p>
        <form className="ah-search" onSubmit={search}>
          <Search size="1.6em" />
          <input type="search" value={query} onChange={e => setQuery(e.target.value)}
            placeholder="Search for APIs..." aria-label="Search for APIs" />
          <button className="ah-btn">Search <ArrowRight size="1.2em" /></button>
        </form>
        <div className="ah-roles">
          {ROLES.map(([id, Icon, name, text, path]) => (
            <button type="button" className="ah-role" key={id} onClick={() => open(path)}>
              <Icon /><span>{name}<small>{text}</small></span><ChevronRight size="1em" />
            </button>
          ))}
        </div>
        <div className="ah-trust">Trusted by industry leaders</div>
        <div className="ah-partners">
          {[1, 2, 3, 4, 5, 6].map(n => <span key={n}>Partner {n}</span>)}
        </div>
        <p className="ah-status" role="status">{status}</p>
      </main>
    </div>
  );
}
