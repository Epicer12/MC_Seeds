# Local development (Windows)

Optional PowerShell helpers for running Memurai, MongoDB, GlassFish, WSO2, and the Vite dev server together.

## One-time setup

1. Copy `config/dev.local.ps1.example` to `config/dev.local.ps1`
2. Set paths for GlassFish, WSO2 APIM, and JDK 21
3. Run:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/dev/dev-setup.ps1
```

Or use `dev-setup.bat` at the repo root.

## Daily workflow

Start WSO2 manually if the automated start is unreliable on your machine, then:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/dev/dev-start.ps1
```

Stop:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/dev/dev-stop.ps1
```

Status:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/dev/dev-status.ps1
```

## URLs

| Service | URL |
|---------|-----|
| Vite UI | http://localhost:5173 |
| API (WSO2) | http://localhost:8280/mcseed/1.0.0 |
| API (direct) | http://localhost:8080/mc-seed-platform/api/v1 |
| Backend health | http://localhost:8080/mc-seed-platform/api/v1/health |

## Frontend API mode

Default: Vite proxies `/api` to GlassFish.

For WSO2 gateway dev, copy `frontend/.env.wso2.example` to `frontend/.env.local`:

```env
VITE_API_ROOT=http://localhost:8280/mcseed/1.0.0
```

## Flags

```powershell
# Rebuild WAR before deploy
powershell -File scripts/dev/dev-start.ps1 -Rebuild

# Skip Memurai/Mongo service start
powershell -File scripts/dev/dev-start.ps1 -SkipInfra

# Start Vite even if WSO2 is still booting
powershell -File scripts/dev/dev-start.ps1 -ContinueWithoutWso2
```

## WSO2

First-time setup: [wso2/WSO2_APIM_SETUP.md](wso2/WSO2_APIM_SETUP.md)

Increase `$Wso2StartupTimeoutSec` in `config/dev.local.ps1` if the gateway needs more than 15 minutes on first boot.

## Requirements

- JDK 21 for GlassFish (JDK 25 is not supported)
- WSO2 APIM 4.x installed separately
- Memurai or Redis, MongoDB as Windows services (or start manually)
