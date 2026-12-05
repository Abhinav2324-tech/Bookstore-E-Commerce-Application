/*
 * Signs an existing customer in with their registered email and password.
 * The authentication provider stores the returned bearer token.
 * Successful sign-in returns the visitor to their requested page.
 * Errors from the backend remain visible beside the form.
 */
import { useState } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom";
import { useAuth } from "../components/AuthProvider.jsx";

export function LoginPage() {
  const { signIn, isAuthenticated } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: "", password: "" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  // Both successful login paths return to the same protected destination.
  const destination = location.state?.from || "/profile";
  if (isAuthenticated) return <Navigate to={destination} replace />;

  async function submit(event) {
    event.preventDefault();
    setBusy(true); setError("");
    try {
      await signIn(form);
      navigate(destination, { replace: true });
    } catch (failure) {
      setError(failure.message);
    } finally { setBusy(false); }
  }

  return (
    <section className="account-page">
      <h1>Welcome back</h1>
      <p>Sign in to access your bookstore account.</p>
      {location.state?.notice && <p role="status">{location.state.notice}</p>}
      <form className="account-form" onSubmit={submit}>
        <label>Email<input type="email" autoComplete="email" required maxLength={254} value={form.email}
          onChange={(event) => setForm({ ...form, email: event.target.value })} /></label>
        <label>Password<input type="password" autoComplete="current-password" required maxLength={72} value={form.password}
          onChange={(event) => setForm({ ...form, password: event.target.value })} /></label>
        {error && <p className="form-error" role="alert">{error}</p>}
        <button className="button" disabled={busy}>{busy ? "Signing in…" : "Sign in"}</button>
      </form>
      <p>New to the bookstore? <Link to="/register">Create an account</Link></p>
    </section>
  );
}
