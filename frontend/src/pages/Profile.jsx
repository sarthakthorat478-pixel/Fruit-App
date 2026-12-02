import { useEffect, useState } from 'react';
import { AtSign, Mail, Phone, Shield, Save, KeyRound, Clock } from 'lucide-react';
import { userApi, errMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import Loader from '../components/Loader';
import { dateTime } from '../utils/format';

export default function Profile() {
  const { updateUser } = useAuth();
  const { toast } = useToast();
  const [profile, setProfile] = useState(null);
  const [form, setForm] = useState({ fullName: '', mobile: '' });
  const [pw, setPw] = useState({ currentPassword: '', newPassword: '' });
  const [saving, setSaving] = useState(false);
  const [changing, setChanging] = useState(false);

  useEffect(() => {
    userApi.profile()
      .then((p) => {
        setProfile(p);
        setForm({ fullName: p.fullName || '', mobile: p.mobile || '' });
      })
      .catch((err) => toast(errMessage(err), 'error'));
  }, [toast]);

  async function saveProfile(e) {
    e.preventDefault();
    setSaving(true);
    try {
      const updated = await userApi.updateProfile(form);
      setProfile(updated);
      updateUser({ fullName: updated.fullName });
      toast('Profile updated');
    } catch (err) {
      toast(errMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  }

  async function changePassword(e) {
    e.preventDefault();
    setChanging(true);
    try {
      await userApi.changePassword(pw);
      setPw({ currentPassword: '', newPassword: '' });
      toast('Password updated');
    } catch (err) {
      toast(errMessage(err), 'error');
    } finally {
      setChanging(false);
    }
  }

  if (!profile) return <Loader />;

  const initials = (profile.fullName || 'U').split(' ').map((s) => s[0]).slice(0, 2).join('').toUpperCase();

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">My Profile</h1>
          <p className="page-subtitle">Manage your account details</p>
        </div>
      </div>

      <div className="grid two-col">
        <div style={{ display: 'flex', flexDirection: 'column', gap: 20 }}>
          <div className="card card-pad">
            <h3 className="card-title mb-4">Edit details</h3>
            <form onSubmit={saveProfile}>
              <div className="field">
                <label>Full name</label>
                <input className="input" value={form.fullName} onChange={(e) => setForm((f) => ({ ...f, fullName: e.target.value }))} required />
              </div>
              <div className="field">
                <label>Mobile</label>
                <input className="input" value={form.mobile} onChange={(e) => setForm((f) => ({ ...f, mobile: e.target.value }))} placeholder="Add a mobile number" />
              </div>
              <button className="btn btn-primary" disabled={saving}>
                <Save size={17} /> {saving ? 'Saving…' : 'Save changes'}
              </button>
            </form>
          </div>

          <div className="card card-pad">
            <h3 className="card-title mb-4">Change password</h3>
            <form onSubmit={changePassword}>
              <div className="field">
                <label>Current password</label>
                <input className="input" type="password" value={pw.currentPassword} onChange={(e) => setPw((p) => ({ ...p, currentPassword: e.target.value }))} required />
              </div>
              <div className="field">
                <label>New password</label>
                <input className="input" type="password" value={pw.newPassword} onChange={(e) => setPw((p) => ({ ...p, newPassword: e.target.value }))} minLength={6} required />
              </div>
              <button className="btn btn-secondary" disabled={changing}>
                <KeyRound size={17} /> {changing ? 'Updating…' : 'Update password'}
              </button>
            </form>
          </div>
        </div>

        <div className="card card-pad" style={{ height: 'fit-content' }}>
          <div style={{ textAlign: 'center', paddingBottom: 18, borderBottom: '1px solid var(--border)' }}>
            <div className="avatar" style={{ width: 76, height: 76, fontSize: 28, margin: '0 auto 12px' }}>{initials}</div>
            <div className="font-bold" style={{ fontSize: 18 }}>{profile.fullName}</div>
            <div className="muted text-sm">@{profile.username}</div>
            <div className="flex gap-2 mt-2" style={{ justifyContent: 'center' }}>
              {profile.roles.map((r) => (
                <span key={r} className={`badge ${r === 'ADMIN' ? 'badge-purple' : 'badge-green'}`}><Shield size={13} /> {r}</span>
              ))}
            </div>
          </div>
          <div style={{ display: 'flex', flexDirection: 'column', gap: 14, paddingTop: 18 }}>
            <InfoRow icon={AtSign} label="Username" value={profile.username} />
            <InfoRow icon={Mail} label="Email" value={profile.email} />
            <InfoRow icon={Phone} label="Mobile" value={profile.mobile || '—'} />
            <InfoRow icon={Clock} label="Last login" value={dateTime(profile.lastLoginAt)} />
          </div>
        </div>
      </div>
    </>
  );
}

function InfoRow({ icon: Icon, label, value }) {
  return (
    <div className="flex gap-3 items-center">
      <span className="stat-icon" style={{ width: 38, height: 38, background: 'var(--surface-2)', color: 'var(--text-muted)' }}>
        <Icon size={18} />
      </span>
      <div>
        <div className="text-xs muted">{label}</div>
        <div className="font-bold text-sm" style={{ wordBreak: 'break-word' }}>{value}</div>
      </div>
    </div>
  );
}
