/* eslint-disable react-refresh/only-export-components */
import { createContext, useCallback, useContext, useEffect, useState } from 'react'
import axios from 'axios'

const KEY = 'token'
export const api = axios.create({ baseURL: import.meta.env.VITE_API_URL ?? 'http://localhost:8081' })
export const homeFor = (role) => (role === 'ADMIN' ? '/admin' : '/dashboard')
const ROLES = ['USER', 'API_PROVIDER', 'ADMIN']
const PUBLIC = ['/api/auth/login', '/api/auth/register', '/api/auth/register/provider']

function isExpired(token) {
  try {
    const { exp } = JSON.parse(atob(token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')))
    return exp ? exp * 1000 <= Date.now() : false
  } catch {
    return true
  }
}

api.interceptors.request.use((config) => {
  const token = localStorage.getItem(KEY)
  if (token && !PUBLIC.includes(config.url)) config.headers.Authorization = `Bearer ${token}`
  return config
})

const AuthContext = createContext(null)
export const useAuth = () => useContext(AuthContext)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [loading, setLoading] = useState(true)
  const [offline, setOffline] = useState(false)

  const clear = useCallback(() => {
    localStorage.removeItem(KEY)
    setUser(null)
  }, [])

  const fetchMe = useCallback(async () => {
    const { data } = await api.get('/api/auth/me')
    if (!ROLES.includes(data.role) || data.enabled === false) throw new Error('This account cannot sign in.')
    setUser(data)
    return data
  }, [])

  useEffect(() => {
    const id = api.interceptors.response.use(undefined, (error) => {
      if (error.response?.status === 401 && !PUBLIC.includes(error.config.url)) clear()
      return Promise.reject(error)
    })
    return () => api.interceptors.response.eject(id)
  }, [clear])

  useEffect(() => {
    const token = localStorage.getItem(KEY)
    const restore = async () => {
      if (!token) return
      if (isExpired(token)) return clear()
      try {
        await fetchMe()
      } catch (error) {
        const status = error.response?.status
        if (!error.response || status >= 500) setOffline(true) // keep the token and allow a retry
        else clear()
      }
    }
    restore().finally(() => setLoading(false))
  }, [clear, fetchMe])

  // log out when the token expires during a session
  useEffect(() => {
    if (!user) return
    const timer = setInterval(() => {
      const token = localStorage.getItem(KEY)
      if (!token || isExpired(token)) clear()
    }, 30000)
    return () => clearInterval(timer)
  }, [user, clear])

  async function login(email, password) {
    const { data: token } = await api.post('/api/auth/login', { email, password }) // plain-text JWT
    localStorage.setItem(KEY, token)
    try {
      return await fetchMe()
    } catch (error) {
      clear()
      throw error
    }
  }

  function logout() {
    localStorage.removeItem(KEY)
    window.location.assign('/')
  }

  return (
    <AuthContext.Provider value={{ user, loading, offline, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
