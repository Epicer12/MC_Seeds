# Infrastructure

## Overview

The platform uses an in-process or Redis-backed job queue for seed searches. MongoDB optionally caches duplicate queries and archives completed jobs. WSO2 API Manager can sit in front of the REST API for gateway deployments.

## Deployment modes

| Mode | UI | API entry |
|------|-----|-----------|
| WAR on GlassFish | `/mc-seed-platform/` | Same host `/api/v1` |
| WAR + WSO2 gateway | `/mc-seed-platform/` | WSO2 public URL (build with `-Pwso2`) |
| Vite dev server | `:5173` | Proxy to GlassFish or `.env.local` → WSO2 |

Build a production WAR:

```powershell
mvn -f mc-seed-platform/pom.xml package -DskipTests
```

## GlassFish JVM options

Add to **server-config** (not default-config):

```
-DMCSEED_JOB_STORE=redis
-DMCSEED_REDIS_HOST=localhost
-DMCSEED_MONGO_ENABLED=true
-DMCSEED_MONGO_URI=mongodb://localhost:27017
-DMCSEED_MONGO_DATABASE=mcseed
```

Health check: `GET /mc-seed-platform/api/v1/health`

Expected fields when services are up: `"jobStore": "redis"`, `"redis": "up"`, `"mongo": "up"`.

## Redis

Memurai or Redis on port 6379. Alternative: `docker compose up -d` (Redis + Mongo only).

Without Redis, jobs run in memory (`MCSEED_JOB_STORE=memory`) and are lost on restart.

## MongoDB

When `MCSEED_MONGO_ENABLED=true`:

- **Query cache** — identical `POST /seeds/query` bodies reuse an existing job
- **Job archive** — completed jobs stored in `query_jobs`

## WSO2 API Manager

Gateway (local default): `http://localhost:8280/mcseed/1.0.0`  
Backend endpoint in Publisher: `http://localhost:8080/mc-seed-platform/api/v1`

Setup: [docs/wso2/WSO2_APIM_SETUP.md](docs/wso2/WSO2_APIM_SETUP.md)

## Configuration

| Variable | Default | Description |
|----------|---------|-------------|
| `MCSEED_JOB_STORE` | `memory` | `memory` or `redis` |
| `MCSEED_REDIS_HOST` | `localhost` | Redis host |
| `MCSEED_MONGO_ENABLED` | `false` | Enable Mongo cache and archive |
| `MCSEED_MONGO_URI` | `mongodb://localhost:27017` | Mongo connection string |
| `MCSEED_MONGO_CACHE_TTL_DAYS` | `7` | Query cache TTL |

Copy [.env.example](.env.example) for reference; GlassFish reads these as JVM system properties.

## Troubleshooting

| Symptom | Fix |
|---------|-----|
| UI assets 404 | Rebuild WAR; production Vite base is `/mc-seed-platform/` |
| `mongo: down` | Start MongoDB; enable `MCSEED_MONGO_ENABLED` |
| `redis: down` | Start Memurai or Redis |
| WSO2 900902 | Disable API security for local dev or configure API keys |
| GlassFish won't start | Use JDK 21, not JDK 25 |

Local dev automation: [docs/DEV.md](docs/DEV.md)
