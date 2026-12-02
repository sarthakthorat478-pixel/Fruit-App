import { useEffect, useState } from 'react';
import { Trash2, Users, Search, Ban, CheckCircle2, ShieldPlus, ShieldMinus } from 'lucide-react';
import { userApi, errMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import { useAuth } from '../../context/AuthContext';
import Loader from '../../components/Loader';
import Modal from '../../components/Modal';
import { date } from '../../utils/format';

export default function ManageUsers() {
  const { toast } = useToast();
  const { user: me } = useAuth();
  const [users, setUsers] = useState(null);
  const [search, setSearch] = useState('');
  const [deleting, setDeleting] = useState(null);

  function load() {
    userApi.all().then(setUsers).catch((err) => toast(errMessage(err), 'error'));
  }
  useEffect(load, [toast]);

  function replace(updated) {
    setUsers((list) => list.map((u) => (u.id === updated.id ? updated : u)));
  }

  async function toggleBlock(u) {
    try { replace(await userApi.setBlocked(u.id, !u.blocked)); toast(u.blocked ? 'User unblocked' : 'User blocked'); }
    catch (err) { toast(errMessage(err), 'error'); }
  }
  async function toggleAdmin(u) {
    const isAdmin = u.roles.includes('ADMIN');
    try { replace(await userApi.setAdmin(u.id, !isAdmin)); toast(isAdmin ? 'Admin removed' : 'Promoted to admin'); }
    catch (err) { toast(errMessage(err), 'error'); }
  }
  async function confirmDelete() {
    try { await userApi.remove(deleting.id); toast('User deleted', 'info'); setDeleting(null); load(); }
    catch (err) { toast(errMessage(err), 'error'); }
  }

  if (!users) return <Loader />;

  const filtered = users.filter((u) =>
    u.fullName.toLowerCase().includes(search.toLowerCase()) ||
    u.email.toLowerCase().includes(search.toLowerCase()) ||
    u.username.toLowerCase().includes(search.toLowerCase()));

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">Customers</h1>
          <p className="page-subtitle">{users.length} registered user(s)</p>
        </div>
        <div className="topbar-search" style={{ width: 240 }}>
          <Search size={17} />
          <input placeholder="Search name, email, username…" value={search} onChange={(e) => setSearch(e.target.value)} />
        </div>
      </div>

      <div className="card">
        {filtered.length === 0 ? (
          <div className="empty"><Users size={44} /><p>No users found.</p></div>
        ) : (
          <div className="table-wrap">
            <table className="data">
              <thead><tr><th>User</th><th>Contact</th><th>Roles</th><th>Status</th><th>Joined</th><th>Actions</th></tr></thead>
              <tbody>
                {filtered.map((u) => {
                  const initials = u.fullName.split(' ').map((s) => s[0]).slice(0, 2).join('').toUpperCase();
                  const isSelf = u.id === me?.id;
                  const isAdmin = u.roles.includes('ADMIN');
                  return (
                    <tr key={u.id}>
                      <td>
                        <div className="flex gap-3 items-center">
                          <div className="avatar" style={{ width: 38, height: 38, fontSize: 13, background: isAdmin ? 'var(--purple)' : 'var(--primary)' }}>{initials}</div>
                          <div>
                            <div className="font-bold">{u.fullName} {isSelf && <span className="badge badge-gray">You</span>}</div>
                            <div className="text-xs muted">@{u.username}</div>
                          </div>
                        </div>
                      </td>
                      <td className="text-sm">{u.email}<br /><span className="muted text-xs">{u.mobile || '—'}</span></td>
                      <td>
                        <div className="flex gap-2" style={{ flexWrap: 'wrap' }}>
                          {u.roles.map((r) => <span key={r} className={`badge ${r === 'ADMIN' ? 'badge-purple' : 'badge-green'}`}>{r}</span>)}
                        </div>
                      </td>
                      <td>{u.blocked ? <span className="badge badge-red">Blocked</span> : <span className="badge badge-green">Active</span>}</td>
                      <td className="muted text-sm">{date(u.createdAt)}</td>
                      <td>
                        <div className="flex gap-2">
                          <button className="btn btn-secondary btn-sm" disabled={isSelf} onClick={() => toggleAdmin(u)} title={isAdmin ? 'Remove admin' : 'Make admin'}>
                            {isAdmin ? <ShieldMinus size={15} /> : <ShieldPlus size={15} />}
                          </button>
                          <button className="btn btn-secondary btn-sm" disabled={isSelf} onClick={() => toggleBlock(u)} title={u.blocked ? 'Unblock' : 'Block'}>
                            {u.blocked ? <CheckCircle2 size={15} /> : <Ban size={15} />}
                          </button>
                          <button className="btn-icon" disabled={isSelf} onClick={() => setDeleting(u)} title="Delete">
                            <Trash2 size={17} color={isSelf ? 'var(--text-soft)' : 'var(--red)'} />
                          </button>
                        </div>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {deleting && (
        <Modal
          title="Delete customer"
          onClose={() => setDeleting(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setDeleting(null)}>Cancel</button>
              <button className="btn btn-danger" onClick={confirmDelete}>Delete</button>
            </>
          }
        >
          <p>Delete <b>{deleting.fullName}</b> (@{deleting.username})? This cannot be undone.</p>
        </Modal>
      )}
    </>
  );
}
