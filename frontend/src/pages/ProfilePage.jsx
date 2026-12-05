/*
 * Displays account details and lets a signed-in customer edit their name.
 * The email remains read only because the backend treats it as the login key.
 * A separate form changes the password after checking the current one.
 * Both actions use the verified bearer token supplied by the auth provider.
 */
import { useState } from "react";
import { useAuth } from "../components/AuthProvider.jsx";

export function ProfilePage() {
  const { user, saveProfile, changePassword, signOut } = useAuth();
  const [name, setName] = useState(user.name);
  const [passwords, setPasswords] = useState({ currentPassword: "", newPassword: "" });
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function submitProfile(event) {
    event.preventDefault(); setBusy(true); setError(""); setMessage("");
    try { await saveProfile({ name }); setMessage("Profile updated."); }
    catch (failure) { setError(failure.message); }
    finally { setBusy(false); }
  }

  async function submitPassword(event) {
    event.preventDefault(); setBusy(true); setError(""); setMessage("");
    try {
      await changePassword(passwords);
      setPasswords({ currentPassword: "", newPassword: "" });
      setMessage("Password changed.");
    } catch (failure) { setError(failure.message); }
    finally { setBusy(false); }
  }

  return (
    <section className="account-page profile-page">
      <div className="section-heading"><h1>Your profile</h1><button className="button secondary" onClick={signOut}>Sign out</button></div>
      <form className="account-form profile-card" onSubmit={submitProfile}>
        <h2>Account details</h2>
        <label>Name<input autoComplete="name" required maxLength={100} value={name} onChange={(event) => setName(event.target.value)} /></label>
        <label>Email<input type="email" value={user.email} readOnly /></label>
        <button className="button" disabled={busy}>Save profile</button>
      </form>
      <form className="account-form profile-card" onSubmit={submitPassword}>
        <h2>Change password</h2>
        <label>Current password<input type="password" autoComplete="current-password" required maxLength={72}
          value={passwords.currentPassword} onChange={(event) => setPasswords({ ...passwords, currentPassword: event.target.value })} /></label>
        <label>New password<input type="password" autoComplete="new-password" required minLength={8} maxLength={72}
          value={passwords.newPassword} onChange={(event) => setPasswords({ ...passwords, newPassword: event.target.value })} /></label>
        <button className="button" disabled={busy}>Change password</button>
      </form>
      {message && <p role="status">{message}</p>}
      {error && <p className="form-error" role="alert">{error}</p>}
    </section>
  );
}
