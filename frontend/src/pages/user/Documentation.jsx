
import { useState } from 'react'
import {
  BookOpen,
  Rocket,
  KeyRound,
  CreditCard,
  Activity,
  ShieldCheck,
  Search,
  ArrowRight,
  Code2,
  Zap,
  Globe,
  Terminal,
  ChevronRight,
  Layers3,
  Copy,
  Check,
} from 'lucide-react'

import './documentation.css'

const documentationSections = [
  {
    id: 'introduction',
    title: 'Introduction',
    icon: BookOpen,
    description: 'Understand the APIHub platform and its ecosystem.',
  },
  {
    id: 'getting-started',
    title: 'Getting Started',
    icon: Rocket,
    description: 'Create an account and start exploring APIs.',
  },
  {
    id: 'authentication',
    title: 'Authentication',
    icon: KeyRound,
    description: 'Learn about API keys and secure access.',
  },
  {
    id: 'subscriptions',
    title: 'Plans & Billing',
    icon: CreditCard,
    description: 'Understand plans, subscriptions and payments.',
  },
  {
    id: 'analytics',
    title: 'Usage & Analytics',
    icon: Activity,
    description: 'Monitor requests and understand API usage.',
  },
  {
    id: 'security',
    title: 'Security',
    icon: ShieldCheck,
    description: 'Follow best practices for secure integration.',
  },
]

const features = [
  {
    icon: Globe,
    title: 'Discover APIs',
    description: 'Explore APIs across multiple categories from one centralized marketplace.',
    color: 'blue',
  },
  {
    icon: KeyRound,
    title: 'Secure Access',
    description: 'Generate and manage API keys to access subscribed services.',
    color: 'purple',
  },
  {
    icon: Zap,
    title: 'Usage Tracking',
    description: 'Track API requests and monitor consumption through usage analytics.',
    color: 'cyan',
  },
  {
    icon: Layers3,
    title: 'Unified Platform',
    description: 'Manage subscriptions, billing and API integrations in one place.',
    color: 'green',
  },
]

function Documentation() {
  const [search, setSearch] = useState('')
  const [copied, setCopied] = useState(false)

  const filteredSections = documentationSections.filter((section) =>
    `${section.title} ${section.description}`
      .toLowerCase()
      .includes(search.toLowerCase())
  )

  const copyExample = async () => {
    const example = `curl -X GET "https://api.example.com/v1/resource" \\
  -H "x-api-key: YOUR_API_KEY"`

    try {
      await navigator.clipboard.writeText(example)
      setCopied(true)
      setTimeout(() => setCopied(false), 1800)
    } catch {
      setCopied(false)
    }
  }

  return (
    <div className="documentation-page">

      {/* Hero */}
      <section className="docs-hero">
        <div className="docs-hero-content">
          <span className="docs-eyebrow">
            <BookOpen size={14} />
            APIHUB DEVELOPER CENTER
          </span>

          <h1>
            Everything you need
            <span> to build with APIHub.</span>
          </h1>

          <p>
            Learn how to discover APIs, manage subscriptions,
            authenticate requests and build powerful integrations
            with the APIHub platform.
          </p>

          <div className="docs-hero-actions">
            <a href="#getting-started" className="docs-primary-button">
              Get Started <ArrowRight size={17} />
            </a>

            <a href="#introduction" className="docs-secondary-button">
              Explore Documentation
            </a>
          </div>

          <div className="docs-hero-meta">
            <span><Check size={14} /> Developer friendly</span>
            <span><Check size={14} /> Easy integration</span>
            <span><Check size={14} /> Secure access</span>
          </div>
        </div>

        <div className="docs-hero-visual">
          <div className="docs-orbit docs-orbit-one"></div>
          <div className="docs-orbit docs-orbit-two"></div>

          <div className="docs-floating-icon docs-float-one">
            <Code2 size={22} />
          </div>

          <div className="docs-floating-icon docs-float-two">
            <Zap size={21} />
          </div>

          <div className="docs-code-window">
            <div className="docs-window-header">
              <div className="docs-window-dots">
                <i></i><i></i><i></i>
              </div>
              <span>APIHub / request.js</span>
            </div>

            <div className="docs-window-code">
              <div><span className="code-muted">01</span> <span className="code-purple">const</span> api = <span className="code-blue">new</span> APIHub()</div>
              <div><span className="code-muted">02</span></div>
              <div><span className="code-muted">03</span> <span className="code-purple">const</span> response = <span className="code-purple">await</span> api.</div>
              <div><span className="code-muted">04</span> &nbsp; .request(<span className="code-green">'/v1/data'</span>)</div>
              <div><span className="code-muted">05</span></div>
              <div><span className="code-muted">06</span> console.log(response)</div>
            </div>

            <div className="docs-code-status">
              <span><span className="docs-status-dot"></span> Developer workspace</span>
              <span>APIHub</span>
            </div>
          </div>
        </div>
      </section>

      {/* Quick Stats */}
      <section className="docs-stats">
        <div>
          <span className="docs-stat-icon"><BookOpen size={19} /></span>
          <div><strong>Developer Guides</strong><span>Learn the platform</span></div>
        </div>
        <div>
          <span className="docs-stat-icon"><Code2 size={19} /></span>
          <div><strong>Code Examples</strong><span>Understand integrations</span></div>
        </div>
        <div>
          <span className="docs-stat-icon"><ShieldCheck size={19} /></span>
          <div><strong>Best Practices</strong><span>Build securely</span></div>
        </div>
      </section>

      {/* Documentation Navigation */}
      <section className="docs-main-section">
        <div className="docs-section-heading">
          <div>
            <span className="docs-section-eyebrow">LEARN THE PLATFORM</span>
            <h2>Documentation</h2>
            <p>Everything explained, one step at a time.</p>
          </div>

          <div className="docs-search">
            <Search size={17} />
            <input
              type="text"
              placeholder="Search documentation..."
              value={search}
              onChange={(event) => setSearch(event.target.value)}
            />
          </div>
        </div>

        <div className="docs-content-grid">
          <aside className="docs-navigation">
            <span className="docs-nav-heading">ON THIS PAGE</span>

            {filteredSections.map((section) => {
              const Icon = section.icon

              return (
                <a href={`#${section.id}`} key={section.id}>
                  <Icon size={17} />
                  <span>{section.title}</span>
                  <ChevronRight size={15} />
                </a>
              )
            })}

            {filteredSections.length === 0 && (
              <p className="docs-no-results">No matching topics found.</p>
            )}
          </aside>

          <div className="docs-article">

            {/* Introduction */}
            <article className="docs-article-section" id="introduction">
              <span className="docs-section-eyebrow">01 — OVERVIEW</span>
              <h2>Welcome to APIHub</h2>

              <p>
                APIHub is a centralized API marketplace designed to
                connect API providers with developers who want to
                discover and integrate useful APIs into their applications.
              </p>

              <p>
                The platform brings API discovery, publishing,
                subscriptions, authentication, payments and usage
                monitoring together in one developer-friendly ecosystem.
              </p>

              <div className="docs-info-panel">
                <Zap size={20} />
                <div>
                  <strong>One platform. Multiple possibilities.</strong>
                  <p>
                    Discover services, manage access and monitor your
                    API consumption from a unified workspace.
                  </p>
                </div>
              </div>

              <h3>What can you do with APIHub?</h3>

              <div className="docs-feature-grid">
                {features.map((feature) => {
                  const Icon = feature.icon

                  return (
                    <div className="docs-feature-card" key={feature.title}>
                      <div className={`docs-feature-icon ${feature.color}`}>
                        <Icon size={21} />
                      </div>
                      <h4>{feature.title}</h4>
                      <p>{feature.description}</p>
                    </div>
                  )
                })}
              </div>
            </article>

            {/* Getting Started */}
            <article className="docs-article-section" id="getting-started">
              <span className="docs-section-eyebrow">02 — QUICK START</span>
              <h2>Getting Started</h2>

              <p>
                Follow these steps to begin using the APIHub platform.
              </p>

              <div className="docs-steps">
                <div className="docs-step">
                  <span>01</span>
                  <div>
                    <h4>Create your account</h4>
                    <p>Register on APIHub and access your developer workspace.</p>
                  </div>
                </div>

                <div className="docs-step">
                  <span>02</span>
                  <div>
                    <h4>Discover an API</h4>
                    <p>Browse the marketplace and explore available API services.</p>
                  </div>
                </div>

                <div className="docs-step">
                  <span>03</span>
                  <div>
                    <h4>Choose a subscription plan</h4>
                    <p>Select a suitable plan based on your application requirements.</p>
                  </div>
                </div>

                <div className="docs-step">
                  <span>04</span>
                  <div>
                    <h4>Generate your API key</h4>
                    <p>Generate an access key for your active subscription.</p>
                  </div>
                </div>

                <div className="docs-step">
                  <span>05</span>
                  <div>
                    <h4>Make API requests</h4>
                    <p>Use your API key to authenticate requests to the gateway.</p>
                  </div>
                </div>
              </div>
            </article>

            {/* Authentication */}
            <article className="docs-article-section" id="authentication">
              <span className="docs-section-eyebrow">03 — ACCESS CONTROL</span>
              <h2>Authentication & API Keys</h2>

              <p>
                APIHub uses API keys to identify and authorize access
                to subscribed API services. Keep your keys private
                and never expose them in public repositories.
              </p>

              <div className="docs-code-block">
                <div className="docs-code-header">
                  <span><Terminal size={15} /> Example API Request</span>
                  <button onClick={copyExample}>
                    {copied ? <Check size={15} /> : <Copy size={15} />}
                    {copied ? 'Copied' : 'Copy'}
                  </button>
                </div>

                <pre><code>{`curl -X GET "https://api.example.com/v1/resource" \\
  -H "x-api-key: YOUR_API_KEY"`}</code></pre>
              </div>

              <div className="docs-warning-panel">
                <ShieldCheck size={19} />
                <p>
                  This is an illustrative request example.
                  Replace the sample URL and key with the actual
                  endpoint and credentials provided for your API.
                </p>
              </div>
            </article>

            {/* Subscriptions */}
            <article className="docs-article-section" id="subscriptions">
              <span className="docs-section-eyebrow">04 — PAYMENTS</span>
              <h2>Plans & Billing</h2>

              <p>
                API providers can offer subscription plans with
                different pricing, durations and request limits.
                Consumers can select plans according to their needs.
              </p>

              <ul className="docs-bullet-list">
                <li>Explore available subscription plans.</li>
                <li>Review pricing and request limits before subscribing.</li>
                <li>Complete payment through the payment gateway.</li>
                <li>Track invoices and payment history.</li>
              </ul>
            </article>

            {/* Analytics */}
            <article className="docs-article-section" id="analytics">
              <span className="docs-section-eyebrow">05 — MONITORING</span>
              <h2>Usage & Analytics</h2>

              <p>
                APIHub records API request activity to help users
                understand consumption and providers monitor their services.
              </p>

              <div className="docs-info-panel">
                <Activity size={20} />
                <div>
                  <strong>Understand your API activity</strong>
                  <p>
                    Usage records can help track requests, response
                    outcomes and consumption against subscription limits.
                  </p>
                </div>
              </div>
            </article>

            {/* Security */}
            <article className="docs-article-section" id="security">
              <span className="docs-section-eyebrow">06 — BEST PRACTICES</span>
              <h2>Security Guidelines</h2>

              <ul className="docs-bullet-list">
                <li>Never share your API keys publicly.</li>
                <li>Store credentials securely using environment variables.</li>
                <li>Use only active subscriptions to access protected APIs.</li>
                <li>Rotate or deactivate keys when they are no longer needed.</li>
                <li>Monitor your API usage regularly.</li>
              </ul>
            </article>

          </div>
        </div>
      </section>

      {/* Footer CTA */}
      <section className="docs-footer-cta">
        <div className="docs-cta-icon"><Rocket size={23} /></div>
        <div>
          <h2>Ready to build something amazing?</h2>
          <p>Explore the API marketplace and find the right APIs for your next project.</p>
        </div>
        <a href="/explore">
          Explore APIs <ArrowRight size={16} />
        </a>
      </section>

    </div>
  )
}

export default Documentation
