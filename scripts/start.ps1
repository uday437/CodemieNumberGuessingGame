<#
.SYNOPSIS  Starts the app locally on 127.0.0.1:8081 in the background and records its PID.
.NOTES     Refuses to start if port 8081 is already in use and reports the owning process.
           Port 8081 is hard-coded in com.gaminghub.Main (no override supported).
#>
. "$PSScriptRoot\common.ps1"

if (-not (Test-Path $script:JarPath)) { throw "JAR not found: $script:JarPath. Run scripts\build.ps1 first." }

$owner = Get-PortOwnerPid
if ($owner) {
    $cmd = Get-ProcessCommandLine $owner
    if (Test-IsThisApp $owner) {
        throw "A prior instance of this app is already running on port $($script:Port) (PID $owner). Run scripts\stop.ps1 first."
    }
    throw "Port $($script:Port) is in use by an UNRELATED process (PID $owner): $cmd. Not touching it; free the port manually."
}

New-Item -ItemType Directory -Force -Path $script:RunDir | Out-Null
$proc = Start-Process -FilePath 'java' -ArgumentList @('-jar', "`"$script:JarPath`"") `
        -WorkingDirectory $script:RepoRoot -WindowStyle Hidden -PassThru `
        -RedirectStandardOutput $script:OutLog -RedirectStandardError $script:ErrLog


# Wait up to 20s for the port to listen.
for ($i = 0; $i -lt 40; $i++) {
    Start-Sleep -Milliseconds 500
    if ($proc.HasExited) { throw "App exited early (code $($proc.ExitCode)). See $script:ErrLog" }
    if (Get-PortOwnerPid) { break }
}
$listen = Get-PortOwnerPid
if (-not $listen) { throw "App did not open port $($script:Port) within 20s. See $script:ErrLog" }
# On Windows the java.exe launcher shim can spawn the real JVM, so record the PID that owns the port.
Set-Content -Path $script:PidFile -Value $listen
Write-Host "STARTED: app PID $listen (launcher PID $($proc.Id)), URL $($script:BaseUrl)"
Write-Host "Logs: $script:OutLog / $script:ErrLog"
