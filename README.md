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
