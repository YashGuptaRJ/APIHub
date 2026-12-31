
import { useEffect, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { Search, ArrowUpRight, Star, Zap, CloudSun, CreditCard, Newspaper, MapPin, ShieldCheck, Heart, X } from 'lucide-react'
import './explore-apis.css'

const categories = ['All APIs', 'Weather', 'Payments', 'Finance', 'News', 'Maps', 'AI & ML']

// Sample data: [id, name, category, description, icon, price, rating, requests, tag]
const apiData = [
  [1, 'Weather Intelligence API', 'Weather', 'Real-time weather forecasts, historical climate data and location-based weather insights.', CloudSun, 149, 4.9, '2.4M', 'POPULAR'],
  [2, 'Secure Payment API', 'Payments', 'A reliable payment processing API with transaction verification and payment tracking.', CreditCard, 299, 4.8, '1.8M', 'TRENDING'],
  [3, 'Global News API', 'News', 'Access global headlines, breaking news and categorized articles from multiple sources.', Newspaper, 99, 4.7, '980K', ''],
  [4, 'GeoLocation API', 'Maps', 'Accurate geolocation, reverse geocoding and location intelligence for your applications.', MapPin, 199, 4.8, '1.2M', ''],
  [5, 'AI Text Intelligence API', 'AI & ML', 'Powerful text analysis, sentiment detection and intelligent language processing.', Zap, 399, 4.9, '760K', 'NEW'],
  [6, 'Market Data API', 'Finance', 'Financial market insights, currency information and real-time market data.', ShieldCheck, 249, 4.6, '540K', ''],
].map(([id, name, category, description, icon, price, rating, requests, tag]) =>
  ({ id, name, category, description, icon, price, rating, requests, tag }))

const count = (v) => parseFloat(v) * (v.endsWith('M') ? 1e6 : 1e3)
const sorters = {
  popular: (a, b) => count(b.requests) - count(a.requests),
  rating: (a, b) => b.rating - a.rating,
  price: (a, b) => a.price - b.price,
}

function loadFavorites() {
  try { return JSON.parse(localStorage.getItem('favorites')) ?? [] } catch { return [] }
}

export default function ExploreApis() {
  const [params, setParams] = useSearchParams()
  const search = params.get('q') ?? ''
  const setSearch = (q) => setParams(q ? { q } : {}, { replace: true })
  const [category, setCategory] = useState('All APIs')
  const [sortBy, setSortBy] = useState('popular')
  const [favorites, setFavorites] = useState(loadFavorites)
  const [selected, setSelected] = useState(null)
  const input = useRef(null)

  useEffect(() => { localStorage.setItem('favorites', JSON.stringify(favorites)) }, [favorites])

  useEffect(() => {
    const onKey = (e) => {
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
        e.preventDefault()
        input.current.focus()
      }
      if (e.key === 'Escape') setSelected(null)
    }
    window.addEventListener('keydown', onKey)
    return () => window.removeEventListener('keydown', onKey)
  }, [])

  const term = search.trim().toLowerCase()
  const results = apiData
    .filter((a) => (category === 'All APIs' || a.category === category) &&
      `${a.name} ${a.description} ${a.category}`.toLowerCase().includes(term))
    .sort(sorters[sortBy])

  const toggle = (id) => setFavorites((f) => f.includes(id) ? f.filter((x) => x !== id) : [...f, id])

  return (
    <div className="marketplace">
      <div className="mp-row">
        <div>
          <h1>Explore <span>APIs</span></h1>
          <p>Discover powerful APIs and integrate them into your applications.</p>
        </div>
        <div className="mp-pill"><Zap size={15} /> {results.length} APIs available</div>
      </div>

      <div className="mp-toolbar">
        <div className="mp-search">
          <Search size={18} />
          <input ref={input} value={search} onChange={(e) => setSearch(e.target.value)}
            placeholder="Search APIs, categories or keywords..." aria-label="Search APIs" />
         
        </div>
        <select className="mp-pill" value={sortBy} onChange={(e) => setSortBy(e.target.value)} aria-label="Sort APIs">
          <option value="popular">Most Popular</option>
          <option value="rating">Top Rated</option>
          <option value="price">Price: Low to High</option>
        </select>
      </div>

      <div className="mp-categories">
        {categories.map((c) => (
          <button key={c} className={c === category ? 'active' : ''} onClick={() => setCategory(c)}>{c}</button>
        ))}
      </div>

      <div className="mp-grid">
        {results.map((api) => {
          const Icon = api.icon
          const liked = favorites.includes(api.id)
          return (
            <article className="mp-card" key={api.id}>
              <div className="mp-row">
                <div className="mp-icon"><Icon size={22} /></div>
                <div className="mp-actions">
                  {api.tag && <span className="mp-tag">{api.tag}</span>}
                  <button className={liked ? 'mp-heart liked' : 'mp-heart'} onClick={() => toggle(api.id)}
                    aria-label="Toggle favorite" aria-pressed={liked}>
                    <Heart size={17} fill={liked ? 'currentColor' : 'none'} />
                  </button>
                </div>
              </div>
              <small>{api.category}</small>
              <h3>{api.name}</h3>
              <p>{api.description}</p>
              <div className="mp-metrics">
                <span><Star size={14} /> {api.rating}</span>
                <span><Zap size={14} /> {api.requests} requests</span>
              </div>
              <div className="mp-row mp-footer">
                <span><strong>₹{api.price}</strong> /month</span>
                <button className="mp-primary" onClick={() => setSelected(api)}>View Details <ArrowUpRight size={14} /></button>
              </div>
            </article>
          )
        })}
      </div>

      {results.length === 0 && (
        <div className="mp-card mp-empty">
          <h3>No APIs found</h3>
          <p>Try another search term or category.</p>
          <button className="mp-primary" onClick={() => { setSearch(''); setCategory('All APIs') }}>Clear filters</button>
        </div>
      )}

      {selected && (
        <div className="mp-overlay" onClick={() => setSelected(null)}>
          <div className="mp-card mp-modal" role="dialog" aria-modal="true" aria-label={selected.name}
            onClick={(e) => e.stopPropagation()}>
            <div className="mp-row">
              <h3>{selected.name}</h3>
              <button className="mp-heart" onClick={() => setSelected(null)} aria-label="Close"><X size={17} /></button>
            </div>
            <p>{selected.description}</p>
            <p>{selected.category} · {selected.rating} rating · {selected.requests} requests · ₹{selected.price}/month</p>
            <Link to="/subscriptions" className="mp-primary">View subscriptions</Link>
          </div>
        </div>
      )}
    </div>
  )
}

