# Rewardly — System Design

> Style: HelloInterview / "Senior Engineer" design doc.
> Every resource decision is explained with a WHY.

---

## 1. Problem Statement

Build a **Reward & Loyalty Platform** that lets operators:
- Issue points to users (for purchases, referrals, milestones)
- Let users redeem points for vouchers (gift cards, subscriptions, rides)
- Track full transaction history per user
- Optionally delegate voucher fulfillment to **Xoxoday** (a third-party rewards marketplace) or run entirely self-contained

---

## 2. Functional Requirements

| # | Requirement |
|---|-------------|
| FR-1 | Operators can issue points to any user by ID |
| FR-2 | Operators can deduct points from a user's balance |
| FR-3 | Users can browse a voucher catalog |
| FR-4 | Users can redeem points for a voucher; receive a unique voucher code |
| FR-5 | Users can check their current point balance |
| FR-6 | Users and operators can view full transaction history |
| FR-7 | All write operations require JWT authentication |
| FR-8 | The system works fully offline (no Xoxoday) via an internal DB-backed path |
| FR-9 | A single config flag switches between Xoxoday and internal mode |

---

## 3. Non-Functional Requirements

| # | Requirement | Target |
|---|-------------|--------|
| NFR-1 | Latency | p99 < 200ms for balance/catalog reads |
| NFR-2 | Consistency | Points balance must never go negative (validated at write time) |
| NFR-3 | Durability | Every point transaction persisted before response |
| NFR-4 | Security | JWT-authenticated API; secrets never in code |
| NFR-5 | Portability | Runs locally on H2; swappable to PostgreSQL with one env-var change |
| NFR-6 | Observability | Structured logging for every service call; health endpoint exposes mode |

---

## 4. Capacity Estimation (Back-of-Envelope)

Assumptions for a mid-size loyalty program:
- 100,000 active users
- 5 point transactions/user/day → 500K writes/day → ~6 writes/sec
- 20 balance reads/user/day → 2M reads/day → ~23 reads/sec

**Storage:**
- `app_users`: 100K rows × ~200 bytes ≈ **20 MB**
- `point_transactions`: 500K/day × 365 days × ~150 bytes ≈ **27 GB/year** → needs archival strategy at scale
- `voucher_catalog`: ~1,000 products × ~500 bytes ≈ **500 KB**
- `redemptions`: ~50K/day × ~300 bytes ≈ **5 GB/year**

**Conclusion:** A single PostgreSQL instance handles this comfortably up to ~10× these numbers. Horizontal sharding by `user_id` is the natural next step beyond that.

---

## 5. High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                          Browser / Admin UI                         │
│                     (HTML + Vanilla JS, port 3000)                  │
└──────────────────────────────┬──────────────────────────────────────┘
                               │  HTTPS / REST  (JWT Bearer token)
                               ▼
┌─────────────────────────────────────────────────────────────────────┐
│                   Spring Boot Backend  (port 8080)                  │
│                                                                     │
│  ┌─────────────┐    ┌──────────────────┐    ┌──────────────────┐   │
│  │ AuthController│  │ RewardController │    │ SecurityConfig   │   │
│  │ /api/auth/** │  │ /api/rewards/**  │    │ JWT Filter Chain │   │
│  └──────┬──────┘    └────────┬─────────┘    └──────────────────┘   │
│         │                    │                                      │
│         ▼                    ▼                                      │
│  ┌──────────────┐   ┌────────────────────────────────────────────┐ │
│  │  JwtUtil     │   │            RewardService  (Facade)          │ │
│  └──────────────┘   │                                            │ │
│                     │   xoxoday.api.enabled = true?              │ │
│                     │        ┌──────┴───────┐                    │ │
│                     │   YES  ▼              ▼  NO                │ │
│                     │ ┌─────────────┐ ┌───────────────────────┐ │ │
│                     │ │XoxodayService│ │ InternalRewardService │ │ │
│                     │ │(WebClient)  │ │ (JPA Repositories)    │ │ │
│                     │ └──────┬──────┘ └──────────┬────────────┘ │ │
│                     └────────┼────────────────────┼─────────────┘ │
└──────────────────────────────┼────────────────────┼───────────────┘
                               │                    │
                               ▼                    ▼
                  ┌───────────────────┐   ┌──────────────────────┐
                  │  Xoxoday API      │   │  H2 / PostgreSQL DB  │
                  │  (OAuth + GraphQL)│   │  (app_users,         │
                  │  External SaaS    │   │   point_transactions,│
                  └───────────────────┘   │   voucher_catalog,   │
                                          │   redemptions)       │
                                          └──────────────────────┘
```

---

## 6. Data Models

### 6.1 `app_users`

| Column | Type | Notes |
|--------|------|-------|
| `id` | BIGINT PK | Auto-increment |
| `external_id` | VARCHAR UNIQUE | User identifier passed by callers |
| `email` | VARCHAR UNIQUE | Optional; used for voucher delivery |
| `available_points` | INT | Current spendable balance |
| `redeemed_points` | INT | Cumulative redeemed, for lifetime stats |
| `created_at` | TIMESTAMP | Immutable |
| `updated_at` | TIMESTAMP | Auto-updated on every write |

**Why `external_id` as a separate column from `id`?**
Internal auto-increment IDs are never exposed outside the service — this avoids ID enumeration attacks and decouples our DB keys from caller-facing identifiers. Callers pass any string (email, UUID, employee ID); we store it and auto-create the user on first contact.

---

### 6.2 `point_transactions`

| Column | Type | Notes |
|--------|------|-------|
| `id` | BIGINT PK | |
| `user_id` | VARCHAR | FK-equivalent to `app_users.external_id` |
| `type` | ENUM | `ISSUE`, `DEDUCT`, `REDEEM` |
| `points` | INT | Always positive; type indicates direction |
| `description` | VARCHAR | Human-readable reason |
| `reference_id` | VARCHAR | UUID or voucher code for cross-reference |
| `created_at` | TIMESTAMP | Immutable (append-only log) |

**Why append-only, no UPDATE?**
Transaction logs are a financial record. They are never modified — only new rows are inserted. This preserves full audit history and simplifies event sourcing or ledger replay.

**Why `user_id` not a FK?**
Keeps the transaction table decoupled from the user table — useful if users are soft-deleted or migrated. Look-ups by `user_id` are covered by `idx_pt_user_id`.

---

### 6.3 `voucher_catalog`

| Column | Type | Notes |
|--------|------|-------|
| `id` | BIGINT PK | |
| `product_id` | VARCHAR UNIQUE | Stable identifier; matches Xoxoday's productId when enabled |
| `product_name` | VARCHAR | |
| `denomination` | INT | Face value in the given currency |
| `currency` | VARCHAR(10) | `USD`, `INR`, etc. |
| `category` | VARCHAR | `Shopping`, `Food & Dining`, `Entertainment`, etc. |
| `description` | TEXT | |
| `image_url` | VARCHAR | Optional branding |
| `active` | BOOLEAN | Soft-delete pattern; removes from catalog without DB deletes |
| `created_at` | TIMESTAMP | |

**Why a local catalog when Xoxoday has one?**
When `xoxoday.api.enabled=false` the system must be self-sufficient. Seeded at startup by `DataInitializer`. When Xoxoday is enabled, this table can be used as a cache to avoid hitting Xoxoday on every catalog request.

---

### 6.4 `redemptions`

| Column | Type | Notes |
|--------|------|-------|
| `id` | BIGINT PK | |
| `user_id` | VARCHAR | |
| `product_id` | VARCHAR | Reference to catalog |
| `product_name` | VARCHAR | Denormalized snapshot; catalog names may change |
| `voucher_code` | VARCHAR UNIQUE | `RWD-XXXXXXXXXXXX` generated at redemption |
| `points_used` | INT | Snapshot of cost at redemption time |
| `status` | ENUM | `PENDING`, `COMPLETED`, `FAILED` |
| `email` | VARCHAR | Delivery email |
| `external_order_id` | VARCHAR | Xoxoday order ID when enabled |
| `created_at` | TIMESTAMP | |
| `updated_at` | TIMESTAMP | |

**Why denormalize `product_name`?**
Catalog entries can be edited or deactivated. A redemption is a historical record — we snapshot the product name at the time of redemption so past records remain accurate.

---

## 7. API Design

Base URL: `http://localhost:8080/api`

All protected endpoints require: `Authorization: Bearer <jwt>`

### Auth

```
POST /api/auth/login
Body: { "username": "admin", "password": "admin" }
Response: { "token": "...", "username": "admin", "expiresIn": 86400000 }

GET /api/auth/validate
Header: Authorization: Bearer <token>
```

### Rewards

```
GET  /api/rewards/health
     → { status, mode ("internal"|"xoxoday"), xoxodayEnabled }

GET  /api/rewards/vouchers/catalog
     → { products: [...], total: N }

POST /api/rewards/vouchers/redeem
     Body: { productId, value, currency, userEmail }
     → { voucherCode, productName, denomination, status, remainingPoints }

GET  /api/rewards/vouchers/{voucherCode}
     → { voucherCode, productName, pointsUsed, status, email, createdAt }

GET  /api/rewards/users/{userId}/balance
     → { userId, availablePoints, redeemedPoints, totalPoints }

POST /api/rewards/points/issue?userId=&points=&description=
     → { userId, pointsIssued, newBalance, transactionId }

POST /api/rewards/points/deduct
     Body: { userId, points, voucherCode, email? }
     → { userId, pointsDeducted, newBalance, transactionId }

GET  /api/rewards/users/{userId}/transactions
     → { userId, transactions: [...], total: N }
```

---

## 8. Xoxoday Integration Design

### Toggle Pattern

```
xoxoday.api.enabled = true | false   (application.properties)
                              │
                    RewardService (Facade)
                    ┌──────────┴──────────┐
              enabled=true          enabled=false
            XoxodayService        InternalRewardService
            (HTTP / OAuth)         (JPA / H2 / PG)
```

**Why a facade instead of conditional logic in controllers?**
Controllers stay clean. Adding a new backend (e.g., Tremendous, Rybbon) means implementing one interface and adding one branch in `RewardService` — zero controller changes.

### Xoxoday OAuth Flow

```
1. Check if pre-configured access_token is set → use it directly
2. Check cached token expiry → reuse if valid
3. POST /oauth/token with Basic(clientId:secret) → store token + expiry
4. All API calls: POST /oauth/api with { query, tag, variables }
```

**Why cache the access token?**
Xoxoday tokens expire in ~15 days. Re-fetching on every request would add 200-500ms latency and exhaust rate limits. We cache with a 1-minute safety margin before expiry.

---

## 9. Security Design

| Layer | Mechanism | Why |
|-------|-----------|-----|
| Authentication | JWT (HMAC-SHA256) | Stateless; no server-side session storage needed |
| Authorization | Spring Security filter chain | Centralized, declarative — no per-controller auth logic |
| Transport | HTTPS (configure in prod) | Protects tokens in transit |
| CORS | Whitelist via `WebConfig` | Prevents cross-origin abuse from unknown frontends |
| H2 Console | `permitAll` on `/h2-console/**` + frame header disabled | Dev convenience; **must be disabled in production** |
| Secrets | `application.properties` (never committed with real values) | Swap for env vars or AWS Secrets Manager in prod |

**JWT expiry:** 24 hours (`jwt.expiration=86400000`). Refresh flow not implemented — short enough that re-login is acceptable for an admin dashboard use case.

---

## 10. Technology Decisions

| Technology | Alternative Considered | Why We Chose This |
|-----------|------------------------|-------------------|
| **Spring Boot 3.2** | Quarkus, Micronaut | Largest ecosystem, best documentation, team familiarity, production-grade out of the box |
| **H2 (dev) + PostgreSQL (prod)** | MySQL, MongoDB | H2 makes local dev zero-config. PostgreSQL is battle-tested for transactional workloads; same JPA dialect swap via one property |
| **Spring Data JPA** | JDBC Template, MyBatis | Eliminates boilerplate for CRUD; still lets us drop to native queries for complex joins |
| **JWT (jjwt 0.12.x)** | Spring Session, OAuth2 | Stateless fits a REST API perfectly; no session store needed |
| **Lombok** | Manual boilerplate | Reduces ~60% of entity/model code; annotationProcessorPaths ensures correct compilation |
| **Vanilla HTML/JS frontend** | React, Vue | Zero build toolchain; instant iteration; appropriate for an admin dashboard |
| **WebFlux WebClient** | RestTemplate (deprecated), Feign | Non-blocking HTTP calls to Xoxoday; RestTemplate is deprecated in Spring 6 |
| **Append-only transactions** | Mutable ledger | Financial audit trail; simplifies replay and reconciliation |

---

## 11. Database Swap Guide (H2 → PostgreSQL)

Change exactly **three lines** in `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://your-host:5432/rewardlydb
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=validate   # use Flyway/Liquibase for prod migrations
```

Add the PostgreSQL driver to `pom.xml`:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

---

## 12. Scalability Considerations

| Concern | Current State | Path to Scale |
|---------|--------------|---------------|
| Stateless API | ✅ JWT, no session | Multiple instances behind a load balancer today |
| DB bottleneck | Single H2/PG instance | Read replicas for balance/catalog reads; CQRS if needed |
| Point balance contention | `@Transactional` on writes | Optimistic locking (`@Version`) for high-concurrency |
| Transaction log growth | In primary DB | Archive rows > 12 months to S3 / cold storage |
| Xoxoday latency | Blocking `.block()` call | Switch to async/reactive chain for high-throughput redemptions |
| Catalog caching | Always DB read | Redis cache with TTL for catalog; invalidate on catalog edit |

---

## 13. Future Improvements

1. **User management API** — create/update/deactivate users via API instead of auto-create on first contact
2. **Points expiry** — add `expires_at` to `point_transactions`; cron job to sweep expired points
3. **Webhook notifications** — emit events on redemption for downstream systems (email, Slack)
4. **Multi-tenant** — add `tenant_id` to all tables to serve multiple organizations from one instance
5. **Flyway migrations** — replace `ddl-auto=create-drop` with versioned SQL migrations for production
6. **Admin dashboard V2** — React SPA with charts for point issuance trends, popular vouchers
7. **Idempotency keys** — `POST /points/issue` should accept an idempotency key to prevent double-issue on retry
8. **Rate limiting** — Spring Security + Bucket4j to prevent abuse of issue/redeem endpoints

---

## 14. Local Development Quick Start

```bash
# 1. Start backend (auto-seeds DB on first run)
cd backend
mvn spring-boot:run

# 2. Start frontend
cd ../frontend
python -m http.server 3000

# 3. Login
POST http://localhost:8080/api/auth/login
{ "username": "admin", "password": "admin" }

# 4. Check mode
GET http://localhost:8080/api/rewards/health
# → { "mode": "internal", "xoxodayEnabled": false }

# 5. Browse catalog
GET http://localhost:8080/api/rewards/vouchers/catalog

# 6. Issue points to a user
POST http://localhost:8080/api/rewards/points/issue?userId=alice@example.com&points=500

# 7. Redeem a voucher
POST http://localhost:8080/api/rewards/vouchers/redeem
{ "productId": "AMZN-100", "value": 100, "currency": "USD", "userEmail": "alice@example.com" }

# 8. H2 Console (dev only)
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:rewardlydb
Username: sa  Password: (empty)
```

---

*Last updated: 2026-04-18*
