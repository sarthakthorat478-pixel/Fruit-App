const MAP = {
  PENDING: 'badge-amber',
  CONFIRMED: 'badge-blue',
  PROCESSING: 'badge-blue',
  SHIPPED: 'badge-purple',
  OUT_FOR_DELIVERY: 'badge-purple',
  DELIVERED: 'badge-green',
  CANCELLED: 'badge-red',
  RETURNED: 'badge-red',
  PAID: 'badge-green',
  FAILED: 'badge-red',
  REFUNDED: 'badge-gray',
};

function label(status) {
  if (!status) return '—';
  return status
    .toLowerCase()
    .split('_')
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(' ');
}

export default function StatusBadge({ status }) {
  return <span className={`badge ${MAP[status] || 'badge-gray'}`}>{label(status)}</span>;
}
