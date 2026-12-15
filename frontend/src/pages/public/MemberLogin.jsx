import {passwordBoundaryError} from '../../auth/password';
import { useState } from "react";
import { useNavigate, useLocation, Link } from "react-router-dom";
import { useMemberAuth } from "../../context/MemberAuthContext";
import AuthLayout from "../../components/public/AuthLayout";
import PasswordField from "../../components/public/PasswordField";
import ForgeIcon from "../../components/public/ForgeIcon";
import { apiErrorMessage } from "../../api/errors";
import { safeReturnTo } from "../../auth/session";

export default function MemberLogin() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const { login } = useMemberAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (loading) return;
    setError("");
    const boundaryError=passwordBoundaryError(password);if(boundaryError){setError(boundaryError);return;}
    setLoading(true);
    try {
      await login(email, password);
      navigate(safeReturnTo(location.state?.from, "/account"), {
        replace: true,
      });
    } catch (err) {
      setError(
        err.response?.status === 401
          ? "Incorrect email or password."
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
      eyebrow="YOUR MEMBER ACCOUNT"
      title="Welcome"
      accent="back."
      description="Your membership, your favourite spaces, your next session."
      storyTitle="Make room for"
      storyAccent="your ambition."
      switchContent={
        <>
          New to TitanForge? <Link to="/signup">Create an account</Link>
        </>
      }
    >
      {error && (
        <div className="forge-auth-error" id="member-login-error" role="alert">
          {error}
        </div>
      )}
      <form
        className="forge-auth-form"
        onSubmit={handleSubmit}
        aria-busy={loading}
        aria-describedby={error ? "member-login-error" : undefined}
      >
        <div className="field">
          <label htmlFor="member-login-email">Email</label>
          <input
            id="member-login-email"
            type="email"
            autoComplete="username"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        </div>
        <PasswordField
          id="member-login-password"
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
          {loading ? "Logging in…" : "Log In"} <ForgeIcon size={18} />
        </button>
      </form>
    </AuthLayout>
  );
}
