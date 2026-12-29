/*
 * Sends account requests to the Spring Boot user endpoints.
 * The bearer token is kept in browser storage for this storefront session.
 * API errors preserve useful validation details for the forms.
 * The base URL can be changed per environment without editing this module.
 */
const API_BASE = (import.meta.env?.VITE_API_URL || import.meta.env?.VITE_API_BASE_URL || "http://localhost:8080").replace(/\/$/, "");
const tokenKey = "bookstore.auth.token";

export class AuthApiError extends Error {
  constructor(message, status) {
    super(message);
    this.name = "AuthApiError";
    this.status = status;
  }
}

async function request(path, { token, ...options } = {}) {
  // Send JSON consistently and attach the token only for signed-in requests.
  const headers = { "Content-Type": "application/json", ...options.headers };
  if (token) headers.Authorization = `Bearer ${token}`;
  const response = await fetch(`${API_BASE}${path}`, { ...options, headers });
  if (response.status === 204) return null;
  const body = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new AuthApiError(body.detail || body.message || "The request could not be completed.", response.status);
  }
  return body;
}

export function saveToken(token) {
  // Treat storage failure as a sign-in failure rather than silently losing persistence.
  localStorage.setItem(tokenKey, token);
}

export function readToken() {
  return localStorage.getItem(tokenKey);
}

export function clearToken() {
  localStorage.removeItem(tokenKey);
}

export function registerAccount({ name, email, password }) {
  // Registration returns account details; the user signs in separately to receive a token.
  return request("/api/users/register", {
    method: "POST",
    body: JSON.stringify({ name: name.trim(), email: email.trim(), password }),
  });
}

export function loginAccount({ email, password }) {
  // The backend returns an access token and the public account profile.
  return request("/api/users/login", {
    method: "POST",
    body: JSON.stringify({ email: email.trim(), password }),
  });
}

export function loadProfile(token) {
  // The server resolves the account from the verified bearer token.
  return request("/api/users/profile", { token });
}

export function updateProfile(token, { name }) {
  // The profile API permits display-name changes while keeping email fixed.
  return request("/api/users/profile", {
    method: "PUT",
    token,
    body: JSON.stringify({ name: name.trim() }),
  });
}

export function changePassword(token, { currentPassword, newPassword }) {
  // A successful password update has no response body.
  return request("/api/users/password", {
    method: "PUT",
    token,
    body: JSON.stringify({ currentPassword, newPassword }),
  });
}
