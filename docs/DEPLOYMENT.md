# Deployment Guide

## 1. Docker Compose (single host — recommended for demo & staging)

**Prerequisites:** a Linux host with Docker Engine + Compose plugin. A Linux host is
strongly recommended because the judge worker launches sibling containers through the
host Docker socket and bind-mounts `/tmp/oj-judge`.

```bash
cp .env.example .env
#   Edit .env: set strong POSTGRES_PASSWORD, RABBITMQ_DEFAULT_PASS,
#   a Base64 256-bit JWT_SECRET, and OJ_ADMIN_PASSWORD.

# Build the sandbox images once (must exist on the host running the worker):
./judge-worker/sandbox/build-images.sh

docker compose up --build -d
docker compose ps
docker compose logs -f backend
```

Services:
- Frontend: `http://<host>:5173`
- API/Swagger: `http://<host>:8080/swagger-ui.html`
- RabbitMQ management: `http://<host>:15672`

### Generating a JWT secret
```bash
openssl rand -base64 48
```
Put the value in `JWT_SECRET`.

## 2. Environment Variables

All configuration is environment-driven (see `.env.example`). Key groups:

- **Postgres:** `POSTGRES_DB/USER/PASSWORD/PORT`
- **Redis:** `REDIS_PORT`
- **RabbitMQ:** `RABBITMQ_DEFAULT_USER/PASS`, ports
- **Backend:** `JWT_SECRET`, `JWT_*_EXPIRATION_MS`, `CORS_ALLOWED_ORIGINS`, `OJ_ADMIN_*`
- **Worker:** `JUDGE_CONCURRENCY`, `JUDGE_DEFAULT_TIME_LIMIT_MS`, `JUDGE_DEFAULT_MEMORY_LIMIT_MB`,
  `JUDGE_WORKER_SANDBOX_IMAGE_*`
- **Frontend:** `VITE_API_BASE_URL` (baked at build time)

## 3. Production hardening checklist

- [ ] Replace all default passwords and the JWT secret.
- [ ] Terminate TLS at a reverse proxy (nginx/Traefik/ALB); serve frontend + API over HTTPS.
- [ ] Point `VITE_API_BASE_URL` and `CORS_ALLOWED_ORIGINS` at your real domain.
- [ ] Use managed Postgres, Redis and RabbitMQ; remove the bundled ones from compose.
- [ ] Run multiple `judge-worker` replicas for throughput; keep each on a host with Docker.
- [ ] Set resource limits (`deploy.resources`) per service.
- [ ] Ship logs/metrics (Actuator `/actuator/prometheus`) to your observability stack.

## 4. AWS (reference topology)

- **Frontend:** build (`npm run build`) → host `dist/` on S3 + CloudFront, or run the nginx
  image on ECS Fargate.
- **Backend:** container image on **ECS Fargate** (or EKS) behind an ALB; autoscale on CPU.
- **Judge worker:** ECS on **EC2** launch type (needs Docker daemon access) or dedicated
  EC2 ASG — Fargate cannot launch sibling Docker containers. Alternatively refactor the
  executor to a per-job Fargate task or Firecracker microVM.
- **Postgres:** Amazon RDS for PostgreSQL. **Redis:** ElastiCache. **RabbitMQ:** Amazon MQ.
- **Secrets:** AWS Secrets Manager / SSM Parameter Store injected as env vars.

## 5. Render (reference)

- Backend & worker as **Docker web/background services**; Postgres and Redis as Render
  managed add-ons; RabbitMQ via CloudAMQP. Frontend as a **Static Site** (`npm run build`,
  publish `dist`). Note the worker's Docker-in-Docker requirement may need a provider that
  grants Docker access; otherwise deploy the worker on a small EC2/VM.

## 6. Database migrations

Flyway runs automatically on backend startup (`spring.flyway.enabled=true`). To add schema
changes, create a new `V3__*.sql` (never edit applied migrations).
