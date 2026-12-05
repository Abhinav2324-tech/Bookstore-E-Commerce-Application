/*
 * Connects storefront paths to their React pages.
 * Public navigation remains available while visitors browse or sign in elsewhere.
 * Signed-in customers and administrators see links relevant to their role.
 * Protected pages and backend endpoints also check access on direct navigation.
 */
import { Link, NavLink, Outlet, Route, Routes } from "react-router-dom";
import { demoMode } from "../api/bookstoreApi.js";
import { useBookstoreSession } from "../api/bookstoreSession.js";
import { useCart } from "../components/CartProvider.jsx";
import { AdminCatalogPage } from "../pages/AdminCatalogPage.jsx";
import { AdminModerationPage } from "../pages/AdminModerationPage.jsx";
import { BookPage } from "../pages/BookPage.jsx";
import { CartPage } from "../pages/CartPage.jsx";
import { CatalogPage } from "../pages/CatalogPage.jsx";
import { DashboardPage } from "../pages/DashboardPage.jsx";
import { HomePage } from "../pages/HomePage.jsx";
import { OrderDetailPage, OrderHistoryPage } from "../pages/OrderPages.jsx";

function StorefrontLayout() {
  const { count } = useCart();
  const session = useBookstoreSession();
  const role = session?.user.role;
  return (
    <>
      <a className="skip" href="#main-content">Skip to content</a>
      <header className="site-header">
        <div className="container header-inner">
          <Link className="wordmark" to="/" aria-label="Bookstore home">Bookstore</Link>
          <nav aria-label="Storefront">
            <NavLink end to="/">Home</NavLink>
            <NavLink to="/books">Browse books</NavLink>
            {(demoMode || role === "USER") && <NavLink to="/dashboard">Dashboard</NavLink>}
            {role === "USER" && !demoMode && <NavLink to="/orders">Orders</NavLink>}
            {role !== "ADMIN" && <NavLink to="/cart">Cart ({count})</NavLink>}
            {role === "ADMIN" && <NavLink to="/admin/catalog">Manage catalog</NavLink>}
            {role === "ADMIN" && <NavLink to="/admin/reviews">Moderate reviews</NavLink>}
          </nav>
        </div>
      </header>
      <main id="main-content" className="container" tabIndex={-1}><Outlet /></main>
    </>
  );
}

export function AppRoutes() {
  // The outer layout stays mounted while visitors move between pages.
  return (
    <Routes>
      <Route element={<StorefrontLayout />}>
        <Route index element={<HomePage />} />
        <Route path="books" element={<CatalogPage />} />
        <Route path="books/:bookId" element={<BookPage />} />
        <Route path="cart" element={<CartPage />} />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="orders" element={<OrderHistoryPage />} />
        <Route path="orders/:orderId" element={<OrderDetailPage />} />
        <Route path="admin/catalog" element={<AdminCatalogPage />} />
        <Route path="admin/reviews" element={<AdminModerationPage />} />
        <Route path="*" element={<section className="status"><h1>Page not found</h1><Link to="/books">Browse books</Link></section>} />
      </Route>
    </Routes>
  );
}
