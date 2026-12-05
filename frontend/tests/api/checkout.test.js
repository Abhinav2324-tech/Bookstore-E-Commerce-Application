/*
 * Verifies the authenticated address and checkout API adapters.
 * Stubbed fetch calls exercise paths, methods, payloads, and bearer headers.
 * Empty responses from successful removals are accepted as HTTP 204 responses.
 * These checks do not require a running Spring Boot server.
 */
import assert from "node:assert/strict";
import test from "node:test";
import { createAddress, deleteAddress, listAddresses, setDefaultAddress, updateAddress } from "../../src/api/customer.js";
import { placeOrder } from "../../src/api/orders.js";

const address = {
  label: "Home", recipientName: "Reader", phoneNumber: "+91 98765 43210", addressLine1: "14 Library Road",
  addressLine2: "", city: "Pune", stateOrRegion: "Maharashtra", postalCode: "411001", country: "India",
  deliveryInstructions: "", isDefault: true,
};

function stubFetch(status, body = {}) {
  const calls = [];
  globalThis.fetch = async (url, options) => {
    calls.push({ url, options });
    return {
      status, ok: status >= 200 && status < 300,
      headers: { get: () => "application/json" },
      json: async () => body,
    };
  };
  return calls;
}

test("lists saved addresses for the signed-in customer", async () => {
  const saved = [{ id: 4, ...address }];
  const calls = stubFetch(200, saved);
  assert.deepEqual(await listAddresses("token"), saved);
  assert.equal(calls[0].url, "http://localhost:8080/api/customers/addresses");
  assert.equal(calls[0].options.headers.Authorization, "Bearer token");
});

test("creates an address with the validated address fields", async () => {
  const calls = stubFetch(201, { id: 4, ...address });
  await createAddress("token", address);
  assert.equal(calls[0].options.method, "POST");
  assert.deepEqual(JSON.parse(calls[0].options.body), address);
});

test("updates and selects an address through their dedicated paths", async () => {
  const calls = stubFetch(200, { id: 4, ...address });
  await updateAddress("token", 4, address);
  await setDefaultAddress("token", 4);
  assert.equal(calls[0].url, "http://localhost:8080/api/customers/addresses/4");
  assert.equal(calls[1].url, "http://localhost:8080/api/customers/addresses/4/default");
  assert.equal(calls[1].options.method, "PUT");
});

test("removes an address and handles the empty 204 result", async () => {
  const calls = stubFetch(204);
  assert.equal(await deleteAddress("token", 4), null);
  assert.equal(calls[0].options.method, "DELETE");
});

test("places an order with the selected saved address", async () => {
  const expected = { id: 19, status: "PENDING", total: 1350, items: [] };
  const calls = stubFetch(201, expected);
  assert.deepEqual(await placeOrder("token", 4), expected);
  assert.equal(calls[0].url, "http://localhost:8080/api/orders");
  assert.equal(calls[0].options.headers.Authorization, "Bearer token");
  assert.deepEqual(JSON.parse(calls[0].options.body), { addressId: 4 });
});

test("shows server conflicts when checkout rejects the cart", async () => {
  stubFetch(409, { detail: "The cart is empty." });
  await assert.rejects(placeOrder("token", 4), /cart is empty/i);
});
