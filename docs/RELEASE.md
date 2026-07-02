# Production build and deployment

## Build WAR

```powershell
# Direct API (same-origin /api/v1 in the UI bundle)
mvn -f mc-seed-platform/pom.xml package -DskipTests

# UI calls WSO2 gateway (set URL in pom profile or -Dvite.api.root)
mvn -f mc-seed-platform/pom.xml package -DskipTests -Pwso2
```

Or on Windows:

```powershell
.\scripts\build-war.ps1
.\scripts\build-war.ps1 -Wso2
```

Deploy `mc-seed-platform/target/mc-seed-platform.war` to GlassFish. Context root: `/mc-seed-platform`.

## Hosted deployment

Public traffic should go through WSO2 API Manager. GlassFish, Redis, and Mongo stay on a private network or localhost.

```text
Internet → HTTPS → WSO2 Gateway → http://127.0.0.1:8080/mc-seed-platform/api/v1
                 ↘ (optional) reverse proxy → GlassFish /mc-seed-platform/ (UI)
```

### Steps

1. Provision a server (JDK 21, Redis, MongoDB, GlassFish, WSO2 APIM).
2. Build the WAR with your public gateway URL:

   ```powershell
   mvn -f mc-seed-platform/pom.xml package -DskipTests `
     "-Dvite.api.root=https://yourdomain.com/mcseed/1.0.0"
   ```

3. Deploy the WAR on GlassFish (internal bind).
4. Import [wso2/openapi.yaml](wso2/openapi.yaml) in WSO2 Publisher; backend `http://127.0.0.1:8080/mc-seed-platform/api/v1`.
5. Enable CORS for your UI origin on the WSO2 API.
6. Terminate TLS at nginx or Caddy; expose only 443 publicly.
7. Set GlassFish JVM flags for Redis and Mongo (see [INFRASTRUCTURE.md](../INFRASTRUCTURE.md)).

### nginx example (single domain)

```text
/mc-seed-platform/   → GlassFish (UI + direct API if needed)
/mcseed/1.0.0/       → WSO2 gateway (API)
```

### Checklist

- [ ] WSO2 API published; rate limits on `POST /seeds/query`
- [ ] Frontend built with public `vite.api.root`
- [ ] Redis and Mongo enabled on GlassFish
- [ ] `GET https://<gateway>/mcseed/1.0.0/health` returns OK

## Verify build

```powershell
jar tf mc-seed-platform\target\mc-seed-platform.war | findstr index.html
.\scripts\check-health.ps1
```
