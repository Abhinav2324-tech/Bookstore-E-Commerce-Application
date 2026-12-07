/*
 * Places a customer order from their authenticated server-side cart.
 * Checkout sends only a saved address ID; prices and stock stay server-owned.
 * The returned order contains the final total and immutable shipping snapshot.
 * Backend conflicts and stock errors are returned to the checkout screen.
 */
import { bookstoreRequest } from "./bookstoreApi.js";

export function placeOrder(token, addressId) {
  // The backend reprices, validates stock, deducts inventory, and clears the cart.
  return bookstoreRequest("/api/orders", {
    token, method: "POST", body: { addressId },
  });
}
