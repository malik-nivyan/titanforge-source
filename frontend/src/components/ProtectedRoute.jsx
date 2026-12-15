import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function ProtectedRoute({ children, allowedRoles }) {
  const { user, loading, sessionError, retrySession } = useAuth();
  const location = useLocation();
  if (loading) return <div className="loader">Restoring your session…</div>;
  if (sessionError && !user) return <div className="alert alert-error" role="alert">{sessionError} <button className="btn btn-ghost" onClick={retrySession}>Retry</button></div>;

  if (!user) {
    return <Navigate to="/login" state={{ from: location.pathname + location.search }} replace />;
  }

  if (allowedRoles && !allowedRoles.includes(user.role)) {
    return (
      <div className="empty-state">
        You don't have access to this section. Ask an admin if you think that's wrong.
      </div>
    );
  }

  return children;
}
