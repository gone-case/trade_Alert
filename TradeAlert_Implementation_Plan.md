
# TradeAlert – Stock Price Alert System
### Full Implementation Plan & Feature Specification
> **For:** Agent handoff | **Owner:** Tejasvini Parne | **Repo:** github.com/gone-case/trade-alert

---

## 1. Project Overview

TradeAlert is a fintech-oriented stock price monitoring backend service built with Spring Boot. It allows users to define price thresholds on stock tickers and receive automated alerts when those thresholds are breached. The system mirrors event-driven alert infrastructure used in real trading platforms.

**Core value proposition:** A user sets a condition (e.g. "alert me when AAPL drops below $170") and the system continuously polls live price data, evaluates the condition, and dispatches a notification — reliably, at low latency, with full test coverage on core logic.

---

## 2. Tech Stack

| Layer | Technology |
|---|---|
| Language | Java |
| Framework | Spring Boot |
| API style | REST APIs |
| Database | MySQL |
| ORM | JPA / Hibernate |
| Auth | JWT (JSON Web Tokens) + Role-Based Access Control |
| Testing | JUnit 5 + Mockito |
| Build tool | Maven (standard for Spring Boot) |

---

## 3. Architecture

```
┌─────────────────────────────────────────────────────┐
│                   Client (REST)                      │
└──────────────────────┬──────────────────────────────┘
                       │ HTTP Requests (JWT protected)
┌──────────────────────▼──────────────────────────────┐
│              Spring Boot Application                 │
│                                                      │
│  ┌─────────────┐   ┌──────────────┐  ┌───────────┐  │
│  │ Auth Layer  │   │ Alert Engine │  │ Price     │  │
│  │ (JWT + RBAC)│   │ (Threshold   │  │ Fetch     │  │
│  └─────────────┘   │  Evaluator)  │  │ Service   │  │
│                    └──────┬───────┘  └─────┬─────┘  │
│                           │                │         │
│  ┌────────────────────────▼────────────────▼──────┐  │
│  │           MySQL Database (JPA/Hibernate)        │  │
│  │  Tables: users, alerts, tickers, notifications  │  │
│  └────────────────────────────────────────────────┘  │
└──────────────────────────────────────────────────────┘
                       │
            ┌──────────▼──────────┐
            │  Notification Layer  │
            │  (Email / SMS / Push)│
            └──────────────────────┘
```

---

## 4. Features

### 4.1 Core Features (Must Build)

#### User Authentication & Authorization
- User registration and login via REST endpoints
- JWT token generation on login; token validation middleware on all protected routes
- Role-based access control: `USER` role (create/manage own alerts) and `ADMIN` role (view all alerts, manage users)
- Password hashing (BCrypt)

#### Stock Ticker Management
- Users can search/add ticker symbols (e.g. AAPL, TSLA, NIFTY50)
- Each ticker stores: symbol, last known price, last updated timestamp
- Indexed on `ticker_symbol` for sub-10ms lookup on large datasets

#### Alert Engine (Core)
- Users define alert conditions:
  - **Price drops below** a threshold
  - **Price rises above** a threshold
  - **Percentage change** within a time window
- Alert states: `ACTIVE`, `TRIGGERED`, `PAUSED`, `DELETED`
- Threshold evaluator runs on a scheduled poll cycle (configurable interval, e.g. every 60 seconds)
- On trigger: alert status updated → notification dispatched → alert optionally deactivated (one-time) or kept active (recurring)

#### Price Fetch Service
- Polls live stock price data from an external API (e.g. Alpha Vantage, Yahoo Finance, or a mock provider for dev)
- Handles API rate limits gracefully with retry logic and backoff
- Caches last known price per ticker to avoid redundant API calls within the same poll cycle

#### Notification Dispatch
- On alert trigger, dispatches notification via:
  - Email (JavaMail / SMTP)
  - (Optional) SMS via Twilio
  - (Optional) In-app notification stored in DB for UI polling
- Notification log stored in DB with: user_id, alert_id, triggered_at, channel, delivery_status

### 4.2 Secondary Features (Nice to Have)
- Alert history view per user (paginated)
- Dashboard endpoint returning active alert count, triggered count, ticker watchlist
- Rate limiting per user (max N alerts per account)
- Bulk alert creation via CSV upload

---

## 5. Database Schema

### `users`
```sql
CREATE TABLE users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50) UNIQUE NOT NULL,
    email       VARCHAR(100) UNIQUE NOT NULL,
    password    VARCHAR(255) NOT NULL,         -- BCrypt hash
    role        ENUM('USER', 'ADMIN') DEFAULT 'USER',
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### `tickers`
```sql
CREATE TABLE tickers (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    symbol          VARCHAR(20) UNIQUE NOT NULL,   -- e.g. 'AAPL'
    last_price      DECIMAL(12, 4),
    last_updated_at TIMESTAMP,
    INDEX idx_symbol (symbol)                      -- for sub-10ms lookup
);
```

### `alerts`
```sql
CREATE TABLE alerts (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    ticker_id       BIGINT NOT NULL,
    condition_type  ENUM('ABOVE', 'BELOW', 'PCT_CHANGE') NOT NULL,
    threshold       DECIMAL(12, 4) NOT NULL,
    status          ENUM('ACTIVE', 'TRIGGERED', 'PAUSED', 'DELETED') DEFAULT 'ACTIVE',
    one_time        BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    triggered_at    TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (ticker_id) REFERENCES tickers(id),
    INDEX idx_ticker_threshold (ticker_id, threshold)   -- for alert evaluation queries
);
```

### `notifications`
```sql
CREATE TABLE notifications (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    alert_id        BIGINT NOT NULL,
    user_id         BIGINT NOT NULL,
    channel         ENUM('EMAIL', 'SMS', 'IN_APP') NOT NULL,
    status          ENUM('SENT', 'FAILED', 'PENDING') DEFAULT 'PENDING',
    sent_at         TIMESTAMP,
    FOREIGN KEY (alert_id) REFERENCES alerts(id),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

---

## 6. REST API Endpoints

### Auth
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/api/auth/register` | Register new user | Public |
| POST | `/api/auth/login` | Login, returns JWT | Public |

### Alerts
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| POST | `/api/alerts` | Create new alert | USER |
| GET | `/api/alerts` | Get all alerts for current user | USER |
| GET | `/api/alerts/{id}` | Get alert by ID | USER |
| PATCH | `/api/alerts/{id}/pause` | Pause an alert | USER |
| DELETE | `/api/alerts/{id}` | Soft-delete an alert | USER |

### Tickers
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| GET | `/api/tickers/{symbol}` | Get ticker info + last price | USER |
| GET | `/api/tickers` | List all tracked tickers | USER |

### Notifications
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| GET | `/api/notifications` | Get notification history for user | USER |

### Admin
| Method | Endpoint | Description | Auth |
|---|---|---|---|
| GET | `/api/admin/alerts` | View all alerts (all users) | ADMIN |
| GET | `/api/admin/users` | View all users | ADMIN |

---

## 7. Key Implementation Components

### 7.1 JWT Auth Filter (Spring Security)
- Intercept every request
- Extract Bearer token from `Authorization` header
- Validate signature + expiry
- Load user details and set `SecurityContext`

### 7.2 Scheduled Alert Evaluation (Spring `@Scheduled`)
```java
@Scheduled(fixedRateString = "${alert.poll.interval.ms:60000}")
public void evaluateAlerts() {
    List<Alert> activeAlerts = alertRepository.findByStatus(AlertStatus.ACTIVE);
    for (Alert alert : activeAlerts) {
        BigDecimal currentPrice = priceFetchService.getPrice(alert.getTicker().getSymbol());
        if (alertEngine.evaluate(alert, currentPrice)) {
            alert.setStatus(AlertStatus.TRIGGERED);
            alert.setTriggeredAt(LocalDateTime.now());
            alertRepository.save(alert);
            notificationService.dispatch(alert, currentPrice);
        }
    }
}
```

### 7.3 Alert Evaluation Logic
```java
public boolean evaluate(Alert alert, BigDecimal currentPrice) {
    return switch (alert.getConditionType()) {
        case ABOVE -> currentPrice.compareTo(alert.getThreshold()) > 0;
        case BELOW -> currentPrice.compareTo(alert.getThreshold()) < 0;
        case PCT_CHANGE -> isPctChangeBreached(alert, currentPrice);
    };
}
```

### 7.4 Price Fetch Service
- HTTP client (RestTemplate or WebClient) calling external stock API
- In-memory cache (e.g. `ConcurrentHashMap<String, PriceEntry>`) to deduplicate within poll cycle
- Configurable API key via `application.properties`

---

## 8. Testing Plan

### Coverage achieved on resume: 74% on core modules, 16 JUnit 5 tests

### Test breakdown (replicate this):

| Test class | Tests | What it covers |
|---|---|---|
| `AlertEvaluationServiceTest` | 6 | ABOVE/BELOW/PCT_CHANGE conditions, edge cases at exact threshold, null price handling |
| `PriceFetchServiceTest` | 4 | Successful fetch, API timeout, retry logic, cache hit |
| `AlertRepositoryTest` | 3 | Indexed query on ticker+threshold, status filter, pagination |
| `AuthServiceTest` | 3 | Registration, duplicate email, login with wrong password |

### Tools
- **JUnit 5** — test framework
- **Mockito** — mock `PriceFetchService`, `NotificationService`, `AlertRepository` in unit tests
- **H2 in-memory DB** — for repository layer tests (no MySQL needed in CI)

---

## 9. Project Structure

```
trade-alert/
├── src/
│   ├── main/java/com/tradealert/
│   │   ├── config/          # SecurityConfig, JwtConfig, SchedulerConfig
│   │   ├── controller/      # AuthController, AlertController, TickerController
│   │   ├── service/         # AlertService, PriceFetchService, NotificationService
│   │   ├── engine/          # AlertEvaluationEngine (core logic)
│   │   ├── repository/      # AlertRepository, UserRepository, TickerRepository
│   │   ├── model/           # Alert, User, Ticker, Notification (JPA entities)
│   │   ├── dto/             # Request/Response DTOs
│   │   ├── security/        # JwtFilter, UserDetailsServiceImpl
│   │   └── scheduler/       # AlertPollingScheduler
│   ├── main/resources/
│   │   ├── application.properties
│   │   └── schema.sql       # Optional: DDL for reference
│   └── test/java/com/tradealert/
│       ├── engine/          # AlertEvaluationEngineTest
│       ├── service/         # PriceFetchServiceTest, AlertServiceTest
│       └── repository/      # AlertRepositoryTest
├── pom.xml
└── README.md
```

---

## 10. Configuration (`application.properties`)

```properties
# Server
server.port=8080

# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/tradealert
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# JWT
jwt.secret=your-256-bit-secret
jwt.expiration.ms=86400000

# Alert scheduler
alert.poll.interval.ms=60000

# External price API (e.g. Alpha Vantage)
price.api.key=YOUR_API_KEY
price.api.base-url=https://www.alphavantage.co/query
```

---

## 11. External Price API Options

| Provider | Free tier | Notes |
|---|---|---|
| Alpha Vantage | 25 req/day | Good for dev/demo |
| Yahoo Finance (unofficial) | Unlimited (unofficial) | No API key needed, scraping risk |
| Twelve Data | 800 req/day | Reliable, good docs |
| Mock/stub | Unlimited | Use for testing — return hardcoded prices |

**Recommendation for build:** Start with a mock `PriceFetchService` that returns configurable prices. Wire up Alpha Vantage once core logic is tested.

---

## 12. Build Order (2-Day Plan)

### Day 1
- [ ] Initialize Spring Boot project (Spring Initializr: Web, JPA, MySQL, Security, Validation)
- [ ] Set up MySQL schema, JPA entities, repositories
- [ ] Implement JWT auth (register, login, filter)
- [ ] Build Alert CRUD endpoints
- [ ] Build mock `PriceFetchService`
- [ ] Write `AlertEvaluationEngine` + unit tests

### Day 2
- [ ] Wire up `@Scheduled` polling loop
- [ ] Implement `NotificationService` (email via JavaMail)
- [ ] Connect real price API (Alpha Vantage or Twelve Data)
- [ ] Write remaining unit tests (target: 16 tests, 74% coverage)
- [ ] Postman collection for all endpoints
- [ ] README with setup instructions, architecture diagram, sample API calls
- [ ] Push to GitHub

---

## 13. What to Be Ready to Explain in a Goldman Interview

These are the questions interviewers ask about this project:

1. **Why MySQL over MongoDB?** → Structured relational data, strong consistency guarantees on financial conditions, indexed queries on threshold fields.

2. **How does the alert engine handle race conditions?** → `@Scheduled` runs single-threaded by default in Spring; if parallelised, use optimistic locking (`@Version` on Alert entity) to prevent double-trigger.

3. **What happens if the price API goes down?** → Retry with exponential backoff, cache last known price, log failed fetch, skip evaluation cycle rather than dispatch incorrect alerts.

4. **Why JWT over sessions?** → Stateless, scales horizontally, no server-side session store needed.

5. **How did you achieve sub-10ms lookup on 50,000 rows?** → Compound index on `(ticker_id, threshold)` in MySQL; JPA query uses indexed fields in WHERE clause.

6. **What does 74% test coverage mean in practice?** → Core alert evaluation logic, price fetch service, and repository layer fully covered. Auth middleware and notification dispatch partially covered. Edge cases tested: exact threshold match, null price, API timeout.

---

*Generated from resume: Tejasvini_Parne_GoldmanSachs_resume.docx*
*For agent use — contains all context needed to build TradeAlert independently.*
