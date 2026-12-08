/*
 * Verifies administrator dashboard, user, and order request contracts.
 * Stubbed HTTP responses keep the checks independent of administrator accounts.
 * Tests assert bearer headers and the backend's role and status payloads.
 * Conflict responses remain available for the admin screens to explain.
 */
import assert from "node:assert/strict";
import test from "node:test";
import { adminOperations } from "../../src/api/bookstoreApi.js";

function json(payload, status = 200) {
  return Response.json(payload, { status });
}

test("loads protected dashboard metrics", async (t) => {
  const expected = { totalCustomers: 12, totalBooks: 8, recentOrders: [] };
  const stub = t.mock.method(globalThis, "fetch", async () => json(expected));
  assert.deepEqual(await adminOperations.dashboard("admin-token"), expected);
  const [{ arguments: [url, request] }] = stub.mock.calls;
  assert.equal(new URL(url).pathname, "/api/admin/dashboard");
  assert.equal(request.headers.Authorization, "Bearer admin-token");
});

test("searches users using name, role, and pagination filters", async (t) => {
  const stub = t.mock.method(globalThis, "fetch", async () => json({ content: [], totalElements: 0 }));
  await adminOperations.users("admin-token", { query: "  Mira ", role: "USER", page: 2, size: 10 });
  const [{ arguments: [url, request] }] = stub.mock.calls;
  const params = new URL(url).searchParams;
  assert.equal(new URL(url).pathname, "/api/admin/users");
  assert.equal(params.get("q"), "Mira");
  assert.equal(params.get("role"), "USER");
  assert.equal(params.get("page"), "2");
  assert.equal(params.get("size"), "10");
  assert.equal(request.headers.Authorization, "Bearer admin-token");
});

test("updates a user role with the backend enum value", async (t) => {
  const stub = t.mock.method(globalThis, "fetch", async () => json({ id: 5, role: "ADMIN" }));
  await adminOperations.changeUserRole("admin-token", 5, "ADMIN");
  const [{ arguments: [url, request] }] = stub.mock.calls;
  assert.equal(new URL(url).pathname, "/api/admin/users/5/role");
  assert.equal(request.method, "PUT");
  assert.deepEqual(JSON.parse(request.body), { role: "ADMIN" });
});

test("loads admin orders and sends allowed status transitions", async (t) => {
  const stub = t.mock.method(globalThis, "fetch", async () => json({ content: [] }));
  await adminOperations.orders("admin-token", 1, 15);
  await adminOperations.updateOrderStatus("admin-token", 21, "PROCESSING");
  const calls = stub.mock.calls.map(({ arguments: [url, request] }) => [new URL(url), request]);
  assert.equal(calls[0][0].pathname, "/api/orders/all");
  assert.equal(calls[0][0].searchParams.get("page"), "1");
  assert.equal(calls[0][0].searchParams.get("size"), "15");
  assert.equal(calls[1][0].pathname, "/api/orders/21/status");
  assert.equal(calls[1][1].method, "PUT");
  assert.deepEqual(JSON.parse(calls[1][1].body), { status: "PROCESSING" });
  assert.ok(calls.every(([, request]) => request.headers.Authorization === "Bearer admin-token"));
});

test("preserves last-administrator and invalid-transition conflicts", async (t) => {
  t.mock.method(globalThis, "fetch", async () => json({ detail: "The last administrator cannot be removed." }, 409));
  await assert.rejects(adminOperations.changeUserRole("admin-token", 1, "USER"),
    { status: 409, message: /last administrator/ });
});
