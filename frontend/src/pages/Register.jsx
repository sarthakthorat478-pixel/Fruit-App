import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Leaf, ShoppingBasket, Heart, BadgeCheck } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { errMessage } from '../api/client';

export default function Register() {
  const { register, verifyOtp } = useAuth();
  const { toast } = useToast();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', username: '', email: '', mobile: '', password: '' });
  const [loading, setLoading] = useState(false);
  const [otpStep, setOtpStep] = useState(false);
  const [otp, setOtp] = useState('');

  const update = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }));

  async function handleSubmit(e) {
    e.preventDefault();
    setLoading(true);
    try {
      const result = await register(form);
      if (result.requiresOtp) {
        setOtpStep(true);
        toast(result.devOtp ? `OTP (dev): ${result.devOtp}` : 'OTP sent to your email', 'info');
      } else {
        toast(`Welcome to FreshCart, ${result.profile.fullName}!`);
        navigate('/app');
      }
    } catch (err) {
      toast(errMessage(err, 'Registration failed'), 'error');
    } finally {
      setLoading(false);
    }
  }

  async function handleVerify(e) {
    e.preventDefault();
    setLoading(true);
    try {
      const profile = await verifyOtp(form.email, otp);
      toast(`Welcome to FreshCart, ${profile.fullName}!`);
      navigate('/app');
    } catch (err) {
      toast(errMessage(err, 'Verification failed'), 'error');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="auth-wrap">
      <div className="auth-side">
        <div className="auth-blob" style={{ width: 260, height: 260, background: '#22c55e', bottom: -50, right: -40 }} />
        <div style={{ position: 'relative' }}>
          <h1>Join the freshest<br />shop in town.</h1>
          <p>Create your customer account to shop for fresh fruit, track orders, and check out in seconds.</p>
          <div className="auth-features">
            <div className="auth-feature"><span className="tick"><ShoppingBasket size={16} /></span> Curated fruit catalog</div>
            <div className="auth-feature"><span className="tick"><Heart size={16} /></span> Wishlist & smart cart</div>
            <div className="auth-feature"><span className="tick"><BadgeCheck size={16} /></span> Order history & coupons</div>
          </div>
        </div>
      </div>

      <div className="auth-main">
        <div className="auth-card">
          <div className="auth-brand">
            <span className="logo"><Leaf size={24} color="var(--primary)" /></span>
            FreshCart
          </div>

          {!otpStep ? (
            <>
              <h2 className="page-title">Create account</h2>
              <p className="muted mb-4">It only takes a minute.</p>
              <form onSubmit={handleSubmit}>
                <div className="field">
                  <label>Full name</label>
                  <input className="input" placeholder="Jane Doe" value={form.fullName} onChange={update('fullName')} required />
                </div>
                <div className="grid" style={{ gridTemplateColumns: '1fr 1fr', gap: 12 }}>
                  <div className="field">
                    <label>Username</label>
                    <input className="input" placeholder="janedoe" value={form.username} onChange={update('username')} minLength={3} required />
                  </div>
                  <div className="field">
                    <label>Mobile</label>
                    <input className="input" placeholder="Optional" value={form.mobile} onChange={update('mobile')} />
                  </div>
                </div>
                <div className="field">
                  <label>Email</label>
                  <input className="input" type="email" placeholder="you@example.com" value={form.email} onChange={update('email')} required />
                </div>
                <div className="field">
                  <label>Password</label>
                  <input className="input" type="password" placeholder="At least 6 characters" value={form.password} onChange={update('password')} minLength={6} required />
                </div>
                <button className="btn btn-primary btn-block" disabled={loading}>
                  {loading ? 'Creating account…' : 'Create account'}
                </button>
              </form>
            </>
          ) : (
            <>
              <h2 className="page-title">Verify email</h2>
              <p className="muted mb-4">Enter the 6-digit code sent to {form.email}.</p>
              <form onSubmit={handleVerify}>
                <div className="field">
                  <label>OTP code</label>
                  <input className="input" placeholder="123456" value={otp} onChange={(e) => setOtp(e.target.value)} required />
                </div>
                <button className="btn btn-primary btn-block" disabled={loading}>
                  {loading ? 'Verifying…' : 'Verify & continue'}
                </button>
              </form>
            </>
          )}

          <p className="muted mt-4" style={{ textAlign: 'center' }}>
            Already have an account? <Link className="link" to="/login">Sign in</Link>
          </p>
        </div>
      </div>
    </div>
  );
}
