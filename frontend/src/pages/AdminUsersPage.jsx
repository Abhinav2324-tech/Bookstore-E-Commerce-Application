/*
 * Searches, filters, and pages through safe administrator user records.
 * Role updates use the backend's protected account-management endpoint.
 * The interface never receives or displays credential data.
 * Server conflict details explain protected last-administrator changes.
 */
import { useCallback, useState } from "react";
import { adminOperations } from "../api/bookstoreApi.js";
import { PageControls } from "../components/PageControls.jsx";
import { useAuth } from "../components/AuthProvider.jsx";
import { useCatalog } from "../api/useCatalog.js";

export function AdminUsersPage() {
  const { token } = useAuth();
  const [query, setQuery] = useState("");
  const [appliedQuery, setAppliedQuery] = useState("");
  const [role, setRole] = useState("");
  const [page, setPage] = useState(0);
  const [revision, setRevision] = useState(0);
  const [pendingRole, setPendingRole] = useState({});
  const [busyId, setBusyId] = useState(null);
  const [message, setMessage] = useState("");
  const [isError, setIsError] = useState(false);
  const load = useCallback(() => adminOperations.users(token, { query: appliedQuery, role, page, size: 20 }),
    [token, appliedQuery, role, page, revision]);
  const result = useCatalog(load);

  function search(event) {
    event.preventDefault();
    setPage(0); setAppliedQuery(query.trim());
  }

  async function saveRole(user) {
    const nextRole = pendingRole[user.id] ?? user.role;
    if (nextRole === user.role) return;
    setBusyId(user.id); setMessage(""); setIsError(false);
    try {
      await adminOperations.changeUserRole(token, user.id, nextRole);
      setMessage(`Updated ${user.name}'s role to ${nextRole}.`);
      setPendingRole((current) => { const next = { ...current }; delete next[user.id]; return next; });
      setRevision((current) => current + 1);
    } catch (error) { setMessage(error.message); setIsError(true); }
    finally { setBusyId(null); }
  }

  return (
    <section className="catalog admin-page">
      <h1>Manage users</h1>
      <form className="user-filters" onSubmit={search}>
        <label>Search name or email<input type="search" value={query} maxLength={254}
          onChange={(event) => setQuery(event.target.value)} placeholder="Search users" /></label>
        <label>Role<select value={role} onChange={(event) => { setRole(event.target.value); setPage(0); }}>
          <option value="">All roles</option><option value="USER">Customer</option><option value="ADMIN">Administrator</option>
        </select></label>
        <button className="button" type="submit">Search</button>
      </form>
      {message && <p role={isError ? "alert" : "status"}>{message}</p>}
      {result.loading && <p role="status">Loading users…</p>}
      {result.error && <p role="alert">Users unavailable: {result.error.message}</p>}
      {result.data?.content.length === 0 && <p>No users match these filters.</p>}
      {result.data?.content.length > 0 && <>
        <p className="result-count">{result.data.totalElements} accounts</p>
        <ul className="record-list user-list">
          {result.data.content.map((user) => (
            <li className="record-row user-row" key={user.id}>
              <div className="user-identity"><strong>{user.name}</strong><a href={`mailto:${user.email}`}>{user.email}</a>
                <span>{user.phoneNumber || "No phone number"}</span></div>
              <label>Role<select value={pendingRole[user.id] ?? user.role}
                onChange={(event) => setPendingRole((current) => ({ ...current, [user.id]: event.target.value }))}>
                <option value="USER">Customer</option><option value="ADMIN">Administrator</option>
              </select></label>
              <button className="button secondary" type="button" disabled={busyId === user.id || (pendingRole[user.id] ?? user.role) === user.role}
                onClick={() => saveRole(user)}>{busyId === user.id ? "Saving…" : "Save role"}</button>
            </li>
          ))}
        </ul>
        <PageControls page={page} hasNext={page + 1 < result.data.totalPages} onChange={setPage} label="User pages" />
      </>}
    </section>
  );
}
