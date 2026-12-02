import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import Loader from './components/Loader';
import Layout from './components/Layout';
import ProtectedRoute from './components/ProtectedRoute';

import Login from './pages/Login';
import Register from './pages/Register';
import Profile from './pages/Profile';

import UserDashboard from './pages/user/UserDashboard';
import Shop from './pages/user/Shop';
import Cart from './pages/user/Cart';
import Wishlist from './pages/user/Wishlist';
import Orders from './pages/user/Orders';
import Addresses from './pages/user/Addresses';

import AdminDashboard from './pages/admin/AdminDashboard';
import ManageFruits from './pages/admin/ManageFruits';
import ManageCategories from './pages/admin/ManageCategories';
import ManageOrders from './pages/admin/ManageOrders';
import ManageCoupons from './pages/admin/ManageCoupons';
import ManageUsers from './pages/admin/ManageUsers';

function Home() {
  const { user, loading, isAdmin } = useAuth();
  if (loading) return <Loader />;
  if (!user) return <Navigate to="/login" replace />;
  return <Navigate to={isAdmin ? '/admin' : '/app'} replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      {/* Customer area */}
      <Route path="/app" element={<ProtectedRoute role="USER"><Layout /></ProtectedRoute>}>
        <Route index element={<UserDashboard />} />
        <Route path="shop" element={<Shop />} />
        <Route path="cart" element={<Cart />} />
        <Route path="wishlist" element={<Wishlist />} />
        <Route path="orders" element={<Orders />} />
        <Route path="addresses" element={<Addresses />} />
        <Route path="profile" element={<Profile />} />
      </Route>

      {/* Admin area */}
      <Route path="/admin" element={<ProtectedRoute role="ADMIN"><Layout /></ProtectedRoute>}>
        <Route index element={<AdminDashboard />} />
        <Route path="fruits" element={<ManageFruits />} />
        <Route path="categories" element={<ManageCategories />} />
        <Route path="orders" element={<ManageOrders />} />
        <Route path="coupons" element={<ManageCoupons />} />
        <Route path="users" element={<ManageUsers />} />
        <Route path="profile" element={<Profile />} />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
