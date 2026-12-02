import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Leaf, User, Lock, ShieldCheck, Truck, Sparkles } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { errMessage } from '../api/client';

const iconStyle = { position: 'absolute', left: 13, top: '50%', transform: 'translateY(-50%)', color: 'var(--text-soft)' };

export default function Login() {
  const { login } = useAuth();
  const { toast } = useToast();
  const navigate = useNavigate();
  const [loginId, setLoginId] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setLoading(true);
    try {
      const profile = await login(loginId, password);
      toast(`Welcome back, ${profile.fullName}!`);
      navigate(profile.roles?.includes('ADMIN') ? '/admin' : '/app');
    } catch (err) {
      toast(errMessage(err, 'Login failed'), 'error');
    } finally {
      setLoading(false);
    }
  }

  function fill(id, pw) {
    setLoginId(id);
    setPassword(pw);
  }

  return (
    <div className="auth-wrap">
      <div className="auth-side">
        <div className="auth-blob" style={{ width: 280, height: 280, background: '#22c55e', top: -60, right: -60 }} />
        <div className="auth-blob" style={{ width: 200, height: 200, background: '#16a34a', bottom: 40, left: -40 }} />
        <div style={{ position: 'relative' }}>
          <h1>Fresh fruit,<br />delivered with care.</h1>
          <p>Shop the freshest produce, track every order, and manage your fruit business from one beautiful dashboard.</p>
          <div className="auth-features">
            <div className="auth-feature"><span className="tick"><Sparkles size={16} /></span> Handpicked, farm-fresh produce</div>
            <div className="auth-feature"><span className="tick"><Truck size={16} /></span> Real-time order tracking</div>
            <div className="auth-feature"><span className="tick"><ShieldCheck size={16} /></span> Secure customer & admin roles</div>
          </div>
        </div>
      </div>

      <div className="auth-main">
        <div className="auth-card">
          <div className="auth-brand">
            <span className="logo"><Leaf size={24} color="var(--primary)" /></span>
            FreshCart
          </div>
          <h2 className="page-title">Sign in</h2>
          <p className="muted mb-4">Welcome back! Please enter your details.</p>

          <form onSubmit={handleSubmit}>
            <div className="field">
              <label>Username or email</label>
              <div style={{ position: 'relative' }}>
                <User size={17} style={iconStyle} />
                <input className="input" style={{ paddingLeft: 40 }} placeholder="admin or you@example.com"
                       value={loginId} onChange={(e) => setLoginId(e.target.value)} required />
              </div>
            </div>
            <div className="field">
              <label>Password</label>
              <div style={{ position: 'relative' }}>
                <Lock size={17} style={iconStyle} />
                <input className="input" style={{ paddingLeft: 40 }} type="password" placeholder="••••••••"
                       value={password} onChange={(e) => setPassword(e.target.value)} required />
              </div>
            </div>
            <button className="btn btn-primary btn-block" disabled={loading}>
              {loading ? 'Signing in…' : 'Sign in'}
            </button>
          </form>

          <div className="demo-box">
            <b>Demo accounts</b> — click to autofill:
            <div className="flex gap-2 mt-2">
              <button className="btn btn-secondary btn-sm" type="button" onClick={() => fill('admin', 'admin123')}>Admin</button>
              <button className="btn btn-secondary btn-sm" type="button" onClick={() => fill('customer', 'user123')}>Customer</button>
            </div>
          </div>

          <p className="muted mt-4" style={{ textAlign: 'center' }}>
            Don’t have an account? <Link className="link" to="/register">Create one</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
