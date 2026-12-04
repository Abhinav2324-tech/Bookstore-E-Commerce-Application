/*
 * Shares the demo cart across the bookstore routes and navbar.
 * React state keeps the display responsive while editing quantities.
 * Browser storage retains demo lines when a visitor reloads the page.
 * The signed-in cart will use the backend API once Bharat's auth flow is connected.
 */
import { createContext, useContext, useEffect, useState } from "react";
import { cartSummary, changeLine } from "../api/cart.js";

const CartContext = createContext(null);
const storageKey = "bookstore.demo.cart";

function restoreCart() {
  // A missing or unreadable cache should behave like an empty cart.
  try {
    const stored = JSON.parse(localStorage.getItem(storageKey) ?? "[]");
    return Array.isArray(stored) ? stored : [];
  } catch {
    return [];
  }
}

export function CartProvider({ children }) {
  const [items, setItems] = useState(restoreCart);

  useEffect(() => {
    // Keep browser persistence optional when storage is disabled.
    try { localStorage.setItem(storageKey, JSON.stringify(items)); } catch { /* In-memory operation still works. */ }
  }, [items]);

  const cart = {
    items,
    ...cartSummary(items),
    add(book) {
      // Add one copy while enforcing the book's total available stock.
      const quantity = items.find((item) => item.id === book.id)?.quantity ?? 0;
      setItems(changeLine(items, book, quantity + 1));
    },
    update(book, quantity) { setItems(changeLine(items, book, quantity)); },
    remove(bookId) { setItems(items.filter((item) => item.id !== bookId)); },
    clear() { setItems([]); },
  };

  return <CartContext.Provider value={cart}>{children}</CartContext.Provider>;
}

export function useCart() {
  return useContext(CartContext);
}
