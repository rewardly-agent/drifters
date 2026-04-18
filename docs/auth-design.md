# Rewardly — Authentication System Design

> HelloInterview / Senior-Engineer style design document.
> Every resource and decision is explained with a WHY.

---

## 1. Problem Statement

The platform needs a **secure, stateless authentication system** that:
- Allows multiple named users (not just a hardcoded `admin/admin`) to log in
- Issues signed JWT tokens so any API request can be verified without server-side session state
- Supports **role-based access** (ADMIN / OPERATOR / VIEWER) so different users have scoped capabilities
- Stores credentials securely (hashed, never plain-text)
- Provides self-service account creation and password management

---

## 2. Functional Requirements

| # | Requirement |
|---|-------------|
| FR-1 | Users log in with username + password and receive a JWT |
| FR-2 | JWT is included in every subsequent API request as `Authorization: Bearer <token>` |
| FR-3 | New accounts can be created via `POST /api/auth/register` (open endpoint) |
| FR-4 | Passwords are stored as BCrypt hashes — never in plain text |
| FR-5 | Each account has a role: `ADMIN`, `OPERATOR`, or `VIEWER` |
| FR-6 | Admins can deactivate / reactivate accounts |
| FR-7 | Any user can change their own password given the current password |
| FR-8 | On first startup, a default `admin` account is auto-created |
| FR-9 | JWT carries the user's role so the frontend can tailor the UI |

---

## 3. Non-Functional Requirements

| # | Requirement | Target |
|---|-------------|--------|
| NFR-1 | Stateless | No server-side session storage — JWT is self-contained |
| NFR-2 | Security | Passwords hashed with BCrypt (cost factor 10); JWT signed with HMAC-SHA384 |
| NFR-3 | Expiry | Tokens expire after 24 hours; must re-login after expiry |
| NFR-4 | Portability | Works on H2 (dev) and PostgreSQL (prod) with no code changes |

---

## 4. High-Level Flow

```
┌──────────────┐        POST /api/auth/login         ┌─────────────────────────┐
│   Browser    │  ──── { username, password } ──────▶ │   AuthController        │
│  (login.html)│                                       │                         │
└──────────────┘                                       │  AuthService.login()    │
                                                       │    ├─ find AuthUser     │
                                                       │    ├─ BCrypt.matches()  │
                                                       │    └─ JwtUtil.generate()│
                                                       └────────────┬────────────┘
                                                                    │ 200 OK
                                                       { token, username, role, expiresIn }
                                                                    │
                    localStorage.setItem('jwt_token')  ◀───────────┘

──────────────────────────────── subsequent requests ─────────────────────────────

┌──────────────┐   GET /api/rewards/*                 ┌──────────────────────────┐
│   Browser    │  ──── Authorization: Bearer <token> ─▶ JwtAuthenticationFilter  │
└──────────────┘                                       │   extractUsername(token) │
                                                       │   extractRole(token)     │
                                                       │   validateToken(token)   │
                                                       │   set SecurityContext    │
                                                       └────────────┬─────────────┘
                                                                    │
                                                           Controller proceeds
```

---

## 5. Data Model

### `auth_users` table

| Column | Type | Notes |
|--------|------|-------|
| `id` | BIGINT PK | Auto-increment |
| `username` | VARCHAR(50) UNIQUE NOT NULL | Login identifier |
| `password_hash` | VARCHAR NOT NULL | BCrypt hash of the password |
| `email` | VARCHAR(120) UNIQUE | Optional — for display and notifications |
| `role` | ENUM(`ADMIN`,`OPERATOR`,`VIEWER`) NOT NULL | Controls access level |
| `active` | BOOLEAN NOT NULL | `false` = soft-deleted, login blocked |
| `created_at` | TIMESTAMP | Immutable |
| `updated_at` | TIMESTAMP | Auto-updated |

**Why a separate `auth_users` table from `app_users`?**
`app_users` is the reward ledger — it stores point balances for end-users (customers).
`auth_users` is the operator credential store — it stores login accounts for platform administrators.
Mixing them would couple reward logic with authentication. Keeping them separate means:
- A reward user (`alice@example.com`) can exist without a login account
- A login account (`admin`) doesn't need a point balance
- Each table evolves independently

---

## 6. Role System

| Role | Permissions |
|------|-------------|
| `ADMIN` | Full access — create accounts, manage catalog, issue/deduct points, view all data |
| `OPERATOR` | Can issue points, deduct points, redeem vouchers, view catalog and balances |
| `VIEWER` | Read-only — can check balances and transaction history; cannot write |

**Current enforcement:** Role is stored in the JWT claim `"role"` and set as a Spring Security `GrantedAuthority` (`ROLE_ADMIN`, `ROLE_OPERATOR`, `ROLE_VIEWER`). All current endpoints require only `authenticated()` — role-level restrictions are ready to be layered in with `@PreAuthorize("hasRole('ADMIN')")`.

---

## 7. JWT Design

### Token Structure

```
Header  { "alg": "HS384", "typ": "JWT" }
Payload {
  "sub":  "admin",           ← username
  "role": "ADMIN",           ← role claim
  "iat":  1776524621,        ← issued-at (Unix seconds)
  "exp":  1776611021         ← expiry = iat + 86400 seconds (24h)
}
Signature  HMAC-SHA384(base64(header) + "." + base64(payload), secret)
```

### Why HMAC-SHA384?
- Symmetric signing — no asymmetric key management overhead for a single-server deployment
- SHA-384 is stronger than SHA-256 with negligible performance difference
- jjwt 0.12.x selects the appropriate algorithm automatically from the key size

### Token Lifetime
24 hours (`jwt.expiration=86400000` ms). Long enough for a day's work session, short enough to limit exposure if a token leaks.

### Why no refresh tokens?
This is an admin dashboard, not a consumer app. Re-login once per day is acceptable. Adding refresh tokens would require server-side state (a refresh token store), breaking the stateless design. Add refresh tokens if sessions need to span multiple days.

---

## 8. Password Security

| Layer | Mechanism |
|-------|-----------|
| Hashing | BCrypt with Spring default cost factor (10 rounds ≈ 100ms per hash) |
| Storage | Only `password_hash` is persisted — raw password never touches the DB |
| Transmission | Over HTTPS in production (configure TLS on the reverse proxy) |
| Validation | Minimum 6 characters enforced by `@Size(min=6)` on `RegisterRequest` |

**Why BCrypt over SHA-256?**
BCrypt is adaptive — the cost factor can be increased as hardware gets faster, making it resistant to brute-force attacks. Plain SHA-256 is not designed for password hashing (no salt, too fast).

**Default seed password:** `Admin@123`
Logged clearly on first startup. Change it immediately in production via:
```
PUT /api/auth/users/admin/password
{ "currentPassword": "Admin@123", "newPassword": "YourSecurePass" }
```

---

## 9. API Reference

### Authentication endpoints (public — no JWT required)

```
POST /api/auth/login
Body:     { "username": "admin", "password": "Admin@123" }
Response: { "token": "eyJ...", "username": "admin", "role": "ADMIN", "expiresIn": 86400000 }

POST /api/auth/register
Body:     { "username": "ops1", "password": "Pass123", "email": "ops@co.com", "role": "OPERATOR" }
Response: { "id": 2, "username": "ops1", "email": "...", "role": "OPERATOR", "active": true }
```

### Protected endpoints (JWT required)

```
GET  /api/auth/validate
     → { "username": "admin", "role": "ADMIN" }

GET  /api/auth/me
     → { "id": 1, "username": "admin", "role": "ADMIN", "active": true, ... }

GET  /api/auth/users
     → [ { id, username, email, role, active, createdAt }, ... ]

PUT  /api/auth/users/{username}/password
     Body: { "currentPassword": "...", "newPassword": "..." }

DELETE /api/auth/users/{username}
     → deactivates (soft delete); cannot log in until reactivated

PUT  /api/auth/users/{username}/reactivate
     → re-enables the account
```

---

## 10. Startup Seeding

`AuthUserInitializer` runs at boot with `@Order(1)` (before `DataInitializer`):
1. Checks `authUserRepository.count()`
2. If `0`: creates default admin from `admin.username` / `admin.password` properties
3. Logs credentials clearly so the operator knows what to use on first login
4. On subsequent boots, skips — existing accounts are never overwritten

---

## 11. Frontend Integration

### login.html
- **Sign In tab**: username + password → `POST /api/auth/login` → store `jwt_token` and `role` in `localStorage`
- **Create Account tab**: username, email, password (×2), role → `POST /api/auth/register`
- Show/hide password toggle on all password fields
- Auto-redirects to `index.html` if a valid token is already in `localStorage`

### admin-db.html → "Login Accounts" section
- Lists all `auth_users` with role badges (ADMIN=purple, OPERATOR=green, VIEWER=yellow)
- "+ New Account" slide panel → calls `POST /api/auth/register`
- 🔴 Deactivate / 🟢 Reactivate toggle per row → calls `DELETE` / `PUT /reactivate`

---

## 12. Security Checklist

| Item | Status |
|------|--------|
| Passwords hashed (BCrypt) | ✅ |
| JWT signed (HMAC-SHA384) | ✅ |
| JWT expiry enforced | ✅ |
| Stateless — no sessions | ✅ |
| CSRF disabled (REST API) | ✅ |
| CORS restricted to known origins | ✅ |
| H2 console protected in dev | ✅ (permitAll in dev, disable in prod) |
| Plain-text password in properties | ⚠️ Used only for first-boot seeding; change immediately |
| No refresh tokens | ⚠️ Acceptable for admin dashboard; add if longer sessions needed |
| Role enforcement at endpoint level | 🔜 Framework ready; add `@PreAuthorize` per endpoint when needed |

---

## 13. Production Hardening Checklist

1. Set `admin.password` to a strong value (or delete the property after first boot)
2. Set `jwt.secret` to a 64+ character random string (never the default)
3. Set `spring.h2.console.enabled=false`
4. Configure HTTPS (TLS termination at nginx/ALB)
5. Add `@PreAuthorize("hasRole('ADMIN')")` to sensitive admin endpoints
6. Set `cors.allowed-origins` to the actual deployed frontend URL
7. Switch `ddl-auto=update` to `validate` and use Flyway for schema migrations

---

*Last updated: 2026-04-19*
