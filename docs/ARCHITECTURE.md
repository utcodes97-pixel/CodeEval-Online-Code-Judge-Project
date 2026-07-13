# Architecture

## Overview

The platform is composed of four independently deployable services plus three
infrastructure components, orchestrated with Docker Compose.

| Service | Responsibility |
|---------|----------------|
| **frontend** | React SPA served by nginx; talks to the API over REST + JWT |
| **backend** | Stateless Spring Boot REST API; owns all persistence and business rules |
| **judge-worker** | Consumes judging jobs, executes code in Docker sandboxes, publishes verdicts |
| **postgres** | Primary relational store |
| **redis** | Caching (problems, languages, leaderboards) |
| **rabbitmq** | Asynchronous work queue between the API and the worker |

The backend and worker are deliberately decoupled through RabbitMQ so that judging
(CPU-heavy, slow, untrusted) never blocks API request threads and can be scaled
horizontally by simply running more worker replicas.

## Backend — Clean Layered Architecture

Each feature is a self-contained package (`auth`, `user`, `problem`, `submission`,
`contest`, `leaderboard`, `dashboard`, `language`, `admin`) following the same layering:

```
Controller  →  Service  →  Repository  →  Database
    │             │
    │             └── Mapper (Entity ⇄ DTO)
    └── DTO (request/response records, Bean-Validation annotated)
```

Cross-cutting concerns live in dedicated packages:

- `config/` — Security, OpenAPI, Redis cache, RabbitMQ topology, Jackson, async & scheduling, admin bootstrap
- `security/` — JWT service, authentication filter, principal, entry points, `SecurityUtils`
- `common/` — API envelopes (`ApiResponse`, `PagedResponse`), exceptions + `GlobalExceptionHandler`, utilities

**Design principles applied:** SOLID, constructor injection everywhere, DTOs at the
boundary (entities never leave the service layer), a single global exception handler
translating domain exceptions to HTTP status codes, and immutable Java `record` DTOs.

## Submission & Judging Data Flow

1. `POST /api/submissions` — the API validates the problem/language/contest rules,
   persists the submission as `PENDING`, increments the problem's submission counter,
   and publishes a **self-contained** `SubmissionJobMessage` (including all test cases)
   to the `oj.submission.exchange`.
2. The **judge worker** consumes the job with a concurrent, manually-acknowledged
   listener. It writes the source to an isolated workspace directory.
3. It compiles once (for compiled languages) inside a disposable sandbox container.
4. It runs the program against each test case, feeding input on stdin, enforcing the
   time/memory/output/pids limits, and comparing normalized output.
5. It aggregates a `JudgeResultMessage` (verdict, score, max time/memory, passed count,
   failing index) and publishes it to the result queue.
6. The API's `ResultConsumer` applies the verdict: updates the submission, marks the
   problem solved for the user (first AC), updates the problem's accepted counter, and —
   for contest submissions — updates the per-problem state and recomputes the
   participant's leaderboard row.

### Reliability

- The submission queue is bound to a **dead-letter exchange**. A job that fails once is
  requeued for a single retry; a second failure publishes an `INTERNAL_ERROR` verdict and
  dead-letters the message, so a poison job can never loop forever.
- Result processing uses manual ack; a processing failure nacks to the DLQ.
- Prefetch = 1 with a bounded consumer pool gives fair, backpressured judging.

## Caching Strategy

Redis caches read-heavy, slowly-changing data:

| Cache | TTL | Invalidation |
|-------|-----|--------------|
| `languages` | 1h | rarely changes |
| `problems` | 5m | time-based |
| `leaderboard` | 15s | evicted on each participant recompute |

## Scaling Notes

- **Backend**: stateless → run N replicas behind a load balancer.
- **Judge worker**: stateless → scale replicas to increase judging throughput; RabbitMQ
  distributes jobs. Each replica needs Docker access.
- **Postgres/Redis/RabbitMQ**: use managed services in production.
