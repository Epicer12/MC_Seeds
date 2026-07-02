# Shared helpers for dev-start / dev-stop / dev-status.

$ErrorActionPreference = "Stop"

function Get-DevRoot {
    return (Resolve-Path (Join-Path $PSScriptRoot "..\..")).Path
}

function Get-DevConfigPath {
    return Join-Path (Get-DevRoot) "config\dev.local.ps1"
}

function Get-PidFilePath {
    $dir = Join-Path (Get-DevRoot) ".dev"
    if (-not (Test-Path $dir)) {
        New-Item -ItemType Directory -Path $dir -Force | Out-Null
    }
    return Join-Path $dir "pids.json"
}

function Set-GlassFishJavaEnv {
    param([string]$JavaHome)
    if (-not $JavaHome) { return }
    if (-not (Test-Path $JavaHome)) {
        Write-DevStep "FAIL" "JavaHome not found: $JavaHome (GlassFish needs JDK 17 or 21, not JDK 25)"
        exit 1
    }
    $env:JAVA_HOME = $JavaHome
    $env:AS_JAVA = $JavaHome
}

function Import-DevConfig {
    $path = Get-DevConfigPath
    if (-not (Test-Path $path)) {
        Write-Host "[FAIL] Missing config: $path"
        Write-Host "       Copy config\dev.local.ps1.example to config\dev.local.ps1"
        Write-Host "       Edit paths, then run dev-setup.bat"
        exit 1
    }
    . $path

    $javaHome = $JavaHome
    if (-not $javaHome -and (Test-Path "C:\Program Files\Java\jdk-21.0.10")) {
        $javaHome = "C:\Program Files\Java\jdk-21.0.10"
    }

    if (-not $GlassFishHome -or -not (Test-Path (Join-Path $GlassFishHome "bin\asadmin.bat"))) {
        Write-Host "[FAIL] GlassFish not found at: $GlassFishHome"
        Write-Host "       Set `$GlassFishHome in config\dev.local.ps1 (must contain bin\asadmin.bat)"
        exit 1
    }
    if (-not $ApimHome -or -not (Test-Path (Join-Path $ApimHome "bin\api-manager.bat"))) {
        Write-Host "[FAIL] WSO2 APIM not found at: $ApimHome"
        Write-Host "       Set `$ApimHome in config\dev.local.ps1"
        exit 1
    }

    Set-GlassFishJavaEnv -JavaHome $javaHome

    return @{
        Root              = Get-DevRoot
        GlassFishHome     = $GlassFishHome
        GlassFishDomain   = if ($GlassFishDomain) { $GlassFishDomain } else { "domain1" }
        JavaHome          = $javaHome
        ApimHome          = $ApimHome
        MemuraiService    = if ($MemuraiService) { $MemuraiService } else { "Memurai" }
        MongoService      = if ($MongoService) { $MongoService } else { "MongoDB" }
        AutoDeployWar     = if ($null -ne $AutoDeployWar) { [bool]$AutoDeployWar } else { $true }
        OpenBrowser       = if ($null -ne $OpenBrowser) { [bool]$OpenBrowser } else { $true }
        BackendHealthUrl  = if ($BackendHealthUrl) { $BackendHealthUrl } else { "http://localhost:8080/mc-seed-platform/api/v1/health" }
        GatewayHealthUrl  = if ($GatewayHealthUrl) { $GatewayHealthUrl } else { "http://localhost:8280/mcseed/1.0.0/health" }
        ViteUrl           = if ($ViteUrl) { $ViteUrl } else { "http://localhost:5173" }
        Wso2GatewayRoot   = if ($Wso2GatewayRoot) { $Wso2GatewayRoot } else { "http://localhost:8280/mcseed/1.0.0" }
        Wso2StartupTimeoutSec = if ($Wso2StartupTimeoutSec) { [int]$Wso2StartupTimeoutSec } else { 900 }
    }
}

function Write-DevStep {
    param([string]$Status, [string]$Message)
    Write-Host "[$Status] $Message"
}

function Test-PortOpen {
    param([int]$Port)
    try {
        $client = New-Object System.Net.Sockets.TcpClient
        $client.Connect("127.0.0.1", $Port)
        $client.Close()
        return $true
    } catch {
        return $false
    }
}

function Test-HttpHealth {
    param([string]$Url, [int]$TimeoutSec = 5)
    try {
        $response = Invoke-RestMethod -Uri $Url -Method Get -TimeoutSec $TimeoutSec
        return $null -ne $response
    } catch {
        return $false
    }
}

function Wait-ForWso2Gateway {
    param(
        $Config,
        [int]$TimeoutSec = 900
    )
    $gatewayUrl = $Config.GatewayHealthUrl
    $deadline = (Get-Date).AddSeconds($TimeoutSec)
    $started = Get-Date
    $lastProgress = [DateTime]::MinValue

    $mins = [math]::Round($TimeoutSec / 60)
    Write-DevStep "..." "Waiting for WSO2 gateway (up to $mins min). First start on Windows often takes 10+ minutes."

    while ((Get-Date) -lt $deadline) {
        $elapsed = [int]((Get-Date) - $started).TotalSeconds
        $portUp = Test-PortOpen -Port 8280

        if ($portUp -and (Test-HttpHealth -Url $gatewayUrl)) {
            Write-DevStep "OK" "WSO2 gateway ready (${elapsed}s): $gatewayUrl"
            return $true
        }

        if ($lastProgress.AddSeconds(30) -lt (Get-Date)) {
            if ($portUp) {
                Write-DevStep "..." "Port 8280 open (${elapsed}s / ${TimeoutSec}s) - waiting for API /health..."
            } else {
                Write-DevStep "..." "WSO2 still booting (${elapsed}s / ${TimeoutSec}s)..."
            }
            $lastProgress = Get-Date
        }
        Start-Sleep -Seconds 5
    }

    $elapsed = [int]((Get-Date) - $started).TotalSeconds
    if (Test-PortOpen -Port 8280) {
        Write-DevStep "FAIL" "WSO2 port 8280 is up but API health failed after ${elapsed}s: $gatewayUrl"
        Write-Host "       The server is running but the API may not be published yet."
        Write-Host "       Open Publisher https://localhost:9443/publisher and publish the mcseed API."
    } else {
        Write-DevStep "FAIL" "WSO2 did not open port 8280 within ${TimeoutSec}s"
        Write-Host "       Check: $($Config.ApimHome)\repository\logs\wso2carbon.log"
        Write-Host "       Or increase `$Wso2StartupTimeoutSec in config\dev.local.ps1"
    }
    return $false
}

function Wait-ForHealth {
    param(
        [string]$Url,
        [string]$Label,
        [int]$TimeoutSec = 120,
        [int]$IntervalSec = 3
    )
    $deadline = (Get-Date).AddSeconds($TimeoutSec)
    while ((Get-Date) -lt $deadline) {
        if (Test-HttpHealth -Url $Url) {
            Write-DevStep "OK" "$Label ready: $Url"
            return $true
        }
        Start-Sleep -Seconds $IntervalSec
    }
    Write-DevStep "FAIL" "$Label not ready after ${TimeoutSec}s: $Url"
    return $false
}

function Get-ServiceStatus {
    param([string]$Name)
    $svc = Get-Service -Name $Name -ErrorAction SilentlyContinue
    if (-not $svc) { return "missing" }
    return $svc.Status.ToString().ToLower()
}

function Start-WindowsService {
    param([string]$Name, [string]$Label)
    $status = Get-ServiceStatus -Name $Name
    if ($status -eq "running") {
        Write-DevStep "SKIP" "$Label already running ($Name)"
        return $true
    }
    if ($status -eq "missing") {
        Write-DevStep "FAIL" "$Label service not found: $Name"
        return $false
    }
    try {
        Start-Service -Name $Name -ErrorAction Stop
        Write-DevStep "OK" "$Label started ($Name)"
        return $true
    } catch {
        try {
            & net.exe start $Name 2>&1 | Out-Null
            if ((Get-ServiceStatus -Name $Name) -eq "running") {
                Write-DevStep "OK" "$Label started via net start ($Name)"
                return $true
            }
        } catch { }
        Write-DevStep "FAIL" "Could not start $Label ($Name). Try Run as Administrator."
        Write-Host "       $_"
        return $false
    }
}

function Stop-WindowsService {
    param([string]$Name, [string]$Label)
    $status = Get-ServiceStatus -Name $Name
    if ($status -ne "running") {
        Write-DevStep "SKIP" "$Label not running ($Name)"
        return
    }
    try {
        Stop-Service -Name $Name -Force -ErrorAction Stop
        Write-DevStep "OK" "$Label stopped ($Name)"
    } catch {
        try {
            & net.exe stop $Name 2>&1 | Out-Null
            Write-DevStep "OK" "$Label stopped via net stop ($Name)"
        } catch {
            Write-DevStep "FAIL" "Could not stop $Label ($Name). Try Run as Administrator."
        }
    }
}

function Get-Asadmin {
    param($Config)
    return Join-Path $Config.GlassFishHome "bin\asadmin.bat"
}

function Invoke-Asadmin {
    param(
        [Parameter(Mandatory)][string]$Asadmin,
        [Parameter(ValueFromRemainingArguments = $true)][string[]]$Args
    )
    $prev = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    $null = & $Asadmin @Args 2>&1
    $code = $LASTEXITCODE
    $ErrorActionPreference = $prev
    return $code
}

function Invoke-AsadminOutput {
    param(
        [Parameter(Mandatory)][string]$Asadmin,
        [Parameter(ValueFromRemainingArguments = $true)][string[]]$Args
    )
    $prev = $ErrorActionPreference
    $ErrorActionPreference = "Continue"
    $out = & $Asadmin @Args 2>&1 | Out-String
    $code = $LASTEXITCODE
    $ErrorActionPreference = $prev
    return @{ ExitCode = $code; Output = $out }
}

function Test-GlassFishDomainRunning {
    param($Config)
    if (Test-PortOpen -Port 8080) {
        if (Test-HttpHealth -Url $Config.BackendHealthUrl -TimeoutSec 3) {
            return $true
        }
    }
    $asadmin = Get-Asadmin -Config $Config
    $result = Invoke-AsadminOutput -Asadmin $asadmin list-domains
    return $result.Output -match "$($Config.GlassFishDomain)\s+running"
}

function Wait-ForGlassFishAdmin {
    param([int]$TimeoutSec = 120)
    $deadline = (Get-Date).AddSeconds($TimeoutSec)
    while ((Get-Date) -lt $deadline) {
        if (Test-PortOpen -Port 4848) {
            Write-DevStep "OK" "GlassFish admin port ready (4848)"
            return $true
        }
        Start-Sleep -Seconds 3
    }
    Write-DevStep "FAIL" "GlassFish admin port not ready after ${TimeoutSec}s"
    return $false
}

function Start-GlassFishDomain {
    param($Config)
    if (Test-GlassFishDomainRunning -Config $Config) {
        Write-DevStep "SKIP" "GlassFish domain '$($Config.GlassFishDomain)' already running"
        return $true
    }
    $asadmin = Get-Asadmin -Config $Config
    Write-DevStep "..." "Starting GlassFish domain '$($Config.GlassFishDomain)' (JDK: $($Config.JavaHome))..."
    $code = Invoke-Asadmin -Asadmin $asadmin start-domain $Config.GlassFishDomain
    if ($code -ne 0) {
        Write-DevStep "FAIL" "asadmin start-domain failed (exit $code)"
        Write-Host "       GlassFish 7 does not work with JDK 25. Set `$JavaHome to JDK 21 in config\dev.local.ps1"
        return $false
    }
    if (-not (Wait-ForGlassFishAdmin)) {
        return $false
    }
    Write-DevStep "OK" "GlassFish domain started"
    return $true
}

function Stop-GlassFishDomain {
    param($Config)
    if (-not (Test-GlassFishDomainRunning -Config $Config)) {
        Write-DevStep "SKIP" "GlassFish domain not running"
        return
    }
    $asadmin = Get-Asadmin -Config $Config
    Invoke-Asadmin -Asadmin $asadmin stop-domain $Config.GlassFishDomain | Out-Null
    Write-DevStep "OK" "GlassFish domain stopped"
}

function Read-PidState {
    $path = Get-PidFilePath
    if (-not (Test-Path $path)) { return $null }
    return Get-Content $path -Raw | ConvertFrom-Json
}

function Save-PidState {
    param([hashtable]$State)
    $path = Get-PidFilePath
    $State | ConvertTo-Json | Set-Content -Path $path -Encoding UTF8
}

function Stop-ProcessByPid {
    param([int]$Pid, [string]$Label)
    if (-not $Pid) { return }
    $proc = Get-Process -Id $Pid -ErrorAction SilentlyContinue
    if ($proc) {
        Stop-Process -Id $Pid -Force -ErrorAction SilentlyContinue
        Write-DevStep "OK" "$Label stopped (PID $Pid)"
    } else {
        Write-DevStep "SKIP" "$Label PID $Pid not found"
    }
}

function Stop-ProcessOnPort {
    param([int]$Port, [string]$Label)
    try {
        $conn = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
        if ($conn) {
            Stop-Process -Id $conn.OwningProcess -Force -ErrorAction SilentlyContinue
            Write-DevStep "OK" "$Label stopped (port $Port, PID $($conn.OwningProcess))"
        } else {
            Write-DevStep "SKIP" "$Label not listening on port $Port"
        }
    } catch {
        Write-DevStep "SKIP" "$Label port $Port check failed"
    }
}

function Ensure-ViteEnv {
    param([string]$GatewayRoot, [string]$Root)
    $envLocal = Join-Path $Root "frontend\.env.local"
    $expected = "VITE_API_ROOT=$GatewayRoot"
    if (Test-Path $envLocal) {
        $content = Get-Content $envLocal -Raw
        if ($content -match [regex]::Escape($GatewayRoot)) {
            Write-DevStep "SKIP" "frontend/.env.local already points at WSO2"
            return
        }
    }
    $example = Join-Path $Root "frontend\.env.wso2.example"
    if (Test-Path $example) {
        Copy-Item $example $envLocal -Force
    } else {
        Set-Content -Path $envLocal -Value $expected -Encoding UTF8
    }
    Write-DevStep "OK" "frontend/.env.local set to WSO2 gateway"
}

function Get-WarPath {
    param([string]$Root)
    return Join-Path $Root "mc-seed-platform\target\mc-seed-platform.war"
}
