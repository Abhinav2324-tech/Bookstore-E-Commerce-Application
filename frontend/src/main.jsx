/*
 * Mounts the public bookstore interface into the browser document.
 * BrowserRouter gives the catalog and book details real shareable URLs.
 * StrictMode checks that rendering and effect cleanup remain safe.
 * Global styles load once for the shell and each page.
 */
import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import { AppRoutes } from "./routes/AppRoutes.jsx";
import { CartProvider } from "./components/CartProvider.jsx";
import { AuthProvider } from "./components/AuthProvider.jsx";
import "./styles.css";

// Mount only after the HTML template provides the root element.
createRoot(document.getElementById("root")).render(
  <StrictMode>
    <BrowserRouter><AuthProvider><CartProvider><AppRoutes /></CartProvider></AuthProvider></BrowserRouter>
  </StrictMode>,
);
