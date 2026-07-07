import { Navigate } from 'react-router-dom';
import { currentUser, hasRole } from '../lib/auth';

const ADMIN_ROLES = ["ADMIN", "STORE_MANAGER", "SUPPORT"];

export default function ProtectedRoute({ roles, children }) {
  // STUDY NOTE - frontend role boundary:
  // This is a UI guard, not the real security boundary. It improves navigation,
  // but the gateway SecurityConfig must still enforce roles on every API call.
  const user = currentUser();
  if (!user) return <Navigate to="/login" replace />;
  if (!user.roles?.some((role) => ADMIN_ROLES.includes(role))) {
    return <Navigate to="/login" replace />;
  }
  return hasRole(roles) ? children : <Navigate to="/dashboard" replace />;
}
