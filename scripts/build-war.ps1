# Builds mc-seed-platform.war with bundled React UI.
# Usage:
#   .\scripts\build-war.ps1           # UI uses relative /api/v1
#   .\scripts\build-war.ps1 -Wso2     # UI uses WSO2 gateway URL (see pom wso2 profile)

param(
    [switch]$Wso2,
    [switch]$SkipFrontend
)

$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $MyInvocation.MyCommand.Path)
$Maven = if ($env:MAVEN_HOME) { Join-Path $env:MAVEN_HOME "bin\mvn.cmd" } else { "mvn" }
if ($Maven -ne "mvn" -and -not (Test-Path $Maven)) { $Maven = "mvn" }

$Args = @("-f", "$Root\mc-seed-platform\pom.xml", "package", "-DskipTests")
if ($Wso2) {
    $Args += "-Pwso2"
}
if ($SkipFrontend) {
    $Args += "-Pskip-frontend"
}

Write-Host "Building WAR (Wso2=$Wso2)..."
& $Maven @Args
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$War = "$Root\mc-seed-platform\target\mc-seed-platform.war"
if ($Wso2) {
    $Dest = "$Root\mc-seed-platform\target\mc-seed-platform-wso2.war"
    Copy-Item -Force $War $Dest
    Write-Host "WAR: $Dest (also $War)"
} else {
    Write-Host "WAR: $War"
}
