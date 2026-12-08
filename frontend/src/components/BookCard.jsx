/*
 * Displays a catalog book consistently on the home and browsing pages.
 * Each book title links to a dedicated details route.
 * The graphic cover uses fixture-specific colors and the book's title.
 * A single price formatter keeps display consistent throughout the storefront.
 */
import { useState } from "react";
import { Link } from "react-router-dom";

const currency = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", maximumFractionDigits: 2 });

export function formatPrice(price) {
  // Display the sample catalog's INR values with the browser's locale rules.
  return currency.format(price);
}

export function BookCover({ book }) {
  const [unavailable, setUnavailable] = useState(null);
  // Fall back to the book cover graphic when the catalog image cannot be loaded.
  if (book.imageUrl && unavailable !== book.imageUrl) {
    return <img className="book-cover-image" src={book.imageUrl} alt="" loading="lazy"
      referrerPolicy="no-referrer" onError={() => setUnavailable(book.imageUrl)} />;
  }
  // Treat the cover as decorative because the surrounding page supplies the same title.
  return (
    <div className={`book-cover cover-${book.theme}`} aria-hidden="true">
      <span>{book.author}</span>
      <strong>{book.title}</strong>
    </div>
  );
}

export function BookCard({ book }) {
  // Give the book a stable URL so visitors can open or share its detail page.
  return (
    <li className="book-card">
      <Link className="book-link" to={`/books/${encodeURIComponent(book.id)}`}>
        <div className="cover-stage"><BookCover book={book} /></div>
        <div className="book-copy">
          <span className="category">{book.category}</span>
          <h2>{book.title}</h2>
          <p>{book.author}</p>
          <strong>{formatPrice(book.price)}</strong>
        </div>
      </Link>
    </li>
  );
}
