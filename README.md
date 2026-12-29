# Bookstore E-Commerce Application

This project is an online bookstore built by two teammates as a full-stack Java project. Think of it as a bookshop you can visit from your browser. You can look through the shelves, search for a title or author, and open a book to flip through its front cover, back cover, and a preview page. Each book has its own description, and readers can share a star rating or a written review.

Create an account to save books to a wishlist, put them in your cart, and place an order using a saved delivery address. The store checks that enough copies are available, calculates the total, and adjusts the stock when you place an order. You can see your orders and their progress from your account. If you cancel an order while it is still pending, its copies become available again. A store administrator can manage books, prices and stock, organize categories, review customer activity, moderate reviews, and update orders as they move toward delivery.

Behind the scenes, the website asks the Java application to fetch books, verify a login, or save an order. The Java application checks the request and stores the result in a database, so your account, saved books, and orders are there next time you sign in. The project includes **51 original demo books** so you can try the full shopping flow as soon as you start it.

**The runnable project is on [`develop`](https://github.com/Abhinav2324-tech/Bookstore-E-Commerce-Application/tree/develop).** This README is the entry point on `main`. The team integrates backend work on `feature/backend` and frontend work on `feature/frontend`, then brings them together on `develop` for testing.

## Live backend

The Spring Boot backend is deployed on Render.

- **API base URL** — [https://bookstore-backend-8su6.onrender.com](https://bookstore-backend-8su6.onrender.com)
- **Health check** — [GET /actuator/health](https://bookstore-backend-8su6.onrender.com/actuator/health)
- **Public catalog** — [GET /api/categories](https://bookstore-backend-8su6.onrender.com/api/categories)

For Postman, set `baseUrl` to the hosted API base URL. The free Render instance can take time to wake after inactivity, and the hosted H2 demo database can reset when the instance restarts or redeploys.

You need **Git**, **JDK 17 or newer**, and **Node.js 22.12 or newer** with npm. The following commands use **PowerShell 7 on Windows**. The backend includes a Maven wrapper, and the default H2 database runs inside the Java application.

Start the backend from a fresh checkout.

```powershell
git clone --branch develop https://github.com/Abhinav2324-tech/Bookstore-E-Commerce-Application.git
cd Bookstore-E-Commerce-Application/backend
$env:BOOKSTORE_JWT_SECRET = [Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
.\mvnw.cmd spring-boot:run
```

If you already cloned the repo, run `git switch develop` and `git pull --ff-only` from its root. IntelliJ users can import the Maven project and run `com.bridgelabz.bookstore.BookstoreApplication`. Set the same environment variables in the IntelliJ run configuration when launching from the IDE. Keep the JWT signing key private and reuse it between restarts if you want existing tokens to stay valid until their normal expiry.

With the backend running, open a second terminal at the repository root and start React.

```powershell
cd frontend
npm ci
npm run dev -- --host localhost --port 5173 --strictPort
```

Open the [storefront](http://localhost:5173) in your browser. The [backend health check](http://localhost:8080/actuator/health) should return `{"status":"UP"}`. The browser uses port **5173** for the website, and React and Postman use port **8080** for the API. If you move the backend, set `VITE_API_BASE_URL` to its new URL and restart Vite. If you move the frontend, set `BOOKSTORE_FRONTEND_ORIGIN` to its exact new origin and restart Spring Boot.

**H2 is the quickest way to run the demo.** When you start the backend from its directory, H2 saves data under `backend/data/`. For MySQL, create a `bookstore` database and a dedicated app account with permissions on that database. Use an administrative MySQL connection in DBeaver or the MySQL command-line client to run the following, replacing the placeholder password.

```sql
CREATE DATABASE IF NOT EXISTS bookstore CHARACTER SET utf8mb4;
CREATE USER 'bookstore_app'@'localhost' IDENTIFIED BY 'your-local-password';
GRANT ALL PRIVILEGES ON bookstore.* TO 'bookstore_app'@'localhost';
```

Set these values in the same PowerShell session as the backend command, or in IntelliJ before starting the backend.

```powershell
$env:BOOKSTORE_DB_URL = 'jdbc:mysql://localhost:3306/bookstore'
$env:BOOKSTORE_DB_USER = 'bookstore_app'
$env:BOOKSTORE_DB_PASSWORD = Read-Host 'MySQL application password' -MaskInput
```

Flyway creates the required tables and loads the starter catalog on first startup. It tracks changes in `flyway_schema_history` and applies later migrations in order. In DBeaver, run `SHOW TABLES FROM bookstore;` to confirm the MySQL schema exists. A fresh MySQL database gets its own demo catalog. To carry over existing H2 accounts or orders, transfer that data separately.

Registration creates a customer account. To try the admin screens with a **local demo database**, register a separate demo user through the app. Then use an authorized database connection to grant that specific account the admin role, sign in again, and open the [admin dashboard](http://localhost:5173/admin/dashboard).

```sql
UPDATE users SET role = 'ADMIN' WHERE email = 'admin-demo@example.com';
```

Use the email you registered for the demo administrator. The **Admin** menu gives access to the dashboard, catalog, users, orders, and review moderation.

**Use the API table below when testing with Postman.** Set `baseUrl` to `http://localhost:8080`. Send JSON bodies with `Content-Type: application/json`. Call the login endpoint, copy the returned `accessToken`, and send it as `Authorization: Bearer <accessToken>` on protected requests. In Postman you can save it in a `token` environment variable and choose **Bearer Token** with `{{token}}`. Public routes work without a token.

| Method and endpoint | Access | Purpose and request inputs |
| --- | --- | --- |
| `GET /actuator/health` | Public | Check whether the Java application is up. |
| `POST /api/users/register` | Public | Create a customer using `name`, `email`, and `password`. |
| `POST /api/users/login` | Public | Sign in with `email` and `password` to receive an access token. |
| `GET /api/users/profile` · `PUT /api/users/profile` | Signed in | Read your profile or update its `name`. |
| `PUT /api/users/password` | Signed in | Change your password with `currentPassword` and `newPassword`. |
| `GET /api/products` | Public | List books. Accepts `q`, `category`, `minPrice`, `maxPrice`, `page`, and `size`. |
| `GET /api/products/{id}` · `GET /api/categories` | Public | Load book details, stock, and gallery images, or list the categories. |
| `GET /api/cart` | Customer | Read cart lines, total quantity, and subtotal. |
| `POST /api/cart/add` · `PUT /api/cart/update` | Customer | Add or replace a quantity using `productId` as a string and `quantity` as an integer. |
| `DELETE /api/cart/remove/{productId}` · `DELETE /api/cart/clear` | Customer | Remove one book or clear the cart. |
| `GET /api/customers/details` · `PUT /api/customers/details` | Customer | Read or update `name`, `phoneNumber`, and `deliveryPreference`. |
| `GET /api/customers/addresses` · `POST /api/customers/addresses` | Customer | List or add delivery addresses. |
| `PUT /api/customers/addresses/{id}` · `DELETE /api/customers/addresses/{id}` | Customer | Edit or remove a saved address. |
| `PUT /api/customers/addresses/{id}/default` | Customer | Make a saved address the default. |
| `POST /api/orders` | Customer | Place an order from the current cart. Send `addressId` to choose a saved address, or use the saved default. |
| `GET /api/orders` · `GET /api/orders/{id}` | Customer | Read your order history or the details of one order. |
| `POST /api/orders/{id}/cancel` | Customer | Cancel your pending order and return its copies to stock. |
| `GET /api/wishlist` | Customer | List saved books. |
| `POST /api/wishlist/add/{productId}` · `DELETE /api/wishlist/remove/{productId}` | Customer | Save or remove a book. |
| `GET /api/feedback/product/{id}` · `GET /api/feedback/product/{id}/rating` | Public | Read written reviews or the average rating and number of ratings. |
| `GET /api/feedback/product/{id}/my-rating` · `PUT /api/feedback/product/{id}/my-rating` | Customer | Read your saved rating or set it with `rating` from 1 to 5. |
| `POST /api/feedback` · `PUT /api/feedback/{id}` | Customer | Create or edit your review. Send `rating` and `comment`, plus `productId` for creation. |
| `DELETE /api/feedback/{id}` | Author or admin | Delete your own review or moderate it as an admin. |
| `GET /api/admin/dashboard` · `GET /api/admin/users` | Admin | View store metrics or search and filter customers and admins. |
| `PUT /api/admin/users/{id}/role` | Admin | Set `role` to `USER` or `ADMIN`. |
| `POST /api/products` · `PUT /api/products/{id}` · `DELETE /api/products/{id}` | Admin | Create, edit, or remove book records and manage stock and editorial content. |
| `POST /api/categories` · `PUT /api/categories/{id}` · `DELETE /api/categories/{id}` | Admin | Create, rename, or remove a category using its `name` for writes. |
| `GET /api/orders/all` · `PUT /api/orders/{id}/status` | Admin | List customer orders or update the fulfillment `status`. |
| `GET /api/admin/feedback` | Admin | List feedback for moderation. |

Catalog searches and other paged endpoints start at `page=0`. For checkout, get the book ID from `GET /api/products`, send it as `productId` when adding to the cart, and use the ID from a saved address when placing an order. Ordinary fulfillment moves from `PENDING` to `PROCESSING`, `SHIPPED`, and `DELIVERED`. The API returns `401` for missing or invalid authentication, `403` for insufficient permissions, and `409` for conflicts such as exceeding available stock.

The code on `develop` uses **Spring Boot**, **Spring Security with JWT**, and **JPA and JDBC** for the Java API and persistence. **React**, **React Router**, and **Vite** run the storefront and admin pages. Backend source and tests follow matching packages in `backend/src/main/java` and `backend/src/test/java`. Flyway migrations are under `backend/src/main/resources/db/migration`, and the React application and tests live under `frontend/src` and `frontend/tests`.

Run the backend tests with `.\mvnw.cmd test` from `backend`. Run `npm test` and `npm run build` from `frontend` after `npm ci`. The integrated branch passed **61 backend tests**, **31 frontend tests**, and the React production build. Browser testing against MySQL also covered account setup, browsing, checkout, stock restoration after cancellation, and admin fulfillment and moderation.

For a short demo, search for **Ink and Tide**, open its gallery, sign in, rate the book, and add two copies to your cart. The seeded price is **₹549** per copy, so the subtotal is **₹1,098**. Save a delivery address, place the order, and open **Account → Orders** to see the result.
