/*
 * Gives customers an overview of the shopping features built so far.
 * The summary uses the same cart state as the navbar and cart page.
 * The view links back to browsing or to the current demo cart.
 * Account and order data will be connected when their APIs are integrated.
 */
import { Link } from "react-router-dom";
import { formatPrice } from "../components/BookCard.jsx";
import { useCart } from "../components/CartProvider.jsx";

export function DashboardPage() {
  const { count, total } = useCart();
  // Derive the dashboard summary from the current cart rather than maintaining a second count.
  return (
    <section className="catalog">
      <h1>Customer dashboard</h1>
      <div className="cart-summary">
        <h2>Shopping cart</h2>
        <p>{count} {count === 1 ? "item" : "items"} · {formatPrice(total)}</p>
        <Link className="button" to="/cart">View cart</Link>
      </div>
    </section>
  );
}
