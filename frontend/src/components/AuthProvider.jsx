/*
 * Shares the signed-in customer identity across frontend routes.
 * A saved bearer token is checked against the profile endpoint on startup.
 * Expired or rejected tokens are removed before protected pages render.
 * Login, profile changes, and sign-out update this shared account state.
 */
import { createContext, useContext, useEffect, useMemo, useState } from "react";
import { changePassword, clearToken, loadProfile, loginAccount, readToken, saveToken, updateProfile } from "../api/auth.js";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(readToken);
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(Boolean(readToken()));

  useEffect(() => {
    // Validate a restored token before considering the visitor authenticated.
    if (!token) { setLoading(false); return; }
    let current = true;
    loadProfile(token)
      .then((profile) => { if (current) setUser(profile); })
      .catch(() => {
        if (current) { clearToken(); setToken(null); setUser(null); }
      })
      .finally(() => { if (current) setLoading(false); });
    return () => { current = false; };
  }, [token]);

  const value = useMemo(() => ({
    token, user, loading, isAuthenticated: Boolean(token && user),
    async signIn(credentials) {
      const result = await loginAccount(credentials);
      saveToken(result.accessToken);
      setToken(result.accessToken);
      setUser(result.user);
      return result.user;
    },
    signOut() {
      // Remove local credentials immediately; server sessions are stateless.
      clearToken(); setToken(null); setUser(null);
    },
    async saveProfile(fields) {
      const profile = await updateProfile(token, fields);
      setUser(profile);
      return profile;
    },
    async changePassword(fields) { return changePassword(token, fields); },
  }), [token, user, loading]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error("useAuth must be used within AuthProvider.");
  return context;
}
