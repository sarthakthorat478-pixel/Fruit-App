import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Package, Clock, CheckCircle2, Wallet, ShoppingCart, ArrowRight } from 'lucide-react';
import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip, Legend } from 'recharts';
import { dashboardApi, errMessage } from '../../api/client';
import { useToast } from '../../context/ToastContext';
import StatCard from '../../components/StatCard';
import StatusBadge from '../../components/StatusBadge';
import Loader from '../../components/Loader';
import { currency, dateTime } from '../../utils/format';

const STATUS_COLORS = {
  PENDING: '#f59e0b', CONFIRMED: '#3b82f6', PROCESSING: '#3b82f6', SHIPPED: '#8b5cf6',
  OUT_FOR_DELIVERY: '#8b5cf6', DELIVERED: '#16a34a', CANCELLED: '#ef4444', RETURNED: '#ef4444',
};

export default function UserDashboard() {
  const { toast } = useToast();
  const [data, setData] = useState(null);

  useEffect(() => {
    dashboardApi.user().then(setData).catch((err) => toast(errMessage(err), 'error'));
  }, [toast]);

  if (!data) return <Loader />;

  const pieData = data.ordersByStatus.map((s) => ({ name: s.name, value: Number(s.value) }));

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Here’s a snapshot of your activity</p>
        </div>
        <Link to="/app/shop" className="btn btn-primary"><ShoppingCart size={17} /> Shop now</Link>
      </div>

      <div className="grid stat-grid mb-4">
        <StatCard icon={Package} label="Total Orders" value={data.totalOrders} tone="green" foot="All time" />
        <StatCard icon={Clock} label="Active" value={data.pendingOrders} tone="amber" foot="Pending / confirmed" />
        <StatCard icon={CheckCircle2} label="Delivered" value={data.deliveredOrders} tone="blue" foot="Completed" />
        <StatCard icon={Wallet} label="Total Spent" value={currency(data.totalSpent)} tone="purple" foot="Excluding cancelled" />
      </div>

      <div className="grid two-col">
        <div className="card">
          <div className="card-header">
            <div>
              <div className="card-title">Recent Orders</div>
              <div className="card-subtitle">Your latest purchases</div>
            </div>
            <Link to="/app/orders" className="btn btn-ghost btn-sm">View all <ArrowRight size={15} /></Link>
          </div>
          {data.recentOrders.length === 0 ? (
            <div className="empty"><Package size={40} /><p>No orders yet. Start shopping!</p></div>
          ) : (
            <div className="table-wrap">
              <table className="data">
                <thead><tr><th>Order</th><th>Items</th><th>Total</th><th>Status</th><th>Date</th></tr></thead>
                <tbody>
                  {data.recentOrders.map((o) => (
                    <tr key={o.id}>
                      <td className="font-bold">{o.orderNumber}</td>
                      <td className="muted">{o.items.length}</td>
                      <td className="font-bold">{currency(o.totalAmount)}</td>
                      <td><StatusBadge status={o.status} /></td>
                      <td className="muted text-sm">{dateTime(o.placedAt)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>

        <div className="card">
          <div className="card-header"><div className="card-title">Orders by Status</div></div>
          <div className="card-pad">
            {pieData.length === 0 ? (
              <div className="empty"><p>No data yet.</p></div>
            ) : (
              <ResponsiveContainer width="100%" height={260}>
                <PieChart>
                  <Pie data={pieData} dataKey="value" nameKey="name" innerRadius={55} outerRadius={90} paddingAngle={3}>
                    {pieData.map((e) => <Cell key={e.name} fill={STATUS_COLORS[e.name] || '#94a3b8'} />)}
                  </Pie>
                  <Tooltip />
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
            )}
          </div>
        </div>
      </div>
    </>
  );
}
