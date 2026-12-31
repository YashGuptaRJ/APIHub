export const date = (v) => (v ? new Date(v).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }) : '—')
export const money = (v, currency = 'INR') => new Intl.NumberFormat('en-IN', { style: 'currency', currency }).format(v || 0)
export const errorMessage = (e, fallback) => (e.response?.status < 500 && typeof e.response.data === 'string' && e.response.data) || fallback