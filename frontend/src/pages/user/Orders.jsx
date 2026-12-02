import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Eye, XCircle, Package } from 'lucide-react';
import { orderApi, errMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import Loader from '../../components/Loader';
import Modal from '../../components/Modal';
import StatusBadge from '../../components/StatusBadge';
import { currency, qty as fmtQty, dateTime } from '../../utils/format';

export default function Orders() {
  const { toast } = useToast();
  const [orders, setOrders] = useState(null);
  const [selected, setSelected] = useState(null);

  function load() {
    orderApi.mine().then(setOrders).catch((err) => toast(errMessage(err), 'error'));
  }
  useEffect(load, [toast]);

  async function cancel(order) {
    try {
      await orderApi.cancel(order.id);
      toast(`Order ${order.orderNumber} cancelled`, 'info');
      load();
      setSelected(null);
    } catch (err) {
      toast(errMessage(err), 'error');
    }
  }

  if (!orders) return <Loader />;

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">My Orders</h1>
          <p className="page-subtitle">{orders.length} order(s) placed</p>
        </div>
      </div>

      {orders.length === 0 ? (
        <div className="card empty">
          <Package size={48} />
          <p>You haven’t placed any orders yet.</p>
          <Link to="/app/shop" className="btn btn-primary mt-4">Start shopping</Link>
        </div>
      ) : (
        <div className="card">
          <div className="table-wrap">
            <table className="data">
              <thead><tr><th>Order</th><th>Date</th><th>Items</th><th>Total</th><th>Payment</th><th>Status</th><th>Actions</th></tr></thead>
              <tbody>
                {orders.map((o) => (
                  <tr key={o.id}>
                    <td className="font-bold">{o.orderNumber}</td>
                    <td className="muted text-sm">{dateTime(o.placedAt)}</td>
                    <td className="muted">{o.items.length}</td>
                    <td className="font-bold">{currency(o.totalAmount)}</td>
                    <td className="text-sm">{o.paymentMethod} · <StatusBadge status={o.paymentStatus} /></td>
                    <td><StatusBadge status={o.status} /></td>
                    <td>
                      <div className="flex gap-2">
                        <button className="btn btn-secondary btn-sm" onClick={() => setSelected(o)}><Eye size={15} /> View</button>
                        {(o.status === 'PENDING' || o.status === 'CONFIRMED') && (
                          <button className="btn btn-danger btn-sm" onClick={() => cancel(o)}><XCircle size={15} /> Cancel</button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {selected && (
        <Modal title={`Order ${selected.orderNumber}`} onClose={() => setSelected(null)}>
          <div className="flex justify-between mb-4">
            <div>
              <div className="text-xs muted">Placed on</div>
              <div className="font-bold">{dateTime(selected.placedAt)}</div>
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

          <div className="mt-4" style={{ borderTop: '1px solid var(--border)', paddingTop: 14 }}>
            <Row label="Subtotal" value={currency(selected.subtotal)} />
            {selected.discount > 0 && <Row label={`Discount (${selected.couponCode})`} value={'−' + currency(selected.discount)} />}
            <Row label="Delivery" value={selected.deliveryFee > 0 ? currency(selected.deliveryFee) : 'Free'} />
            <div className="flex justify-between mt-2">
              <span className="font-bold" style={{ fontSize: 16 }}>Total</span>
              <span className="font-bold" style={{ fontSize: 18, color: 'var(--primary-dark)' }}>{currency(selected.totalAmount)}</span>
            </div>
          </div>

          <div className="mt-4 text-sm">
            <div className="muted">Delivering to</div>
            <div>{selected.shipping?.name} · {selected.shipping?.mobile}</div>
            <div>{selected.shipping?.line1}, {selected.shipping?.city}, {selected.shipping?.state} {selected.shipping?.pincode}</div>
          </div>
        </Modal>
      )}
    </>
  );
}

function Row({ label, value }) {
  return (
    <div className="flex justify-between mb-4">
      <span className="muted">{label}</span>
      <span className="font-bold">{value}</span>
    </div>
  );
}
