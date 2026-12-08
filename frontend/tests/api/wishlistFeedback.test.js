/*
 * Checks the customer wishlist and review API request contracts.
 * Stubbed responses expose paths, methods, payloads, and bearer headers.
 * Public book ratings and reviews are requested without a customer token.
 * These tests run without a live backend or catalog database.
 */
import assert from "node:assert/strict";
import test from "node:test";
import { customerFeedback, customerWishlist } from "../../src/api/bookstoreApi.js";

function json(payload, status = 200) {
  return Response.json(payload, { status });
}

test("reads a customer's wishlist and adds or removes catalog IDs", async (t) => {
  const stub = t.mock.method(globalThis, "fetch", async (url) => json([{ productId: "8", title: "River Book" }]));
  await customerWishlist.list("reader-token");
  await customerWishlist.add("reader-token", "8");
  await customerWishlist.remove("reader-token", "8");
  const calls = stub.mock.calls.map(({ arguments: [url, request] }) => [new URL(url).pathname, request]);
  assert.deepEqual(calls.map(([path, request]) => [path, request.method ?? "GET"]), [
    ["/api/wishlist", "GET"], ["/api/wishlist/add/8", "POST"], ["/api/wishlist/remove/8", "DELETE"],
  ]);
  assert.ok(calls.every(([, request]) => request.headers.Authorization === "Bearer reader-token"));
});

test("loads public reviews and rating summary without authentication", async (t) => {
  const stub = t.mock.method(globalThis, "fetch", async () => json([]));
  await customerFeedback.list("8");
  await customerFeedback.rating("8");
  const paths = stub.mock.calls.map(({ arguments: [url, request] }) => [new URL(url).pathname, new URL(url).search, request.headers.Authorization]);
  assert.deepEqual(paths, [
    ["/api/feedback/product/8", "?page=0&size=20", undefined],
    ["/api/feedback/product/8/rating", "", undefined],
  ]);
});

test("creates a review with the authenticated customer and selected book", async (t) => {
  const stub = t.mock.method(globalThis, "fetch", async () => json({ id: 3 }, 201));
  await customerFeedback.create("reader-token", { productId: 8, rating: 5, comment: "A lovely book" });
  const [{ arguments: [url, request] }] = stub.mock.calls;
  assert.equal(new URL(url).pathname, "/api/feedback");
  assert.equal(request.headers.Authorization, "Bearer reader-token");
  assert.deepEqual(JSON.parse(request.body), { productId: "8", rating: 5, comment: "A lovely book" });
});

test("updates and removes a customer's review using its ID", async (t) => {
  const stub = t.mock.method(globalThis, "fetch", async () => new Response(null, { status: 204 }));
  await customerFeedback.update("reader-token", 3, { rating: 4, comment: "Updated thoughts" });
  await customerFeedback.remove("reader-token", 3);
  const calls = stub.mock.calls.map(({ arguments: [url, request] }) => [new URL(url).pathname, request]);
  assert.equal(calls[0][0], "/api/feedback/3");
  assert.equal(calls[0][1].method, "PUT");
  assert.deepEqual(JSON.parse(calls[0][1].body), { rating: 4, comment: "Updated thoughts" });
  assert.equal(calls[1][1].method, "DELETE");
});

test("preserves duplicate-review conflicts for the review form", async (t) => {
  t.mock.method(globalThis, "fetch", async () => json({ detail: "You have already reviewed this book." }, 409));
  await assert.rejects(customerFeedback.create("reader-token", {
    productId: 8, rating: 5, comment: "A second review",
  }), { status: 409, message: /already reviewed/ });
});
