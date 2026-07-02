# One-time dev environment setup: create config, validate paths, configure GlassFish JVM.

. "$PSScriptRoot\dev-common.ps1"
$Root = Get-DevRoot
$configPath = Get-DevConfigPath
$example = Join-Path $Root "config\dev.local.ps1.example"

Write-Host ""
Write-Host "MC Seed Platform - dev setup"
Write-Host "============================"
Write-Host ""

if (-not (Test-Path $configPath)) {
    if (-not (Test-Path $example)) {
        Write-DevStep "FAIL" "Missing $example"
        exit 1
    }
    Copy-Item $example $configPath
    Write-DevStep "OK" "Created config\dev.local.ps1 from example"
    Write-Host ""
    Write-Host "IMPORTANT: Edit config\dev.local.ps1 with your GlassFish and WSO2 paths."
    Write-Host "           Then run dev-setup.bat again (or dev-start.bat)."
    Write-Host ""
    exit 0
}

$Config = Import-DevConfig
Write-DevStep "OK" "Config loaded"
Write-DevStep "OK" "GlassFish: $($Config.GlassFishHome)"
Write-DevStep "OK" "WSO2 APIM: $($Config.ApimHome)"

& "$PSScriptRoot\dev-setup-glassfish.ps1"
if ($LASTEXITCODE -ne 0) { exit 1 }

Ensure-ViteEnv -GatewayRoot $Config.Wso2GatewayRoot -Root $Root

Write-Host ""
Write-DevStep "OK" "Setup complete. Run dev-start.bat to start everything."
