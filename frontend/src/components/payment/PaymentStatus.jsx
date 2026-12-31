import { CircleCheck, CircleX, Clock } from 'lucide-react'
import '../../styles/payment.css'

const views = {
  success: [CircleCheck, 'Payment successful'],
  failed: [CircleX, 'Payment not completed'],
  pending: [Clock, 'Payment pending confirmation'],
}

export default function PaymentStatus({ status, message, children }) {
  const [Icon, title] = views[status]
  return (
    <div className={`pay-status ${status}`} role="status">
      <Icon size={44} />
      <h3>{title}</h3>
      {message && <p>{message}</p>}
      {children}
    </div>
  )
}
