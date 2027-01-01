import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import PaymentCheckout from './pages/user/PaymentCheckout'
import { AuthProvider } from './context/AuthContext'
import ProtectedRoute from './components/auth/ProtectedRoute'
import LandingPage from './pages/landing/LandingPage'
import Login from './pages/auth/Login'
import Register from './pages/auth/Register'
import ProviderRegister from './pages/auth/ProviderRegister'
import AdminDashboard from './pages/admin/AdminDashboard'
import DashboardLayout from './layouts/DashboardLayout'
import DashboardOverview from './pages/user/DashboardOverview'
import ExploreApis from './pages/user/ExploreApis'
import ApiPlans from './pages/user/ApiPlans'
import PublicDocs from './pages/docs/PublicDocs'
import MyApiKeys from './pages/user/MyApiKeys'
import MySubscriptions from './pages/user/MySubscriptions'
import Billing from './pages/user/Billing'
import ProviderSection from './pages/user/ProviderSection'

const members = ['USER', 'API_PROVIDER']
const page = (element, roles = members) => (
  <ProtectedRoute roles={roles}>
    <DashboardLayout>{element}</DashboardLayout>
  </ProtectedRoute>
)
const admin = <ProtectedRoute roles={['ADMIN']}><AdminDashboard /></ProtectedRoute>

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/" element={<LandingPage />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register key="user" />} />
          <Route path="/register/provider" element={<ProviderRegister />} />
          <Route path="/checkout" element={page(<PaymentCheckout />, ['USER'])} />
          <Route path="/dashboard" element={page(<DashboardOverview />)} />
          <Route path="/explore" element={page(<ExploreApis />)} />
          <Route path="/explore/:apiId/plans" element={page(<ApiPlans />)} />
          <Route path="/docs" element={<PublicDocs />} />
          <Route path="/documentation" element={<Navigate to="/docs" replace />} />
          <Route path="/keys" element={page(<MyApiKeys />)} />
          <Route path="/subscriptions" element={page(<MySubscriptions />)} />
          <Route path="/billing" element={page(<Billing />)} />
          <Route path="/provider/apis" element={page(<ProviderSection title="My APIs" />, ['API_PROVIDER'])} />
          <Route path="/provider/publish" element={page(<ProviderSection title="Publish API" />, ['API_PROVIDER'])} />
          <Route path="/admin" element={admin} />
          <Route path="/admin/:section" element={admin} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  )
}


