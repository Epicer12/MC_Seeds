# Show status of dev stack components.

. "$PSScriptRoot\dev-common.ps1"
$Config = Import-DevConfig

Write-Host ""
Write-Host "MC Seed Platform - dev status"
Write-Host "============================="
Write-Host ""

function Show-Row {
    param([string]$Name, [string]$Status, [string]$Detail = "")
    $pad = $Name.PadRight(12)
    if ($Detail) {
        Write-Host "  $pad $Status  ($Detail)"
    } else {
        Write-Host "  $pad $Status"
    }
}

$mem = Get-ServiceStatus -Name $Config.MemuraiService
$mon = Get-ServiceStatus -Name $Config.MongoService
$gf = if (Test-GlassFishDomainRunning -Config $Config) { "running" } else { "stopped" }
$wso2 = if (Test-PortOpen -Port 8280) { "up" } else { "down" }
$vite = if (Test-PortOpen -Port 5173) { "up" } else { "down" }
$api = if (Test-HttpHealth -Url $Config.BackendHealthUrl) { "ok" } else { "down" }
$gw = if (Test-HttpHealth -Url $Config.GatewayHealthUrl) { "ok" } else { "down" }

Show-Row "Memurai" $mem $Config.MemuraiService
Show-Row "MongoDB" $mon $Config.MongoService
Show-Row "GlassFish" $gf "domain $($Config.GlassFishDomain)"
Show-Row "Backend" $api $Config.BackendHealthUrl
Show-Row "WSO2" $wso2 "port 8280"
Show-Row "Gateway" $gw $Config.GatewayHealthUrl
Show-Row "Vite" $vite $Config.ViteUrl

Write-Host ""
