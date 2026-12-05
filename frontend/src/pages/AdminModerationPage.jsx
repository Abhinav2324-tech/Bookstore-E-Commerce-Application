/*
 * Lists submitted reviews for the signed-in administrator to moderate.
 * Each record shows the book ID, author display name, rating, and comment.
 * Removal requires a confirmation and a successful server response.
 * Pagination uses the server's twenty-record review pages.
 */
import { useCallback, useState } from "react";
import { Link } from "react-router-dom";
import { moderation } from "../api/bookstoreApi.js";
import { useBookstoreSession } from "../api/bookstoreSession.js";
import { useCatalog } from "../api/useCatalog.js";
import { PageControls } from "../components/PageControls.jsx";

export function AdminModerationPage() {
  const session = useBookstoreSession();
  return (
    <section className="catalog">
      <h1>Review moderation</h1>
      {session?.user.role === "ADMIN"
        ? <ReviewList key={session.user.id} token={session.accessToken} />
        : <p>Sign in with an administrator account to moderate reviews.</p>}
    </section>
  );
}

function ReviewList({ token }) {
  const [page, setPage] = useState(0);
  const [revision, setRevision] = useState(0);
  const [selected, setSelected] = useState(null);
  const [busy, setBusy] = useState(false);
  const [notice, setNotice] = useState(null);
  const load = useCallback(() => moderation.list(token, page), [token, page, revision]);
  const result = useCatalog(load);

  async function remove(review) {
    setBusy(true);
    setNotice(null);
    try {
      await moderation.remove(token, review.id);
      setSelected(null);
      setNotice({ message: "Review removed." });
      // Go back one page if the removed review was the last record on this page.
      if (result.data.length === 1 && page > 0) setPage(page - 1);
      setRevision((current) => current + 1);
    } catch (error) {
      setNotice({ message: error.message, error: true });
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      {notice && <p role={notice.error ? "alert" : "status"}>{notice.message}</p>}
      {result.loading && <p role="status">Loading reviews…</p>}
      {result.error && <p role="alert">{result.error.message}</p>}
      {result.data?.length === 0 && <p>No reviews on this page.</p>}
      {result.data && (
        <>
          <ul className="record-list">
            {result.data.map((review) => (
              <li key={review.id} className="record-row">
                <div>
                  <strong>{review.rating}/5 by {review.authorName}</strong>
                  <p><Link to={`/books/${encodeURIComponent(review.productId)}`}>Book #{review.productId}</Link></p>
                  <p>{review.comment}</p>
                </div>
                {selected === review.id ? (
                  <div className="page-actions">
                    <button type="button" className="button" disabled={busy}
                      onClick={() => remove(review)}>Confirm removal</button>
                    <button type="button" className="button secondary" disabled={busy}
                      onClick={() => setSelected(null)}>Keep review</button>
                  </div>
                ) : <button type="button" className="button secondary" disabled={busy}
                  onClick={() => setSelected(review.id)}>Remove review</button>}
              </li>
            ))}
          </ul>
          <PageControls page={page} hasNext={result.data.length === 20} label="Review pages" onChange={setPage} />
        </>
      )}
    </>
  );
}
