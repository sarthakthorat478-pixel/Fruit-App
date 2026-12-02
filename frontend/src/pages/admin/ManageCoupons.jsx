import { useEffect, useState } from 'react';
import { Plus, Pencil, Trash2, Ticket } from 'lucide-react';
import { couponApi, errMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import Loader from '../../components/Loader';
import Modal from '../../components/Modal';
import { currency } from '../../utils/format';

const EMPTY = {
  code: '', description: '', discountType: 'PERCENT', discountValue: '',
  minOrderAmount: '', maxDiscount: '', usageLimit: '', active: true,
};

export default function ManageCoupons() {
  const { toast } = useToast();
  const [coupons, setCoupons] = useState(null);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(null);

  function load() {
    couponApi.list().then(setCoupons).catch((err) => toast(errMessage(err), 'error'));
  }
  useEffect(load, [toast]);

  const update = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }));

  function openNew() { setForm(EMPTY); setEditing({}); }
  function openEdit(c) {
    setForm({
      code: c.code, description: c.description || '', discountType: c.discountType,
      discountValue: c.discountValue, minOrderAmount: c.minOrderAmount || '',
      maxDiscount: c.maxDiscount || '', usageLimit: c.usageLimit || '', active: c.active,
    });
    setEditing(c);
  }

  async function save(e) {
    e.preventDefault();
    setSaving(true);
    const payload = {
      code: form.code, description: form.description, discountType: form.discountType,
      discountValue: parseFloat(form.discountValue),
      minOrderAmount: form.minOrderAmount ? parseFloat(form.minOrderAmount) : 0,
      maxDiscount: form.maxDiscount ? parseFloat(form.maxDiscount) : 0,
      usageLimit: form.usageLimit ? parseInt(form.usageLimit, 10) : 0,
      active: form.active,
    };
    try {
      if (editing.id) await couponApi.update(editing.id, payload);
      else await couponApi.create(payload);
      toast(editing.id ? 'Coupon updated' : 'Coupon created');
      setEditing(null);
      load();
    } catch (err) {
      toast(errMessage(err), 'error');
    } finally {
      setSaving(false);
    }
  }

  async function confirmDelete() {
    try {
      await couponApi.remove(deleting.id);
      toast('Coupon deleted', 'info');
      setDeleting(null);
      load();
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  if (!coupons) return <Loader />;

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">Coupons</h1>
          <p className="page-subtitle">{coupons.length} coupon(s)</p>
        </div>
        <button className="btn btn-primary" onClick={openNew}><Plus size={17} /> Create coupon</button>
      </div>

      <div className="card">
        {coupons.length === 0 ? (
          <div className="empty"><Ticket size={44} /><p>No coupons yet.</p></div>
        ) : (
          <div className="table-wrap">
            <table className="data">
              <thead><tr><th>Code</th><th>Discount</th><th>Min order</th><th>Used</th><th>Status</th><th>Actions</th></tr></thead>
              <tbody>
                {coupons.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <div className="font-bold">{c.code}</div>
                      <div className="text-xs muted">{c.description}</div>
                    </td>
                    <td className="font-bold">{c.discountType === 'PERCENT' ? `${c.discountValue}%` : currency(c.discountValue)}</td>
                    <td>{currency(c.minOrderAmount)}</td>
                    <td className="muted">{c.usedCount}{c.usageLimit > 0 ? ` / ${c.usageLimit}` : ''}</td>
                    <td>{c.active ? <span className="badge badge-green">Active</span> : <span className="badge badge-gray">Inactive</span>}</td>
                    <td>
                      <div className="flex gap-2">
                        <button className="btn btn-secondary btn-sm" onClick={() => openEdit(c)}><Pencil size={15} /> Edit</button>
                        <button className="btn-icon" onClick={() => setDeleting(c)}><Trash2 size={17} color="var(--red)" /></button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {editing && (
        <Modal
          title={editing.id ? 'Edit coupon' : 'Create coupon'}
          onClose={() => setEditing(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setEditing(null)}>Cancel</button>
              <button className="btn btn-primary" form="coupon-form" disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
            </>
          }
        >
          <form id="coupon-form" onSubmit={save}>
            <div className="grid" style={{ gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              <div className="field"><label>Code</label><input className="input" value={form.code} onChange={update('code')} placeholder="FRESH10" required /></div>
              <div className="field">
                <label>Type</label>
                <select className="select" value={form.discountType} onChange={update('discountType')}>
                  <option value="PERCENT">Percent (%)</option>
                  <option value="FLAT">Flat (₹)</option>
                </select>
              </div>
            </div>
            <div className="field"><label>Description</label><input className="input" value={form.description} onChange={update('description')} /></div>
            <div className="grid" style={{ gridTemplateColumns: '1fr 1fr 1fr', gap: 12 }}>
              <div className="field"><label>Value</label><input className="input" type="number" step="0.01" min="0" value={form.discountValue} onChange={update('discountValue')} required /></div>
              <div className="field"><label>Min order (₹)</label><input className="input" type="number" step="0.01" min="0" value={form.minOrderAmount} onChange={update('minOrderAmount')} /></div>
              <div className="field"><label>Max discount (₹)</label><input className="input" type="number" step="0.01" min="0" value={form.maxDiscount} onChange={update('maxDiscount')} /></div>
            </div>
            <div className="field"><label>Usage limit (0 = unlimited)</label><input className="input" type="number" min="0" value={form.usageLimit} onChange={update('usageLimit')} /></div>
            <label className="flex gap-2 items-center" style={{ cursor: 'pointer' }}>
              <input type="checkbox" checked={form.active} onChange={(e) => setForm((f) => ({ ...f, active: e.target.checked }))} style={{ accentColor: 'var(--primary)' }} />
              <span className="text-sm">Active</span>
            </label>
          </form>
        </Modal>
      )}

      {deleting && (
        <Modal
          title="Delete coupon"
          onClose={() => setDeleting(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setDeleting(null)}>Cancel</button>
              <button className="btn btn-danger" onClick={confirmDelete}>Delete</button>
            </>
          }
        >
          <p>Delete coupon <b>{deleting.code}</b>?</p>
        </Modal>
      )}
    </>
  );
}
