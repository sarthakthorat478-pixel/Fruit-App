export default function Loader({ label }) {
  return (
    <div className="loader-center">
      <div style={{ textAlign: 'center' }}>
        <div className="spinner" style={{ margin: '0 auto' }} />
        {label && <p className="muted mt-2">{label}</p>}
      </div>
    </div>
  );
}
