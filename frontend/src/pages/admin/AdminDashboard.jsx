import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { Apple, ShoppingBag, Users, IndianRupee, Clock, AlertTriangle, ArrowRight } from 'lucide-react';
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
  PieChart, Pie, Cell, Legend,
} from 'recharts';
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

export default function AdminDashboard() {
  const { toast } = useToast();
  const [data, setData] = useState(null);

  useEffect(() => {
    dashboardApi.admin().then(setData).catch((err) => toast(errMessage(err), 'error'));
  }, [toast]);

  if (!data) return <Loader />;

  const pieData = data.ordersByStatus.map((s) => ({ name: s.name, value: Number(s.value) }));
  const barData = data.topFruits.map((p) => ({ name: p.name, sold: Number(p.value) }));

  return (
    <>
      <div className="content-head">
        <div>
          <h1 className="page-title">Admin Dashboard</h1>
          <p className="page-subtitle">Business overview at a glance</p>
        </div>
      </div>

      <div className="grid stat-grid mb-4">
        <StatCard icon={IndianRupee} label="Total Revenue" value={currency(data.totalRevenue)} tone="green" foot="Excluding cancelled" />
        <StatCard icon={ShoppingBag} label="Total Orders" value={data.totalOrders} tone="blue" foot={`${data.pendingOrders} pending`} />
        <StatCard icon={Users} label="Customers" value={data.totalCustomers} tone="purple" foot="Registered users" />
        <StatCard icon={Apple} label="Fruits" value={data.totalFruits} tone="orange" foot="In catalog" />
        <StatCard icon={Clock} label="Pending Orders" value={data.pendingOrders} tone="amber" foot="Need attention" />
        <StatCard icon={AlertTriangle} label="Low Stock" value={data.lowStockFruits} tone="red" foot="≤ 10 kg left" />
      </div>

      <div className="grid two-col mb-4">
        <div className="card">
          <div className="card-header">
            <div>
              <div className="card-title">Top Selling Fruits</div>
              <div className="card-subtitle">By quantity sold</div>
            </div>
          </div>
          <div className="card-pad">
            {barData.length === 0 ? (
              <div className="empty"><p>No sales data yet.</p></div>
            ) : (
              <ResponsiveContainer width="100%" height={280}>
                <BarChart data={barData} margin={{ top: 10, right: 10, left: -10, bottom: 0 }}>
                  <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#eef2f6" />
                  <XAxis dataKey="name" tick={{ fontSize: 12 }} interval={0} angle={-12} textAnchor="end" height={50} />
                  <YAxis tick={{ fontSize: 12 }} allowDecimals={false} />
                  <Tooltip cursor={{ fill: 'rgba(22,163,74,0.06)' }} />
                  <Bar dataKey="sold" fill="#16a34a" radius={[6, 6, 0, 0]} maxBarSize={48} />
                </BarChart>
              </ResponsiveContainer>
            )}
          </div>
        </div>

        <div className="card">
          <div className="card-header"><div className="card-title">Orders by Status</div></div>
          <div className="card-pad">
            {pieData.length === 0 ? (
              <div className="empty"><p>No orders yet.</p></div>
            ) : (
              <ResponsiveContainer width="100%" height={280}>
                <PieChart>
                  <Pie data={pieData} dataKey="value" nameKey="name" innerRadius={55} outerRadius={95} paddingAngle={3}>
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

      <div className="card">
        <div className="card-header">
          <div>
            <div className="card-title">Recent Orders</div>
            <div className="card-subtitle">Latest customer activity</div>
          </div>
          <Link to="/admin/orders" className="btn btn-ghost btn-sm">Manage orders <ArrowRight size={15} /></Link>
        </div>
        {data.recentOrders.length === 0 ? (
          <div className="empty"><ShoppingBag size={40} /><p>No orders yet.</p></div>
        ) : (
          <div className="table-wrap">
            <table className="data">
              <thead><tr><th>Order</th><th>Customer</th><th>Items</th><th>Total</th><th>Status</th><th>Date</th></tr></thead>
              <tbody>
                {data.recentOrders.map((o) => (
                  <tr key={o.id}>
                    <td className="font-bold">{o.orderNumber}</td>
                    <td>{o.customerName}</td>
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
    </>
  );
}
