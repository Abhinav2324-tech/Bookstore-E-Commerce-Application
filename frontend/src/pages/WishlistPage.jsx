/*
 * Lists the signed-in customer's saved bookstore titles.
 * Saved entries link back to live book details and can be removed here.
 * The API response retains a title even if a catalog entry later disappears.
 * Loading, empty, and request-error states remain visible on the page.
 */
import { useCallback, useState } from "react";
import { Link } from "react-router-dom";
import { customerWishlist } from "../api/bookstoreApi.js";
import { useAuth } from "../components/AuthProvider.jsx";
import { useCatalog } from "../api/useCatalog.js";

export function WishlistPage() {
  const { token } = useAuth();
  const [revision, setRevision] = useState(0);
  const [busyId, setBusyId] = useState(null);
  const [message, setMessage] = useState("");
  const load = useCallback(() => customerWishlist.list(token), [token, revision]);
  const result = useCatalog(load);

  async function remove(productId) {
    setBusyId(productId); setMessage("");
    try {
      await customerWishlist.remove(token, productId);
      setRevision((value) => value + 1);
      setMessage("Book removed from your wishlist.");
    } catch (error) { setMessage(error.message); }
    finally { setBusyId(null); }
  }

  return (
    <section className="catalog wishlist-page">
      <h1>Your wishlist</h1>
      {message && <p role="status">{message}</p>}
      {result.loading && <p role="status">Loading your saved books…</p>}
      {result.error && <p role="alert">{result.error.message}</p>}
      {result.data?.length === 0 && <div className="status"><p>You haven’t saved any books yet.</p><Link to="/books">Browse books</Link></div>}
      {result.data?.length > 0 && (
        <ul className="wishlist-list">
          {result.data.map((book) => (
            <li className="wishlist-row" key={book.productId}>
              <div><Link to={`/books/${encodeURIComponent(book.productId)}`}>{book.title}</Link>
                <p>Book #{book.productId}</p></div>
              <div className="page-actions">
                <Link className="button secondary" to={`/books/${encodeURIComponent(book.productId)}`}>View book</Link>
                <button className="button secondary" type="button" disabled={busyId === book.productId}
                  onClick={() => remove(book.productId)}>{busyId === book.productId ? "Removing…" : "Remove"}</button>
              </div>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
