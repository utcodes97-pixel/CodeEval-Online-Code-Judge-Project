# Troubleshooting

### Backend fails to start: Flyway validation / migration error
Ensure the database is empty on first run or matches the migration history. Never edit an
already-applied migration; add a new `V{n}__*.sql`. Check `SPRING_DATASOURCE_*` values.

### Backend can't connect to Postgres/Redis/RabbitMQ
Compose starts the API only after those pass health checks. If running services manually,
confirm hosts/ports and credentials via the `SPRING_*` env vars.

### Submissions stay `PENDING` forever
The judge worker isn't consuming or can't run Docker:
- `docker compose logs judge-worker` — look for connection or Docker errors.
- Confirm the worker container has the Docker socket mounted (`/var/run/docker.sock`).
- Confirm the sandbox images exist on the host: `docker images | grep oj-sandbox`.
  If missing, run `./judge-worker/sandbox/build-images.sh`.

### Every submission returns `INTERNAL_ERROR`
Usually the sandbox bind mount path doesn't resolve on the host. The worker writes to
`OJ_JUDGE_WORK_DIR` and mounts `OJ_JUDGE_HOST_WORK_DIR` into sandboxes — these must point
to the **same host directory**. In compose this is `/tmp/oj-judge` bind-mounted identically.

### Everything is `TIME_LIMIT_EXCEEDED`
- The host is under heavy load or CPU quota (`OJ_JUDGE_DEFAULT_CPUS`) is too low.
- Cold `docker run` startup latency can dominate very small limits; the run limit is the
  per-test `timeout`, but first-run image pulls are separate — pre-pull sandbox images.

### Java submissions fail with memory errors
Java carries JVM overhead; the seeded `languages.memory_factor` gives Java 2× the base
memory. Increase the problem's memory limit or the factor if needed.

### CORS errors in the browser
Add your frontend origin to `CORS_ALLOWED_ORIGINS` (comma-separated) and rebuild/restart
the backend.

### 401 immediately after login
Check the system clock (JWT exp is time-based) and that `JWT_SECRET` is identical across
restarts (a changed secret invalidates all tokens).

### Frontend build fails
Run `npm install` then `npm run build`. Ensure Node 20+. The build bakes
`VITE_API_BASE_URL`; set it before building the image.
