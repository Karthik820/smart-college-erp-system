# Smart College — ERP Platform

A college ERP with role-based access (Admin / Faculty / Student) covering
attendance, assignments & submissions, timetables, notices, events,
placements, alerts and real-time chat.

- **Backend:** Spring Boot 3.2 (Java 17), Spring Security + JWT, JPA/Hibernate,
  Flyway migrations, WebSocket/STOMP, Swagger, PostgreSQL (prod) / H2 (dev).
- **Frontend:** React 19 + Vite, Tailwind CSS, Axios, React Router.

---

## Repository layout

```
backend/    Spring Boot API (com.smartcollege)
frontend/   React + Vite SPA
docker-compose.yml   Full stack (db + backend + frontend)
.env.example         Environment template for compose/prod
```

---

## Quick start (local, no Docker)

### Backend (dev profile = local H2 file DB)
```bash
cd backend
mvn spring-boot:run
# API:     http://localhost:8080
# Swagger: http://localhost:8080/swagger-ui.html
# Health:  http://localhost:8080/actuator/health
```
The dev profile seeds a default admin: `admin@college.com` / `admin123`.

### Frontend
```bash
cd frontend
cp .env.example .env        # optional; defaults to localhost:8080
npm install
npm run dev                 # http://localhost:5173
```

---

## Configuration (environment variables)

Secrets are **never** committed. All production values come from the environment.

| Variable | Used by | Purpose |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | backend | `dev` (H2) or `prod` (PostgreSQL) |
| `DB_URL` / `DB_USERNAME` / `DB_PASSWORD` | backend (prod) | PostgreSQL connection — **required** in prod |
| `JWT_SECRET` | backend | 256-bit+ signing secret — **required** in prod |
| `CORS_ALLOWED_ORIGINS` | backend | Comma-separated allowed frontend origins |
| `SEED_DEMO_DATA` | backend | `true`/`false` demo seeding (default `false` in prod) |
| `TWILIO_*` | backend | SMS/voice; blank = mock mode (logs only) |
| `VITE_API_BASE_URL` | frontend (build) | Backend API base URL baked into the bundle |

See `.env.example` for the full list.

---

## Run the full stack with Docker

```bash
cp .env.example .env        # fill in real secrets first
docker compose up --build
# frontend  http://localhost:5173
# backend   http://localhost:8080
```

The backend image runs as a non-root user with the `prod` profile; Flyway
applies migrations on startup and Hibernate runs in `validate` mode (Flyway
owns the schema).

---

## Tests

```bash
cd backend
mvn test
```
Includes JWT unit tests, AuthService (Mockito) unit tests, and a full
context-load smoke test against an isolated in-memory H2 database (`test` profile).

---

## Security notes

- JWT access tokens (15 min) + opaque refresh tokens (7 days, DB-backed, rotated on login).
- Account lockout after 5 failed logins (15-minute window).
- Method-level authorization via `@PreAuthorize`.
- **Before deploying:** generate a fresh `JWT_SECRET`, set strong DB credentials,
  and restrict `CORS_ALLOWED_ORIGINS` to your real frontend origin(s).
