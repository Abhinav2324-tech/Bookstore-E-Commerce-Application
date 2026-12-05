/*
 * Saves or removes the current catalog book in a customer's server wishlist.
 * Guests keep their place and return here after signing in.
 * The backend de-duplicates repeated saves and verifies the product ID.
 * Status messages explain failures without interrupting book browsing.
 */
import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { customerWishlist } from "../api/bookstoreApi.js";
import { useAuth } from "./AuthProvider.jsx";

export function WishlistButton({ bookId }) {
  const { token, user } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();
  const [saved, setSaved] = useState(false);
  const [loading, setLoading] = useState(false);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState("");

  useEffect(() => {
    if (!token || user?.role !== "USER") { setSaved(false); setLoading(false); return; }
    let active = true;
    setLoading(true);
    customerWishlist.list(token)
      .then((items) => { if (active) setSaved(items.some((item) => item.productId === String(bookId))); })
      .catch((error) => { if (active) setMessage(error.message); })
      .finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [bookId, token, user?.role]);

  // Administrators manage the catalog and do not have customer wishlists.
  if (user?.role === "ADMIN") return null;

  async function toggle() {
    // Guests sign in first; the saved book remains in the return destination.
    if (!token || user?.role !== "USER") {
      navigate("/login", { state: { from: location } });
      return;
    }
    setBusy(true); setMessage("");
    try {
      const items = saved
        ? await customerWishlist.remove(token, bookId)
        : await customerWishlist.add(token, bookId);
      setSaved(items.some((item) => item.productId === String(bookId)));
      setMessage(saved ? "Removed from your wishlist." : "Saved to your wishlist.");
    } catch (error) { setMessage(error.message); }
    finally { setBusy(false); }
  }

  return (
    <div className="wishlist-control">
      <button className="button secondary" type="button" aria-pressed={saved}
        disabled={loading || busy} onClick={toggle}>
        {loading ? "Checking wishlist…" : saved ? "Remove from wishlist" : "Save to wishlist"}
      </button>
      {message && <p role="status">{message}</p>}
    </div>
  );
}
