/*
 * Exposes the current account to the screens that use protected bookstore APIs.
 * Bharat's authentication client owns creating and clearing the session.
 * Same-tab changes use a custom event, while storage events cover other updates.
 * The backend remains responsible for enforcing roles and validating each token.
 */
import { useMemo, useSyncExternalStore } from "react";

export const sessionKey = "bookstore.session";
export const sessionEvent = "bookstore:session-change";

function readSession() {
  // Treat blocked storage or an absent login as an anonymous browsing session.
  try { return window.sessionStorage.getItem(sessionKey); } catch { return null; }
}

function subscribe(listener) {
  window.addEventListener(sessionEvent, listener);
  window.addEventListener("storage", listener);
  return () => {
    window.removeEventListener(sessionEvent, listener);
    window.removeEventListener("storage", listener);
  };
}

export function parseSession(raw) {
  try {
    const value = JSON.parse(raw);
    return typeof value?.accessToken === "string" && value.accessToken.trim()
      && value.user?.id && ["USER", "ADMIN"].includes(value.user.role) ? value : null;
  } catch {
    return null;
  }
}

export function useBookstoreSession() {
  const raw = useSyncExternalStore(subscribe, readSession, () => null);
  return useMemo(() => parseSession(raw), [raw]);
}
