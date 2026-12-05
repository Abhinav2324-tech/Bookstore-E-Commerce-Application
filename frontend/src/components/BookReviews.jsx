/*
 * Shows a book's public review list and computed rating summary.
 * Signed-in customers can add one review or edit and remove their own.
 * The backend controls ownership, duplicate prevention, and rating totals.
 * Review mutations reload the public list so displayed values stay current.
 */
import { useCallback, useEffect, useState } from "react";
import { Link, useLocation } from "react-router-dom";
import { customerFeedback } from "../api/bookstoreApi.js";
import { useCatalog } from "../api/useCatalog.js";
import { useAuth } from "./AuthProvider.jsx";

const initialReview = { rating: "5", comment: "" };

export function BookReviews({ productId }) {
  const { token, user } = useAuth();
  const location = useLocation();
  const [revision, setRevision] = useState(0);
  const [draft, setDraft] = useState(initialReview);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const load = useCallback(async () => {
    const [reviews, rating] = await Promise.all([
      customerFeedback.list(productId), customerFeedback.rating(productId),
    ]);
    return { reviews, rating };
  }, [productId, revision]);
  const result = useCatalog(load);
  const myReview = result.data?.reviews.find((review) => review.authorId === user?.id);

  useEffect(() => {
    // Seed the form from the customer's existing review when it arrives.
    setDraft(myReview ? { rating: String(myReview.rating), comment: myReview.comment } : initialReview);
  }, [myReview?.id, myReview?.rating, myReview?.comment]);

  async function submit(event) {
    event.preventDefault(); setBusy(true); setError(""); setNotice("");
    const payload = { rating: Number(draft.rating), comment: draft.comment.trim() };
    try {
      if (myReview) await customerFeedback.update(token, myReview.id, payload);
      else await customerFeedback.create(token, { ...payload, productId });
      setNotice(myReview ? "Your review was updated." : "Your review was added.");
      setRevision((value) => value + 1);
    } catch (failure) { setError(failure.message); }
    finally { setBusy(false); }
  }

  async function remove() {
    setBusy(true); setError(""); setNotice("");
    try {
      await customerFeedback.remove(token, myReview.id);
      setNotice("Your review was removed.");
      setRevision((value) => value + 1);
    } catch (failure) { setError(failure.message); }
    finally { setBusy(false); }
  }

  return (
    <section className="book-reviews" aria-labelledby="reviews-title">
      <h2 id="reviews-title">Reviews & ratings</h2>
      {result.loading && <p role="status">Loading reviews…</p>}
      {result.error && <p role="alert">Reviews are unavailable: {result.error.message}</p>}
      {result.data && <p className="rating-summary" aria-label="Book rating">
        <strong>{result.data.rating.count ? `★ ${Number(result.data.rating.average).toFixed(1)}` : "No ratings yet"}</strong>
        {result.data.rating.count > 0 && <span> from {result.data.rating.count} {result.data.rating.count === 1 ? "review" : "reviews"}</span>}
      </p>}

      {user?.role === "USER" ? (
        <form className="review-form" onSubmit={submit}>
          <h3>{myReview ? "Edit your review" : "Write a review"}</h3>
          <label>Rating<select required value={draft.rating} onChange={(event) => setDraft({ ...draft, rating: event.target.value })}>
            {[5, 4, 3, 2, 1].map((rating) => <option key={rating} value={rating}>{rating} {rating === 1 ? "star" : "stars"}</option>)}
          </select></label>
          <label>Review<textarea required minLength={1} maxLength={1000} value={draft.comment}
            onChange={(event) => setDraft({ ...draft, comment: event.target.value })} /></label>
          {error && <p className="form-error" role="alert">{error}</p>}
          {notice && <p role="status">{notice}</p>}
          <div className="page-actions">
            <button className="button" disabled={busy || result.loading}>{busy ? "Saving…" : myReview ? "Save changes" : "Submit review"}</button>
            {myReview && <button className="button secondary" type="button" disabled={busy} onClick={remove}>Remove my review</button>}
          </div>
        </form>
      ) : user?.role !== "ADMIN" && (
        <p><Link to="/login" state={{ from: location }}>Sign in as a customer</Link> to write a review.</p>
      )}

      {result.data && (result.data.reviews.length === 0 ? <p>No written reviews yet.</p> : (
        <ul className="review-list">
          {result.data.reviews.map((review) => (
            <li className="review-card" key={review.id}>
              <div className="review-heading"><strong>{review.authorName}</strong>
                <span aria-label={`${review.rating} out of 5 stars`}>{"★".repeat(review.rating)}{"☆".repeat(5 - review.rating)}</span></div>
              <p>{review.comment}</p>
              <time dateTime={review.createdAt}>{new Date(review.createdAt).toLocaleDateString()}</time>
            </li>
          ))}
        </ul>
      ))}
    </section>
  );
}
