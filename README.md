# Bookstore E-Commerce Application

The bookstore uses a Spring Boot REST API and a React frontend.

## Run the backend

Install JDK 17 or later. In PowerShell 7, run:

```powershell
cd backend
.\mvnw.cmd test
$env:BOOKSTORE_JWT_SECRET = [Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
.\mvnw.cmd spring-boot:run
```

Use a persistent, private signing key for a shared environment. Changing the key invalidates existing tokens. Local development uses an H2 database under `backend/data/`. To use MySQL, create a database and set `BOOKSTORE_DB_URL`, `BOOKSTORE_DB_USER`, and `BOOKSTORE_DB_PASSWORD`. Flyway applies the schema on startup.

The health endpoint is `GET /actuator/health`. The default frontend origin is `http://localhost:5173`. Set `BOOKSTORE_FRONTEND_ORIGIN` to use a different origin.

## Account API

| Request | JSON body | Result |
|---|---|---|
| `POST /api/users/register` | `name`, `email`, `password` | `201` with the public customer profile |
| `POST /api/users/login` | `email`, `password` | `200` with `accessToken`, `tokenType`, `expiresIn` in seconds, and `user` |
| `GET /api/users/profile` | None | `200` with the signed-in user's profile |
| `PUT /api/users/profile` | `name` | `200` with the updated profile |
| `PUT /api/users/password` | `currentPassword`, `newPassword` | `204` |

All profiles expose `id`, `name`, `email`, and `role`. Send `Authorization: Bearer <accessToken>` for protected requests. Registration always creates a `USER`. Admin provisioning is handled separately from customer registration. A password change affects subsequent logins. Existing tokens expire at the end of their 30-minute lifetime.

## Run the storefront

With the backend running, open a second terminal and run the following commands from the frontend folder.

```powershell
npm ci
npm run dev -- --host localhost --port 5173 --strictPort
```

Use Node.js 22.12 or later and open [Bookstore](http://localhost:5173). Flyway loads 51 original sample books in either the configured MySQL database or the default local H2 database. The live store uses these records for catalog searches, cart inventory, and checkout. Each seed title includes original artwork and an individual description. Existing catalog and customer data keep their record IDs.

## Catalog and cart API

Use a customer bearer token for `GET /api/cart`, `POST /api/cart/add`, `PUT /api/cart/update`, `DELETE /api/cart/remove/{productId}`, and `DELETE /api/cart/clear`. Add and update accept `productId` and `quantity`. Each successful operation returns the current `items`, `itemCount`, and `total`. Stock is checked on add and update. The quoted subtotal uses the stored line price.

## Wishlist and reviews

Wishlist routes use a customer token. Use `GET /api/wishlist`, `POST /api/wishlist/add/{productId}`, and `DELETE /api/wishlist/remove/{productId}`. Repeating a save leaves one entry per account and book.

Customers create reviews with `POST /api/feedback` using `productId`, `rating` (1–5), and `comment`. Only the author can edit through `PUT /api/feedback/{id}`. The author or an administrator can delete through `DELETE /api/feedback/{id}`. Administrators can list reviews through `GET /api/admin/feedback`.

The public routes `GET /api/feedback/product/{id}` and `GET /api/feedback/product/{id}/rating` return the reviews and the rating summary. Lists accept zero-based `page` and `size` (1–100). A book with no ratings returns `count: 0` and `average: null`. Customers can read and save their own star selection through GET and PUT `/api/feedback/product/{id}/my-rating`. The PUT body contains `rating` and preserves any existing written review.

## Demonstrate the live store

1. Start the backend and frontend. Open **Browse books** and search for **Ink and Tide**.
2. Open the book and cycle through the front cover, back cover, and preview. Read its description below the gallery.
3. Sign in with a customer account. Click a star to save the rating immediately. Add a written review if desired.
4. Add the book to your cart, select or add a delivery address, and verify the new order in **Account → Orders**.
