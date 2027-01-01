import { useNavigate } from 'react-router-dom'
import providerApiService from '../../services/providerApiService'
import ApiForm from './ApiForm'
import '../../styles/subscriptions-billing.css'
import './provider.css'

export default function PublishApi() {
  const navigate = useNavigate()

  async function publish(body) {
    await providerApiService.publish(body)
    navigate('/provider/apis', { state: { notice: 'API submitted. It is waiting for admin approval.' } })
  }

  return (
    <div className="sb">
      <header>
        <h1>Publish <span>API</span></h1>
        <p>Submit your API for review. It appears in the marketplace after an admin approves it.</p>
      </header>
      <div className="sb-card">
        <ApiForm submitLabel="Submit for approval" onSubmit={publish} />
      </div>
    </div>
  )
}
