# Inventory Management API

A Spring Boot REST API for managing inventory products. It provides PostgreSQL-backed product CRUD operations and stateless JWT authentication with `USER` and `ADMIN` roles.

## Features

- Create, list, retrieve, update, and delete products.
- Store products and users in PostgreSQL through Spring Data JPA/Hibernate.
- Register users with validation and BCrypt-hashed passwords.
- Log in with a username or email and receive a signed JWT.
- Protect every product endpoint with `Authorization: Bearer <token>`.
- Allow both `USER` and `ADMIN` to access current product operations.
- Return JSON errors for invalid input, duplicate users, invalid credentials, missing/invalid/expired JWTs, and forbidden requests.
- Use the product ID from the URL during updates, preventing a request-body ID from updating the wrong product.
- Include automated tests for application startup, JWT validity/expiry, and product-update behavior.

## Technology

- Java 21
- Spring Boot 4.1.1
- Spring MVC, Spring Data JPA, Spring Security, Bean Validation
- PostgreSQL
- JWT with JJWT
- Lombok
- Maven

## Prerequisites

- Java 21 or later
- PostgreSQL running locally
- A PostgreSQL database named `testdb`, unless `DB_URL` points elsewhere
- Maven Wrapper (included)

## Configuration

The repository contains no passwords or JWT secrets. Configure these user/system environment variables before starting the application:

| Variable | Required | Example / purpose |
| --- | --- | --- |
| `DB_URL` | No | Defaults to `jdbc:postgresql://localhost:5432/testdb` |
| `DB_USERNAME` | Yes | PostgreSQL username |
| `DB_PASSWORD` | Yes | PostgreSQL password |
| `JWT_SECRET` | Yes | Base64-encoded secret representing at least 32 random bytes |
| `JWT_EXPIRATION_MS` | No | Token lifetime in milliseconds; defaults to `3600000` (one hour) |

Generate a temporary JWT secret in PowerShell:

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
```

To persist variables for future Windows sessions, add them through **Edit environment variables for your account**, then restart IntelliJ IDEA or open a new terminal.

The application uses `spring.jpa.hibernate.ddl-auto=update`. Hibernate creates the `users` table when needed and preserves existing product records.

## Run the application

From the folder containing `pom.xml`:

```powershell
.\mvnw.cmd spring-boot:run
```

The API runs on `http://localhost:8080` by default.

## Data model

### Product

| Field | Type |
| --- | --- |
| `id` | generated integer ID |
| `name` | string |
| `price` | integer |
| `description` | string |
| `quantity` | integer |

### User

| Field | Notes |
| --- | --- |
| `id` | generated long ID |
| `username` | unique |
| `email` | unique |
| `password` | BCrypt hash; never returned by the API |
| `role` | `USER` or `ADMIN` |
| `createdAt` | creation timestamp |

## API

### Authentication

These two endpoints are public.

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Register a new `USER` account |
| `POST` | `/api/auth/login` | Authenticate with username/email and password |

#### Register

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
  "username": "ayush",
  "email": "ayush@example.com",
  "password": "secure-password"
}
```

The username must contain 3–50 characters, the email must be valid, and the password must contain 8–72 characters. Registration always assigns the `USER` role; clients cannot self-assign `ADMIN`.

#### Login

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "usernameOrEmail": "ayush@example.com",
  "password": "secure-password"
}
```

Successful login returns a Bearer token and safe user data:

```json
{
  "token": "<jwt>",
  "tokenType": "Bearer",
  "user": {
    "id": 1,
    "username": "ayush",
    "email": "ayush@example.com",
    "role": "USER",
    "createdAt": "2026-12-01T12:00:00Z"
  }
}
```

### Products

All product endpoints require a valid JWT. Include this request header:

```http
Authorization: Bearer <token>
```

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/products` | Return all products |
| `GET` | `/api/products/{prodId}` | Return one product or `404` |
| `POST` | `/api/products` | Create a product |
| `PUT` | `/api/products/{prodId}` | Update an existing product; the URL ID is authoritative |
| `DELETE` | `/api/product/{prodId}` | Delete one product |

Use this JSON body for create or update requests:

```json
{
  "name": "Keyboard",
  "price": 4500,
  "description": "Mechanical keyboard",
  "quantity": 10
}
```

The product API retains its current response messages, such as `"Product Created Successfully"`, `"Updated Successfully"`, and `"Product Deleted Successfully"`.

## Security flow

1. A user registers and the password is BCrypt-hashed before persistence.
2. On login, Spring Security verifies the password and issues a signed JWT.
3. The JWT includes the user ID, username, role, issued-at time, and expiry.
4. `JwtAuthenticationFilter` verifies the Bearer token on incoming requests.
5. The authenticated user is loaded from the database and their role is placed in the security context.
6. Product routes permit `USER` and `ADMIN` roles.

Spring Security represents roles as `ROLE_USER` and `ROLE_ADMIN`. Therefore, `hasRole("ADMIN")` checks the `ROLE_ADMIN` authority.

There are no admin-only endpoints yet. For local development, an already registered user can be promoted manually:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'ayush';
```

## Error responses

Security and authentication errors use JSON containing a timestamp, status, error, message, and request path.

| Situation | Status |
| --- | --- |
| Invalid registration or login input | `400 Bad Request` |
| Duplicate username or email | `409 Conflict` |
| Invalid username/email or password | `401 Unauthorized` |
| Missing, invalid, expired, or deleted-user JWT | `401 Unauthorized` |
| Authenticated user without a permitted role | `403 Forbidden` |
| Requested product does not exist | `404 Not Found` for get/delete |

## Project structure

```text
src/main/java/com/ayush/myApp
├── config/       # Spring Security configuration
├── controller/   # Auth and product REST endpoints
├── dto/          # Authentication request/response/error objects
├── exception/    # Global authentication/validation error handling
├── model/        # Product, User, and Role entities
├── repository/   # Spring Data JPA repositories
├── security/     # JWT, filter, UserDetails, and JSON security errors
└── service/      # Product and user business logic
```

## Tests

Run all tests with the database environment variables configured:

```powershell
.\mvnw.cmd test
```

The current suite verifies:

- Spring Boot application-context startup and PostgreSQL connectivity.
- Valid JWT generation and validation.
- Expired JWT rejection.
- Product updates use the URL ID instead of an ID sent in the request body.
- Product updates do not save a product that does not exist.

## Notes and current scope

- This is a backend-only project; it does not include a frontend.
- Product routes currently accept the `Product` entity directly and do not yet have product-specific validation DTOs.
- The API does not yet include categories, suppliers, stock-movement history, pagination, search, password reset, refresh tokens, or admin-only operations.
- `ddl-auto=update` is convenient for learning/local development. Use database migrations such as Flyway or Liquibase before deploying to production.
