# URL Shortener Service

A backend URL shortener built with **Kotlin**, **Ktor**, and **PostgreSQL**. Generates unique short codes, redirects users, and tracks click analytics.

## Architecture

```
Client → Ktor Routing → UrlService (validation/generation) → UrlRepository → PostgreSQL
                                                                    ↑
                                                          HikariCP Connection Pool
```

**Key design decisions:**
- **HikariCP connection pooling** over raw JDBC connections for concurrent request handling
- **UUID-based short codes** with collision retry logic (up to 5 attempts)
- **Repository pattern** for clean separation between routing and data access
- **Duplicate detection** to prevent redundant database entries

## Tech Stack

- **Kotlin** + **Ktor** (Netty engine)
- **PostgreSQL** with raw JDBC + prepared statements
- **HikariCP** for connection pooling
- **kotlinx.serialization** for JSON handling
- **Docker** + **Docker Compose** for containerized deployment

## API Endpoints

### `POST /shorten`
Create a shortened URL.

**Request:**
```json
{ "longUrl": "https://example.com" }
```

**Response (201 Created):**
```json
{
  "shortCode": "a1b2c3d4",
  "shortUrl": "http://localhost:8080/a1b2c3d4"
}
```

**Errors:**
- `400` — Invalid or empty URL
- `200` — URL already exists (returns existing short code)

### `GET /{code}`
Redirects to the original URL (302). Increments click counter.

**Errors:**
- `404` — Short code not found

### `GET /stats/{code}`
Returns analytics for a short link.

**Response (200 OK):**
```json
{
  "shortCode": "a1b2c3d4",
  "longUrl": "https://example.com",
  "clickCount": 42,
  "createdAt": "2026-01-14 02:19:31.174382"
}
```

### `GET /health`
Health check endpoint. Returns `ok`.

## Running Locally

### Prerequisites
- Java 17+
- PostgreSQL running on `localhost:5432`

### Setup
1. Create a database:
   ```sql
   CREATE DATABASE url_shortener;
   ```
2. Update `src/main/resources/application.yaml` with your DB credentials
3. Run:
   ```bash
   ./gradlew run
   ```

### With Docker Compose (Recommended)
No prerequisites other than Docker.
```bash
docker compose up --build
```
This starts both the app and PostgreSQL. The API is available at `http://localhost:8080`.

## Testing

```bash
# Shorten a URL
curl -X POST http://localhost:8080/shorten \
  -H "Content-Type: application/json" \
  -d '{"longUrl": "google.com"}'

# Test redirect (opens in browser)
curl -L http://localhost:8080/<short_code>

# Check click stats
curl http://localhost:8080/stats/<short_code>

# Validation test (should return 400)
curl -X POST http://localhost:8080/shorten \
  -H "Content-Type: application/json" \
  -d '{"longUrl": ""}'
```

## Database Schema

```sql
CREATE TABLE url_mapping (
    id          BIGSERIAL PRIMARY KEY,
    short_code  VARCHAR(10) UNIQUE NOT NULL,
    long_url    TEXT NOT NULL,
    click_count INTEGER DEFAULT 0,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```