import { Navigate } from 'react-router-dom';
import { hasRole } from '../lib/auth';
export default function ProtectedRoute({ roles, children }) {
  // STUDY NOTE - frontend role boundary:
  // This redirects when local session state is missing or unauthorized. Backend
  // security still lives at the gateway.
  return hasRole(roles) ? children : <Navigate to="/login" replace />;
}
