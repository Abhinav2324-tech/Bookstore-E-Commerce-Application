# Bookstore storefront

Use Node.js 22.12 or newer. From this directory, run `npm ci` and `npm run dev`. Run `npm test` for catalog tests and `npm run build` to generate the production bundle.

The storefront includes a home page, book search and category filtering, and individual book pages. The preview uses original sample records. The catalog adapter in `src/api/catalog.js` defines the three operations the screens need: list categories, list or search books, and load one book by ID. Once the catalog API is ready, connect the adapter and confirm field naming, price currency, pagination, and availability with Bharat.
