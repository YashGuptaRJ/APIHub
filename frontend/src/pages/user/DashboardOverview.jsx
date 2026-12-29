
import {
  Activity,
  ArrowUpRight,
  ArrowDownRight,
  KeyRound,
  CreditCard,
  Zap,
  DollarSign,
  Plus,
  ArrowRight,
  Clock,
  CheckCircle2,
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

import '../../styles/dashboard-overview.css'

const usageData = [
  { day: 'Mon', requests: 1200 },
  { day: 'Tue', requests: 1800 },
  { day: 'Wed', requests: 1500 },
  { day: 'Thu', requests: 2400 },
  { day: 'Fri', requests: 2100 },
  { day: 'Sat', requests: 3100 },
  { day: 'Sun', requests: 2800 },
]

const stats = [
  {
    title: 'Total API Requests',
    value: '24,580',
    change: '+12.8%',
    positive: true,
    icon: Activity,
    color: 'blue',
  },
  {
    title: 'Active Subscriptions',
    value: '08',
    change: '+2 this month',
    positive: true,
    icon: CreditCard,
    color: 'purple',
  },
  {
    title: 'Active API Keys',
    value: '12',
    change: '2 inactive',
    positive: true,
    icon: KeyRound,
    color: 'cyan',
  },
  {
    title: 'Monthly Spending',
    value: '₹2,450',
    change: '-4.2%',
    positive: true,
    icon: DollarSign,
    color: 'green',
  },
]

const activities = [
  {
    name: 'Weather API',
    endpoint: '/api/weather/current',
    time: '2 minutes ago',
    status: 'Success',
  },
  {
    name: 'Payment API',
    endpoint: '/api/payments/verify',
    time: '18 minutes ago',
    status: 'Success',
  },
  {
    name: 'News API',
    endpoint: '/api/news/latest',
    time: '35 minutes ago',
    status: 'Success',
  },
]

function DashboardOverview() {
  return (
    <div className="overview">

      {/* Page Header */}
      <div className="overview-header">
        <div>
          <span className="overview-eyebrow">
            DEVELOPER WORKSPACE
          </span>

          <h1>Dashboard Overview</h1>

          <p>
            Monitor your APIs, track usage and manage your subscriptions.
          </p>
        </div>

        <button className="primary-action">
          <Plus size={17} />
          Explore APIs
        </button>
      </div>

      {/* Statistics */}
      <div className="stats-grid">
        {stats.map((stat) => {
          const Icon = stat.icon

          return (
            <div className="stat-card" key={stat.title}>
              <div className="stat-card-top">
                <div className={`stat-icon ${stat.color}`}>
                  <Icon size={20} />
                </div>

                <span className="stat-change">
                  {stat.positive ? (
                    <ArrowUpRight size={14} />
                  ) : (
                    <ArrowDownRight size={14} />
                  )}
                  {stat.change}
                </span>
              </div>

              <h3>{stat.value}</h3>
              <p>{stat.title}</p>
            </div>
          )
        })}
      </div>

      {/* Analytics */}
      <div className="analytics-card">
        <div className="section-heading">
          <div>
            <h2>API Usage Analytics</h2>
            <p>Track your API request activity over time.</p>
          </div>

          <span className="chart-period">Last 7 days</span>
        </div>

        <div className="chart-summary">
          <div>
            <h3>14,900</h3>
            <span>Total requests this week</span>
          </div>

          <span className="chart-growth">
            <ArrowUpRight size={15} />
            18.6%
          </span>
        </div>

        <div className="chart-container">
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart data={usageData}>
              <defs>
                <linearGradient
                  id="usageGradient"
                  x1="0"
                  y1="0"
                  x2="0"
                  y2="1"
                >
                  <stop
                    offset="0%"
                    stopColor="#3b82f6"
                    stopOpacity={0.35}
                  />
                  <stop
                    offset="100%"
                    stopColor="#3b82f6"
                    stopOpacity={0}
                  />
                </linearGradient>
              </defs>

              <CartesianGrid
                stroke="rgba(255,255,255,0.06)"
                vertical={false}
              />

              <XAxis
                dataKey="day"
                axisLine={false}
                tickLine={false}
                tick={{ fill: '#7185a5', fontSize: 11 }}
                dy={10}
              />

              <YAxis
                axisLine={false}
                tickLine={false}
                tick={{ fill: '#7185a5', fontSize: 11 }}
                width={40}
              />

              <Tooltip
                contentStyle={{
                  background: '#14233e',
                  border: '1px solid rgba(255,255,255,0.12)',
                  borderRadius: '10px',
                  color: '#fff',
                }}
              />

              <Area
                type="monotone"
                dataKey="requests"
                stroke="#3b82f6"
                strokeWidth={3}
                fill="url(#usageGradient)"
              />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      </div>

      {/* Recent Activity */}
      <div className="activity-card">
        <div className="section-heading">
          <div>
            <h2>Recent API Activity</h2>
            <p>Your latest API requests and responses.</p>
          </div>

          <button className="view-all">
            View all <ArrowRight size={15} />
          </button>
        </div>

        <div className="activity-list">
          {activities.map((activity) => (
            <div className="activity-item" key={activity.endpoint}>
              <div className="activity-icon">
                <Zap size={18} />
              </div>

              <div className="activity-details">
                <strong>{activity.name}</strong>
                <span>{activity.endpoint}</span>
              </div>

              <div className="activity-time">
                <Clock size={13} />
                {activity.time}
              </div>

              <span className="activity-status">
                <CheckCircle2 size={14} />
                {activity.status}
              </span>
            </div>
          ))}
        </div>
      </div>

    </div>
  )
}

export default DashboardOverview
