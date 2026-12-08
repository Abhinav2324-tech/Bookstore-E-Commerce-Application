/*
 * Creates a customer account through the public registration endpoint.
 * Client validation mirrors the backend name, email, and password limits.
 * A new account continues to sign in so the server can issue its token.
 * Duplicate email and validation errors are shown without losing the form.
 */
import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { registerAccount } from "../api/auth.js";

export function RegisterPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({ name: "", email: "", password: "" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function submit(event) {
    event.preventDefault(); setBusy(true); setError("");
    try {
      await registerAccount(form);
      navigate("/login", { replace: true, state: { notice: "Account created. Sign in to continue." } });
    } catch (failure) {
      setError(failure.message);
    } finally { setBusy(false); }
  }

  return (
    <section className="account-page">
      <h1>Create account</h1>
      <p>Join the bookstore to manage your account and orders.</p>
      <form className="account-form" onSubmit={submit}>
        <label>Name<input autoComplete="name" required maxLength={100} value={form.name}
          onChange={(event) => setForm({ ...form, name: event.target.value })} /></label>
        <label>Email<input type="email" autoComplete="email" required maxLength={254} value={form.email}
          onChange={(event) => setForm({ ...form, email: event.target.value })} /></label>
        <label>Password<input type="password" autoComplete="new-password" required minLength={8} maxLength={72} value={form.password}
          onChange={(event) => setForm({ ...form, password: event.target.value })} />
          <span className="field-hint">Use at least 8 characters.</span></label>
        {error && <p className="form-error" role="alert">{error}</p>}
        <button className="button" disabled={busy}>{busy ? "Creating account…" : "Create account"}</button>
      </form>
      <p>Already registered? <Link to="/login">Sign in</Link></p>
    </section>
  );
}
