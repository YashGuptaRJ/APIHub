
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'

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
        <Route path="/" element={<Navigate to="/dashboard" replace />} />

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

        <Route path="*" element={<Navigate to="/dashboard" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App


