export function currency(value) {
  const num = Number(value || 0);
  return num.toLocaleString('en-IN', {
    style: 'currency',
    currency: 'INR',
    maximumFractionDigits: 2,
  });
}

export function qty(value) {
  const num = Number(value || 0);
  // Trim trailing zeros: 2.00 -> 2, 1.50 -> 1.5
  return `${parseFloat(num.toFixed(2))} kg`;
}

export function date(value) {
  if (!value) return '—';
  return new Date(value).toLocaleDateString('en-IN', { year: 'numeric', month: 'short', day: 'numeric' });
}

export function dateTime(value) {
  if (!value) return '—';
  return new Date(value).toLocaleString('en-IN', {
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit',
  });
}
