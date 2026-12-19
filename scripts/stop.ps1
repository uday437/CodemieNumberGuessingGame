<#
.SYNOPSIS  Stops the locally running app (also the rollback action for this demo deployment).
.NOTES     Only stops a java process that is running this app's JAR. An unrelated process
           on the port is reported and left alone.
#>
. "$PSScriptRoot\common.ps1"

$owner = Get-PortOwnerPid
if (-not $owner) {
    Write-Host "Nothing is listening on port $($script:Port)."
} elseif (Test-IsThisApp $owner) {
    Write-Host "Stopping app instance PID $owner ..."
    Stop-Process -Id $owner -Force
    Start-Sleep -Seconds 1
    if (Get-PortOwnerPid) { throw "Port $($script:Port) is still in use after stop." }
    Write-Host "STOPPED. Port $($script:Port) is free."
} else {
    Write-Warning "Port $($script:Port) is held by an UNRELATED process (PID $owner): $(Get-ProcessCommandLine $owner). Not stopping it."
    exit 2
}
if (Test-Path $script:PidFile) { Remove-Item $script:PidFile -Force }
