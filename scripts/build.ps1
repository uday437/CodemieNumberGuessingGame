<#
.SYNOPSIS  Builds the executable JAR with "mvn clean package" (runs the 43 default unit tests).
.PARAMETER SkipTests  Pass -DskipTests (not used for the documented demo build).
.NOTES     "clean" deletes target/. Refuses to run while the app is running from target/
           (Windows locks the JAR); stop it first with scripts\stop.ps1.
#>
param([switch]$SkipTests)
. "$PSScriptRoot\common.ps1"

$owner = Get-PortOwnerPid
if ($owner -and (Test-IsThisApp $owner)) {
    throw "App is running from target/ (PID $owner). Run scripts\stop.ps1 before rebuilding."
}

Push-Location $script:RepoRoot
try {
    java -version
    mvn -version
    $mvnArgs = @('clean', 'package')
    if ($SkipTests) { $mvnArgs += '-DskipTests' }
    & mvn @mvnArgs
    if ($LASTEXITCODE -ne 0) { throw "Maven build FAILED (exit code $LASTEXITCODE)." }
    if (-not (Test-Path $script:JarPath)) { throw "Build reported success but JAR not found: $script:JarPath" }
    $f = Get-Item $script:JarPath
    Write-Host "BUILD OK: $($f.FullName) ($($f.Length) bytes)"
    Write-Host "SHA256  : $((Get-FileHash $f.FullName -Algorithm SHA256).Hash)"
} finally { Pop-Location }
