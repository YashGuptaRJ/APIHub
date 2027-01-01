import PublishApi from '../provider/PublishApi'
import MyApis from '../provider/MyApis'

export default function ProviderSection({ title }) {
  return title === 'Publish API' ? <PublishApi /> : <MyApis />
}