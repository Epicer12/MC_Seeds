# Start full website dev stack: Memurai, Mongo, GlassFish, WSO2, Vite.

param(
    [switch]$Rebuild,
    [switch]$SkipInfra,
    [switch]$ContinueWithoutWso2
)

. "$PSScriptRoot\dev-common.ps1"
$Config = Import-DevConfig
$Root = $Config.Root
$asadmin = Get-Asadmin -Config $Config
$pidState = @{}

Write-Host ""
Write-Host "MC Seed Platform - dev start (website mode)"
Write-Host "==========================================="
Write-Host ""

# 1-2. Infrastructure services
if (-not $SkipInfra) {
    if (-not (Start-WindowsService -Name $Config.MemuraiService -Label "Memurai")) { exit 1 }
    if (-not (Start-WindowsService -Name $Config.MongoService -Label "MongoDB")) { exit 1 }
} else {
    Write-DevStep "SKIP" "Infrastructure (-SkipInfra)"
}

# 3-5. GlassFish + JVM options
if (-not (Start-GlassFishDomain -Config $Config)) { exit 1 }
& "$PSScriptRoot\dev-setup-glassfish.ps1"
if ($LASTEXITCODE -ne 0) { exit 1 }

# 6. WAR build + deploy
$warPath = Get-WarPath -Root $Root
if ($Rebuild -or -not (Test-Path $warPath)) {
    Write-DevStep "..." "Building WAR..."
    & (Join-Path $Root "scripts\build-war.ps1")
    if ($LASTEXITCODE -ne 0) { exit 1 }
} elseif ($Config.AutoDeployWar) {
    Write-DevStep "SKIP" "WAR exists (use -Rebuild to force build): $warPath"
}

if ($Config.AutoDeployWar) {
    if (-not (Test-Path $warPath)) {
        Write-DevStep "FAIL" "WAR not found: $warPath"
        exit 1
    }
    Write-DevStep "..." "Deploying WAR to GlassFish..."
    $code = Invoke-Asadmin -Asadmin $asadmin deploy --force --name mc-seed-platform --contextroot mc-seed-platform $warPath
    if ($code -ne 0) {
        Write-DevStep "FAIL" "asadmin deploy failed (exit $code)"
        exit 1
    }
    Write-DevStep "OK" "WAR deployed"
}

# 7. Backend health
if (-not (Wait-ForHealth -Url $Config.BackendHealthUrl -Label "GlassFish API" -TimeoutSec 120)) {
    exit 1
}

# 8. WSO2 APIM
if (Test-PortOpen -Port 8280) {
    Write-DevStep "SKIP" "WSO2 gateway port 8280 already in use (assuming APIM running)"
} else {
    $apimBat = Join-Path $Config.ApimHome "bin\api-manager.bat"
    Write-DevStep "..." "Starting WSO2 APIM (new window, may take several minutes)..."
    $wso2Proc = Start-Process -FilePath "cmd.exe" `
        -ArgumentList "/c", "`"$apimBat`" --run" `
        -WorkingDirectory (Join-Path $Config.ApimHome "bin") `
        -WindowStyle Minimized `
        -PassThru
    $pidState.wso2Pid = $wso2Proc.Id
    Write-DevStep "OK" "WSO2 started (wrapper PID $($wso2Proc.Id))"
}

# 9. Gateway health (WSO2 can take 10+ min on first start)
if (-not (Wait-ForWso2Gateway -Config $Config -TimeoutSec $Config.Wso2StartupTimeoutSec)) {
    Write-Host ""
    Write-Host "Hint: See docs\wso2\WSO2_APIM_SETUP.md"
    if (-not $ContinueWithoutWso2) {
        Write-Host "      To start Vite anyway while WSO2 finishes: dev-start.bat -ContinueWithoutWso2"
        exit 1
    }
    Write-DevStep "..." "Continuing without WSO2 (-ContinueWithoutWso2)"
}

# 10-11. Vite
Ensure-ViteEnv -GatewayRoot $Config.Wso2GatewayRoot -Root $Root

if (Test-PortOpen -Port 5173) {
    Write-DevStep "SKIP" "Vite already running on port 5173"
} else {
    $frontendDir = Join-Path $Root "frontend"
    Write-DevStep "..." "Starting Vite dev server..."
    $viteProc = Start-Process -FilePath "cmd.exe" `
        -ArgumentList "/c", "npm run dev" `
        -WorkingDirectory $frontendDir `
        -WindowStyle Normal `
        -PassThru
    $pidState.vitePid = $viteProc.Id
    Write-DevStep "OK" "Vite started (wrapper PID $($viteProc.Id))"
    Start-Sleep -Seconds 3
}

if ($pidState.Count -gt 0) {
    Save-PidState -State $pidState
}

# 12. Summary
Write-Host ""
Write-Host "Ready:"
Write-Host "  UI (Vite):     $($Config.ViteUrl)"
Write-Host "  API (WSO2):    $($Config.Wso2GatewayRoot)"
Write-Host "  API (direct):  $($Config.BackendHealthUrl)"
Write-Host ""

if ($Config.OpenBrowser) {
    Start-Process $Config.ViteUrl
    Write-DevStep "OK" "Browser opened"
}

Write-Host "Stop everything with: dev-stop.bat"
