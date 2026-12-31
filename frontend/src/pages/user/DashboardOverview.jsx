import { useState } from 'react'
import { useAuth } from '../../context/AuthContext'
import { ArrowUp, ArrowRight, Box, KeyRound, CreditCard, Star, BarChart3, Zap, CloudSun, Newspaper, LayoutGrid, CircleCheck, Calendar, Clock, Rocket } from 'lucide-react'
import { ResponsiveContainer, AreaChart, Area, XAxis, YAxis, Tooltip, CartesianGrid } from 'recharts'
import { Link } from 'react-router-dom'
import '../../styles/dashboard-overview.css'

// Sample data: replace with backend responses later
const series = (days, values) => days.map((day, i) => ({ day, requests: values[i] }))
const usageData = {
  '7D': series(['Dec 24', 'Dec 25', 'Dec 26', 'Dec 27', 'Dec 28', 'Dec 29', 'Dec 30'], [7400, 9800, 8900, 12200, 12400, 13500, 14500]),
  '30D': series(Array.from({ length: 30 }, (_, i) => `Dec ${i + 1}`),
    [2200, 3600, 4600, 4900, 4300, 3600, 4500, 5700, 6900, 8100, 7600, 7000, 7800, 8600, 9300, 10200, 11200, 12200, 10300, 8300, 8600, 8800, 7700, 9400, 8400, 7300, 9800, 12200, 12500, 14500]),
  '90D': series(['Oct 1', 'Oct 15', 'Nov 1', 'Nov 15', 'Dec 1', 'Dec 15', 'Dec 30'], [1800, 3200, 5900, 5100, 7600, 10400, 14500]),
}
const stats = [
  ['Total Subscriptions', '5', '+12%', Box, '#c5f946'],
  ['Active API Keys', '4', '+8%', KeyRound, '#3b9cff'],
  ['Total Billed', '₹199.00', '+5%', CreditCard, '#a66bff'],
  ['Average Rating', '4.8', '+0.2', Star, '#c5f946'],
]
const topApis = [
  ['Weather API', '42.5K', 32, CloudSun], ['News API', '28.7K', 22, Newspaper],
  ['Payment API', '24.1K', 18, CreditCard], ['Others', '44.7K', 28, LayoutGrid],
]
const activities = [
  ['Subscription activated – Premium Plan', '2 hours ago', CircleCheck, '#4ade80'],
  ['New API Key generated', '3 hours ago', KeyRound, '#c5f946'],
  ['Payment successful – ₹199.00', '1 day ago', CreditCard, '#3b9cff'],
]

export default function DashboardOverview() {
  const { user } = useAuth()
  const [period, setPeriod] = useState('30D')
  

  return (
    <div className="overview">
      <div className="ov-heading">
        <div>
          <h1>Welcome back,<span>{user.name}!</span></h1>
          <p>Here’s what’s happening with your APIHub account today.</p>
        </div>
        <label className="ov-date">
          <Calendar size={15} />
          <select value={period} onChange={(e) => setPeriod(e.target.value)} aria-label="Date range">
            <option value="7D">Last 7 days</option>
            <option value="30D">Last 30 days</option>
            <option value="90D">Last 90 days</option>
          </select>
        </label>
      </div>

      <section className="ov-stats">
        {stats.map(([title, value, change, Icon, color]) => (
          <article className="ov-card ov-stat" key={title} style={{ color }}>
            <div className="ov-stat-icon"><Icon size={22} /></div>
            <div>
              <p>{title}</p>
              <h2>{value}</h2>
              <small><ArrowUp size={12} /> {change}</small>
            </div>
            <svg viewBox="0 0 60 30" aria-hidden="true">
              <path d="M0 28 C10 28 12 18 22 17 S34 22 42 12 S52 8 60 2" fill="none" stroke="currentColor" strokeWidth="1.5" />
            </svg>
          </article>
        ))}
      </section>

      <section className="ov-middle">
        <article className="ov-card" id="api-usage-overview">
          <div className="ov-title">
            <h3><BarChart3 size={18} /> API Usage Overview</h3>
            <div className="ov-periods">
              {Object.keys(usageData).map((p) => (
                <button key={p} className={p === period ? 'active' : ''} onClick={() => setPeriod(p)}>{p}</button>
              ))}
            </div>
          </div>
          <div className="ov-chart">
            <ResponsiveContainer width="100%" height="100%">
              <AreaChart data={usageData[period]} margin={{ top: 8, right: 8, left: -20, bottom: 0 }}>
                <CartesianGrid stroke="#23262b" />
                <XAxis dataKey="day" tick={{ fill: '#a4a8b0', fontSize: 11 }} tickLine={false} minTickGap={40} />
                <YAxis tick={{ fill: '#a4a8b0', fontSize: 11 }} tickLine={false} axisLine={false} tickFormatter={(v) => `${v / 1000}K`} />
                <Tooltip contentStyle={{ background: '#15171b', border: '1px solid #2a2d33', borderRadius: 8 }} />
                <Area dataKey="requests" stroke="#c5f946" strokeWidth={2} fill="#c5f946" fillOpacity={0.14} dot={{ r: 3, fill: '#c5f946' }} />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        </article>

        <article className="ov-card">
          <div className="ov-title"><h3><Zap size={18} /> Top APIs</h3></div>
          {topApis.map(([name, requests, percent, Icon]) => (
            <div className="ov-api" key={name}>
              <Icon size={20} />
              <strong>{name}</strong>
              <span>{requests} requests</span>
              <div className="ov-track"><div style={{ width: `${percent * 2}%` }} /></div>
              <b>{percent}%</b>
            </div>
          ))}
        </article>
      </section>

      <section className="ov-bottom">
        <article className="ov-card">
          <div className="ov-title">
            <h3><Clock size={18} /> Recent Activity</h3>
            <Link to="/subscriptions" className="ov-link">View All <ArrowRight size={14} /></Link>
          </div>
          {activities.map(([text, time, Icon, color]) => (
            <div className="ov-activity" key={text}>
              <Icon size={17} color={color} /><span>{text}</span><time>{time}</time>
            </div>
          ))}
        </article>

        <article className="ov-card ov-actions">
          <div className="ov-title"><h3><Zap size={18} /> Quick Actions</h3></div>
          <Link to="/explore" className="ov-primary"><Rocket size={16} /> Browse APIs <ArrowRight size={15} /></Link>
          <a href="#api-usage-overview"><BarChart3 size={16} /> View Analytics</a>
        </article>
      </section>
    </div>
  )
}
