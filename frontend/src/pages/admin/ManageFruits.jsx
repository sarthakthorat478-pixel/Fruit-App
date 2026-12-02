import { useEffect, useState } from 'react';
import { Plus, Pencil, Trash2, Search, PackageX, Boxes } from 'lucide-react';
import { fruitApi, categoryApi, errMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import Loader from '../../components/Loader';
import Modal from '../../components/Modal';
import { currency, qty as fmtQty } from '../../utils/format';

const EMPTY = {
  name: '', categoryId: '', pricePerKg: '', stockQuantity: '', originCountry: '',
  imageUrl: '', description: '', featured: false, bestSeller: false, seasonal: false, active: true,
};
const FALLBACK_IMG =
  'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="42" height="42"><rect width="100%" height="100%" fill="%23f1f5f9"/><text x="50%" y="50%" font-size="22" text-anchor="middle" dy=".35em">🍎</text></svg>';

export default function ManageFruits() {
  const { toast } = useToast();
  const [fruits, setFruits] = useState(null);
  const [categories, setCategories] = useState([]);
  const [search, setSearch] = useState('');
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(null);
  const [stockFor, setStockFor] = useState(null);
  const [stock, setStock] = useState({ type: 'IN', quantity: '', note: '' });

  function load() {
    Promise.all([fruitApi.listAll(), categoryApi.list()])
      .then(([f, c]) => { setFruits(f); setCategories(c); })
      .catch((err) => toast(errMessage(err), 'error'));
  }
  useEffect(load, [toast]);

  const update = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }));
  const toggle = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.checked }));

  function openNew() { setForm(EMPTY); setEditing({}); }
  function openEdit(f) {
    setForm({
      name: f.name, categoryId: f.categoryId || '', pricePerKg: f.pricePerKg,
      stockQuantity: f.stockQuantity, originCountry: f.originCountry || '',
      imageUrl: f.primaryImage || '', description: f.description || '',
      featured: f.featured, bestSeller: f.bestSeller, seasonal: f.seasonal, active: f.active,
    });
    setEditing(f);
  }

  async function save(e) {
    e.preventDefault();
    setSaving(true);
    const payload = {
      name: form.name,
      categoryId: form.categoryId ? Number(form.categoryId) : null,
      pricePerKg: parseFloat(form.pricePerKg),
      stockQuantity: parseFloat(form.stockQuantity),
      originCountry: form.originCountry,
      description: form.description,
      featured: form.featured, bestSeller: form.bestSeller, seasonal: form.seasonal, active: form.active,
      imageUrls: form.imageUrl ? [form.imageUrl] : [],
    };
    try {
      if (editing.id) await fruitApi.update(editing.id, payload);
      else await fruitApi.create(payload);
      toast(editing.id ? 'Fruit updated' : 'Fruit added');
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
      await fruitApi.remove(deleting.id);
      toast('Fruit deleted', 'info');
      setDeleting(null);
      load();
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  async function adjustStock(e) {
    e.preventDefault();
    try {
      await fruitApi.adjustStock(stockFor.id, { type: stock.type, quantity: parseFloat(stock.quantity), note: stock.note });
      toast('Stock updated');
      setStockFor(null);
      setStock({ type: 'IN', quantity: '', note: '' });
      load();
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  if (!fruits) return <Loader />;

  const filtered = fruits.filter((f) => f.name.toLowerCase().includes(search.toLowerCase()));

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">Fruits</h1>
          <p className="page-subtitle">{fruits.length} fruit(s) in catalog</p>
        </div>
        <div className="flex gap-3">
          <div className="topbar-search" style={{ width: 200 }}>
            <Search size={17} />
            <input placeholder="Search…" value={search} onChange={(e) => setSearch(e.target.value)} />
          </div>
          <button className="btn btn-primary" onClick={openNew}><Plus size={17} /> Add fruit</button>
        </div>
      </div>

      <div className="card">
        {filtered.length === 0 ? (
          <div className="empty"><PackageX size={44} /><p>No fruits found.</p></div>
        ) : (
          <div className="table-wrap">
            <table className="data">
              <thead><tr><th>Fruit</th><th>Category</th><th>Price/kg</th><th>Stock</th><th>Flags</th><th>Actions</th></tr></thead>
              <tbody>
                {filtered.map((f) => (
                  <tr key={f.id}>
                    <td>
                      <div className="flex gap-3 items-center">
                        <img className="thumb" src={f.primaryImage || FALLBACK_IMG} alt={f.name} onError={(e) => (e.target.src = FALLBACK_IMG)} />
                        <div>
                          <div className="font-bold">{f.name}</div>
                          <div className="text-xs muted">{f.originCountry}</div>
                        </div>
                      </div>
                    </td>
                    <td><span className="badge badge-gray">{f.categoryName || '—'}</span></td>
                    <td className="font-bold">{currency(f.pricePerKg)}</td>
                    <td>
                      {Number(f.stockQuantity) <= 0 ? <span className="badge badge-red">Out</span>
                        : Number(f.stockQuantity) <= 10 ? <span className="badge badge-amber">{fmtQty(f.stockQuantity)}</span>
                        : <span className="badge badge-green">{fmtQty(f.stockQuantity)}</span>}
                    </td>
                    <td>
                      <div className="flex gap-2" style={{ flexWrap: 'wrap' }}>
                        {f.featured && <span className="badge badge-blue">Featured</span>}
                        {f.bestSeller && <span className="badge badge-purple">Best</span>}
                        {!f.active && <span className="badge badge-gray">Hidden</span>}
                      </div>
                    </td>
                    <td>
                      <div className="flex gap-2">
                        <button className="btn btn-secondary btn-sm" onClick={() => openEdit(f)}><Pencil size={15} /> Edit</button>
                        <button className="btn-icon" title="Adjust stock" onClick={() => setStockFor(f)}><Boxes size={17} /></button>
                        <button className="btn-icon" title="Delete" onClick={() => setDeleting(f)}><Trash2 size={17} color="var(--red)" /></button>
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
          title={editing.id ? 'Edit fruit' : 'Add fruit'}
          onClose={() => setEditing(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setEditing(null)}>Cancel</button>
              <button className="btn btn-primary" form="fruit-form" disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
            </>
          }
        >
          <form id="fruit-form" onSubmit={save}>
            <div className="field"><label>Name</label><input className="input" value={form.name} onChange={update('name')} required /></div>
            <div className="grid" style={{ gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              <div className="field">
                <label>Category</label>
                <select className="select" value={form.categoryId} onChange={update('categoryId')}>
                  <option value="">— None —</option>
                  {categories.map((c) => <option key={c.id} value={c.id}>{c.name}</option>)}
                </select>
              </div>
              <div className="field"><label>Origin country</label><input className="input" value={form.originCountry} onChange={update('originCountry')} /></div>
            </div>
            <div className="grid" style={{ gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              <div className="field"><label>Price per kg (₹)</label><input className="input" type="number" step="0.01" min="0" value={form.pricePerKg} onChange={update('pricePerKg')} required /></div>
              <div className="field"><label>Stock (kg)</label><input className="input" type="number" step="0.01" min="0" value={form.stockQuantity} onChange={update('stockQuantity')} required /></div>
            </div>
            <div className="field"><label>Image URL</label><input className="input" value={form.imageUrl} onChange={update('imageUrl')} placeholder="https://…" /></div>
            <div className="field"><label>Description</label><textarea className="textarea" value={form.description} onChange={update('description')} /></div>
            <div className="flex gap-4" style={{ flexWrap: 'wrap' }}>
              <Check label="Active" checked={form.active} onChange={toggle('active')} />
              <Check label="Featured" checked={form.featured} onChange={toggle('featured')} />
              <Check label="Best seller" checked={form.bestSeller} onChange={toggle('bestSeller')} />
              <Check label="Seasonal" checked={form.seasonal} onChange={toggle('seasonal')} />
            </div>
          </form>
        </Modal>
      )}

      {stockFor && (
        <Modal
          title={`Adjust stock · ${stockFor.name}`}
          onClose={() => setStockFor(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setStockFor(null)}>Cancel</button>
              <button className="btn btn-primary" form="stock-form">Apply</button>
            </>
          }
        >
          <p className="muted mb-4">Current stock: <b>{fmtQty(stockFor.stockQuantity)}</b></p>
          <form id="stock-form" onSubmit={adjustStock}>
            <div className="grid" style={{ gridTemplateColumns: '1fr 1fr', gap: 12 }}>
              <div className="field">
                <label>Type</label>
                <select className="select" value={stock.type} onChange={(e) => setStock((s) => ({ ...s, type: e.target.value }))}>
                  <option value="IN">Stock IN (add)</option>
                  <option value="OUT">Stock OUT (remove)</option>
                  <option value="ADJUSTMENT">Set exact (kg)</option>
                </select>
              </div>
              <div className="field"><label>Quantity (kg)</label><input className="input" type="number" step="0.01" min="0" value={stock.quantity} onChange={(e) => setStock((s) => ({ ...s, quantity: e.target.value }))} required /></div>
            </div>
            <div className="field"><label>Note</label><input className="input" value={stock.note} onChange={(e) => setStock((s) => ({ ...s, note: e.target.value }))} placeholder="Optional" /></div>
          </form>
        </Modal>
      )}

      {deleting && (
        <Modal
          title="Delete fruit"
          onClose={() => setDeleting(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setDeleting(null)}>Cancel</button>
              <button className="btn btn-danger" onClick={confirmDelete}>Delete</button>
            </>
          }
        >
          <p>Delete <b>{deleting.name}</b>? This cannot be undone.</p>
        </Modal>
      )}
    </>
  );
}

function Check({ label, checked, onChange }) {
  return (
    <label className="flex gap-2 items-center" style={{ cursor: 'pointer' }}>
      <input type="checkbox" checked={checked} onChange={onChange} style={{ accentColor: 'var(--primary)' }} />
      <span className="text-sm">{label}</span>
    </label>
  );
}
