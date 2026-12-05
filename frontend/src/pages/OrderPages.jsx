/*
 * Shows a signed-in customer's orders and saved order details.
 * The list follows the server's pagination and links to each order.
 * A pending order can be cancelled after the customer confirms the action.
 * The server remains responsible for ownership checks and stock restoration.
 */
import { useCallback, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { customerOrders } from "../api/bookstoreApi.js";
import { useBookstoreSession } from "../api/bookstoreSession.js";
import { useCatalog } from "../api/useCatalog.js";
import { formatPrice } from "../components/BookCard.jsx";
import { PageControls } from "../components/PageControls.jsx";

const formatDate = (value) => new Date(value).toLocaleString();

export function OrderHistoryPage() {
  const session = useBookstoreSession();
  return (
    <section className="catalog">
      <h1>Order history</h1>
      {session?.user.role === "USER" ? <OrderList key={session.user.id} token={session.accessToken} />
        : <p>Sign in with a customer account to see your orders.</p>}
    </section>
  );
}

function OrderList({ token }) {
  const [page, setPage] = useState(0);
  const load = useCallback(() => customerOrders.list(token, page), [token, page]);
  const result = useCatalog(load);
  const orders = result.data?.content;

  return (
    <>
      {result.loading && <p role="status">Loading your orders…</p>}
      {result.error && <p role="alert">{result.error.message}</p>}
      {orders?.length === 0 && <p>{page === 0 ? "You haven’t placed an order yet." : "No orders on this page."}</p>}
      {orders?.length > 0 && (
        <ul className="record-list">
          {orders.map((order) => (
            <li key={order.id} className="record-row">
              <div><Link to={`/orders/${order.id}`}>Order #{order.id}</Link>
                <p>{formatDate(order.createdAt)}</p></div>
              <span>{order.status}</span>
              <strong>{formatPrice(order.total)}</strong>
            </li>
          ))}
        </ul>
      )}
      {result.data && <PageControls page={page} hasNext={page + 1 < result.data.totalPages}
        onChange={setPage} label="Order history pages" />}
    </>
  );
}

export function OrderDetailPage() {
  const { orderId } = useParams();
  const session = useBookstoreSession();
  return (
    <section className="catalog">
      <Link className="back-link" to="/orders">Back to order history</Link>
      <h1>Order #{orderId}</h1>
      {session?.user.role === "USER"
        ? <OrderDetail key={`${session.user.id}:${orderId}`} orderId={orderId} token={session.accessToken} />
        : <p>Sign in with a customer account to see this order.</p>}
    </section>
  );
}

function OrderDetail({ orderId, token }) {
  const load = useCallback(() => customerOrders.detail(token, orderId), [token, orderId]);
  const result = useCatalog(load);
  const [updated, setUpdated] = useState(null);
  const [confirm, setConfirm] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState("");
  const order = updated ?? result.data;

  async function cancel() {
    // Display the updated status returned by the backend instead of assuming success.
    setBusy(true);
    setError("");
    try { setUpdated(await customerOrders.cancel(token, orderId)); setConfirm(false); }
    catch (failure) { setError(failure.message); }
    finally { setBusy(false); }
  }

  if (result.loading) return <p role="status">Loading order…</p>;
  if (result.error) return <p role="alert">{result.error.message}</p>;
  const address = order.shippingAddress;
  return (
    <>
      <p role="status">Status <strong>{order.status}</strong></p>
      <p>Placed {formatDate(order.createdAt)}</p>
      {address && (
        <section className="cart-summary" aria-label="Delivery address">
          <h2>Delivery address</h2>
          <p>{address.recipientName}<br />{address.addressLine1}
            {address.addressLine2 && <><br />{address.addressLine2}</>}<br />
            {[address.city, address.stateOrRegion, address.postalCode, address.country].filter(Boolean).join(", ")}</p>
        </section>
      )}
      <ul className="record-list">
        {order.items.map((item) => (
          <li key={item.productId} className="record-row">
            <span>{item.title}</span><span>Qty {item.quantity}</span><strong>{formatPrice(item.lineTotal)}</strong>
          </li>
        ))}
      </ul>
      <p><strong>Total {formatPrice(order.total)}</strong></p>
      {error && <p role="alert">{error}</p>}
      {order.status === "PENDING" && (confirm ? (
        <div className="page-actions">
          <button className="button" type="button" disabled={busy} onClick={cancel}>Confirm cancellation</button>
          <button className="button secondary" type="button" disabled={busy} onClick={() => setConfirm(false)}>Keep order</button>
        </div>
      ) : <button className="button secondary" type="button" onClick={() => setConfirm(true)}>Cancel order</button>)}
    </>
  );
}
