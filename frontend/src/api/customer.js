/*
 * Calls the signed-in customer details and saved-address endpoints.
 * Every request uses the active bearer token from the auth provider.
 * Address payloads match the backend validation contract.
 * The server decides ownership and default-address consistency.
 */
import { bookstoreRequest } from "./bookstoreApi.js";

export function listAddresses(token) {
  // Load only the saved addresses belonging to the authenticated customer.
  return bookstoreRequest("/api/customers/addresses", { token });
}

export function createAddress(token, address) {
  // The first saved address becomes default according to the backend rule.
  return bookstoreRequest("/api/customers/addresses", {
    token, method: "POST", body: address,
  });
}

export function updateAddress(token, id, address) {
  // Keep the current address ID in the path and editable data in the body.
  return bookstoreRequest(`/api/customers/addresses/${id}`, {
    token, method: "PUT", body: address,
  });
}

export function setDefaultAddress(token, id) {
  // Let the server atomically replace the existing default address.
  return bookstoreRequest(`/api/customers/addresses/${id}/default`, { token, method: "PUT" });
}

export function deleteAddress(token, id) {
  // A successful removal has no response body.
  return bookstoreRequest(`/api/customers/addresses/${id}`, { token, method: "DELETE" });
}
