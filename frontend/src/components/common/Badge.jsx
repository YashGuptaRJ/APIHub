export default function Badge({ status }) {
  return <span className={`sb-badge ${String(status).toLowerCase()}`}>{status}</span>
}
