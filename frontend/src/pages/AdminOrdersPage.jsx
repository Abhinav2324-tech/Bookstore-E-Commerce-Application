/*
 * Lists paginated customer orders for administrator fulfillment work.
 * Status controls only offer forward transitions supported by the backend.
 * Each change is saved through the protected order status endpoint.
 * Server conflicts remain visible and never imply an update succeeded.
 */
import { useCallback, useState } from "react";
import { adminOperations } from "../api/bookstoreApi.js";
import { PageControls } from "../components/PageControls.jsx";
import { useAuth } from "../components/AuthProvider.jsx";
import { useCatalog } from "../api/useCatalog.js";
import { formatPrice } from "../components/BookCard.jsx";

const nextStatuses = {
  PENDING: ["PROCESSING", "CANCELLED"],
  PROCESSING: ["SHIPPED", "CANCELLED"],
  SHIPPED: ["DELIVERED"],
  DELIVERED: [],
  CANCELLED: [],
};

const formatDate = (value) => new Date(value).toLocaleString();

export function AdminOrdersPage() {
  const { token } = useAuth();
  const [page, setPage] = useState(0);
  const [revision, setRevision] = useState(0);
  const [selection, setSelection] = useState({});
  const [busyId, setBusyId] = useState(null);
  const [message, setMessage] = useState("");
  const [isError, setIsError] = useState(false);
  const load = useCallback(() => adminOperations.orders(token, page, 20), [token, page, revision]);
  const result = useCatalog(load);

  async function saveStatus(order) {
    const status = selection[order.id] ?? nextStatuses[order.status][0];
    if (!status) return;
    setBusyId(order.id); setMessage(""); setIsError(false);
    try {
      await adminOperations.updateOrderStatus(token, order.id, status);
      setMessage(`Order #${order.id} updated to ${status}.`);
      setSelection((current) => { const next = { ...current }; delete next[order.id]; return next; });
      setRevision((current) => current + 1);
    } catch (error) { setMessage(error.message); setIsError(true); }
    finally { setBusyId(null); }
  }

  return (
    <section className="catalog admin-page">
      <h1>Manage orders</h1>
      {message && <p role={isError ? "alert" : "status"}>{message}</p>}
      {result.loading && <p role="status">Loading orders…</p>}
      {result.error && <p role="alert">Orders unavailable: {result.error.message}</p>}
      {result.data?.content.length === 0 && <p>No orders to manage.</p>}
      {result.data?.content.length > 0 && <>
        <p className="result-count">{result.data.totalElements} orders</p>
        <ul className="record-list admin-orders-list">
          {result.data.content.map((order) => {
            const transitions = nextStatuses[order.status] ?? [];
            const selected = selection[order.id] ?? transitions[0] ?? "";
            return (
              <li className="admin-order-card" key={order.id}>
                <div className="admin-order-heading">
                  <div><strong>Order #{order.id}</strong><p>Customer #{order.customerId} · {formatDate(order.createdAt)}</p></div>
                  <span className={`status-pill status-${order.status.toLowerCase()}`}>{order.status}</span>
                  <strong>{formatPrice(Number(order.total))}</strong>
                </div>
                <ul className="admin-order-items">
                  {order.items.map((item) => <li key={item.productId}>{item.title} × {item.quantity}</li>)}
                </ul>
                <p className="admin-order-address">Ship to {order.shippingAddress.recipientName}: {order.shippingAddress.city}, {order.shippingAddress.country}</p>
                {transitions.length > 0 && <div className="page-actions order-status-actions">
                  <label>Update status<select value={selected} disabled={busyId === order.id}
                    onChange={(event) => setSelection((current) => ({ ...current, [order.id]: event.target.value }))}>
                    {transitions.map((status) => <option key={status} value={status}>{status}</option>)}
                  </select></label>
                  <button className="button" type="button" disabled={busyId === order.id || !selected}
                    onClick={() => saveStatus(order)}>{busyId === order.id ? "Saving…" : "Update order"}</button>
                </div>}
              </li>
            );
          })}
        </ul>
        <PageControls page={page} hasNext={page + 1 < result.data.totalPages} onChange={setPage} label="Order pages" />
      </>}
    </section>
  );
}
