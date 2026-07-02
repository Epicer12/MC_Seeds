# Tests MC Seed API through WSO2 Gateway (HTTP).
# Prerequisites: WSO2 APIM running, API published at /mcseed/1.0.0, GlassFish backend up.
# Usage: .\scripts\test-wso2-gateway.ps1

$ErrorActionPreference = "Stop"
$GatewayBase = $env:WSO2_GATEWAY_URL
if (-not $GatewayBase) {
    $GatewayBase = "http://localhost:8280/mcseed/1.0.0"
}

Write-Host "Gateway base: $GatewayBase"
Write-Host ""

Write-Host "GET /health ..."
try {
    $health = Invoke-RestMethod -Uri "$GatewayBase/health" -Method Get
    $health | ConvertTo-Json -Depth 5
} catch {
    Write-Host "FAILED: $_"
    Write-Host "Is WSO2 running? Is the API published? See docs/wso2/WSO2_APIM_SETUP.md"
    exit 1
}

Write-Host ""
Write-Host "GET /platform (first 3 capabilities) ..."
$platform = Invoke-RestMethod -Uri "$GatewayBase/platform" -Method Get
Write-Host "scope: $($platform.scope)"
Write-Host "capabilities: $($platform.capabilities[0..2] -join ', ')..."

Write-Host ""
Write-Host "OK — gateway can reach GlassFish backend."
