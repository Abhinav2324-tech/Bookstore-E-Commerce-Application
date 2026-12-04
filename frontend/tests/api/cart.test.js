/*
 * Verifies the fixture cart's quantity limits and amount calculations.
 * The tests call the same functions that the React cart provider uses.
 * A rejected change leaves the previous list available to the UI.
 * A decimal-price scenario checks that minor-unit math is consistent.
 */
import assert from "node:assert/strict";
import test from "node:test";
import { cartSummary, changeLine } from "../../src/api/cart.js";

test("updates one line per book and keeps exact subtotals", () => {
  const book = { id: "fixture", title: "Fixture", price: 49.10, availableStock: 3 };
  const items = changeLine(changeLine([], book, 1), book, 3);
  // Check that changing an existing line replaces its quantity.
  assert.equal(items.length, 1);
  assert.deepEqual(cartSummary(items), { count: 3, total: 147.30 });
});

test("rejects quantities that exceed available stock", () => {
  const book = { id: "fixture", title: "Fixture", price: 49.10, availableStock: 1 };
  const items = changeLine([], book, 1);
  // Rejected quantities leave the previously accepted line intact.
  assert.throws(() => changeLine(items, book, 2), /Only 1/);
  assert.throws(() => changeLine(items, book, 0), /positive/);
  assert.equal(items[0].quantity, 1);
});
