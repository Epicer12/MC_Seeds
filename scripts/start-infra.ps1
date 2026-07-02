# Starts Redis + Mongo for local development (requires Docker).
# Usage: .\scripts\start-infra.ps1

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)

Set-Location $Root

if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Host "Docker is not installed or not on PATH."
    Write-Host "Install Docker Desktop, or run Redis/Mongo natively (see INFRASTRUCTURE.md)."
    exit 1
}

Write-Host "Starting Redis (6379) and MongoDB (27017)..."
docker compose up -d

Write-Host ""
Write-Host "Waiting for health checks..."
Start-Sleep -Seconds 3
docker compose ps

Write-Host ""
Write-Host "Next steps:"
Write-Host "  1. Set GlassFish JVM options: -DMCSEED_JOB_STORE=redis -DMCSEED_REDIS_HOST=localhost"
Write-Host "  2. Redeploy mc-seed-platform WAR"
Write-Host "  3. GET /api/v1/health should show jobStore=redis, redis=up"
