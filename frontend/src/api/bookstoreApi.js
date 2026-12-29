/*
 * Sends the bookstore requests used by Abhinav's storefront and account views.
 * Public catalog calls work without a session and protected calls add a bearer token.
 * The adapter preserves HTTP errors so each page can explain what happened.
 * Demo catalog reads stay available through the explicit Vite demo flag.
 */
import * as sample from "./catalog.js";

export const demoMode = import.meta.env?.VITE_BOOKSTORE_DEMO === "true";
const baseUrl = (import.meta.env?.VITE_API_URL || import.meta.env?.VITE_API_BASE_URL || "http://localhost:8080").replace(/\/$/, "");

export class ApiError extends Error {
  constructor(status, message) {
    super(message);
    this.status = status;
  }
}

export async function bookstoreRequest(path, { token, method = "GET", body, signal } = {}) {
  // Set JSON content type only for requests that actually contain a body.
  const headers = { Accept: "application/json" };
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers["Content-Type"] = "application/json";

  const response = await fetch(baseUrl + path, {
    method, headers, body: body === undefined ? undefined : JSON.stringify(body), signal,
  });
  // DELETE endpoints may legitimately return no content.
  if (response.status === 204) return null;
  const data = (response.headers.get("content-type") ?? "").includes("json") ? await response.json() : null;
  if (!response.ok) {
    throw new ApiError(response.status, data?.detail ?? data?.message ?? (
      response.status === 401 ? "Your session has expired. Sign in again."
        : response.status === 403 ? "Your account cannot perform this action."
          : `The bookstore API returned HTTP ${response.status}.`
    ));
  }
  return data;
}

const segment = (value) => encodeURIComponent(value);

export async function catalogPage({ query = "", category = "", page = 0, size = 20 } = {}) {
  // Keep fixture filtering available for the original offline storefront demo.
  if (demoMode) {
    const books = await sample.listBooks({ query, category });
    return { items: books.slice(page * size, (page + 1) * size), total: books.length, pages: Math.ceil(books.length / size) };
  }
  const params = new URLSearchParams({ page, size });
  if (query.trim()) params.set("q", query.trim());
  if (category) params.set("category", category);
  const result = await bookstoreRequest(`/api/products?${params}`);
  return { items: result.content.map(bookView), total: result.totalElements, pages: result.totalPages };
}

export async function catalogCategories() {
  if (demoMode) return (await sample.listCategories()).map((name) => ({ name }));
  return bookstoreRequest("/api/categories");
}

export async function catalogBook(id) {
  if (demoMode) return sample.getBook(id);
  try {
    return bookView(await bookstoreRequest(`/api/products/${segment(id)}`));
  } catch (error) {
    // Return a missing state for an absent book and preserve other failures.
    if (error.status === 404 || (error.status === 400 && !/^\d+$/.test(id))) return null;
    throw error;
  }
}

export function bookView(book) {
  // Keep IDs as strings so cart lines and URL parameters use the same representation.
  return {
    id: String(book.id), title: book.title, author: book.author, isbn: book.isbn, price: book.price,
    availableStock: book.stockQuantity, category: book.category?.name, categoryId: book.category?.id,
    imageUrl: safeImage(book.imageUrl), description: book.description,
    backImageUrl: safeImage(book.backImageUrl), previewImageUrl: safeImage(book.previewImageUrl),
  };
}

function safeImage(path) {
  if (!path) return null;
  // Published collection artwork is bundled with the frontend for both database engines.
  if (/^\/book-art\/[a-z0-9-]+\/(front|back|preview)\.webp$/.test(path)) return path;
  try {
    const url = new URL(path, baseUrl);
    return ["http:", "https:"].includes(url.protocol) ? url.href : null;
  } catch {
    return null;
  }
}

export const customerCart = {
  read: (token, signal) => bookstoreRequest("/api/cart", { token, signal }),
  add: (token, productId) => bookstoreRequest("/api/cart/add", { token, method: "POST", body: { productId, quantity: 1 } }),
  update: (token, productId, quantity) => bookstoreRequest("/api/cart/update", { token, method: "PUT", body: { productId, quantity } }),
  remove: (token, id) => bookstoreRequest(`/api/cart/remove/${segment(id)}`, { token, method: "DELETE" }),
  clear: (token) => bookstoreRequest("/api/cart/clear", { token, method: "DELETE" }),
};

export const customerOrders = {
  list: (token, page = 0) => bookstoreRequest(`/api/orders?page=${page}&size=12`, { token }),
  detail: (token, id) => bookstoreRequest(`/api/orders/${segment(id)}`, { token }),
  cancel: (token, id) => bookstoreRequest(`/api/orders/${segment(id)}/cancel`, { token, method: "POST" }),
};

export const customerWishlist = {
  list: (token) => bookstoreRequest("/api/wishlist", { token }),
  add: (token, productId) => bookstoreRequest(`/api/wishlist/add/${segment(productId)}`, { token, method: "POST" }),
  remove: (token, productId) => bookstoreRequest(`/api/wishlist/remove/${segment(productId)}`, { token, method: "DELETE" }),
};

export const customerFeedback = {
  list: (productId, page = 0, size = 20) => bookstoreRequest(
    `/api/feedback/product/${segment(productId)}?page=${page}&size=${size}`),
  rating: (productId) => bookstoreRequest(`/api/feedback/product/${segment(productId)}/rating`),
  own: async (token, productId) => {
    try {
      return await bookstoreRequest(`/api/feedback/product/${segment(productId)}/my-rating`, { token });
    } catch (error) {
      if (error.status === 404) return null;
      throw error;
    }
  },
  rate: (token, productId, rating) => bookstoreRequest(`/api/feedback/product/${segment(productId)}/my-rating`, {
    token, method: "PUT", body: { rating },
  }),
  create: (token, { productId, rating, comment }) => bookstoreRequest("/api/feedback", {
    token, method: "POST", body: { productId: String(productId), rating, comment },
  }),
  update: (token, id, { rating, comment }) => bookstoreRequest(`/api/feedback/${segment(id)}`, {
    token, method: "PUT", body: { rating, comment },
  }),
  remove: (token, id) => bookstoreRequest(`/api/feedback/${segment(id)}`, { token, method: "DELETE" }),
};

export const moderation = {
  list: (token, page = 0) => bookstoreRequest(`/api/admin/feedback?page=${page}&size=20`, { token }),
  remove: (token, id) => bookstoreRequest(`/api/feedback/${segment(id)}`, { token, method: "DELETE" }),
};

export const adminOperations = {
  dashboard: (token) => bookstoreRequest("/api/admin/dashboard", { token }),
  users: (token, { query = "", role = "", page = 0, size = 20 } = {}) => {
    const params = new URLSearchParams({ page, size });
    if (query.trim()) params.set("q", query.trim());
    if (role) params.set("role", role);
    return bookstoreRequest(`/api/admin/users?${params}`, { token });
  },
  changeUserRole: (token, id, role) => bookstoreRequest(`/api/admin/users/${segment(id)}/role`, {
    token, method: "PUT", body: { role },
  }),
  orders: (token, page = 0, size = 20) => bookstoreRequest(`/api/orders/all?page=${page}&size=${size}`, { token }),
  updateOrderStatus: (token, id, status) => bookstoreRequest(`/api/orders/${segment(id)}/status`, {
    token, method: "PUT", body: { status },
  }),
};

export function catalogWrite(token, type, method, id, body) {
  // The catalog owner's administrator endpoints will implement these HTTP operations.
  const root = type === "books" ? "/api/products" : "/api/categories";
  return bookstoreRequest(id == null ? root : `${root}/${segment(id)}`, { token, method, body });
}
