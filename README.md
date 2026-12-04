# Bookstore E-Commerce Application

The bookstore uses a Spring Boot REST API and a React frontend.

## Run the backend

Install JDK 17 or later. From the repository root, run:

```powershell
cd backend
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

The health endpoint is `http://localhost:8080/actuator/health`. Local development uses an H2 database under `backend/data/`. To use MySQL, provide `BOOKSTORE_DB_URL`, `BOOKSTORE_DB_USER`, and `BOOKSTORE_DB_PASSWORD` and create the database first.
