# Banking System

A student banking backend built with Spring Boot, Spring Security, JWT, Spring Data JPA, and MySQL. It exposes a REST API for customer registration, accounts, balance operations, transfers, admin top-ups, and transaction history. There is no web interface; use Swagger UI, Postman, or another HTTP client.

## What it does

- Registers and authenticates customers and admins with separate database tables.
- Issues a JWT after signup or login. Protected requests must send it as a Bearer token.
- Creates a SAVINGS account with a starting balance of **$1,000.00** when a customer signs up. Admins do not get customer accounts.
- Lets customers open more SAVINGS or CURRENT accounts. Additional accounts start at $0.00.
- Lets customers view their own accounts, deposit to and withdraw from them, and view a paged transaction history.
- Lets a customer transfer funds from an account they own to another account.
- Lets an administrator add funds to a customer's account through an admin-only endpoint.
- Rejects invalid or non-positive amounts and withdrawals or transfers that exceed the available balance.
- Records successful balance operations and transfers in the transaction history.

Deposits in this learning project directly increase the account balance. They are not connected to real cash, a card, or a payment service.

## Roles

| Role | What it can do |
| --- | --- |
| Customer (`USER`) | Use the account and transfer endpoints for customer banking. The customer can only view or debit their own accounts. |
| Administrator (`ADMIN`) | Sign up and log in separately, then add money to a customer's account. Admin accounts do not receive customer bank accounts. |

Admin signup requires the `X-Admin-Signup-Key` header. It is disabled when `ADMIN_SIGNUP_KEY` is empty.

## Project level

This is a **beginner-to-intermediate** project: the endpoints and data model are suitable for learning, while JWT roles, transaction rollback, row locking, and concurrent transfers go beyond basic CRUD. For a third-year student, it is a solid internship portfolio project once you can run it locally, demonstrate its flows, and explain how the transfer locking works.

Before presenting it, verify the build and test suite on your machine. The local configuration uses `spring.jpa.hibernate.ddl-auto=update` to keep data across restarts; a migration tool such as Flyway is a good next step for controlled schema changes. Useful additional tests include login/authorization and account ownership. This is an educational simulator; its deposits and admin top-ups change local database balances and do not move real money.

## Technology and project layout

- Java 25
- Spring Boot, Spring MVC, Spring Security, Spring Data JPA, Hibernate
- MySQL
- JWT authentication and BCrypt password hashing
- Swagger UI / OpenAPI

Code is grouped under `src/main/java/com/pranavjunare/Banking_System/`:

| Folder | Contents |
| --- | --- |
| `controller/` | HTTP endpoints |
| `service/` | Authentication and banking logic |
| `repo/` | Database queries |
| `entity/` | Database models |
| `dto/` | Request and response classes |
| `config/` | Security and API documentation setup |
| `security/` | JWT creation and validation |
| `exception/` | JSON error responses |

The main tables are `user_accounts`, `admin_accounts`, `accounts`, and `transactions`.

## Run locally

### Requirements

- JDK 25
- MySQL
- The database `mybank` created in MySQL

The current local defaults are MySQL user `root` and password `12345`. You can override the connection settings with `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.

Set a private admin signup key and a Base64-encoded JWT secret before using the app:

```powershell
$env:ADMIN_SIGNUP_KEY = "your-local-admin-signup-key"
$env:JWT_SECRET = "your-base64-encoded-secret-of-at-least-32-bytes"
```

Start the app from the project folder:

```powershell
.\mvnw.cmd spring-boot:run
```

**Database note:** `spring.jpa.hibernate.ddl-auto=update` preserves local data when the app restarts. For a production deployment, use explicit schema migrations instead of Hibernate auto-update.

## Try it with Swagger UI

After the server starts, open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html). Register or log in, copy the JWT from the response, click **Authorize**, and paste the token to try customer banking endpoints. Swagger adds the `Bearer` prefix automatically.

All protected requests use this header:

```text
Authorization: Bearer <JWT>
```

## API routes

### Authentication

| Method | Route | Use |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Register a customer (`/api/auth/signup` is an alias) |
| `POST` | `/api/auth/login` | Log in as a customer |
| `POST` | `/api/auth/admin/signup` | Register an admin using `X-Admin-Signup-Key` |
| `POST` | `/api/auth/admin/login` | Log in as an admin |

Customer signup body:

```json
{
  "name": "Asha Rao",
  "email": "asha@example.com",
  "password": "at-least-8-characters"
}
```

Login body:

```json
{
  "email": "asha@example.com",
  "password": "at-least-8-characters"
}
```

The response contains a JWT and the account identity. Customer signup also creates the initial $1,000 savings account. Use `role` in the response to see whether the authenticated account is `USER` or `ADMIN`.

### Customer accounts and transactions

| Method | Route | Use |
| --- | --- | --- |
| `POST` | `/api/accounts` | Open an additional account |
| `GET` | `/api/accounts` | List your accounts |
| `GET` | `/api/accounts/{id}` | View an account and balance |
| `POST` | `/api/accounts/{id}/deposit` | Deposit into your account |
| `POST` | `/api/accounts/{id}/withdraw` | Withdraw from your account |
| `POST` | `/api/transfers` | Transfer between accounts |
| `GET` | `/api/accounts/{id}/transactions?page=0&size=20` | View a paged account statement |

Open an additional account:

```json
{ "accountType": "SAVINGS" }
```

`accountType` accepts `SAVINGS` or `CURRENT`.

Deposit or withdraw:

```json
{ "amount": 25.00 }
```

Transfer:

```json
{
  "fromAccountId": 1,
  "toAccountId": 2,
  "amount": 25.00
}
```

### Admin top-up

`POST /api/admin/accounts/{id}/deposit` requires an admin JWT. It accepts the same body as a customer deposit, such as `{ "amount": 250.00 }`. It credits the selected account and records an `ADMIN_DEPOSIT` transaction with the admin email as the initiator.

Amounts use decimal money values with up to two decimal places. To send money to another customer, enter their account ID in the transfer form. The sender must own the source account; the destination may belong to another customer.

## How transfers are kept consistent

A deposit, withdrawal, admin top-up, or transfer updates the balance and writes a transaction entry in one database transaction. If a step fails, the change rolls back. Transactions are tagged `DEPOSIT`, `WITHDRAW`, `ADMIN_DEPOSIT`, or `TRANSFER`. Transfers lock both account rows in ascending account ID order. This helps prevent concurrent requests from spending the same funds and reduces lock-order deadlocks between transfers. The account also has a version field and a database rule that blocks negative balances.

## Tests

The test suite includes a concurrent-transfer check using an in-memory H2 database. Run it with:

```powershell
.\mvnw.cmd test
```

## Existing database migration

If you have data from the earlier single-table `app_users` version, Hibernate leaves that old table in place. Once the updated app has created the new tables, stop it and follow the steps in [`docs/migrate_legacy_app_users.sql`](docs/migrate_legacy_app_users.sql) to copy those users into the separated tables.

