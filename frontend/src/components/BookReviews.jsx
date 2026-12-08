/*
 * Publishes a customer's selected star as soon as the customer activates it.
 * An optional written review shares the same account and book rating.
 * Public ratings and comments refresh after writes without losing a draft.
 * Native buttons provide keyboard access and announce the selected value.
 */
import { useCallback, useState } from "react";
import { Link, useLocation } from "react-router-dom";
import { customerFeedback } from "../api/bookstoreApi.js";
import { useCatalog } from "../api/useCatalog.js";
import { useAuth } from "./AuthProvider.jsx";

export function BookReviews({ productId }) {
  const { token, user } = useAuth();
  const location = useLocation();
  const [revision, setRevision] = useState(0);
  const [commentDraft, setCommentDraft] = useState(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const customerToken = user?.role === "USER" ? token : null;

  const load = useCallback(async () => {
    // Fetch ownership separately so an older review still appears in the form.
    const [reviews, rating, own] = await Promise.all([
      customerFeedback.list(productId), customerFeedback.rating(productId),
      customerToken ? customerFeedback.own(customerToken, productId) : null,
    ]);
    return { reviews, rating, own };
  }, [productId, revision, customerToken]);
  const result = useCatalog(load);
  const myReview = result.data?.own;
  const savedComment = myReview?.comment ?? "";
  const rating = myReview?.rating ?? 0;
  // A rating-only refresh keeps an unsaved comment intact.
  const comment = commentDraft ?? savedComment;

  async function save(action, message) {
    setBusy(true);
    setError("");
    setNotice("");
    try {
      await action();
      setNotice(message);
      setRevision((value) => value + 1);
    } catch (failure) {
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="book-reviews" aria-labelledby="reviews-title">
      <h2 id="reviews-title">Ratings and reviews</h2>
      {result.loading && <p role="status">Loading reviews…</p>}
      {result.error && <p role="alert">Reviews are unavailable. {result.error.message}</p>}
      {result.data && <p className="rating-summary" aria-label="Book rating">
        <strong>{result.data.rating.count ? "★ " + Number(result.data.rating.average).toFixed(1) : "No ratings yet"}</strong>
        {result.data.rating.count > 0 && <span>from {result.data.rating.count} {result.data.rating.count === 1 ? "rating" : "ratings"}</span>}
      </p>}
      {customerToken ? (
        <form className="review-form" onSubmit={(event) => {
          event.preventDefault();
          if (!myReview || !comment.trim()) return;
          save(async () => {
            await customerFeedback.update(customerToken, myReview.id, { rating, comment: comment.trim() });
            setCommentDraft(null);
          }, "Your review was saved.");
        }}>
          <fieldset className="star-field">
            <legend>Rate this book</legend>
            <div className="star-picker">
              {[1, 2, 3, 4, 5].map((value) => (
                <button key={value} type="button" className={value <= rating ? "star filled" : "star"}
                  aria-label={"Rate " + value + " out of 5 stars"} aria-pressed={value === rating}
                  disabled={busy || result.loading || Boolean(result.error)}
                  onClick={() => save(() => customerFeedback.rate(customerToken, productId, value),
                    "Your " + value + "-star rating was saved.")}>★</button>
              ))}
            </div>
          </fieldset>
          <label>Write a review
            <textarea maxLength={1000} value={comment} placeholder="What did you think of this book?"
              onChange={(event) => setCommentDraft(event.target.value)} />
          </label>
          {error && <p className="form-error" role="alert">{error}</p>}
          {notice && <p role="status">{notice}</p>}
          <div className="page-actions">
            <button className="button" disabled={busy || result.loading || !rating || !comment.trim()}>Save review</button>
            {myReview && <button className="button secondary" type="button" disabled={busy || result.loading}
              onClick={() => save(async () => {
                await customerFeedback.remove(customerToken, myReview.id);
                setCommentDraft(null);
              }, "Your rating and review were removed.")}>
              {savedComment ? "Remove rating and review" : "Remove rating"}
            </button>}
          </div>
        </form>
      ) : user?.role !== "ADMIN" && <p><Link to="/login" state={{ from: location }}>Sign in</Link> to rate or review this book.</p>}
      {result.data && (result.data.reviews.length === 0 ? <p>No written reviews yet.</p> : (
        <ul className="review-list">
          {result.data.reviews.map((review) => (
            <li className="review-card" key={review.id}>
              <div className="review-heading"><strong>{review.authorName}</strong>
                <span aria-label={review.rating + " out of 5 stars"}>{"★".repeat(review.rating)}{"☆".repeat(5 - review.rating)}</span>
              </div>
              <p>{review.comment}</p>
              <time dateTime={review.createdAt}>{new Date(review.createdAt).toLocaleDateString()}</time>
            </li>
          ))}
        </ul>
      ))}
    </section>
  );
}
