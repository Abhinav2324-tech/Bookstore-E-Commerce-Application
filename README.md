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

## Demo catalog and cart API

Set `SPRING_PROFILES_ACTIVE=demo` before starting the backend to enable sample books. This is only for local development. Live data will come from a `CatalogLookup` adapter.

Use a customer bearer token for `GET /api/cart`, `POST /api/cart/add`, `PUT /api/cart/update`, `DELETE /api/cart/remove/{productId}`, and `DELETE /api/cart/clear`. Add and update accept `productId` and `quantity`. Each successful operation returns the current `items`, `itemCount`, and `total`. Stock is checked on add and update. The quoted subtotal uses the stored line price.

## Wishlist and reviews

Wishlist routes use a customer token. Use `GET /api/wishlist`, `POST /api/wishlist/add/{productId}`, and `DELETE /api/wishlist/remove/{productId}`. Repeating a save leaves one entry per account and book.

Customers create reviews with `POST /api/feedback` using `productId`, `rating` (1–5), and `comment`. Only the author can edit through `PUT /api/feedback/{id}`. The author or an administrator can delete through `DELETE /api/feedback/{id}`. Administrators can list reviews through `GET /api/admin/feedback`.

The public routes `GET /api/feedback/product/{id}` and `GET /api/feedback/product/{id}/rating` return the reviews and the rating summary. Lists accept zero-based `page` and `size` (1–100). A book with no reviews returns `count: 0` and `average: null`.

## Demonstrate the first four steps

1. Start this backend branch with the `demo` profile and a local JWT signing key. Register and log in with the account API, then call the protected profile endpoint using the returned token.
2. On the frontend branch, browse the sample catalog, filter by category, and open **Ink and Tide**.
3. Add the book to the React cart, change the quantity, and check the subtotal and navbar count. The React demo saves to browser storage. To show the backend's persisted cart, use the customer token to add `{"productId":"ink-and-tide","quantity":2}` through the cart API.
4. Save `ink-and-tide` twice and show that the wishlist contains one entry. Submit a review and open the public rating endpoint. Try editing the review with a different customer's token to demonstrate owner checks.

Bharat's catalog adapter will supply live titles, prices, and stock. His account UI will supply the bearer token to the React cart. His wishlist and review screens will call the APIs above.
