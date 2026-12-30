import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Code, Users, Briefcase, Rocket, GraduationCap, LayoutGrid, Search, ArrowRight, ChevronRight, ChevronDown, Sun } from 'lucide-react';
import '../../styles/landing-page.css';

const ROLES = [
  ['PROVIDER', Code, 'API Provider', 'Publish and monetize your APIs'],
  ['CONSUMER', Users, 'API Consumer', 'Discover and use powerful APIs'],
  ['BUSINESS', Briefcase, 'Business', 'Integrate APIs for your business'],
  ['FOUNDER', Rocket, 'Startup Founder', 'Build and scale with APIs'],
  ['DEVELOPER', GraduationCap, 'Developer', 'Explore APIs for development'],
  ['OTHER', LayoutGrid, 'Other', 'Explore more options'],
];

export default function LandingPage() {
  const [theme, setTheme] = useState('dark');
  const [role, setRole] = useState(null);
  const [query, setQuery] = useState('');
  const navigate = useNavigate();
  const [status, setStatus] = useState('');

  function search(e) {
    e.preventDefault();
    if (!query.trim()) return setStatus('Type an API name to search.');
    navigate(`/explore?q=${encodeURIComponent(query.trim())}`);
  }

  return (
    <div className={`apihub ${theme}`}>
      <div className="ah-clouds" /><div className="ah-wave" />
      <header className="ah-header">
        <Link className="ah-logo" to="/"><i /><span>API<b>Hub</b></span></Link>
        <nav className="ah-nav">
          <details className="ah-menu">
            <summary>Explore APIs <ChevronDown size="1.2em" /></summary>
            <div>
              <Link to="/explore?q=Payments">Payments</Link>
              <Link to="/explore?q=Maps">Maps</Link>
              <Link to="/explore?q=AI">AI and data</Link>
            </div>
          </details>
          <a>For Providers</a>
          <Link to="/subscriptions">Pricing</Link>
          <Link to="/documentation">Docs</Link>
          <a>About</a>
        </nav>
        <div className="ah-actions">
          <button aria-label="Switch light or dark theme"
            onClick={() => setTheme(theme === 'dark' ? 'light' : 'dark')}><Sun size="1.6em" /></button>
          <button className="ah-login">Login</button>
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
          {ROLES.map(([id, Icon, name, text]) => (
            <button type="button" className="ah-role" key={id} aria-pressed={role === id}
              onClick={() => { setRole(id); setStatus(`${name} selected`); }}>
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