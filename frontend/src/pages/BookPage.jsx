/*
 * Shows one book using the identifier in the public URL.
 * The detail view uses the catalog adapter for the current book.
 * Unavailable data and an unknown identifier produce different messages.
 * Visitors can return to browsing from every result state.
 */
import { useCallback, useState } from "react";
import { useCart } from "../components/CartProvider.jsx";
import { Link, useParams } from "react-router-dom";
import { catalogBook } from "../api/bookstoreApi.js";
import { useCatalog } from "../api/useCatalog.js";
import { BookCover, formatPrice } from "../components/BookCard.jsx";
import { WishlistButton } from "../components/WishlistButton.jsx";
import { BookReviews } from "../components/BookReviews.jsx";

export function BookPage() {
  const { bookId } = useParams();
  const cart = useCart();
  const [notice, setNotice] = useState(null);
  // Reload the detail data when navigation changes the book ID.
  const request = useCallback(() => catalogBook(bookId), [bookId]);
  const { data: book, loading, error } = useCatalog(request);
  return (
    <section className="detail">
      <Link className="back-link" to="/books">Back to books</Link>
      {loading && <p role="status">Loading book…</p>}
      {error && <p role="alert">This book is unavailable. Refresh the page to try again.</p>}
      {book === null && <h1>Book not found</h1>}
      {book && <>
        <div className="detail-grid">
          <div className="cover-stage detail-cover"><BookCover book={book} /></div>
          <div className="detail-copy">
            <span className="category">{book.category}</span>
            <h1>{book.title}</h1>
            <p className="author">By {book.author}</p>
            {book.description && <p>{book.description}</p>}
            <strong>{formatPrice(book.price)}</strong>
            <div className="book-action">
              <button className="button" type="button" disabled={cart.loading || cart.busy || book.availableStock === 0} onClick={async () => {
                // Keep the visitor on the book page and report the result of the add.
                try {
                  if (!cart.ready) throw new Error("Sign in with a customer account to add a book.");
                  await cart.add(book);
                  setNotice({ bookId, message: "Added to your cart." });
                } catch (failure) {
                  setNotice({ bookId, message: failure.message, error: true });
                }
              }}>{book.availableStock === 0 ? "Out of stock" : "Add to cart"}</button>
              {notice?.bookId === bookId && <p role={notice.error ? "alert" : "status"}>{notice.message}</p>}
            </div>
            <WishlistButton bookId={book.id} />
          </div>
        </div>
        <BookReviews key={book.id} productId={book.id} />
      </>}
    </section>
  );
}
