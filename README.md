# Online Judge — Production-Grade Coding Judge Platform

A full-stack, containerized **online coding judge** (in the spirit of LeetCode / Codeforces)
that securely compiles and runs untrusted user code against hidden test cases and returns
automated verdicts. Built as a portfolio-quality reference implementation demonstrating
clean architecture, secure sandboxing, asynchronous processing, and a modern SPA frontend.

<p align="center">
  <em>Java 21 · Spring Boot 3 · PostgreSQL · Redis · RabbitMQ · Docker · React + TypeScript + Tailwind</em>
</p>

---

## Table of Contents

- [Features](#features)
- [Architecture](#architecture)
- [Tech Stack](#tech-stack)
- [Repository Layout](#repository-layout)
- [Quick Start (Docker Compose)](#quick-start-docker-compose)
- [Local Development](#local-development)
- [Judging Pipeline](#judging-pipeline)
- [Security Model](#security-model)
- [API & Documentation](#api--documentation)
- [Testing](#testing)
- [Further Documentation](#further-documentation)

---

## Features

**Authentication & Users**
- Signup, login, logout with **JWT access + refresh token rotation**
- **BCrypt** password hashing (strength 12), role-based access control (`USER` / `ADMIN`)
- Password reset flow, profile management, per-user statistics

**Problems**
- Rich problems: statement, input/output format, constraints, explanation, samples, hidden test cases, difficulty, tags, time & memory limits
- Full-text-ish search + filtering by difficulty and tag, with pagination
- Admin CRUD and bulk **test-case upload**

**Code Editor & Judging**
- Monaco editor with syntax highlighting, theme, per-problem **auto-save**
- Languages: **C++17, Java 21, Python 3**
- Secure Docker-sandboxed execution with all standard verdicts:
  `Accepted, Wrong Answer, Compilation Error, Runtime Error, TLE, MLE, Output Limit Exceeded`

**Contests & Leaderboards**
- Admin-authored contests with problems, points and registration
- ICPC-style live leaderboard: rank, solved, score, penalty — updated automatically as submissions are judged

**Dashboards**
- User dashboard: solved count, submission activity graph, accuracy, recent activity, rating
- Admin dashboard: manage users, problems, contests, test cases and view platform analytics

**Engineering**
- Clean layered architecture (Controller → Service → Repository, with DTO / Mapper / Entity separation)
- Global exception handling, bean validation, uniform API envelopes
- Redis caching, RabbitMQ work queue with dead-letter queue and retry
- OpenAPI/Swagger docs, health/metrics via Actuator
- Fully **Dockerized** multi-container setup

---

## Architecture

```
                         ┌─────────────────────────────┐
                         │   React + TS + Tailwind SPA  │
                         │      (nginx, port 5173)      │
                         └──────────────┬──────────────┘
                                        │ REST / JWT
                         ┌──────────────▼──────────────┐
                         │   Spring Boot API (8080)     │
                         │  auth · users · problems ·   │
                         │  submissions · contests ·    │
                         │  leaderboard · dashboard ·   │
                         │  admin                       │
                         └───┬─────────┬─────────┬──────┘
              JPA/Hikari     │         │ cache   │ AMQP (publish job /
                     ┌───────▼──┐  ┌───▼───┐  ┌──▼───────────── consume result)
                     │ Postgres │  │ Redis │  │   RabbitMQ      │
                     └──────────┘  └───────┘  └──┬──────────▲───┘
                                                 │ job      │ verdict
                                        ┌────────▼──────────┴────────┐
                                        │      Judge Worker          │
                                        │  (RabbitMQ consumer)       │
                                        └────────────┬───────────────┘
                                                     │ docker run (isolated)
                                     ┌───────────────▼────────────────┐
                                     │  Ephemeral sandbox containers   │
                                     │  cpp / java / python            │
                                     │  --network none, cpu/mem/pids   │
                                     └─────────────────────────────────┘
```

See [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) for a detailed breakdown.

---

## Tech Stack

| Layer            | Technology                                                        |
|------------------|-------------------------------------------------------------------|
| Backend API      | Java 21, Spring Boot 3.3, Spring Security, Spring Data JPA, Maven  |
| Judge Worker     | Java 21, Spring AMQP, Docker CLI (docker-out-of-docker)            |
| Frontend         | React 18, TypeScript, Vite, Tailwind CSS, Monaco Editor, Recharts |
| Database         | PostgreSQL 16 (Flyway migrations)                                  |
| Cache            | Redis 7                                                            |
| Message Queue    | RabbitMQ 3.13                                                      |
| Auth             | JWT (jjwt), BCrypt                                                 |
| API Docs         | springdoc-openapi (Swagger UI)                                     |
| Testing          | JUnit 5, Mockito, AssertJ                                          |
| Containerization | Docker, Docker Compose                                             |

---

## Repository Layout

```
online-judge/
├── backend/            # Spring Boot REST API (clean architecture)
├── judge-worker/       # RabbitMQ consumer + Docker sandbox executor
│   └── sandbox/        # Dockerfiles for cpp/java/python sandboxes
├── frontend/           # React + TypeScript + Tailwind SPA
├── docs/               # Architecture, API, DB schema, ER diagram, deployment...
├── docker-compose.yml  # Full multi-container orchestration
├── .env.example        # Environment variable template
└── README.md
```

A full folder tree is documented in [`docs/FOLDER_STRUCTURE.md`](docs/FOLDER_STRUCTURE.md).

---

## Quick Start (Docker Compose)

**Prerequisites:** Docker & Docker Compose, and a host Docker daemon the worker can use.

```bash
# 1. Clone and configure
git clone <your-repo-url> online-judge
cd online-judge
cp .env.example .env          # then edit secrets in .env

# 2. Build the language sandbox images (used by the judge worker)
./judge-worker/sandbox/build-images.sh

# 3. Launch the whole stack
docker compose up --build -d

# 4. Open the app
#    Frontend:     http://localhost:5173
#    API + Swagger http://localhost:8080/swagger-ui.html
#    RabbitMQ UI   http://localhost:15672
```

A bootstrap admin account is created on first start from the `OJ_ADMIN_*` variables in `.env`
(default `admin` / `Admin@12345` — **change these**). Three demo problems are seeded automatically.

> **Note on judging:** the worker launches sibling Docker containers via the mounted host
> Docker socket and a bind mount at `/tmp/oj-judge`. See
> [`docs/DEPLOYMENT.md`](docs/DEPLOYMENT.md) and [`docs/TROUBLESHOOTING.md`](docs/TROUBLESHOOTING.md)
> for platform-specific notes (Linux host recommended).

---

## Local Development

**Backend**
```bash
cd backend
# requires JDK 21 + Maven, and Postgres/Redis/RabbitMQ running (e.g. via compose)
mvn spring-boot:run   # http://localhost:8080
```

**Judge worker**
```bash
cd judge-worker
mvn spring-boot:run   # needs Docker + the sandbox images built
```

**Frontend**
```bash
cd frontend
npm install
npm run dev           # http://localhost:5173
```

---

## Judging Pipeline

```
Submission (API) → persist (PENDING) → publish job to RabbitMQ
      → Judge Worker consumes → write source to workspace
      → create sandbox container → compile → run against each test case
      → compare output → aggregate verdict → publish result to RabbitMQ
      → API consumes result → update submission + solved set + contest/leaderboard
```

Verdicts short-circuit on the first failing test. Time/memory usage is aggregated as the max
across all executed cases. Full detail in [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md).

---

## Security Model

- **Password hashing:** BCrypt (cost 12)
- **Auth:** stateless JWT; short-lived access tokens + rotating refresh tokens (reuse detection revokes the family)
- **RBAC:** method + URL security; admin endpoints require `ROLE_ADMIN`
- **Sandbox isolation** for every execution:
  `--network none` (no internet), `--memory`/`--memory-swap` (hard cap), `--cpus` (CPU quota),
  `--pids-limit` (fork-bomb guard), `--cap-drop ALL`, `--security-opt no-new-privileges`,
  non-root user, and an execution `timeout`
- **Input validation** via Bean Validation on every request DTO
- **SQL injection** prevented by parameterized JPA queries
- **XSS/headers** handled by the frontend nginx security headers and JSON-only API
- **Output limit** enforced to prevent disk/memory exhaustion from runaway output

Details in [`docs/SECURITY.md`](docs/SECURITY.md).

---

## API & Documentation

- Interactive Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- A complete endpoint reference lives in [`docs/API.md`](docs/API.md).

---

## Testing

```bash
cd backend      && mvn test    # service unit tests (JUnit 5 + Mockito)
cd judge-worker && mvn test    # judging pipeline + output comparator tests
cd frontend     && npm run build   # type-checks the SPA
```

---

## Further Documentation

| Document | Contents |
|----------|----------|
| [ARCHITECTURE.md](docs/ARCHITECTURE.md) | System design, components, data flow |
| [API.md](docs/API.md) | Full REST endpoint reference |
| [DATABASE.md](docs/DATABASE.md) | Schema, relationships, constraints, indexes |
| [ER_DIAGRAM.md](docs/ER_DIAGRAM.md) | Entity-relationship diagram (Mermaid) |
| [SECURITY.md](docs/SECURITY.md) | Threat model & controls |
| [DEPLOYMENT.md](docs/DEPLOYMENT.md) | Production deployment (Compose / AWS / Render) |
| [FOLDER_STRUCTURE.md](docs/FOLDER_STRUCTURE.md) | Full project tree |
| [TROUBLESHOOTING.md](docs/TROUBLESHOOTING.md) | Common issues & fixes |
| [FUTURE_IMPROVEMENTS.md](docs/FUTURE_IMPROVEMENTS.md) | Roadmap |

## License

MIT — see individual file headers.
