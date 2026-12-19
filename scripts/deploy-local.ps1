<#
.SYNOPSIS  Convenience wrapper for the LOCAL DEMO deployment: [build] -> start -> smoke test.
.EXAMPLE   .\scripts\deploy-local.ps1 -Build
.NOTES     Local demo only. Not a production deployment mechanism.
#>
param([switch]$Build)
$ErrorActionPreference = 'Stop'
if ($Build) { & "$PSScriptRoot\build.ps1" }
& "$PSScriptRoot\start.ps1"
& "$PSScriptRoot\smoke-test.ps1"
exit $LASTEXITCODE
