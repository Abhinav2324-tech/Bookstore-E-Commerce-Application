/*
 * Checks the account API adapter's requests and browser token storage.
 * Mocked fetch responses keep these tests independent of a running backend.
 * Request payloads and bearer headers match the Spring Boot endpoint contract.
 * Error responses verify that useful server details reach account forms.
 */
import assert from "node:assert/strict";
import test from "node:test";
import { AuthApiError, changePassword, clearToken, loadProfile, loginAccount, readToken, registerAccount, saveToken, updateProfile } from "../../src/api/auth.js";

const user = { id: 7, name: "Barath", email: "barath@example.com", role: "USER" };

function stubFetch(status, body = {}) {
  const calls = [];
  globalThis.fetch = async (url, options) => {
    calls.push({ url, options });
    return { status, ok: status >= 200 && status < 300, json: async () => body };
  };
  return calls;
}

test("registers with trimmed name and email at the backend route", async () => {
  const calls = stubFetch(201, user);
  assert.deepEqual(await registerAccount({ name: " Barath ", email: " barath@example.com ", password: "password1" }), user);
  assert.equal(calls[0].url, "http://localhost:8080/api/users/register");
  assert.deepEqual(JSON.parse(calls[0].options.body), { name: "Barath", email: "barath@example.com", password: "password1" });
});

test("logs in and returns the access token response", async () => {
  const result = { accessToken: "token-value", tokenType: "Bearer", expiresIn: 3600, user };
  const calls = stubFetch(200, result);
  assert.deepEqual(await loginAccount({ email: " barath@example.com ", password: "password1" }), result);
  assert.deepEqual(JSON.parse(calls[0].options.body), { email: "barath@example.com", password: "password1" });
});

test("loads the signed-in profile with a bearer token", async () => {
  const calls = stubFetch(200, user);
  assert.deepEqual(await loadProfile("secret"), user);
  assert.equal(calls[0].options.headers.Authorization, "Bearer secret");
});

test("updates the display name using the authenticated profile endpoint", async () => {
  const calls = stubFetch(200, { ...user, name: "B. Kamal" });
  assert.equal((await updateProfile("secret", { name: " B. Kamal " })).name, "B. Kamal");
  assert.equal(calls[0].options.method, "PUT");
  assert.deepEqual(JSON.parse(calls[0].options.body), { name: "B. Kamal" });
});

test("changes the password and accepts the empty 204 response", async () => {
  const calls = stubFetch(204);
  assert.equal(await changePassword("secret", { currentPassword: "old-pass", newPassword: "new-pass1" }), null);
  assert.deepEqual(JSON.parse(calls[0].options.body), { currentPassword: "old-pass", newPassword: "new-pass1" });
});

test("surfaces backend problem detail and HTTP status", async () => {
  stubFetch(409, { detail: "An account already uses this email." });
  await assert.rejects(registerAccount({ name: "B", email: "b@example.com", password: "password1" }),
    (error) => error instanceof AuthApiError && error.status === 409 && error.message.includes("already uses"));
});

test("stores and removes the bearer token", () => {
  const values = new Map();
  globalThis.localStorage = {
    setItem(key, value) { values.set(key, value); },
    getItem(key) { return values.get(key) ?? null; },
    removeItem(key) { values.delete(key); },
  };
  saveToken("saved-token");
  assert.equal(readToken(), "saved-token");
  clearToken();
  assert.equal(readToken(), null);
});
