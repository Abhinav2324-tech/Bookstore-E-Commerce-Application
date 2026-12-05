/*
 * Tests request contracts that join the React screens to the Spring backend.
 * Networking is replaced with a stub so headers and URL parameters are observable.
 * Public catalog mapping and protected action methods are checked separately.
 * Error tests verify the UI receives the server's stock or authorization message.
 */
import assert from "node:assert/strict";
import test from "node:test";
import { catalogBook, catalogPage, catalogWrite, customerCart, customerOrders, moderation } from "../../src/api/bookstoreApi.js";
import { parseSession } from "../../src/api/bookstoreSession.js";

function json(payload, status = 200) {
  return Response.json(payload, { status });
}

test("maps live inventory and paging data into the storefront shape", async (t) => {
  const book = { id: 8, title: "Example Book", price: 99.50, stockQuantity: 3, category: { id: 2, name: "Nature" } };
  const fetchStub = t.mock.method(globalThis, "fetch", async () => json({ content: [book], totalElements: 21, totalPages: 2 }));
  const page = await catalogPage({ query: " Example ", category: "Nature", page: 1, size: 20 });
  const [url, request] = fetchStub.mock.calls[0].arguments;
  // Show that browsing passes filters without attaching any customer credentials.
  assert.equal(new URL(url).searchParams.get("q"), "Example");
  assert.equal(new URL(url).searchParams.get("category"), "Nature");
  assert.equal(new URL(url).searchParams.get("page"), "1");
  assert.equal(request.headers.Authorization, undefined);
  assert.equal(page.total, 21);
  assert.equal(page.items[0].availableStock, 3);
  assert.equal(page.items[0].id, "8");
  assert.equal(page.items[0].categoryId, 2);
});

test("handles a missing book and surfaces a stock conflict", async (t) => {
  t.mock.method(globalThis, "fetch", async (url) => url.includes("/products/")
    ? json({ detail: "Book not found." }, 404)
    : json({ detail: "The requested quantity exceeds available stock." }, 409));
  assert.equal(await catalogBook("91"), null);
  await assert.rejects(customerCart.update("session", "8", 10), { status: 409, message: /exceeds available stock/ });
});

test("sends protected cart, cancellation, review, and catalog actions", async (t) => {
  const stub = t.mock.method(globalThis, "fetch", async () => new Response(null, { status: 204 }));
  await customerCart.add("session", "8");
  await customerOrders.cancel("session", 19);
  await moderation.remove("session", 7);
  await catalogWrite("session", "categories", "PUT", 3, { name: "Fiction" });
  // Ensure each action uses the backend's method, path, and bearer header.
  const calls = stub.mock.calls.map(({ arguments: [url, options] }) => [new URL(url).pathname, options]);
  assert.deepEqual(calls.map(([path, options]) => [path, options.method]), [
    ["/api/cart/add", "POST"], ["/api/orders/19/cancel", "POST"], ["/api/feedback/7", "DELETE"], ["/api/categories/3", "PUT"],
  ]);
  assert.ok(calls.every(([, options]) => options.headers.Authorization === "Bearer session"));
  assert.deepEqual(JSON.parse(calls[0][1].body), { productId: "8", quantity: 1 });
});

test("reads sessions supplied by the account integration", () => {
  assert.equal(parseSession("invalid"), null);
  assert.equal(parseSession(JSON.stringify({ accessToken: "", user: { id: 1, role: "USER" } })), null);
  const session = { accessToken: "session", user: { id: 42, role: "ADMIN" } };
  assert.deepEqual(parseSession(JSON.stringify(session)), session);
});
