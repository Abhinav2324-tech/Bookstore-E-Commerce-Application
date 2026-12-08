/*
 * Summarizes current bookstore activity for administrator accounts.
 * The dashboard API returns live user, inventory, order, and revenue metrics.
 * Recent orders link to the admin fulfillment queue.
 * Loading and backend failures stay visible without showing stale metrics.
 */
import { useCallback } from "react";
import { Link } from "react-router-dom";
import { adminOperations } from "../api/bookstoreApi.js";
import { useCatalog } from "../api/useCatalog.js";
import { useAuth } from "../components/AuthProvider.jsx";
import { formatPrice } from "../components/BookCard.jsx";

const formatDate = (value) => new Date(value).toLocaleString();

export function AdminDashboardPage() {
  const { token } = useAuth();
  const load = useCallback(() => adminOperations.dashboard(token), [token]);
  const result = useCatalog(load);

  return (
    <section className="catalog admin-page">
      <h1>Admin dashboard</h1>
      {result.loading && <p role="status">Loading dashboard…</p>}
      {result.error && <p role="alert">Dashboard unavailable: {result.error.message}</p>}
      {result.data && <>
        <div className="metric-grid">
          <Metric label="Customers" value={result.data.totalCustomers} />
          <Metric label="Administrators" value={result.data.totalAdministrators} />
          <Metric label="Books" value={result.data.totalBooks} />
          <Metric label="Inventory units" value={result.data.inventoryUnits} />
          <Metric label="Orders" value={result.data.totalOrders} />
          <Metric label="Pending orders" value={result.data.pendingOrders} />
          <Metric label="Reviews" value={result.data.totalReviews} />
          <Metric label="Revenue" value={formatPrice(Number(result.data.revenue))} />
        </div>
        <div className="section-heading admin-section-heading">
          <h2>Recent orders</h2><Link className="button secondary" to="/admin/orders">Manage orders</Link>
        </div>
        {result.data.recentOrders.length === 0 ? <p>No orders yet.</p> : (
          <ul className="record-list">
            {result.data.recentOrders.map((order) => (
              <li className="record-row" key={order.id}>
                <div><strong>Order #{order.id}</strong><p>{order.customerName} · {formatDate(order.createdAt)}</p></div>
                <span className={`status-pill status-${order.status.toLowerCase()}`}>{order.status}</span>
                <strong>{formatPrice(Number(order.total))}</strong>
                <Link to="/admin/orders">Update status</Link>
              </li>
            ))}
          </ul>
        )}
      </>}
    </section>
  );
}

function Metric({ label, value }) {
  // Keep each total labeled so the summary cards remain readable to screen readers.
  return <article className="metric-card"><span>{label}</span><strong>{value}</strong></article>;
}
