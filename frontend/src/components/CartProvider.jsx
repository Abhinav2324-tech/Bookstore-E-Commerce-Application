/*
 * Shares the cart across book pages, the navbar, and the dashboard.
 * A signed-in customer receives the server's saved quantities and totals.
 * The explicit demo mode keeps the earlier browser-only cart available.
 * Switching accounts remounts live cart state so no customer sees old lines.
 */
import { createContext, useContext, useEffect, useRef, useState } from "react";
import { cartSummary, changeLine } from "../api/cart.js";
import { customerCart, demoMode } from "../api/bookstoreApi.js";
import { useBookstoreSession } from "../api/bookstoreSession.js";

const CartContext = createContext(null);
const storageKey = "bookstore.demo.cart";
const emptyCart = { items: [], count: 0, total: 0 };

function restoreCart() {
  // A missing or unreadable cache should behave like an empty cart.
  try {
    const stored = JSON.parse(localStorage.getItem(storageKey) ?? "[]");
    return Array.isArray(stored) ? stored : [];
  } catch {
    return [];
  }
}

function DemoCartProvider({ children }) {
  const [items, setItems] = useState(restoreCart);

  useEffect(() => {
    // Keep in-memory operation available when browser storage is disabled.
    try { localStorage.setItem(storageKey, JSON.stringify(items)); } catch { }
  }, [items]);

  const cart = {
    items, ready: true, demo: true, ...cartSummary(items),
    add(book) {
      const quantity = items.find((item) => item.id === book.id)?.quantity ?? 0;
      setItems(changeLine(items, book, quantity + 1));
    },
    update(book, quantity) { setItems(changeLine(items, book, quantity)); },
    remove(bookId) { setItems(items.filter((item) => item.id !== bookId)); },
    clear() { setItems([]); },
  };

  return <CartContext.Provider value={cart}>{children}</CartContext.Provider>;
}

/*
 * Loads one customer's server cart for the lifetime of their current session.
 * A reload starts a fresh read and the obsolete result is ignored.
 * A shared operation lock prevents overlapping quantity mutations in the UI.
 * Stock decisions and totals always come back from the server.
 */
function LiveCartProvider({ token, children }) {
  const [snapshot, setSnapshot] = useState(emptyCart);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [revision, setRevision] = useState(0);
  const activeRequest = useRef(false);

  useEffect(() => {
    const abort = new AbortController();
    customerCart.read(token, abort.signal).then(
      (value) => {
        if (!abort.signal.aborted) { setSnapshot(toCart(value)); setLoading(false); }
      },
      (failure) => {
        if (!abort.signal.aborted) { setError(failure.message); setLoading(false); }
      },
    );
    return () => abort.abort();
  }, [token, revision]);

  async function change(action) {
    if (loading || activeRequest.current) throw new Error("Wait for the cart to finish loading.");
    activeRequest.current = true;
    setBusy(true);
    setError("");
    try {
      setSnapshot(toCart(await action()));
    } finally {
      activeRequest.current = false;
      setBusy(false);
    }
  }

  const cart = {
    ...snapshot, loading, busy, error, ready: true,
    retry() { setLoading(true); setError(""); setRevision((value) => value + 1); },
    add: (book) => change(() => customerCart.add(token, book.id)),
    update: (book, quantity) => change(() => customerCart.update(token, book.id, quantity)),
    remove: (id) => change(() => customerCart.remove(token, id)),
    clear: () => change(() => customerCart.clear(token)),
  };
  return <CartContext.Provider value={cart}>{children}</CartContext.Provider>;
}

function toCart(cart) {
  // Keep the UI model stable despite different source payloads in demo and live modes.
  return {
    items: cart.items.map((line) => ({
      id: line.productId, title: line.title, price: line.unitPrice, quantity: line.quantity,
    })),
    count: cart.itemCount, total: cart.total,
  };
}

export function CartProvider({ children }) {
  const session = useBookstoreSession();
  if (demoMode) return <DemoCartProvider>{children}</DemoCartProvider>;
  if (session?.user.role === "USER") {
    return <LiveCartProvider key={session.accessToken} token={session.accessToken}>{children}</LiveCartProvider>;
  }
  return <CartContext.Provider value={{ ...emptyCart, ready: false }}>{children}</CartContext.Provider>;
}

export function useCart() {
  return useContext(CartContext);
}
