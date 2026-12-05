/*
 * Gives customers an overview of their shopping activity.
 * Its count and subtotal come from the same provider as the cart page.
 * Signed-in customers can also navigate to their order history.
 * Demo users retain the same storefront and cart links for offline practice.
 */
import { Link } from "react-router-dom";
import { formatPrice } from "../components/BookCard.jsx";
import { useCart } from "../components/CartProvider.jsx";

export function DashboardPage() {
  const cart = useCart();
  return (
    <section className="catalog">
      <h1>Customer dashboard</h1>
      {!cart.ready ? <p>Sign in with a customer account to see your dashboard.</p> : (
        <div className="cart-summary">
          <h2>Shopping cart</h2>
          {cart.loading ? <p role="status">Loading your cart…</p> : (
            <p>{cart.error || `${cart.count} ${cart.count === 1 ? "item" : "items"} · ${formatPrice(cart.total)}`}</p>
          )}
          <div className="page-actions">
            <Link className="button" to="/cart">View cart</Link>
            {!cart.demo && <Link to="/orders">Order history</Link>}
          </div>
        </div>
      )}
    </section>
  );
}
