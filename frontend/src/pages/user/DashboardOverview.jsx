
import { useState } from 'react'
import {
  ArrowUpRight,
  ArrowDownRight,
  KeyRound,
  CreditCard,
  Star,
  Activity,
  Cloud,
  Newspaper,
  Wallet,
  CheckCircle2,
  Plus,
  ArrowRight,
  Clock,
  Key,
  Zap,
} from 'lucide-react'
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  XAxis,
  YAxis,
  Tooltip,
  CartesianGrid,
} from 'recharts'
import { Link } from 'react-router-dom'
import '../../styles/dashboard-overview.css'

const usageData = {
  '7D': [
    { day: 'Mon', requests: 2200 },
    { day: 'Tue', requests: 4100 },
    { day: 'Wed', requests: 3200 },
    { day: 'Thu', requests: 5800 },
    { day: 'Fri', requests: 4700 },
    { day: 'Sat', requests: 7600 },
    { day: 'Sun', requests: 6900 },
  ],
  '30D': [
    { day: 'Dec 1', requests: 2200 },
    { day: 'Dec 3', requests: 4500 },
    { day: 'Dec 5', requests: 3500 },
    { day: 'Dec 7', requests: 8000 },
    { day: 'Dec 9', requests: 6500 },
    { day: 'Dec 11', requests: 8500 },
    { day: 'Dec 13', requests: 12000 },
    { day: 'Dec 15', requests: 8000 },
    { day: 'Dec 17', requests: 7000 },
    { day: 'Dec 19', requests: 9500 },
    { day: 'Dec 21', requests: 7000 },
    { day: 'Dec 23', requests: 12000 },
    { day: 'Dec 25', requests: 14500 },
    { day: 'Dec 27', requests: 10500 },
    { day: 'Dec 30', requests: 15500 },
  ],
  '90D': [
    { day: 'Oct 1', requests: 1800 },
    { day: 'Oct 10', requests: 3500 },
    { day: 'Oct 20', requests: 2800 },
    { day: 'Nov 1', requests: 6200 },
    { day: 'Nov 10', requests: 4800 },
    { day: 'Nov 20', requests: 8500 },
    { day: 'Dec 1', requests: 7500 },
    { day: 'Dec 10', requests: 11000 },
    { day: 'Dec 20', requests: 9500 },
    { day: 'Dec 30', requests: 15500 },
  ],
}

const stats = [
  {
    title: 'Total Subscriptions',
    value: '5',
    change: '+12%',
    positive: true,
    icon: CreditCard,
    color: 'lime',
    points: '0,20 12,15 24,18 36,8 48,12 60,3',
  },
  {
    title: 'Active API Keys',
    value: '4',
    change: '+8%',
    positive: true,
    icon: KeyRound,
    color: 'blue',
    points: '0,18 12,20 24,11 36,15 48,5 60,8',
  },
  {
    title: 'Total Billed',
    value: '₹199.00',
    change: '+5%',
    positive: true,
    icon: Wallet,
    color: 'purple',
    points: '0,20 12,17 24,19 36,10 48,13 60,4',
  },
  {
    title: 'Average Rating',
    value: '4.8',
    change: '+0.2',
    positive: true,
    icon: Star,
    color: 'lime',
    points: '0,19 12,13 24,16 36,8 48,10 60,3',
  },
]

const topApis = [
  { name: 'Weather API', requests: '12,450', percent: 82, icon: Cloud },
  { name: 'News API', requests: '8,320', percent: 61, icon: Newspaper },
  { name: 'Payment API', requests: '5,680', percent: 43, icon: Wallet },
  { name: 'Others', requests: '2,140', percent: 22, icon: Zap },
]

const activities = [
  {
    title: 'Subscription activated',
    detail: 'Premium Plan',
    time: '2 hours ago',
    icon: CheckCircle2,
    color: 'lime',
  },
  {
    title: 'New API Key generated',
    detail: 'Weather API',
    time: '5 hours ago',
    icon: Key,
    color: 'blue',
  },
  {
    title: 'Payment successful',
    detail: '₹199.00',
    time: 'Yesterday',
    icon: CreditCard,
    color: 'purple',
  },
]

function MiniSparkline({ points }) {
  return (
    <svg className="mini-sparkline" viewBox="0 0 60 24">
      <polyline points={points} fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  )
}

function CustomTooltip({ active, payload, label }) {
  if (!active || !payload?.length) return null

  return (
    <div className="usage-tooltip">
      <span>{label}</span>
      <strong>{payload[0].value.toLocaleString()} requests</strong>
    </div>
  )
}

function DashboardOverview() {
  const [period, setPeriod] = useState('30D')

  return (
    <div className="overview">
      <div className="overview-heading">
        <div>
          <h1>Welcome back, <span>Yash!</span></h1>
          <p>Here's what's happening with your APIHub account today.</p>
        </div>

        <button className="date-filter">
          <Clock size={14} />
          Last 30 days
        </button>
      </div>

      <section className="stats-grid">
        {stats.map((stat) => {
          const Icon = stat.icon

          return (
            <article className="stat-card" key={stat.title}>
              <div className="stat-card-top">
                <div className={`stat-icon ${stat.color}`}>
                  <Icon size={17} />
                </div>
                <MiniSparkline points={stat.points} />
              </div>

              <p className="stat-title">{stat.title}</p>

              <div className="stat-bottom">
                <h2>{stat.value}</h2>
                <span className="stat-change">
                  <ArrowUpRight size={13} />
                  {stat.change}
                </span>
              </div>
            </article>
          )
        })}
      </section>

      <section className="analytics-grid">
        <article className="panel usage-panel" id="api-usage-overview">
          <div className="panel-heading">
            <div>
              <h3>API Usage Overview</h3>
              <p>Monitor your API request activity</p>
            </div>

            <div className="period-switch">
              {['7D', '30D', '90D'].map((item) => (
                <button
                  key={item}
                  className={period === item ? 'active' : ''}
                  onClick={() => setPeriod(item)}
                >
                  {item}
                </button>
              ))}
            </div>
          </div>

          <div className="usage-chart">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart
                data={usageData[period]}
                margin={{ top: 12, right: 8, left: -18, bottom: 0 }}
              >
                <defs>
                  <linearGradient id="usageGradient" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stopColor="#c5f946" stopOpacity={0.22} />
                    <stop offset="100%" stopColor="#c5f946" stopOpacity={0} />
                  </linearGradient>
                </defs>

                <CartesianGrid stroke="#25272b" strokeDasharray="3 5" vertical={false} />

                <XAxis
                  dataKey="day"
                  tick={{ fill: '#777b83', fontSize: 10 }}
                  axisLine={false}
                  tickLine={false}
                  minTickGap={22}
                />

                <YAxis
                  tick={{ fill: '#777b83', fontSize: 10 }}
                  axisLine={false}
                  tickLine={false}
                  tickFormatter={(value) => `${value / 1000}k`}
                />

                <Tooltip content={<CustomTooltip />} />

                <Area
                  type="monotone"
                  dataKey="requests"
                  stroke="#c5f946"
                  strokeWidth={2.5}
                  fill="url(#usageGradient)"
                  activeDot={{ r: 5, fill: '#c5f946', stroke: '#111' }}
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </article>

        <article className="panel top-apis-panel">
          <div className="panel-heading">
            <div>
              <h3>Top APIs</h3>
              <p>Most used APIs this month</p>
            </div>
            <Activity size={18} className="panel-heading-icon" />
          </div>

          <div className="top-apis-list">
            {topApis.map((api) => {
              const Icon = api.icon

              return (
                <div className="top-api-item" key={api.name}>
                  <div className="top-api-info">
                    <div className="top-api-name">
                      <span className="api-small-icon"><Icon size={15} /></span>
                      <strong>{api.name}</strong>
                    </div>
                    <span className="api-request-count">{api.requests}</span>
                  </div>

                  <div className="api-progress-track">
                    <div
                      className="api-progress-fill"
                      style={{ width: `${api.percent}%` }}
                    />
                  </div>
                </div>
              )
            })}
          </div>
        </article>
      </section>

      <section className="bottom-grid">
        <article className="panel activity-panel">
          <div className="panel-heading">
            <div>
              <h3>Recent Activity</h3>
              <p>Your latest account activities</p>
            </div>
            <button className="text-action">
              View all <ArrowRight size={14} />
            </button>
          </div>

          <div className="activity-list">
            {activities.map((activity) => {
              const Icon = activity.icon

              return (
                <div className="activity-item" key={activity.title}>
                  <div className={`activity-icon ${activity.color}`}>
                    <Icon size={16} />
                  </div>

                  <div className="activity-description">
                    <strong>{activity.title}</strong>
                    <span>{activity.detail}</span>
                  </div>

                  <span className="activity-time">{activity.time}</span>
                </div>
              )
            })}
          </div>
        </article>

        <article className="panel quick-actions-panel">
          <div className="panel-heading">
            <div>
              <h3>Quick Actions</h3>
              <p>Manage your APIHub account</p>
            </div>
          </div>

          <div className="quick-actions">
            <Link to="/explore" className="quick-action-primary">
              <Plus size={16} />
              Browse APIs
              <ArrowRight size={15} />
            </Link>

            <a href="#api-usage-overview" className="quick-action-secondary">
              <Activity size={16} />
              View Analytics
              <ArrowRight size={15} />
            </a>
          </div>
        </article>
      </section>
    </div>
  )
}

export default DashboardOverview
