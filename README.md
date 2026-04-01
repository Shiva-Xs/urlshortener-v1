# URL Shortener

A URL shortener built with Spring Boot 3, Spring Security, JPA/Hibernate, Flyway, and PostgreSQL. Serves a vanilla-JS frontend directly from the app — no Node.js, no separate frontend server.

---

## Tech Stack

| Layer       | Technology                                     |
|-------------|------------------------------------------------|
| Language    | Java 21                                        |
| Framework   | Spring Boot 3.4, Spring MVC, Spring Security 6 |
| Persistence | Spring Data JPA, Hibernate, Flyway             |
| Database    | PostgreSQL                                     |
| Frontend    | Vanilla JS, Bootstrap 5.3 (via WebJars)        |
| Build       | Maven                                          |

---

## Features

### Guest users (no account needed)
- Shorten any URL instantly
- Guest links are always **public** and expire after **25 days** (configurable)

### Registered users
- Set a **custom expiry** (1–365 days) or never expire
- Mark links as **private** — only you can follow them
- View, copy, and bulk-delete your links from the **My URLs** dashboard
- Click-count tracking per link

---

## Project Structure

```
src/main/java/com/shivaxdev/urlshortener/
├── SpringBootUrlShortenerApplication.java
├── ApplicationProperties.java               # Type-safe config (@ConfigurationProperties)
│
├── config/
│   └── WebSecurityConfig.java               # Auth rules, dual entry points (JSON/redirect)
│
├── domain/
│   ├── entities/         ShortUrl.java, User.java
│   ├── models/           ShortUrlDto, CreateShortUrlCmd, CreateUserCmd,
│   │                     PagedResult, AccessResult
│   ├── repositories/     ShortUrlRepository.java, UserRepository.java
│   └── services/         ShortUrlService.java, UserService.java,
│                         SecurityUserDetailsService.java, AppUserDetails.java,
│                         RandomUtils.java
│
└── web/
    ├── GlobalExceptionHandler.java           # REST-only 500 handler
    ├── controllers/
    │   ├── WebController.java                # Page forwards + GET /s/{key} redirect
    │   ├── ShortUrlRestController.java       # POST /api/urls, GET /api/urls/my, POST /api/urls/delete
    │   ├── AuthRestController.java           # POST /api/auth/register, GET /api/auth/me
    │   └── CustomErrorController.java        # Routes 4xx/5xx → static error pages
    └── util/
        ├── SecurityUtils.java               # Reads id + name from principal (no DB call)
        └── ValidationUtils.java             # Shared BindingResult → error map helper

src/main/resources/
├── application.properties
├── application-dev.properties               # SQL logging (activate with --spring.profiles.active=dev)
├── static/
│   ├── index.html          Homepage + URL shortener form
│   ├── login.html
│   ├── register.html
│   ├── my-urls.html        Authenticated user dashboard
│   ├── error/              404.html, 500.html, expired.html
│   ├── css/styles.css
│   └── js/common.js        Shared: fetch wrapper, navbar, pagination helpers
└── db/migration/
    ├── V1__create_tables.sql
    └── V2__insert_sample_data.sql
```

---

## Database Schema

```sql
CREATE TABLE users (
    id         BIGSERIAL PRIMARY KEY,
    email      VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,   -- BCrypt
    name       VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE short_urls (
    id           BIGSERIAL PRIMARY KEY,
    short_key    VARCHAR(10)  NOT NULL UNIQUE,
    original_url TEXT         NOT NULL,
    is_private   BOOLEAN      NOT NULL DEFAULT FALSE,
    expires_at   TIMESTAMPTZ,                   -- NULL = never expires
    created_by   BIGINT REFERENCES users(id),   -- NULL = guest link
    click_count  BIGINT       NOT NULL DEFAULT 0,
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

---

## API Reference

All API responses are JSON. Errors include an `error` key and a `message` or `errors` map.

### Public endpoints

| Method | Path                 | Description              |
|--------|----------------------|--------------------------|
| `GET`  | `/s/{shortKey}`      | Redirect to original URL |
| `POST` | `/api/urls`          | Create a short URL       |
| `POST` | `/api/auth/register` | Register a new account   |
| `GET`  | `/api/auth/me`       | Current session info     |

**POST `/api/urls` — request:**
```json
{
  "originalUrl":      "https://example.com/long-path",
  "isPrivate":        false,
  "expirationInDays": 25
}
```
`isPrivate` and `expirationInDays` are optional and ignored for guest users.

**POST `/api/urls` — response (201):**
```json
{
  "id":          1,
  "shortKey":    "aB3xYz",
  "shortUrl":    "http://localhost:8080/s/aB3xYz",
  "originalUrl": "https://example.com/long-path",
  "isPrivate":   false,
  "expiresAt":   "2025-04-27T10:00:00Z",
  "clickCount":  0,
  "createdAt":   "2025-03-28T10:00:00Z"
}
```

### Authenticated endpoints (session cookie required)

| Method | Path               | Description                     |
|--------|--------------------|---------------------------------|
| `GET`  | `/api/urls/my`     | Paginated list of your URLs     |
| `POST` | `/api/urls/delete` | Delete your URLs by ID list     |

**POST `/api/urls/delete` — body:** `[1, 2, 3]`

Only deletes URLs you own. Silently ignores IDs that belong to other users.

### Pagination

Paginated responses:
```json
{
  "data":          [...],
  "pageNumber":    1,
  "totalPages":    5,
  "totalElements": 47
}
```
Pass `?page=N` (1-based). Page size configured via `app.page-size` (default: 10).

---

## Configuration

| Property                    | Default                                     | Description                              |
|-----------------------------|---------------------------------------------|------------------------------------------|
| `APP_BASE_URL`              | `http://localhost:8080`                     | Used to build the full short URL         |
| `app.default-expiry-in-days`| `25`                                        | Expiry for guest links                   |
| `app.page-size`             | `10`                                        | Results per page                         |
| `DB_URL`                    | `jdbc:postgresql://localhost:5432/postgres` | JDBC connection string                   |
| `DB_USERNAME`               | `postgres`                                  | Database username                        |
| `DB_PASSWORD`               | `postgres`                                  | **Set via env var in prod**              |

---

## Running Locally

**Prerequisites:** Java 21, PostgreSQL (or Docker)

```bash
# 1. Start PostgreSQL
docker run -d --name pg -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:16

# 2. Clone and run
git clone https://github.com/Shiva-Xs/urlshortener-v1
cd urlshortener-v1
./mvnw spring-boot:run

# 3. Open http://localhost:8080
```

Flyway runs automatically on startup and creates the schema + seed data.

**Seed credentials:**

| Email             | Password |
|-------------------|----------|
| testuser@gmail.com | testuser@123 |

Enable SQL logging:
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

---

## Security Notes

**Authentication entry points** — A `DelegatingAuthenticationEntryPoint` routes unauthenticated requests:
- `/api/**` → JSON `401 Unauthorized`
- Everything else → redirect to `/login`

**Private URL privacy** — When a key exists but access is denied, the redirect serves the same `404.html` as a genuinely missing key. This prevents leaking the existence of private URLs.

**Short key generation** — Uses `SecureRandom` over a 62-character alphabet (6 chars → ~56 billion combinations). On the rare chance of a collision, `uniqueShortKey()` retries up to 3 times before failing. The DB `UNIQUE` constraint is the authoritative guard.

**Atomic click counting** — Click increments use a JPQL `UPDATE` query rather than read-modify-write, avoiding lost-update race conditions under concurrent traffic.

**Session-based auth** — User id and name are stored in `AppUserDetails` at login time. Subsequent requests read from the principal directly — no extra DB query per request.

---

## Known Limitations / Future Work

- No email verification on registration
- No password reset flow
- Short keys are not customisable
- No rate limiting on URL creation
- Expired links are not purged from the DB (a scheduled cleanup job would help)
- No analytics beyond raw click count
