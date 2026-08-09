# TradeAlert – Stock Price Alert System

TradeAlert is a high-performance, fintech-oriented stock price monitoring backend service built with **Spring Boot 3**, **Spring Security (JWT)**, **Spring Data JPA**, and **MySQL**. It allows users to set real-time stock price thresholds (`ABOVE`, `BELOW`, `PCT_CHANGE`) and automatically dispatches notifications when conditions are breached.

---

## 🚀 Key Features

- 🔐 **JWT Authentication & Role-Based Security**: User registration, login, and authorization (`USER` vs `ADMIN` roles).
- 📈 **Stock Ticker Tracking**: Dynamic ticker search, price history indexing (`idx_symbol`), and caching.
- ⚡ **Core Alert Engine**: Low-latency threshold evaluator supporting `ABOVE`, `BELOW`, and percentage change conditions (`PCT_CHANGE`).
- ⏱️ **Scheduled Price Polling**: Automated polling cycle using Spring `@Scheduled` to fetch live prices and evaluate active alerts.
- 📩 **Multi-Channel Dispatch & Log**: Automated notification dispatch (Email/JavaMail) and persistence in DB.
- 🛡️ **Sub-10ms Query Optimization**: Compound index on `(ticker_id, threshold)` for fast trigger evaluations.

---

## 🛠️ Technology Stack

- **Framework**: Spring Boot 3.2.5
- **Java Version**: Java 21
- **Security**: Spring Security, JJWT (JWT)
- **Database**: MySQL / H2 In-Memory (Dev & Test)
- **ORM**: JPA / Hibernate
- **Build Tool**: Maven
- **Testing**: JUnit 5, Mockito, Spring Security Test

---

## 📐 Architecture Overview

```
┌─────────────────────────────────────────────────────┐
│                   Client (REST)                      │
└──────────────────────┬──────────────────────────────┘
                       │ HTTP Requests (JWT Protected)
┌──────────────────────▼──────────────────────────────┐
│              Spring Boot Application                 │
│                                                      │
│  ┌─────────────┐   ┌──────────────┐  ┌───────────┐  │
│  │ Auth Layer  │   │ Alert Engine │  │ Price     │  │
│  │ (JWT + RBAC)│   │ (Evaluator)  │  │ Fetch     │  │
│  └─────────────┘   └──────┬───────┘  └─────┬─────┘  │
│                           │                │         │
│  ┌────────────────────────▼────────────────▼──────┐  │
│  │           MySQL Database (JPA/Hibernate)        │  │
│  │  Tables: users, alerts, tickers, notifications  │  │
│  └────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────┘
                       │
             ┌──────────▼──────────┐
             │  Notification Layer  │
             │  (Email / In-App)   │
             └──────────────────────┘
```

---

## 📡 REST API Documentation

### Auth
- `POST /api/auth/register` – Register new user
- `POST /api/auth/login` – Authenticate user and receive JWT Bearer token

### Alerts (USER Authorized)
- `POST /api/alerts` – Create new price alert
- `GET /api/alerts` – Get all active/paused alerts for authenticated user
- `GET /api/alerts/{id}` – Get detailed alert info
- `PATCH /api/alerts/{id}/pause` – Toggle PAUSED / ACTIVE status
- `DELETE /api/alerts/{id}` – Soft-delete an alert

### Tickers & Notifications
- `GET /api/tickers` – List all tracked stock tickers
- `GET /api/tickers/{symbol}` – Search or track single symbol
- `GET /api/notifications` – View notification delivery logs for user

### Admin (ADMIN Role Only)
- `GET /api/admin/alerts` – System-wide view of all alerts across all users
- `GET /api/admin/users` – User management list

---

## 🧪 Testing Coverage

The codebase includes **16 JUnit 5 / Mockito unit tests** covering:
- `AlertEvaluationEngineTest`: Condition evaluation (`ABOVE`, `BELOW`, `PCT_CHANGE`), null safety, exact price edge cases.
- `PriceFetchServiceTest`: Fetch validation, cache hit deduplication, rate limit retry logic.
- `AlertRepositoryTest`: JPA queries, indexed threshold triggers, soft-delete filtering.
- `AuthServiceTest`: User registration, duplicate email rejection, invalid login exception.

To run the test suite:
```bash
mvn test
```

---

## 📦 Running the Service

```bash
mvn spring-boot:run
```
By default, the application runs on `http://localhost:8080` with H2 console accessible at `http://localhost:8080/h2-console`.
