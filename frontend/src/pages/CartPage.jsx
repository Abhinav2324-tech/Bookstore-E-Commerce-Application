/*
 * Displays a customer's demo cart with line-level quantity controls.
 * Book titles link back to their corresponding catalog details.
 * The subtotal and total number of copies come from shared cart state.
 * Visible error messages explain rejected updates without losing the cart.
 */
import { useState } from "react";
import { Link } from "react-router-dom";
import { formatPrice } from "../components/BookCard.jsx";
import { useCart } from "../components/CartProvider.jsx";

export function CartPage() {
  const cart = useCart();
  const [message, setMessage] = useState("");

  function update(item, quantity) {
    // Keep the existing line when the requested quantity exceeds demo stock.
    try {
      cart.update(item, quantity);
      setMessage("");
    } catch (error) {
      setMessage(error.message);
    }
  }

  return (
    <section className="catalog">
      <h1>Your cart</h1>
      <p>Demo cart uses sample inventory.</p>
      {message && <p role="alert">{message}</p>}
      {cart.items.length === 0 ? (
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
                  <button type="button" className="button secondary" disabled={item.quantity <= 1}
                    aria-label={`Decrease quantity of ${item.title}`}
                    onClick={() => update(item, item.quantity - 1)}>−</button>
                  <span aria-label={`Quantity of ${item.title}`}>{item.quantity}</span>
                  <button type="button" className="button secondary"
                    aria-label={`Increase quantity of ${item.title}`}
                    onClick={() => update(item, item.quantity + 1)}>+</button>
                  <button type="button" className="button secondary" onClick={() => {
                    cart.remove(item.id);
                    setMessage("");
                  }}>Remove</button>
                </div>
              </li>
            ))}
          </ul>
          <div className="cart-subtotal">
            <strong>Subtotal {formatPrice(cart.total)}</strong>
            <button className="button secondary" type="button" onClick={() => {
              cart.clear();
              setMessage("");
            }}>Clear cart</button>
          </div>
        </>
      )}
    </section>
  );
}
