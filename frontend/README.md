# Bookstore storefront

Use Node.js 22.12 or newer. From this directory, run `npm ci` and `npm run dev`. Run `npm test` for catalog tests and `npm run build` to generate the production bundle.

The storefront includes a home page, book search and category filtering, and individual book pages. The preview uses original sample records. The catalog adapter in `src/api/catalog.js` defines the three operations the screens need: list categories, list or search books, and load one book by ID. Once the catalog API is ready, connect the adapter and confirm field naming, price currency, pagination, and availability with Bharat.

## Cart and customer dashboard

The React demo uses browser storage and the sample inventory. Visitors can add books, change quantities, remove lines, clear the cart, and see the item count on the dashboard and navbar. The Spring Boot cart API persists a signed-in customer's lines; connecting those cart operations is a later frontend task.

## Authentication and profile

Set `VITE_API_BASE_URL` to the Spring Boot server origin when it is not `http://localhost:8080`. Registration and login use `/api/users/register` and `/api/users/login`; profile read and edit and password change use the corresponding authenticated `/api/users/profile` and `/api/users/password` endpoints. The login response token is sent as a bearer token on protected requests. The backend's `BOOKSTORE_FRONTEND_ORIGIN` must allow the Vite origin, which defaults to `http://localhost:5173`.
