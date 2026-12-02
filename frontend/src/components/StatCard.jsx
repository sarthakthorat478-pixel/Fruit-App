const TONES = {
  green: { bg: 'var(--primary-light)', fg: 'var(--primary-dark)' },
  blue: { bg: 'var(--blue-light)', fg: '#1d4ed8' },
  orange: { bg: 'var(--orange-light)', fg: '#c2410c' },
  purple: { bg: 'var(--purple-light)', fg: '#6d28d9' },
  red: { bg: 'var(--red-light)', fg: '#b91c1c' },
  amber: { bg: 'var(--amber-light)', fg: '#b45309' },
};

export default function StatCard({ icon: Icon, label, value, foot, tone = 'green' }) {
  const t = TONES[tone] || TONES.green;
  return (
    <div className="stat-card">
      <div className="stat-top">
        <span className="stat-label">{label}</span>
        <span className="stat-icon" style={{ background: t.bg, color: t.fg }}>
          {Icon && <Icon size={22} />}
        </span>
      </div>
      <div className="stat-value">{value}</div>
      {foot && <div className="stat-foot">{foot}</div>}
    </div>
  );
}
