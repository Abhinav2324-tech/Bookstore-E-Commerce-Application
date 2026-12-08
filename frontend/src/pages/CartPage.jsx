/*
 * Shows the current customer's cart and server-calculated subtotal.
 * The demo flag still allows the same screen to use sample inventory.
 * Loading and failed requests keep their own messages and retry control.
 * Cart actions report rejected changes without removing existing lines.
 */
import { useState } from "react";
import { Link } from "react-router-dom";
import { formatPrice } from "../components/BookCard.jsx";
import { useCart } from "../components/CartProvider.jsx";

export function CartPage() {
  const cart = useCart();
  const [message, setMessage] = useState("");

  async function act(operation) {
    // Preserve the last good cart when a server request is rejected.
    setMessage("");
    try { await operation(); } catch (error) { setMessage(error.message); }
  }

  return (
    <section className="catalog">
      <h1>Your cart</h1>
      {cart.demo && <p>Demo cart uses sample inventory.</p>}
      {!cart.ready && <p>Sign in with a customer account to use your saved cart.</p>}
      {cart.loading && <p role="status">Loading your cart…</p>}
      {cart.error && <p role="alert">{cart.error} <button type="button" onClick={cart.retry}>Retry</button></p>}
      {message && <p role="alert">{message}</p>}
      {cart.ready && !cart.loading && !cart.error && (cart.items.length === 0 ? (
        <div className="status"><p>Your cart is empty.</p><Link to="/books">Browse books</Link></div>
      ) : (
        <>
          <ul className="cart-lines">
            {cart.items.map((item) => (
              <li key={item.id} className="cart-line">
                <div>
                  <Link to={`/books/${encodeURIComponent(item.id)}`}>{item.title}</Link>
                  <p>{formatPrice(item.price)} each</p>
                </div>
                <div className="cart-controls">
                  <button type="button" className="button secondary" disabled={cart.busy || item.quantity <= 1}
                    aria-label={`Decrease quantity of ${item.title}`}
                    onClick={() => act(() => cart.update(item, item.quantity - 1))}>−</button>
                  <span aria-label={`Quantity of ${item.title}`}>{item.quantity}</span>
                  <button type="button" className="button secondary" disabled={cart.busy}
                    aria-label={`Increase quantity of ${item.title}`}
                    onClick={() => act(() => cart.update(item, item.quantity + 1))}>+</button>
                  <button type="button" className="button secondary" disabled={cart.busy}
                    onClick={() => act(() => cart.remove(item.id))}>Remove</button>
                </div>
              </li>
            ))}
          </ul>
          <div className="cart-subtotal">
            <strong>Subtotal {formatPrice(cart.total)}</strong>
            <div className="cart-controls">
              <button className="button secondary" type="button" disabled={cart.busy}
                onClick={() => act(cart.clear)}>Clear cart</button>
              {!cart.demo && <Link className="button" to="/checkout">Checkout</Link>}
            </div>
          </div>
        </>
      ))}
    </section>
  );
}
