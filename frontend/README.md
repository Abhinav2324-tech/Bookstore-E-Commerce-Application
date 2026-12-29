# Bookstore storefront

Use Node.js 22.12 or newer. From this directory, run `npm ci` and `npm run dev`. Use `npm test` for request and fixture tests and `npm run build` for the production bundle.

The frontend calls the Spring Boot server at `http://localhost:8080` locally. For deployment, set the frontend build environment variable `VITE_API_URL` to the backend's full Render URL (for example, `https://your-backend.onrender.com`). `VITE_API_BASE_URL` is also accepted for compatibility. Set `BOOKSTORE_FRONTEND_ORIGIN` on the backend to the deployed frontend's exact origin so browser requests pass CORS checks.

## Deploy on Render

The repository's `render.yaml` defines a Render Static Site using this directory, `npm ci`, `npm run build`, and `dist`. Set `VITE_API_URL` to the actual backend URL in the Static Site's environment settings before deploying. The blueprint leaves that value for you to provide because the backend hostname is specific to your Render service. The rewrite rule serves the SPA entry point for nested routes.

## Storefront and customer account

Browse book pages backed by the current catalog. The live catalog needs data in the backend books and categories tables. Registration, login, profile editing, password changes, and sign-out use the shared authentication provider. The React cart sends the logged-in customer's bearer token to update saved SQL cart lines. Customers can open their order history from the navbar, view order details, and cancel a pending order.

Set `VITE_BOOKSTORE_DEMO=true` before starting Vite to keep using the original sample catalog and browser cart offline. That demo cart is separate from the SQL-backed cart.

## Admin catalog and moderation

Administrators can open `/admin/catalog` to browse the existing catalog and prepare book and category changes. Admin review moderation at `/admin/reviews` uses the available review APIs.

The catalog write actions expect `POST /api/products` and `POST /api/categories`, then `PUT` and `DELETE` on the corresponding `/{id}` paths. Book payloads contain `title`, `author`, `isbn`, `price`, `stockQuantity`, `categoryId`, and `imageUrl`. Category writes send `{name}`. Until those backend endpoints are available, the screen reports rejected writes and keeps the existing data.
