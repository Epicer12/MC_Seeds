# Stop website dev stack (Vite, WSO2, GlassFish). Memurai/Mongo left running by default.

param(
    [switch]$StopInfra
)

. "$PSScriptRoot\dev-common.ps1"
$Config = Import-DevConfig
$state = Read-PidState

Write-Host ""
Write-Host "MC Seed Platform - dev stop"
Write-Host "==========================="
Write-Host ""

# 1. Vite
if ($state -and $state.vitePid) {
    Stop-ProcessByPid -Pid ([int]$state.vitePid) -Label "Vite"
}
Stop-ProcessOnPort -Port 5173 -Label "Vite"

# 2. WSO2
$wso2Stop = Join-Path $Config.ApimHome "bin\wso2server.bat"
if (Test-Path $wso2Stop) {
  if (Test-PortOpen -Port 8280) {
    Write-DevStep "..." "Stopping WSO2 APIM..."
    & $wso2Stop stop 2>&1 | Out-Null
    Start-Sleep -Seconds 5
    if (Test-PortOpen -Port 8280) {
      if ($state -and $state.wso2Pid) {
        Stop-ProcessByPid -Pid ([int]$state.wso2Pid) -Label "WSO2 wrapper"
      }
    } else {
      Write-DevStep "OK" "WSO2 stopped"
    }
  } else {
    Write-DevStep "SKIP" "WSO2 gateway port 8280 not listening"
  }
} elseif ($state -and $state.wso2Pid) {
  Stop-ProcessByPid -Pid ([int]$state.wso2Pid) -Label "WSO2"
}

# 3. GlassFish
Stop-GlassFishDomain -Config $Config

# 4. Optional infra
if ($StopInfra) {
  Stop-WindowsService -Name $Config.MongoService -Label "MongoDB"
  Stop-WindowsService -Name $Config.MemuraiService -Label "Memurai"
} else {
  Write-DevStep "SKIP" "Memurai/Mongo left running (use -StopInfra to stop)"
}

# 5. PID file
$pidFile = Get-PidFilePath
if (Test-Path $pidFile) {
  Remove-Item $pidFile -Force
  Write-DevStep "OK" "Cleared .dev/pids.json"
}

Write-Host ""
Write-DevStep "OK" "Dev stack stopped"
