/*
 * Prevents account pages from rendering before authentication is resolved.
 * Visitors without a verified profile are sent to sign in.
 * The original destination is kept so a successful login can return there.
 * Loading feedback avoids a redirect flicker while a saved token is checked.
 */
import { Navigate, useLocation } from "react-router-dom";
import { useAuth } from "./AuthProvider.jsx";

export function RequireAuth({ children }) {
  const { isAuthenticated, loading } = useAuth();
  const location = useLocation();
  // Keep protected content hidden until the saved token check completes.
  if (loading) return <p className="status" role="status">Checking your account…</p>;
  if (!isAuthenticated) return <Navigate to="/login" replace state={{ from: location }} />;
  return children;
}
