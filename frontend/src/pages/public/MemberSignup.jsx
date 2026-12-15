import {passwordBoundaryError} from '../../auth/password';
import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import { useMemberAuth } from "../../context/MemberAuthContext";
import AuthLayout from "../../components/public/AuthLayout";
import PasswordField from "../../components/public/PasswordField";
import ForgeIcon from "../../components/public/ForgeIcon";
import { apiErrorMessage } from "../../api/errors";

const cleanName = (v) => v.replace(/[^A-Za-z ]/g, "");
export default function MemberSignup() {
  const [form, setForm] = useState({
    fullName: "",
    email: "",
    password: "",
    phone: "",
  });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);
  const { signup } = useMemberAuth();
  const navigate = useNavigate();
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (loading) return;
    setError("");
    const boundaryError=passwordBoundaryError(form.password);if(boundaryError){setError(boundaryError);return;}
    if (form.password.length < 8) {
      setError("Password must be at least 8 characters.");
      return;
    }
    setLoading(true);
    try {
      await signup(form.fullName, form.email, form.password, form.phone);
      navigate("/account");
    } catch (err) {
      setError(
        apiErrorMessage(err, "Could not create your account. Try again."),
      );
    } finally {
      setLoading(false);
    }
  };
  return (
    <AuthLayout
      eyebrow="BECOME A TITANFORGE MEMBER"
      title="Your next"
      accent="chapter."
      description="Create your account. Find the space to become more."
      storyTitle="A new beginning."
      storyAccent="Entirely yours."
      switchContent={
        <>
          Already a member? <Link to="/member-login">Log in</Link>
        </>
      }
    >
      {error && (
        <div className="forge-auth-error" id="member-signup-error" role="alert">
          {error}
        </div>
      )}
      <form
        className="forge-auth-form"
        onSubmit={handleSubmit}
        aria-busy={loading}
        aria-describedby={error ? "member-signup-error" : undefined}
      >
        <div className="field">
          <label htmlFor="member-signup-name">Full Name</label>
          <input
            id="member-signup-name"
            autoComplete="name"
            value={form.fullName}
            onChange={(e) =>
              setForm({ ...form, fullName: cleanName(e.target.value) })
            }
            required
          />
        </div>
        <div className="field">
          <label htmlFor="member-signup-email">Email</label>
          <input
            id="member-signup-email"
            type="email"
            autoComplete="username"
            value={form.email}
            onChange={(e) => setForm({ ...form, email: e.target.value })}
            required
          />
        </div>
        <div className="field">
          <label htmlFor="member-signup-phone">
            Phone <span className="forge-field-optional">(optional)</span>
          </label>
          <input
            id="member-signup-phone"
            type="tel"
            autoComplete="tel"
            value={form.phone}
            onChange={(e) => setForm({ ...form, phone: e.target.value })}
          />
        </div>
        <PasswordField
          id="member-signup-password"
          autoComplete="new-password"
          minLength={8}
          value={form.password}
          onChange={(e) => setForm({ ...form, password: e.target.value })}
          aria-describedby="password-hint"
          required
        />
        <p className="forge-field-hint" id="password-hint">
          Use at least 8 characters and no more than 72 UTF-8 bytes. Passwords are never shortened.
        </p>
        <button
          className="forge-button forge-button-primary forge-auth-submit"
          type="submit"
          disabled={loading}
        >
          {loading ? "Creating account…" : "Sign Up"} <ForgeIcon size={18} />
        </button>
      </form>
    </AuthLayout>
  );
}
