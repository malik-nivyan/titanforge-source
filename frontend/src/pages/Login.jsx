import {passwordBoundaryError} from '../auth/password';
import { useState } from "react";
import { useNavigate, useLocation, Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { apiErrorMessage } from "../api/errors";
import { safeReturnTo } from "../auth/session";
import AuthLayout from "../components/public/AuthLayout";
import PasswordField from "../components/public/PasswordField";
import ForgeIcon from "../components/public/ForgeIcon";

export default function Login() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (loading) return;
    setError("");
    const boundaryError=passwordBoundaryError(password);if(boundaryError){setError(boundaryError);return;}
    setLoading(true);
    try {
      await login(username, password);
      navigate(safeReturnTo(location.state?.from, "/admin"), { replace: true });
    } catch (err) {
      setError(
        err.response?.status === 401
          ? "Invalid username or password."
          : apiErrorMessage(
              err,
              "Could not reach the service. Please try again.",
            ),
      );
    } finally {
      setLoading(false);
    }
  };
  return (
    <AuthLayout
      staff
      eyebrow="THE STAFF PORTAL"
      title="Staff"
      accent="access."
      description="Sign in to manage your TitanForge workspace."
      storyTitle="Behind every"
      storyAccent="great session."
      switchContent={
        <Link to="/">
          Back to TitanForge <span aria-hidden="true">↗</span>
        </Link>
      }
    >
      {error && (
        <div className="forge-auth-error" id="staff-login-error" role="alert">
          {error}
        </div>
      )}
      <form
        className="forge-auth-form"
        onSubmit={handleSubmit}
        aria-busy={loading}
        aria-describedby={error ? "staff-login-error" : undefined}
      >
        <div className="field">
          <label htmlFor="username">Username</label>
          <input
            id="username"
            autoComplete="username"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            required
          />
        </div>
        <PasswordField
          id="password"
          autoComplete="current-password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
        />
        <button
          className="forge-button forge-button-primary forge-auth-submit"
          type="submit"
          disabled={loading}
        >
          {loading ? "Logging in…" : "Login"} <ForgeIcon size={18} />
        </button>
      </form>
    </AuthLayout>
  );
}
