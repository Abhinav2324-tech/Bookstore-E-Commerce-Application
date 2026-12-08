/*
 * Lists books from the configured live or sample catalog.
 * Search, category, and pagination are reflected in the URL.
 * Changing a filter returns the visitor to the first results page.
 * Results use server totals when the live catalog is active.
 */
import { useCallback } from "react";
import { useSearchParams } from "react-router-dom";
import { catalogCategories, catalogPage } from "../api/bookstoreApi.js";
import { useCatalog } from "../api/useCatalog.js";
import { BookCard } from "../components/BookCard.jsx";
import { PageControls } from "../components/PageControls.jsx";

export function CatalogPage() {
  const [params, setParams] = useSearchParams();
  const query = params.get("q") ?? "";
  const category = params.get("category") ?? "";
  const requestedPage = Number(params.get("page") ?? 0);
  const page = Number.isInteger(requestedPage) && requestedPage >= 0 && requestedPage <= 2147483647 ? requestedPage : 0;
  const load = useCallback(() => catalogPage({ query, category, page, size: 12 }), [query, category, page]);
  const books = useCatalog(load);
  const categories = useCatalog(catalogCategories);

  function setFilter(key, value) {
    // Filters and the page must change together so stale offsets do not hide matches.
    const next = new URLSearchParams(params);
    next.delete("page");
    if (value) next.set(key, value);
    else next.delete(key);
    setParams(next, { replace: true });
  }

  function setPage(value) {
    const next = new URLSearchParams(params);
    if (value > 0) next.set("page", value);
    else next.delete("page");
    setParams(next);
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
            {categories.data?.map(({ name }) => <option key={name} value={name}>{name}</option>)}
          </select>
        </label>
      </div>
      {categories.error && <p role="alert">Categories are unavailable.</p>}
      {books.loading && <p role="status">Loading books…</p>}
      {books.error && <p role="alert">Books are unavailable. Check that the backend is running and refresh.</p>}
      {books.data && (
        <>
          <p className="result-count" role="status">{books.data.total} {books.data.total === 1 ? "book" : "books"}</p>
          {books.data.items.length > 0 ? (
            <ul className="book-grid">{books.data.items.map((book) => <BookCard key={book.id} book={book} />)}</ul>
          ) : (
            <div className="status">
              <p>{query || category ? "No books match these filters on this page." : "No books are available on this page."}</p>
              {(query || category || page > 0) && (
                <button className="button secondary" type="button" onClick={() => setParams({})}>Reset results</button>
              )}
            </div>
          )}
          <PageControls page={page} hasNext={page + 1 < books.data.pages}
            onChange={setPage} label="Catalog pages" />
        </>
      )}
    </section>
  );
}
