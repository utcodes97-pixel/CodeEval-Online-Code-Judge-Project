# Security Model

## Authentication & Authorization
- **BCrypt** password hashing at cost factor 12.
- **JWT** stateless auth: HS256 access tokens (15 min default) and rotating refresh
  tokens (7 days). Refresh tokens are persisted; on reuse of a revoked token the entire
  token family for that user is revoked (theft mitigation). Password change/reset revokes
  all sessions.
- **RBAC**: `USER` and `ADMIN` roles enforced both at the URL layer (Spring Security
  matchers) and via `@EnableMethodSecurity`. Admin routes live under `/api/admin/**`.
- A JSON `401`/`403` is returned (never an HTML redirect) via custom entry-point and
  access-denied handlers.

## Sandbox Isolation (untrusted code execution)
Every compilation and execution runs in a disposable Docker container with:

| Control | Flag / mechanism | Purpose |
|---------|------------------|---------|
| No network | `--network none` | Prevents internet access / exfiltration |
| Memory cap | `--memory`, `--memory-swap` (equal) | Hard RAM ceiling; OOM ⇒ MLE |
| CPU quota | `--cpus` | Bounds CPU usage |
| Process cap | `--pids-limit` | Fork-bomb protection |
| Drop privileges | `--cap-drop ALL`, `--security-opt no-new-privileges` | Minimizes kernel attack surface |
| Non-root | sandbox user (uid 1000) in images | No root inside container |
| Filesystem | single writable `/box` bind mount, ephemeral container | Isolation + auto-cleanup |
| Time limit | `timeout` around the run command | Enforces TLE |
| Output limit | byte cap while draining stdout | Prevents disk/memory exhaustion (OLE) |
| File descriptors | `--ulimit nofile` | Bounds fd usage |

Workspaces are created per submission and deleted after judging.

## Web Application Security
- **Input validation**: Jakarta Bean Validation on every request DTO; a global handler
  returns structured field errors.
- **SQL injection**: all data access is through parameterized Spring Data JPA queries; no
  string-concatenated SQL.
- **XSS**: the API is JSON-only; the frontend renders text (no `dangerouslySetInnerHTML`)
  and nginx sets `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`.
- **CSRF**: the API is stateless and token-based (no cookies used for auth), so CSRF does
  not apply; tokens are sent via the `Authorization` header. CORS is restricted to the
  configured origins.
- **Secrets**: all secrets (JWT key, DB/RabbitMQ credentials, admin bootstrap) are
  injected via environment variables; `.env` is git-ignored.

## Operational
- Actuator exposes only `health`/`info` publicly; other endpoints require auth.
- Expired refresh tokens are purged hourly.
