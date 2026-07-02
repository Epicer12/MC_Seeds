# Checks backend health (GlassFish direct).
# Usage: .\scripts\check-health.ps1

$ErrorActionPreference = "Stop"
$Url = $env:HEALTH_URL
if (-not $Url) {
    $Url = "http://localhost:8080/mc-seed-platform/api/v1/health"
}

Write-Host "GET $Url"
try {
    $response = Invoke-RestMethod -Uri $Url -Method Get
    $response | ConvertTo-Json -Depth 5
} catch {
    Write-Host "FAILED: $_"
    Write-Host "Is GlassFish running with mc-seed-platform deployed?"
    exit 1
}
