import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import Loader from './Loader';

export default function ProtectedRoute({ children, role }) {
  const { user, loading, isAdmin } = useAuth();
  const location = useLocation();

  if (loading) return <Loader />;
  if (!user) return <Navigate to="/login" state={{ from: location }} replace />;

  if (role === 'ADMIN' && !isAdmin) return <Navigate to="/app" replace />;
  if (role === 'USER' && isAdmin) return <Navigate to="/admin" replace />;

  return children;
}
