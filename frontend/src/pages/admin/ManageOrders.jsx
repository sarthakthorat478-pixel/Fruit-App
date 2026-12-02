import { useEffect, useMemo, useState } from 'react';
import { Eye, ClipboardList } from 'lucide-react';
import { orderApi, errMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import Loader from '../../components/Loader';
import Modal from '../../components/Modal';
import StatusBadge from '../../components/StatusBadge';
import { currency, qty as fmtQty, dateTime } from '../../utils/format';

const STATUSES = ['PENDING', 'CONFIRMED', 'PROCESSING', 'SHIPPED', 'OUT_FOR_DELIVERY', 'DELIVERED', 'CANCELLED', 'RETURNED'];

export default function ManageOrders() {
  const { toast } = useToast();
  const [orders, setOrders] = useState(null);
  const [filter, setFilter] = useState('ALL');
  const [selected, setSelected] = useState(null);

  function load() {
    orderApi.all().then(setOrders).catch((err) => toast(errMessage(err), 'error'));
  }
  useEffect(load, [toast]);

  async function changeStatus(order, status) {
    try {
      const updated = await orderApi.updateStatus(order.id, status);
      setOrders((list) => list.map((o) => (o.id === order.id ? updated : o)));
      if (selected?.id === order.id) setSelected(updated);
      toast(`${order.orderNumber} → ${status.toLowerCase().replace(/_/g, ' ')}`);
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  const filtered = useMemo(() => {
    if (!orders) return [];
    return filter === 'ALL' ? orders : orders.filter((o) => o.status === filter);
  }, [orders, filter]);

  if (!orders) return <Loader />;

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">Orders</h1>
          <p className="page-subtitle">{orders.length} total order(s)</p>
        </div>
      </div>

      <div className="flex gap-2 mb-4" style={{ flexWrap: 'wrap' }}>
        {['ALL', ...STATUSES].map((s) => (
          <button key={s} className={`chip-filter ${filter === s ? 'active' : ''}`} onClick={() => setFilter(s)}>
            {s === 'ALL' ? 'All' : s.charAt(0) + s.slice(1).toLowerCase().replace(/_/g, ' ')}
            {s !== 'ALL' && <span style={{ marginLeft: 6, opacity: 0.7 }}>{orders.filter((o) => o.status === s).length}</span>}
          </button>
        ))}
      </div>

      <div className="card">
        {filtered.length === 0 ? (
          <div className="empty"><ClipboardList size={44} /><p>No orders in this view.</p></div>
        ) : (
          <div className="table-wrap">
            <table className="data">
              <thead><tr><th>Order</th><th>Customer</th><th>Total</th><th>Payment</th><th>Date</th><th>Status</th><th>Update</th><th></th></tr></thead>
              <tbody>
                {filtered.map((o) => (
                  <tr key={o.id}>
                    <td className="font-bold">{o.orderNumber}</td>
                    <td>
                      <div className="font-bold">{o.customerName}</div>
                      <div className="text-xs muted">{o.customerEmail}</div>
                    </td>
                    <td className="font-bold">{currency(o.totalAmount)}</td>
                    <td className="text-xs">{o.paymentMethod}<br /><StatusBadge status={o.paymentStatus} /></td>
                    <td className="muted text-sm">{dateTime(o.placedAt)}</td>
                    <td><StatusBadge status={o.status} /></td>
                    <td>
                      <select className="select" style={{ padding: '7px 10px', width: 'auto' }} value={o.status} onChange={(e) => changeStatus(o, e.target.value)}>
                        {STATUSES.map((s) => <option key={s} value={s}>{s.charAt(0) + s.slice(1).toLowerCase().replace(/_/g, ' ')}</option>)}
                      </select>
                    </td>
                    <td><button className="btn btn-secondary btn-sm" onClick={() => setSelected(o)}><Eye size={15} /></button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {selected && (
        <Modal title={selected.orderNumber} onClose={() => setSelected(null)}>
          <div className="flex justify-between mb-4">
            <div>
              <div className="text-xs muted">Customer</div>
              <div className="font-bold">{selected.customerName}</div>
              <div className="text-sm muted">{selected.customerEmail}</div>
            </div>
            <StatusBadge status={selected.status} />
          </div>

          <table className="data" style={{ border: '1px solid var(--border)', borderRadius: 10, overflow: 'hidden' }}>
            <thead><tr><th>Item</th><th>Qty</th><th>Price</th><th>Subtotal</th></tr></thead>
            <tbody>
              {selected.items.map((it, i) => (
                <tr key={i}>
                  <td className="font-bold">{it.fruitName}</td>
                  <td>{fmtQty(it.quantityKg)}</td>
                  <td>{currency(it.pricePerKg)}</td>
                  <td className="font-bold">{currency(it.lineTotal)}</td>
                </tr>
              ))}
            </tbody>
          </table>

          <div className="flex justify-between mt-4" style={{ borderTop: '1px solid var(--border)', paddingTop: 14 }}>
            <span className="font-bold">Total</span>
            <span className="font-bold" style={{ fontSize: 18, color: 'var(--primary-dark)' }}>{currency(selected.totalAmount)}</span>
          </div>

          <div className="mt-4 text-sm">
            <div className="muted">Shipping to</div>
            <div>{selected.shipping?.name} · {selected.shipping?.mobile}</div>
            <div>{selected.shipping?.line1}, {selected.shipping?.city}, {selected.shipping?.state} {selected.shipping?.pincode}</div>
          </div>
        </Modal>
      )}
    </>
  );
}
