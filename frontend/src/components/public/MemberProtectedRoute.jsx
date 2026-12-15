import { Navigate, useLocation } from 'react-router-dom';
import { useMemberAuth } from '../../context/MemberAuthContext';

export default function MemberProtectedRoute({ children }) {
  const { member, loading, sessionError, retrySession } = useMemberAuth();
  const location = useLocation();
  if (loading) return <div className="loader">Restoring your session…</div>;
  if (sessionError && !member) return <div className="public-site"><div className="alert alert-error" role="alert">{sessionError} <button className="pub-btn pub-btn-outline" onClick={retrySession}>Retry</button></div></div>;

  if (!member) {
    return <Navigate to="/member-login" state={{ from: location.pathname + location.search }} replace />;
  }

  return children;
}
