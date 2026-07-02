# WSO2 API Manager — MC Seed Platform (Windows)

WSO2 APIM sits in front of GlassFish as the public API gateway.

```text
Browser / frontend  →  WSO2 Gateway (:8280 HTTP or :8243 HTTPS)
                            ↓
                     GlassFish (:8080/mc-seed-platform/api/v1/...)
                            ↓
                     Memurai / Redis (jobs)
```

## Prerequisites

| Requirement | Notes |
|-------------|--------|
| **JDK 17** | Set `JAVA_HOME`; WSO2 APIM 4.x requires JDK 11 or 17 |
| **~4 GB RAM** | APIM alone; close heavy apps if needed |
| **~1 GB disk** | WSO2 ZIP extract + logs |
| **GlassFish running** | Backend at `http://localhost:8080/mc-seed-platform` |
| **Memurai** (optional) | Redis jobs — already configured |

No Docker required.

---

## 1. Install WSO2 API Manager

1. Download **WSO2 API Manager 4.x** (ZIP): [https://wso2.com/api-manager/](https://wso2.com/api-manager/)
2. Extract to a short path, e.g. `C:\wso2am-4.3.0\`
3. Set `JAVA_HOME` to JDK 17
4. Start APIM:

```cmd
cd C:\wso2am-4.3.0\bin
api-manager.bat --run
```

First start takes several minutes. Wait until the console shows the server is ready.

### Default URLs

| Portal | URL |
|--------|-----|
| **Publisher** (create APIs) | https://localhost:9443/publisher |
| **Developer Portal** | https://localhost:9443/devportal |
| **Gateway HTTP** | http://localhost:8280 |
| **Gateway HTTPS** | https://localhost:8243 |
| **Admin login** | `admin` / `admin` |

Accept the self-signed certificate warning in the browser for `:9443` and `:8243`.

---

## 2. Verify backend (before WSO2)

GlassFish must respond directly:

```text
http://localhost:8080/mc-seed-platform/api/v1/health
```

---

## 3. Create the API in Publisher

1. Open **https://localhost:9443/publisher** → login `admin` / `admin`
2. **Create API** → **Import OpenAPI Definition**
3. Choose **OpenAPI File** → select:

```text
MC_Seeds\docs\wso2\openapi.yaml
```

4. Set these values when prompted:

| Field | Value |
|-------|--------|
| **Name** | MC Seed Platform |
| **Context** | `/mcseed` |
| **Version** | `1.0.0` |
| **Endpoint** | `http://localhost:8080/mc-seed-platform/api/v1` |

5. **Create** — WSO2 imports all resources (`/health`, `/seeds/query`, `/loot/...`).

### Endpoint configuration

After import, open the API → **Endpoints**:

- **Production/Sandbox URL:** `http://localhost:8080/mc-seed-platform/api/v1`
- Save

WSO2 maps gateway `/mcseed/1.0.0/health` → backend `http://localhost:8080/mc-seed-platform/api/v1/health`.

---

## 4. Rate limiting (recommended)

Protect expensive seed searches.

1. In Publisher, open your API → **Resources**
2. Select **POST** `/seeds/query` → **Operation Policies** (or **Rate Limiting** depending on APIM version)
3. Assign a throttle policy, e.g.:
   - **10 requests per minute** per IP (Unauthenticated)
4. For other GET endpoints, a higher limit is fine (e.g. 60/min)

Alternatively create a custom policy in **Admin Portal** → **Rate Limiting Policies**.

---

## 5. CORS (for frontend via gateway)

If the React app calls the gateway from `http://localhost:5173`:

1. Publisher → your API → **Runtime** → **CORS**
2. Enable CORS
3. Allow origins: `http://localhost:5173` (or `*` for local dev only)
4. Allow methods: `GET, POST, OPTIONS`
5. Allow headers: `Content-Type, Accept, Authorization`

Save and redeploy the API.

---

## 6. Publish to gateway

1. Publisher → **Lifecycle** → **Publish**
2. API state becomes **Published**

---

## 7. Test the gateway

Use **HTTP** gateway first (no certificate issues):

```powershell
curl http://localhost:8280/mcseed/1.0.0/health
```

Expected: same JSON as GlassFish direct, including `"infrastructure"`.

Submit a search:

```powershell
curl -X POST http://localhost:8280/mcseed/1.0.0/seeds/query `
  -H "Content-Type: application/json" `
  -d "{\"version\":\"1.17.1\",\"constraints\":{\"operator\":\"AND\",\"clauses\":[{\"type\":\"structure_near_spawn\",\"structure\":\"desert_pyramid\",\"maxDistanceBlocks\":300}]},\"search\":{\"maxResults\":1,\"maxSeedsToCheck\":50000,\"requireBiomeAndTerrain\":true}}"
```

Or run the helper script from repo root:

```powershell
.\scripts\test-wso2-gateway.ps1
```

---

## 8. Point the frontend at WSO2

### Option A — via WSO2 gateway (production-like)

1. Copy `frontend/.env.wso2.example` to `frontend/.env.local`:

```env
VITE_API_ROOT=http://localhost:8280/mcseed/1.0.0
```

2. Restart Vite:

```powershell
cd frontend
npm run dev
```

The app calls `http://localhost:8280/mcseed/1.0.0/health` etc.

### Option B — direct to GlassFish (default, no WSO2)

Leave `VITE_API_ROOT` unset. Vite proxies `/api` → GlassFish (unchanged).

---

## Architecture summary

| Mode | Frontend API base | Use when |
|------|-------------------|----------|
| **Direct** | `/api/v1` (Vite proxy) | Daily dev, no WSO2 running |
| **Gateway** | `http://localhost:8280/mcseed/1.0.0` | Demo, WSO2 requirement, rate limits |

---

## Troubleshooting

| Problem | Fix |
|---------|-----|
| Gateway 404 | API not Published; check context/version (`/mcseed/1.0.0`) |
| Gateway 500 / timeout | GlassFish not running or wrong endpoint URL |
| CORS error in browser | Enable CORS on API in Publisher |
| HTTPS certificate error | Use HTTP gateway `:8280` for local dev |
| `9099` port conflict | Another process using APIM ports — change in `deployment.toml` |
| APIM won't start | Check `JAVA_HOME`, need JDK 17, check `%APIM_HOME%\repository\logs\wso2carbon.log` |

### Logs

```text
%APIM_HOME%\repository\logs\wso2carbon.log
```

---

## Ports reference (default APIM 4.x)

| Port | Service |
|------|---------|
| 9443 | Publisher / Dev Portal / Admin (HTTPS) |
| 8280 | Gateway (HTTP) |
| 8243 | Gateway (HTTPS) |
| 8080 | GlassFish (backend — separate) |

Run **either** GlassFish or ensure they don't conflict — both use 8080 by default!  
If WSO2 also binds 8080, change the GlassFish HTTP port in the admin console (WSO2 gateway is typically **8280**, management **9443**). Verify ports for your APIM version.

---

## Hosted deployment (WSO2 required)

For a **public website**, all API traffic must use WSO2. GlassFish stays internal.

```text
Internet → HTTPS (443) → WSO2 Gateway → http://127.0.0.1:8080/mc-seed-platform/api/v1
```

### Build hosted WAR

Set the public gateway URL when building the frontend into the WAR:

```powershell
mvn -f mc-seed-platform/pom.xml package -DskipTests `
  "-Dvite.api.root=https://api.yourdomain.com/mcseed/1.0.0"
```

Deploy the WAR on GlassFish (not public). Publish the same API in WSO2 with backend `http://127.0.0.1:8080/mc-seed-platform/api/v1`.

### nginx single-domain example (optional)

```text
https://yourdomain.com/mc-seed-platform/  → proxy → GlassFish (UI)
https://yourdomain.com/mcseed/1.0.0/      → proxy → WSO2 gateway (API)
```

Enable **CORS** on the WSO2 API for `https://yourdomain.com`.

### Hosted checklist

- WSO2 APIM running with API published
- Rate limits on `POST /seeds/query`
- TLS certificate (Let's Encrypt)
- Firewall: only 443 public; 8080/6379/27017 internal
- Redis + Mongo on server; GlassFish JVM flags set

See [docs/RELEASE.md](../RELEASE.md) for the full hosted guide.

---

## Next steps

- Tune rate-limit policies for production
- Point DNS at your VPS
- See [docs/RELEASE.md](../RELEASE.md) for production deployment
