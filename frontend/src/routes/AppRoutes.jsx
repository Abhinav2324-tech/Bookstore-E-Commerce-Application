/*
 * Maps public URLs to pages and provides their common storefront layout.
 * The shell keeps navigation and the main-content target in one place.
 * Book URLs accept the catalog ID as a route parameter.
 * Unrecognized paths offer a route back to the catalog.
 */
import { Link, Navigate, NavLink, Outlet, Route, Routes } from "react-router-dom";
import { HomePage } from "../pages/HomePage.jsx";
import { CatalogPage } from "../pages/CatalogPage.jsx";
import { BookPage } from "../pages/BookPage.jsx";

import { CartPage } from "../pages/CartPage.jsx";
import { DashboardPage } from "../pages/DashboardPage.jsx";
import { useCart } from "../components/CartProvider.jsx";
import { useAuth } from "../components/AuthProvider.jsx";
import { RequireAuth } from "../components/RequireAuth.jsx";
import { LoginPage } from "../pages/LoginPage.jsx";
import { RegisterPage } from "../pages/RegisterPage.jsx";
import { ProfilePage } from "../pages/ProfilePage.jsx";

function StorefrontLayout() {
  const { count } = useCart();
  const { isAuthenticated } = useAuth();
  // Keep keyboard access to the main content and navigation on every route.
  return (
    <>
      <a className="skip" href="#main-content">Skip to content</a>
      <header className="site-header">
        <div className="container header-inner">
          <Link className="wordmark" to="/" aria-label="Bookstore home">Bookstore</Link>
          <nav aria-label="Storefront">
            <NavLink end to="/">Home</NavLink>
            <NavLink to="/books">Browse books</NavLink>
            <NavLink to="/dashboard">Dashboard</NavLink>
            <NavLink to="/cart">Cart ({count})</NavLink>
            {isAuthenticated ? <NavLink to="/profile">Profile</NavLink> : <NavLink to="/login">Sign in</NavLink>}
          </nav>
        </div>
      </header>
      <main id="main-content" className="container" tabIndex={-1}><Outlet /></main>
    </>
  );
}

export function AppRoutes() {
  // Keep these public routes independent of the account screens Bharat will add.
  return (
    <Routes>
      <Route element={<StorefrontLayout />}>
        <Route path="login" element={<LoginPage />} />
        <Route path="register" element={<RegisterPage />} />
        <Route path="profile" element={<RequireAuth><ProfilePage /></RequireAuth>} />
        <Route index element={<HomePage />} />
        <Route path="books" element={<CatalogPage />} />
        <Route path="cart" element={<CartPage />} />
        <Route path="dashboard" element={<DashboardPage />} />
        <Route path="books/:bookId" element={<BookPage />} />
        <Route path="account" element={<Navigate to="/profile" replace />} />
        <Route path="*" element={<section className="status"><h1>Page not found</h1><Link to="/books">Browse books</Link></section>} />
      </Route>
    </Routes>
  );
}
