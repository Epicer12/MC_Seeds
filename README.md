# MC Seed Platform

Constraint-based Minecraft seed search for Java Edition 1.17 and below. The backend evaluates structure placement and chest loot from official loot tables; the React UI builds queries and displays matching seeds.

## Stack

| Layer | Technology |
|-------|------------|
| Backend | Jakarta EE 10, JAX-RS, CDI (GlassFish / Payara) |
| Frontend | React 19, TypeScript, Vite |
| Jobs | Redis (Memurai or Docker) |
| Persistence | MongoDB (optional query cache and job archive) |
| API gateway | WSO2 API Manager (optional, for gateway deployments) |

## Repository layout

```text
mc-seed-platform/   Jakarta EE WAR (API + bundled production UI)
frontend/             React source (dev server and Maven build input)
docs/                 Deployment and WSO2 setup
scripts/              Build and local dev helpers
config/               Local path templates (copy dev.local.ps1.example)
```

## Prerequisites

- JDK 17 or 21 (GlassFish 7; avoid JDK 25 for the app server)
- Maven 3.8+
- Node.js 18+ (frontend dev and WAR build)
- GlassFish 7 or Payara 6+
- Redis and MongoDB for production-like local runs (see [INFRASTRUCTURE.md](INFRASTRUCTURE.md))

## Build

```bash
# WAR with UI (API uses relative /api/v1 in the bundle)
mvn -f mc-seed-platform/pom.xml package -DskipTests

# WAR with WSO2 gateway URL baked into the UI
mvn -f mc-seed-platform/pom.xml package -DskipTests -Pwso2
```

Deploy `mc-seed-platform/target/mc-seed-platform.war` to GlassFish. Context root: `/mc-seed-platform`.

## Local development

**Backend:** run or deploy the WAR on GlassFish with Redis/Mongo JVM flags (see [INFRASTRUCTURE.md](INFRASTRUCTURE.md)).

**Frontend:**

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api` to GlassFish unless `VITE_API_ROOT` is set in `.env.local` (for WSO2 gateway dev).

**Helper scripts:** see [docs/DEV.md](docs/DEV.md) for optional PowerShell automation on Windows.

## API

Base path: `/mc-seed-platform/api/v1`

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/health` | GET | Service and infrastructure status |
| `/platform` | GET | Supported versions and structures |
| `/loot/catalog` | GET | Loot tables for a structure |
| `/loot/validate` | POST | Validate item requirements against loot JSON |
| `/seeds/query` | POST | Submit async seed search job |
| `/seeds/query/{jobId}` | GET | Job status and results |

OpenAPI for WSO2 import: [docs/wso2/openapi.yaml](docs/wso2/openapi.yaml)

## Documentation

- [INFRASTRUCTURE.md](INFRASTRUCTURE.md) — Redis, Mongo, WSO2, configuration
- [docs/DEV.md](docs/DEV.md) — Windows dev environment setup
- [docs/RELEASE.md](docs/RELEASE.md) — production WAR and hosting notes
- [docs/wso2/WSO2_APIM_SETUP.md](docs/wso2/WSO2_APIM_SETUP.md) — WSO2 API Manager on Windows

## Tests

```bash
mvn -f mc-seed-platform/pom.xml test -Pskip-frontend
```
