
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'

import LandingPage from './pages/landing/LandingPage'

import DashboardLayout from './layouts/DashboardLayout'
import DashboardOverview from './pages/user/DashboardOverview'
import ExploreApis from './pages/user/ExploreApis'
import Documentation from './pages/user/Documentation'
import MyApiKeys from './pages/user/MyApiKeys'
import SubscriptionsBilling from './pages/user/SubscriptionsBilling'

function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Homepage */}
        <Route path="/" element={<LandingPage />} />

        {/* User Dashboard */}
        <Route
          path="/dashboard"
          element={
            <DashboardLayout>
              <DashboardOverview />
            </DashboardLayout>
          }
        />

        <Route
          path="/explore"
          element={
            <DashboardLayout>
              <ExploreApis />
            </DashboardLayout>
          }
        />

        <Route
          path="/documentation"
          element={
            <DashboardLayout>
              <Documentation />
            </DashboardLayout>
          }
        />

        <Route
          path="/keys"
          element={
            <DashboardLayout>
              <MyApiKeys />
            </DashboardLayout>
          }
        />

        <Route
          path="/subscriptions"
          element={
            <DashboardLayout>
              <SubscriptionsBilling />
            </DashboardLayout>
          }
        />

        {/* Unknown routes */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
