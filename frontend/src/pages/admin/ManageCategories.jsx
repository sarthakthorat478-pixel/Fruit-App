import { useEffect, useState } from 'react';
import { Plus, Pencil, Trash2, Tags } from 'lucide-react';
import { categoryApi, errMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import Loader from '../../components/Loader';
import Modal from '../../components/Modal';

const EMPTY = { name: '', description: '', imageUrl: '', active: true };

export default function ManageCategories() {
  const { toast } = useToast();
  const [categories, setCategories] = useState(null);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(EMPTY);
  const [saving, setSaving] = useState(false);
  const [deleting, setDeleting] = useState(null);

  function load() {
    categoryApi.listAll().then(setCategories).catch((err) => toast(errMessage(err), 'error'));
  }
  useEffect(load, [toast]);

  const update = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }));

  function openNew() { setForm(EMPTY); setEditing({}); }
  function openEdit(c) { setForm({ name: c.name, description: c.description || '', imageUrl: c.imageUrl || '', active: c.active }); setEditing(c); }

  async function save(e) {
    e.preventDefault();
    setSaving(true);
    try {
      if (editing.id) await categoryApi.update(editing.id, form);
      else await categoryApi.create(form);
      toast(editing.id ? 'Category updated' : 'Category added');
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
      await categoryApi.remove(deleting.id);
      toast('Category deleted', 'info');
      setDeleting(null);
      load();
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  if (!categories) return <Loader />;

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">Categories</h1>
          <p className="page-subtitle">{categories.length} categor(ies)</p>
        </div>
        <button className="btn btn-primary" onClick={openNew}><Plus size={17} /> Add category</button>
      </div>

      <div className="card">
        {categories.length === 0 ? (
          <div className="empty"><Tags size={44} /><p>No categories yet.</p></div>
        ) : (
          <div className="table-wrap">
            <table className="data">
              <thead><tr><th>Name</th><th>Description</th><th>Status</th><th>Actions</th></tr></thead>
              <tbody>
                {categories.map((c) => (
                  <tr key={c.id}>
                    <td className="font-bold">{c.name}</td>
                    <td className="muted text-sm">{c.description || '—'}</td>
                    <td>{c.active ? <span className="badge badge-green">Active</span> : <span className="badge badge-gray">Hidden</span>}</td>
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
          title={editing.id ? 'Edit category' : 'Add category'}
          onClose={() => setEditing(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setEditing(null)}>Cancel</button>
              <button className="btn btn-primary" form="cat-form" disabled={saving}>{saving ? 'Saving…' : 'Save'}</button>
            </>
          }
        >
          <form id="cat-form" onSubmit={save}>
            <div className="field"><label>Name</label><input className="input" value={form.name} onChange={update('name')} required /></div>
            <div className="field"><label>Description</label><textarea className="textarea" value={form.description} onChange={update('description')} /></div>
            <div className="field"><label>Image URL</label><input className="input" value={form.imageUrl} onChange={update('imageUrl')} placeholder="https://…" /></div>
            <label className="flex gap-2 items-center" style={{ cursor: 'pointer' }}>
              <input type="checkbox" checked={form.active} onChange={(e) => setForm((f) => ({ ...f, active: e.target.checked }))} style={{ accentColor: 'var(--primary)' }} />
              <span className="text-sm">Active (visible to customers)</span>
            </label>
          </form>
        </Modal>
      )}

      {deleting && (
        <Modal
          title="Delete category"
          onClose={() => setDeleting(null)}
          footer={
            <>
              <button className="btn btn-secondary" onClick={() => setDeleting(null)}>Cancel</button>
              <button className="btn btn-danger" onClick={confirmDelete}>Delete</button>
            </>
          }
        >
          <p>Delete <b>{deleting.name}</b>? Fruits in this category won’t be deleted.</p>
        </Modal>
      )}
    </>
  );
}
