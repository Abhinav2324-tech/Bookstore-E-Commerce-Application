# Bookstore storefront

Use Node.js 22.12 or newer. From this directory, run `npm ci` and `npm run dev`. Run `npm test` for request and fixture tests and `npm run build` for the production bundle.

The storefront uses the Spring API at `http://localhost:8080`. Set `VITE_BOOKSTORE_API_URL` if your backend runs at another URL. Keep Vite and the backend CORS origin aligned. The live catalog needs data in the backend books and categories tables. Set `VITE_BOOKSTORE_DEMO=true` before starting Vite for the earlier storefront and browser-cart demo. The live customer cart is separate from the demo cart.

## Account integration

The sign-in client owns the login flow. After calling `POST /api/users/login`, store its `{accessToken, user}` payload in `sessionStorage` under `bookstore.session` and dispatch `new Event("bookstore:session-change")` on `window`. On logout, remove the key and dispatch the same event. These pages use the bearer token for requests. Spring Security applies the current permissions.

To verify a protected page before the login UI is available, obtain the login response from your local Postman session, then set the session only in the browser tab where you run the local Vite app:

```js
sessionStorage.setItem("bookstore.session", JSON.stringify({
  accessToken: "<local accessToken>",
  user: { id: 1, role: "USER" }
}));
window.dispatchEvent(new Event("bookstore:session-change"));
```

Use the actual ID and role from the response. Customers can visit `/cart`, `/dashboard`, and `/orders`. Administrators can visit `/admin/catalog` and `/admin/reviews`.

## Admin catalog write contract

The admin catalog screen reads the available books and categories from the live API. Its write actions expect `POST /api/products` and `POST /api/categories`, then `PUT` and `DELETE` on the corresponding `/{id}` paths. Book payloads contain `title`, `author`, `isbn`, `price`, `stockQuantity`, `categoryId`, and `imageUrl`. Category writes send `{name}`. Until those backend endpoints are available, the screen reports any rejected write and keeps the existing data. Review moderation uses the available backend endpoints.
