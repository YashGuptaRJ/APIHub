import { useEffect, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { Search, ArrowUpRight, Zap, CloudSun, CreditCard, Newspaper, MapPin, ShieldCheck, Heart, X } from 'lucide-react'
import { api as http } from '../../context/AuthContext'
import { errorMessage } from '../../utils/format'
import './explore-apis.css'

const ALL = 'All APIs'
const icons = { weather: CloudSun, payments: CreditCard, finance: ShieldCheck, news: Newspaper, maps: MapPin }
const iconFor = (category) => icons[category?.toLowerCase()] ?? Zap

const sorters = {
  newest: (a, b) => b.id - a.id,
  name: (a, b) => a.name.localeCompare(b.name),
}

function loadFavorites() {
  try { return JSON.parse(localStorage.getItem('favorites')) ?? [] } catch { return [] }
}

export default function ExploreApis() {
  const [params, setParams] = useSearchParams()
  const search = params.get('q') ?? ''
  const setSearch = (q) => setParams(q ? { q } : {}, { replace: true })
  const [category, setCategory] = useState(ALL)
  const [sortBy, setSortBy] = useState('newest')
  const [apis, setApis] = useState(null)
  const [error, setError] = useState('')
  const [version, setVersion] = useState(0)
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

  useEffect(() => {
    let active = true
    http.get('/api/apis')
      .then(({ data }) => {
        if (!active) return
        setApis(data)
        setError('')
      })
      .catch((e) => active && setError(errorMessage(e, 'Could not load APIs.')))
    return () => { active = false }
  }, [version])

  const categories = [ALL, ...new Set((apis ?? []).map((a) => a.category))]
  const term = search.trim().toLowerCase()
  const results = (apis ?? [])
    .filter((a) => (category === ALL || a.category === category) &&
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
        <div className="mp-pill"><Zap size={15} /> {apis ? results.length : '—'} APIs available</div>
      </div>

      <div className="mp-toolbar">
        <div className="mp-search">
          <Search size={18} />
          <input ref={input} value={search} onChange={(e) => setSearch(e.target.value)}
            placeholder="Search APIs, categories or keywords..." aria-label="Search APIs" />
         
        </div>
        <select className="mp-pill" value={sortBy} onChange={(e) => setSortBy(e.target.value)} aria-label="Sort APIs">
          <option value="newest">Newest</option>
          <option value="name">Name: A to Z</option>
        </select>
      </div>

      <div className="mp-categories">
        {categories.map((c) => (
          <button key={c} className={c === category ? 'active' : ''} onClick={() => setCategory(c)}>{c}</button>
        ))}
      </div>

      <div className="mp-grid">
        {results.map((api) => {
          const Icon = iconFor(api.category)
          const liked = favorites.includes(api.id)
          return (
            <article className="mp-card" key={api.id}>
              <div className="mp-row">
                <div className="mp-icon"><Icon size={22} /></div>
                <div className="mp-actions">
                  <button className={liked ? 'mp-heart liked' : 'mp-heart'} onClick={() => toggle(api.id)}
                    aria-label="Toggle favorite" aria-pressed={liked}>
                    <Heart size={17} fill={liked ? 'currentColor' : 'none'} />
                  </button>
                </div>
              </div>
              <small>{api.category}</small>
              <h3>{api.name}</h3>
              <p>{api.description}</p>
              <div className="mp-row mp-footer">
                <span>Plans and pricing inside</span>
                <button className="mp-primary" onClick={() => setSelected(api)}>View Details <ArrowUpRight size={14} /></button>
              </div>
            </article>
          )
        })}
      </div>

      {error && (
        <div className="mp-card mp-empty" role="alert">
          <p>{error}</p>
          <button className="mp-primary" onClick={() => setVersion((v) => v + 1)}>Retry</button>
        </div>
      )}
      {!apis && !error && <div className="mp-card mp-empty">Loading APIs…</div>}

      {apis && results.length === 0 && (
        <div className="mp-card mp-empty">
          <h3>No APIs found</h3>
          <p>Try another search term or category.</p>
          <button className="mp-primary" onClick={() => { setSearch(''); setCategory(ALL) }}>Clear filters</button>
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
            <p>{selected.category}</p>
            <Link to={`/explore/${selected.id}/plans`} className="mp-primary">View plans</Link>
          </div>
        </div>
      )}
    </div>
  )
}

