/*
 * Lets visitors search the catalog and narrow their results by category.
 * Search and category values are stored in the browser URL.
 * The page refreshes the result count when either filter changes.
 * Loading, empty, and error states remain separate for visitors.
 */
import { useCallback } from "react";
import { useSearchParams } from "react-router-dom";
import { listBooks, listCategories } from "../api/catalog.js";
import { useCatalog } from "../api/useCatalog.js";
import { BookCard } from "../components/BookCard.jsx";

export function CatalogPage() {
  const [params, setParams] = useSearchParams();
  const query = params.get("q") ?? "";
  const category = params.get("category") ?? "";
  // Keep each request stable until the visitor changes a filter.
  const request = useCallback(() => listBooks({ query, category }), [query, category]);
  const books = useCatalog(request);
  const categories = useCatalog(listCategories);

  function setFilter(key, value) {
    // Replace this URL while typing so each keystroke does not create a back-button entry.
    const next = new URLSearchParams(params);
    if (value) next.set(key, value);
    else next.delete(key);
    setParams(next, { replace: true });
  }

  return (
    <section aria-labelledby="catalog-title" className="catalog">
      <h1 id="catalog-title">Browse books</h1>
      <div className="filters" role="search">
        <label>
          Search
          <input type="search" placeholder="Title or author" value={query}
            onChange={(event) => setFilter("q", event.target.value)} />
        </label>
        <label>
          Category
          <select value={category} onChange={(event) => setFilter("category", event.target.value)}>
            <option value="">All categories</option>
            {categories.data?.map((name) => <option key={name} value={name}>{name}</option>)}
          </select>
        </label>
      </div>
      {categories.error && <p role="alert">Categories are unavailable.</p>}
      {books.loading && <p role="status">Loading books…</p>}
      {books.error && <p role="alert">Books are unavailable. Refresh the page to try again.</p>}
      {books.data && (
        <>
          <p className="result-count" role="status">{books.data.length} {books.data.length === 1 ? "book" : "books"}</p>
          {books.data.length ? (
            <ul className="book-grid">{books.data.map((book) => <BookCard key={book.id} book={book} />)}</ul>
          ) : (
            <div className="status">
              <p>No books match these filters.</p>
              <button className="button secondary" type="button" onClick={() => setParams({}, { replace: true })}>Clear filters</button>
            </div>
          )}
        </>
      )}
    </section>
  );
}
