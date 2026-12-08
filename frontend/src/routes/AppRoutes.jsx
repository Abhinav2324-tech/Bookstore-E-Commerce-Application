/*
 * Connects account, storefront, order, and administration URLs to their pages.
 * The shared layout uses the same authenticated user as the account screens.
 * Guest visitors can reach the catalog and see where to sign in.
 * Protected views use the existing account guard and server role checks.
 */
import { Link, Navigate, NavLink, Outlet, Route, Routes, useLocation, useNavigate } from "react-router-dom";
import { demoMode } from "../api/bookstoreApi.js";
import { useAuth } from "../components/AuthProvider.jsx";
import { useCart } from "../components/CartProvider.jsx";
import { RequireAuth } from "../components/RequireAuth.jsx";
import { AdminCatalogPage } from "../pages/AdminCatalogPage.jsx";
import { AdminModerationPage } from "../pages/AdminModerationPage.jsx";
import { BookPage } from "../pages/BookPage.jsx";
import { CartPage } from "../pages/CartPage.jsx";
import { CatalogPage } from "../pages/CatalogPage.jsx";
import { DashboardPage } from "../pages/DashboardPage.jsx";
import { HomePage } from "../pages/HomePage.jsx";
import { LoginPage } from "../pages/LoginPage.jsx";
import { OrderDetailPage, OrderHistoryPage } from "../pages/OrderPages.jsx";
import { ProfilePage } from "../pages/ProfilePage.jsx";
import { RegisterPage } from "../pages/RegisterPage.jsx";
import { CheckoutPage } from "../pages/CheckoutPage.jsx";
import { OrderConfirmationPage } from "../pages/OrderConfirmationPage.jsx";
import { WishlistPage } from "../pages/WishlistPage.jsx";
import { AdminDashboardPage } from "../pages/AdminDashboardPage.jsx";
import { AdminUsersPage } from "../pages/AdminUsersPage.jsx";
import { AdminOrdersPage } from "../pages/AdminOrdersPage.jsx";

function StorefrontLayout() {
  const { count } = useCart();
  const { user, isAuthenticated, loading } = useAuth();
  const role = user?.role;
  const navigate = useNavigate();
  const location = useLocation();

  function search(event) {
    event.preventDefault();
    // Begin each new search on the first page and preserve it in the URL.
    const query = new FormData(event.currentTarget).get("q").trim();
    navigate(query ? "/books?" + new URLSearchParams({ q: query }) : "/books");
  }

  return (
    <>
      <a className="skip" href="#main-content">Skip to content</a>
      <header className="site-header">
        <div className="container header-inner">
          <Link className="wordmark" to="/" aria-label="Bookstore home">
            <span className="brand-mark" aria-hidden="true"><i /><i /><i /></span>Bookstore
          </Link>
          <nav className="primary-nav" aria-label="Storefront">
            <NavLink end to="/">Home</NavLink>
            <NavLink to="/books">Browse books</NavLink>
          </nav>
          <form className="header-search" role="search" aria-label="Search books" onSubmit={search}>
            <input name="q" type="search" aria-label="Search by title or author" placeholder="Search title or author"
              key={location.search} defaultValue={new URLSearchParams(location.search).get("q") ?? ""} />
            <button type="submit" aria-label="Search"><span className="search-icon" aria-hidden="true" /></button>
          </form>
          <nav className="account-nav" aria-label="Account and cart">
            {role !== "ADMIN" && <NavLink className="header-cart" to="/cart">Cart <span>{count}</span></NavLink>}
            {isAuthenticated ? (
              <details className="account-menu" key={location.key}>
                <summary>{role === "ADMIN" ? "Admin" : "Account"}</summary>
                <div className="account-links">
                  <NavLink to="/profile">Profile</NavLink>
                  {(demoMode || role === "USER") && <NavLink to="/dashboard">Dashboard</NavLink>}
                  {role === "USER" && !demoMode && <NavLink to="/orders">Orders</NavLink>}
                  {role === "USER" && <NavLink to="/wishlist">Wishlist</NavLink>}
                  {role === "ADMIN" && <>
                    <NavLink to="/admin/dashboard">Admin dashboard</NavLink>
                    <NavLink to="/admin/catalog">Manage catalog</NavLink>
                    <NavLink to="/admin/users">Manage users</NavLink>
                    <NavLink to="/admin/orders">Manage orders</NavLink>
                    <NavLink to="/admin/reviews">Moderate reviews</NavLink>
                  </>}
                </div>
              </details>
            ) : !loading && <NavLink className="header-sign-in" to="/login">Sign in</NavLink>}
          </nav>
        </div>
      </header>
      <main id="main-content" className="container" tabIndex={-1}><Outlet /></main>
      <footer className="site-footer">
        <div className="container footer-inner">
          <Link className="wordmark" to="/">Bookstore</Link>
          <Link to="/books">Browse the catalog</Link>
        </div>
      </footer>
    </>
  );
}

function RequireCustomer({ children }) {
  const { user } = useAuth();
  // Checkout is for customer accounts; administrators use the catalog tools.
  return user?.role === "USER" ? children : <Navigate to="/profile" replace />;
}

function RequireAdmin({ children }) {
  const { user } = useAuth();
  // Keep administrator pages out of customer navigation and direct access.
  return user?.role === "ADMIN" ? children : <Navigate to="/" replace />;
}

export function AppRoutes() {
  // Guest cart access remains available in the explicit offline demo.
  return (
    <Routes>
      <Route element={<StorefrontLayout />}>
        <Route index element={<HomePage />} />
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />
        <Route path="profile" element={<RequireAuth><ProfilePage /></RequireAuth>} />
        <Route path="checkout" element={demoMode ? <Navigate to="/cart" replace /> :
          <RequireAuth><RequireCustomer><CheckoutPage /></RequireCustomer></RequireAuth>} />
        <Route path="order-confirmation" element={<RequireAuth><RequireCustomer><OrderConfirmationPage /></RequireCustomer></RequireAuth>} />
        <Route path="wishlist" element={<RequireAuth><RequireCustomer><WishlistPage /></RequireCustomer></RequireAuth>} />
        <Route path="admin" element={<Navigate to="/admin/dashboard" replace />} />
        <Route path="admin/dashboard" element={<RequireAuth><RequireAdmin><AdminDashboardPage /></RequireAdmin></RequireAuth>} />
        <Route path="admin/users" element={<RequireAuth><RequireAdmin><AdminUsersPage /></RequireAdmin></RequireAuth>} />
        <Route path="admin/orders" element={<RequireAuth><RequireAdmin><AdminOrdersPage /></RequireAdmin></RequireAuth>} />
        <Route path="account" element={<Navigate to="/profile" replace />} />
        <Route path="books" element={<CatalogPage />} />
        <Route path="books/:bookId" element={<BookPage />} />
        <Route path="cart" element={demoMode ? <CartPage /> : <RequireAuth><CartPage /></RequireAuth>} />
        <Route path="dashboard" element={demoMode ? <DashboardPage /> : <RequireAuth><DashboardPage /></RequireAuth>} />
        <Route path="orders" element={<RequireAuth><OrderHistoryPage /></RequireAuth>} />
        <Route path="orders/:orderId" element={<RequireAuth><OrderDetailPage /></RequireAuth>} />
        <Route path="admin/catalog" element={<RequireAuth><AdminCatalogPage /></RequireAuth>} />
        <Route path="admin/reviews" element={<RequireAuth><AdminModerationPage /></RequireAuth>} />
        <Route path="*" element={<section className="status"><h1>Page not found</h1><Link to="/books">Browse books</Link></section>} />
      </Route>
    </Routes>
  );
}
