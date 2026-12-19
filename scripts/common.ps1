# Shared helpers for the local build/deploy scripts (Windows PowerShell 5.1+).
$ErrorActionPreference = 'Stop'

$script:RepoRoot = Split-Path -Parent $PSScriptRoot
$script:Port     = 8081
$script:JarName  = 'numberguessinggame-1.0-SNAPSHOT.jar'
$script:JarPath  = Join-Path $script:RepoRoot "target\$($script:JarName)"
$script:RunDir   = Join-Path $script:RepoRoot 'target\run'
$script:PidFile  = Join-Path $script:RunDir 'app.pid'
$script:OutLog   = Join-Path $script:RunDir 'app.out.log'
$script:ErrLog   = Join-Path $script:RunDir 'app.err.log'
$script:BaseUrl  = "http://localhost:$($script:Port)"

# Returns the PID listening on the app port, or $null if the port is free.
function Get-PortOwnerPid {
    $conn = Get-NetTCPConnection -LocalPort $script:Port -State Listen -ErrorAction SilentlyContinue |
            Select-Object -First 1
    if ($conn) { return [int]$conn.OwningProcess }
    return $null
}

# Returns the command line of a process (or $null).
function Get-ProcessCommandLine([int]$ProcessId) {
    $p = Get-CimInstance Win32_Process -Filter "ProcessId = $ProcessId" -ErrorAction SilentlyContinue
    if ($p) { return $p.CommandLine }
    return $null
}

# True only if the process is a java process running this application's JAR.
function Test-IsThisApp([int]$ProcessId) {
    $cmd = Get-ProcessCommandLine $ProcessId
    return [bool]($cmd -and $cmd -match 'java' -and $cmd -match [regex]::Escape($script:JarName))
}

# HTTP helper that returns the real status code even for 4xx/5xx responses.
Add-Type -AssemblyName System.Net.Http
function Invoke-Http([string]$Method, [string]$Url, [string]$Body = $null) {
    $client = New-Object System.Net.Http.HttpClient
    $client.Timeout = [TimeSpan]::FromSeconds(10)
    try {
        $req = New-Object System.Net.Http.HttpRequestMessage ([System.Net.Http.HttpMethod]::new($Method), $Url)
        if ($Method -eq 'POST') {
            $req.Content = New-Object System.Net.Http.StringContent ($Body, [Text.Encoding]::UTF8, 'text/plain')
        }
        $resp = $client.SendAsync($req).GetAwaiter().GetResult()
        $text = $resp.Content.ReadAsStringAsync().GetAwaiter().GetResult()
        return [pscustomobject]@{
            Status      = [int]$resp.StatusCode
            ContentType = "$($resp.Content.Headers.ContentType)"
            Body        = $text
            Length      = $text.Length
        }
    } finally { $client.Dispose() }
}
