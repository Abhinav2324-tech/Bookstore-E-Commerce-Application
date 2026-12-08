/*
 * Introduces the bookstore and gives readers a direct way into the catalog.
 * Featured titles are loaded through the same adapter as the browsing page.
 * Each title opens the shared book-details route.
 * The main browsing link remains available even if the featured list fails.
 */
import { Link } from "react-router-dom";
import { catalogPage } from "../api/bookstoreApi.js";
import { useCatalog } from "../api/useCatalog.js";
import { BookCard, BookCover } from "../components/BookCard.jsx";

export function HomePage() {
  const books = useCatalog(catalogPage);
  // Use actual catalog covers for both the feature area and the titles below.
  const featured = books.data?.items.slice(0, 4) ?? [];
  return (
    <>
      <section className="hero">
        <div>
          <h1>Find a book<br />worth keeping.</h1>
          <p>Browse fiction, mysteries, and books for curious readers.</p>
          <Link className="button" to="/books">Browse books</Link>
        </div>
        {featured[0] && (
          <div className="hero-cover" aria-hidden="true">
            {featured.slice(0, 3).map((book) => <div className="hero-jacket" key={book.id}><BookCover book={book} /></div>)}
          </div>
        )}
      </section>
      <section aria-labelledby="featured">
        <div className="section-heading">
          <h2 id="featured">Featured books</h2>
          <Link to="/books">View all books</Link>
        </div>
        {books.loading && <p role="status">Loading featured books…</p>}
        {books.error && <p role="alert">Featured books are unavailable.</p>}
        {featured.length > 0 && <ul className="book-grid">{featured.map((book) => <BookCard key={book.id} book={book} />)}</ul>}
      </section>
    </>
  );
}
