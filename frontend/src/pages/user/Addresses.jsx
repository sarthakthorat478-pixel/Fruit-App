import { useEffect, useState } from 'react';
import { MapPin, Plus, Pencil, Trash2, Home } from 'lucide-react';
import { addressApi, errMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import Loader from '../../components/Loader';
import Modal from '../../components/Modal';

const EMPTY = { label: '', fullName: '', mobile: '', line1: '', line2: '', city: '', state: '', pincode: '', country: 'India', defaultAddress: false };

export default function Addresses() {
  const { toast } = useToast();
  const [addresses, setAddresses] = useState(null);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(null);

  function load() {
    addressApi.list().then(setAddresses).catch((err) => toast(errMessage(err), 'error'));
  }
  useEffect(load, [toast]);

  const update = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }));

  function openNew() { setForm(EMPTY); setEditing({}); }
  function openEdit(a) { setForm({ ...a }); setEditing(a); }

  async function save(e) {
    e.preventDefault();
    setSaving(true);
    try {
      if (editing.id) await addressApi.update(editing.id, form);
      else await addressApi.create(form);
      toast('Address saved');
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
      await addressApi.remove(deleting.id);
      toast('Address deleted', 'info');
      setDeleting(null);
      load();
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  if (!addresses) return <Loader />;

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">Addresses</h1>
          <p className="page-subtitle">{addresses.length} saved address(es)</p>
        </div>
        <button className="btn btn-primary" onClick={openNew}><Plus size={17} /> Add address</button>
      </div>

      {addresses.length === 0 ? (
        <div className="card empty"><MapPin size={48} /><p>No addresses yet. Add one for faster checkout.</p></div>
      ) : (
        <div className="grid" style={{ gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))' }}>
          {addresses.map((a) => (
            <div className="card card-pad" key={a.id}>
              <div className="flex justify-between items-center mb-4">
                <span className="badge badge-gray"><Home size={13} /> {a.label || 'Address'}</span>
                {a.defaultAddress && <span className="badge badge-green">Default</span>}
              </div>
              <div className="font-bold">{a.fullName}</div>
              <div className="text-sm muted mt-2">{a.line1}{a.line2 ? `, ${a.line2}` : ''}</div>
              <div className="text-sm muted">{a.city}, {a.state} {a.pincode}</div>
              <div className="text-sm muted">{a.country} · {a.mobile}</div>
              <div className="flex gap-2 mt-4">
                <button className="btn btn-secondary btn-sm" onClick={() => openEdit(a)}><Pencil size={15} /> Edit</button>
                <button className="btn-icon" onClick={() => setDeleting(a)}><Trash2 size={17} color="var(--red)" /></button>
              </div>
            </div>
          ))}
        </div>
      )}

      {editing && (
        <Modal
          title={editing.id ? 'Edit address' : 'Add address'}
          onClose={() => setEditing(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setEditing(null)}>Cancel</button>
              <button className="btn btn-primary" form="addr-form" disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
            </>
          }
        >
          <form id="addr-form" onSubmit={save}>
            <div className="grid" style={{ gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              <div className="field"><label>Label</label><input className="input" placeholder="Home / Work" value={form.label} onChange={update('label')} /></div>
              <div className="field"><label>Full name</label><input className="input" value={form.fullName} onChange={update('fullName')} required /></div>
            </div>
            <div className="field"><label>Mobile</label><input className="input" value={form.mobile} onChange={update('mobile')} required /></div>
            <div className="field"><label>Address line 1</label><input className="input" value={form.line1} onChange={update('line1')} required /></div>
            <div className="field"><label>Address line 2</label><input className="input" value={form.line2} onChange={update('line2')} /></div>
            <div className="grid" style={{ gridTemplateColumns: '1fr 1fr 1fr', gap: 12 }}>
              <div className="field"><label>City</label><input className="input" value={form.city} onChange={update('city')} required /></div>
              <div className="field"><label>State</label><input className="input" value={form.state} onChange={update('state')} required /></div>
              <div className="field"><label>Pincode</label><input className="input" value={form.pincode} onChange={update('pincode')} required /></div>
            </div>
            <label className="flex gap-2 items-center" style={{ cursor: 'pointer' }}>
              <input type="checkbox" checked={form.defaultAddress} onChange={(e) => setForm((f) => ({ ...f, defaultAddress: e.target.checked }))} style={{ accentColor: 'var(--primary)' }} />
              <span className="text-sm">Set as default address</span>
            </label>
          </form>
        </Modal>
      )}

      {deleting && (
        <Modal
          title="Delete address"
          onClose={() => setDeleting(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setDeleting(null)}>Cancel</button>
              <button className="btn btn-danger" onClick={confirmDelete}>Delete</button>
            </>
          }
        >
          <p>Delete this address for <b>{deleting.fullName}</b>?</p>
        </Modal>
      )}
    </>
  );
}
