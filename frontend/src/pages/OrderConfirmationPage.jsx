/*
 * Confirms a successfully created order using the backend's saved response.
 * The server response supplies the final total, status, items, and address snapshot.
 * This route does not create or modify orders when opened directly.
 * Customers can return to the bookstore after checking their confirmation.
 */
import { Link, Navigate, useLocation } from "react-router-dom";
import { formatPrice } from "../components/BookCard.jsx";

export function OrderConfirmationPage() {
  const order = useLocation().state?.order;
  // A confirmation is only valid when the checkout API returned an order.
  if (!order) return <Navigate to="/cart" replace />;
  const address = order.shippingAddress;
  return (
    <section className="catalog confirmation-page">
      <p className="confirmation-kicker">Order received</p>
      <h1>Thank you for your order</h1>
      <p>Order #{order.id} · {order.status}</p>
      <div className="confirmation-card">
        <h2>Delivery to {address.label}</h2>
        <p>{address.recipientName}<br />{address.addressLine1}{address.addressLine2 ? `, ${address.addressLine2}` : ""}<br />
          {address.city}, {address.stateOrRegion} {address.postalCode}<br />{address.country}</p>
      </div>
      <ul className="summary-lines">
        {order.items.map((item) => <li key={item.productId}><span>{item.title} × {item.quantity}</span><strong>{formatPrice(Number(item.lineTotal))}</strong></li>)}
      </ul>
      <p className="summary-total"><strong>Total</strong><strong>{formatPrice(Number(order.total))}</strong></p>
      <Link className="button" to="/books">Continue browsing</Link>
    </section>
  );
}
