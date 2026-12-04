/*
 * Tests the behavior the React catalog depends on.
 * These cases run against the current storefront adapter from Node.
 * Search and category matching are verified together.
 * Missing results are checked so the UI can distinguish its empty states.
 */
import assert from "node:assert/strict";
import test from "node:test";
import { getBook, listBooks, listCategories } from "../../src/api/catalog.js";

test("searches by title or author regardless of surrounding spaces and case", async () => {
  // Verify title and author search using different fixture records.
  assert.equal((await listBooks({ query: " INK " }))[0].id, "ink-and-tide");
  assert.equal((await listBooks({ query: "maya sen" })).length, 2);
});

test("combines search and category and returns no matches for disjoint filters", async () => {
  // Design has no books by the author in the search query.
  assert.deepEqual(await listBooks({ query: "Maya Sen", category: "Design" }), []);
  assert.equal((await listBooks({ category: "Fiction" })).length, 2);
});

test("provides unique, sorted categories and resolves detail URLs", async () => {
  // Check catalog navigation and a valid and invalid detail identifier.
  assert.deepEqual(await listCategories(), ["Design", "Fiction", "Mystery", "Nature", "Science"]);
  assert.equal((await getBook("quiet-orbits")).title, "Quiet Orbits");
  assert.equal(await getBook("missing-book"), null);
});
