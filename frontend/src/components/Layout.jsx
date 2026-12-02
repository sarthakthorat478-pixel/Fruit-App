import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  LayoutDashboard,
  Store,
  ShoppingCart,
  Heart,
  Package,
  MapPin,
  User,
  Apple,
  Tags,
  ClipboardList,
  Ticket,
  Users,
  LogOut,
  Leaf,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useCart } from '../context/CartContext';

export default function Layout() {
  const { user, isAdmin, logout } = useAuth();
  const { cart } = useCart();
  const navigate = useNavigate();

  const userNav = [
    { to: '/app', label: 'Dashboard', icon: LayoutDashboard, end: true },
    { to: '/app/shop', label: 'Shop', icon: Store },
    { to: '/app/cart', label: 'My Cart', icon: ShoppingCart, badge: cart.itemCount },
    { to: '/app/wishlist', label: 'Wishlist', icon: Heart },
    { to: '/app/orders', label: 'My Orders', icon: Package },
    { to: '/app/addresses', label: 'Addresses', icon: MapPin },
    { to: '/app/profile', label: 'Profile', icon: User },
  ];

  const adminNav = [
    { to: '/admin', label: 'Dashboard', icon: LayoutDashboard, end: true },
    { to: '/admin/fruits', label: 'Fruits', icon: Apple },
    { to: '/admin/categories', label: 'Categories', icon: Tags },
    { to: '/admin/orders', label: 'Orders', icon: ClipboardList },
    { to: '/admin/coupons', label: 'Coupons', icon: Ticket },
    { to: '/admin/users', label: 'Customers', icon: Users },
    { to: '/admin/profile', label: 'Profile', icon: User },
  ];

  const nav = isAdmin ? adminNav : userNav;

  function handleLogout() {
    logout();
    navigate('/login');
  }

  const initials = (user?.fullName || 'U')
    .split(' ')
    .map((s) => s[0])
    .slice(0, 2)
    .join('')
    .toUpperCase();

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <span className="logo"><Leaf size={22} /></span>
          FreshCart
        </div>
        <div className="sidebar-role">{isAdmin ? 'Admin Panel' : 'Customer'}</div>

        <nav className="sidebar-nav">
          <div className="sidebar-section">Menu</div>
          {nav.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}
            >
              <item.icon size={19} />
              <span>{item.label}</span>
              {item.badge > 0 && <span className="nav-badge">{item.badge}</span>}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          <button className="nav-item" style={{ width: '100%' }} onClick={handleLogout}>
            <LogOut size={19} />
            <span>Logout</span>
          </button>
        </div>
      </aside>

      <div className="main">
        <header className="topbar">
          <div>
            <div className="text-sm muted">Welcome back,</div>
            <div className="font-bold">{user?.fullName}</div>
          </div>
          <div className="spacer" />

          {!isAdmin && (
            <button className="btn-icon icon-btn-badge" onClick={() => navigate('/app/cart')} aria-label="Cart">
              <ShoppingCart size={22} />
              {cart.itemCount > 0 && <span className="dot">{cart.itemCount}</span>}
            </button>
          )}

          <div className="topbar-user">
            <div className="avatar">{initials}</div>
            <div style={{ lineHeight: 1.2 }}>
              <div className="font-bold text-sm">{user?.fullName}</div>
              <div className="text-xs muted">@{user?.username}</div>
            </div>
          </div>
        </header>

        <main className="content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
