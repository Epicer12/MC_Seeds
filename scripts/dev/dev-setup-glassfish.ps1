# Idempotent: ensure MC Seed JVM options on GlassFish server-config.
# Restarts domain only when new options were added.

param(
    [switch]$ForceRestart
)

. "$PSScriptRoot\dev-common.ps1"
$Config = Import-DevConfig
$asadmin = Get-Asadmin -Config $Config
$domain = $Config.GlassFishDomain

# Create arg may need escaping for asadmin (e.g. mongodb:// URI)
$required = @(
    @{ Check = "-DMCSEED_JOB_STORE=redis"; Create = "-DMCSEED_JOB_STORE=redis" },
    @{ Check = "-DMCSEED_REDIS_HOST=localhost"; Create = "-DMCSEED_REDIS_HOST=localhost" },
    @{ Check = "-DMCSEED_MONGO_ENABLED=true"; Create = "-DMCSEED_MONGO_ENABLED=true" },
    @{ Check = "-DMCSEED_MONGO_URI=mongodb://localhost:27017"; Create = "-DMCSEED_MONGO_URI=mongodb\://localhost\:27017" }
)

if (-not (Test-GlassFishDomainRunning -Config $Config)) {
    if (-not (Start-GlassFishDomain -Config $Config)) { exit 1 }
}

$existing = (Invoke-AsadminOutput -Asadmin $asadmin list-jvm-options).Output
$added = @()
foreach ($opt in $required) {
    if ($existing -notmatch [regex]::Escape($opt.Check)) {
        $code = Invoke-Asadmin -Asadmin $asadmin create-jvm-options $opt.Create
        if ($code -eq 0) {
            $added += $opt.Check
            Write-DevStep "OK" "Added JVM option: $($opt.Check)"
        } else {
            Write-DevStep "FAIL" "Could not add JVM option: $($opt.Check)"
            exit 1
        }
    } else {
        Write-DevStep "SKIP" "JVM option present: $($opt.Check)"
    }
}

if ($added.Count -gt 0 -or $ForceRestart) {
    Write-DevStep "..." "Restarting GlassFish to apply JVM options..."
    $code = Invoke-Asadmin -Asadmin $asadmin restart-domain $domain
    if ($code -ne 0) {
        Write-DevStep "FAIL" "restart-domain failed (exit $code)"
        exit 1
    }
    Write-DevStep "OK" "GlassFish restarted"
} else {
    Write-DevStep "SKIP" "No JVM changes; domain left running"
}

Write-Host ""
Write-DevStep "OK" "GlassFish JVM setup complete (server-config)"
