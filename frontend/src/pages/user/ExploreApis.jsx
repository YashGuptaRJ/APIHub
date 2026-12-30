
import {
  Search,
  SlidersHorizontal,
  ArrowUpRight,
  Star,
  Zap,
  CloudSun,
  CreditCard,
  Newspaper,
  MapPin,
  ShieldCheck,
  ChevronDown,
  Heart,
} from 'lucide-react'

import { useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import './explore-apis.css'

const categories = [
  'All APIs',
  'Weather',
  'Payments',
  'Finance',
  'News',
  'Maps',
  'AI & ML',
]

const apiData = [
  {
    id: 1,
    name: 'Weather Intelligence API',
    category: 'Weather',
    description: 'Real-time weather forecasts, historical climate data and location-based weather insights.',
    icon: CloudSun,
    color: 'blue',
    price: '₹149',
    period: '/month',
    rating: '4.9',
    requests: '2.4M',
    tag: 'POPULAR',
  },
  {
    id: 2,
    name: 'Secure Payment API',
    category: 'Payments',
    description: 'A reliable payment processing API with transaction verification and payment tracking.',
    icon: CreditCard,
    color: 'purple',
    price: '₹299',
    period: '/month',
    rating: '4.8',
    requests: '1.8M',
    tag: 'TRENDING',
  },
  {
    id: 3,
    name: 'Global News API',
    category: 'News',
    description: 'Access global headlines, breaking news and categorized articles from multiple sources.',
    icon: Newspaper,
    color: 'cyan',
    price: '₹99',
    period: '/month',
    rating: '4.7',
    requests: '980K',
    tag: '',
  },
  {
    id: 4,
    name: 'GeoLocation API',
    category: 'Maps',
    description: 'Accurate geolocation, reverse geocoding and location intelligence for your applications.',
    icon: MapPin,
    color: 'green',
    price: '₹199',
    period: '/month',
    rating: '4.8',
    requests: '1.2M',
    tag: '',
  },
  {
    id: 5,
    name: 'AI Text Intelligence API',
    category: 'AI & ML',
    description: 'Powerful text analysis, sentiment detection and intelligent language processing.',
    icon: Zap,
    color: 'orange',
    price: '₹399',
    period: '/month',
    rating: '4.9',
    requests: '760K',
    tag: 'NEW',
  },
  {
    id: 6,
    name: 'Market Data API',
    category: 'Finance',
    description: 'Financial market insights, currency information and real-time market data.',
    icon: ShieldCheck,
    color: 'pink',
    price: '₹249',
    period: '/month',
    rating: '4.6',
    requests: '540K',
    tag: '',
  },
]

function ExploreApis() {

  //const [search, setSearch] = useState('')
  const [searchParams] = useSearchParams()
  const [search, setSearch] = useState(searchParams.get('q') ?? '')
  const [activeCategory, setActiveCategory] = useState('All APIs')
  const [sortBy, setSortBy] = useState('popular')
  const [favorites, setFavorites] = useState([])

  const filteredApis = apiData
    .filter((api) => {
      const matchesSearch =
        api.name.toLowerCase().includes(search.toLowerCase()) ||
        api.description.toLowerCase().includes(search.toLowerCase()) ||
        api.category.toLowerCase().includes(search.toLowerCase())

      const matchesCategory =
        activeCategory === 'All APIs' ||
        api.category === activeCategory

      return matchesSearch && matchesCategory
    })
    .sort((a, b) => {
      if (sortBy === 'rating') {
        return Number(b.rating) - Number(a.rating)
      }

      if (sortBy === 'price') {
        return Number(a.price.replace(/[^\d]/g, '')) -
          Number(b.price.replace(/[^\d]/g, ''))
      }

      return 0
    })

  const toggleFavorite = (id) => {
    setFavorites((previous) =>
      previous.includes(id)
        ? previous.filter((item) => item !== id)
        : [...previous, id]
    )
  }

  return (
    <div className="marketplace">

      {/* Header */}
      <div className="marketplace-header">
        <div>
          <span className="marketplace-eyebrow">
            API DISCOVERY CENTER
          </span>

          <h1>Explore APIs</h1>

          <p>
            Discover powerful APIs and integrate them into your applications.
          </p>
        </div>

        <div className="marketplace-count">
          <Zap size={16} />
          <span>{filteredApis.length} APIs available</span>
        </div>
      </div>

      {/* Search */}
      <div className="marketplace-toolbar">
        <div className="marketplace-search">
          <Search size={19} />

          <input
            type="text"
            placeholder="Search APIs, categories or keywords..."
            value={search}
            onChange={(event) => setSearch(event.target.value)}
          />

          <span className="search-hint">⌘ K</span>
        </div>

        <div className="marketplace-sort">
          <SlidersHorizontal size={17} />

          <select
            value={sortBy}
            onChange={(event) => setSortBy(event.target.value)}
          >
            <option value="popular">Most Popular</option>
            <option value="rating">Top Rated</option>
            <option value="price">Price: Low to High</option>
          </select>

          <ChevronDown size={15} />
        </div>
      </div>

      {/* Categories */}
      <div className="category-section">
        <span className="category-label">BROWSE CATEGORIES</span>

        <div className="category-list">
          {categories.map((category) => (
            <button
              key={category}
              className={`category-button ${
                activeCategory === category ? 'active' : ''
              }`}
              onClick={() => setActiveCategory(category)}
            >
              {category}
            </button>
          ))}
        </div>
      </div>

      {/* Section Heading */}
      <div className="marketplace-section-heading">
        <div>
          <h2>Discover APIs</h2>
          <p>Explore APIs selected for your development needs.</p>
        </div>

        <span>{filteredApis.length} results</span>
      </div>

      {/* API Cards */}
      <div className="api-grid">
        {filteredApis.map((api) => {
          const Icon = api.icon

          return (
            <article className="api-card" key={api.id}>

              <div className="api-card-top">
                <div className={`api-icon ${api.color}`}>
                  <Icon size={23} />
                </div>

                <div className="api-card-actions">
                  {api.tag && (
                    <span className={`api-tag ${api.tag.toLowerCase()}`}>
                      {api.tag}
                    </span>
                  )}

                  <button
                    className={`favorite-button ${
                      favorites.includes(api.id) ? 'favorited' : ''
                    }`}
                    onClick={() => toggleFavorite(api.id)}
                    aria-label="Toggle favorite"
                  >
                    <Heart
                      size={17}
                      fill={
                        favorites.includes(api.id)
                          ? 'currentColor'
                          : 'none'
                      }
                    />
                  </button>
                </div>
              </div>

              <span className="api-category">{api.category}</span>

              <h3>{api.name}</h3>

              <p className="api-description">
                {api.description}
              </p>

              <div className="api-metrics">
                <span>
                  <Star size={14} fill="#fbbf24" color="#fbbf24" />
                  {api.rating}
                </span>

                <span>
                  <Zap size={14} />
                  {api.requests} requests
                </span>
              </div>

              <div className="api-card-footer">
                <div className="api-price">
                  <strong>{api.price}</strong>
                  <span>{api.period}</span>
                </div>

                <button className="api-details-button">
                  View Details
                  <ArrowUpRight size={15} />
                </button>
              </div>

            </article>
          )
        })}
      </div>

      {/* Empty State */}
      {filteredApis.length === 0 && (
        <div className="marketplace-empty">
          <Search size={30} />
          <h3>No APIs found</h3>
          <p>Try another search term or category.</p>

          <button
            onClick={() => {
              setSearch('')
              setActiveCategory('All APIs')
            }}
          >
            Clear filters
          </button>
        </div>
      )}

    </div>
  )
}

export default ExploreApis

