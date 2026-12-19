<#
.SYNOPSIS  Health check + HTTP smoke tests against the running app. Prints real status codes.
.NOTES     Exits 0 if all checks pass, 1 otherwise. Uses POST /api/new-game, which resets the
           in-memory game state shared by all clients.
#>
. "$PSScriptRoot\common.ps1"
$b = $script:BaseUrl
$script:fail = 0

function Check([string]$Name, [int]$Expected, $r, [string]$Contains = '') {
    $ok = ($r.Status -eq $Expected)
    if ($ok -and $Contains) {
        $ok = ($r.Body -like "*$Contains*") -or ($r.ContentType -like "*$Contains*")
    }
    if ($ok) { $label = 'PASS' } else { $label = 'FAIL'; $script:fail++ }
    $snippet = ($r.Body -replace '\s+', ' ')
    if ($snippet.Length -gt 70) { $snippet = $snippet.Substring(0, 70) }
    '{0} {1,-46} HTTP {2} (expected {3}) {4}' -f $label, $Name, $r.Status, $Expected, $snippet
}

Check 'GET /'                    200 (Invoke-Http GET "$b/") 'text/html'
Check 'GET /index.html'          200 (Invoke-Http GET "$b/index.html") 'text/html'
Check 'GET /css/style.css'       200 (Invoke-Http GET "$b/css/style.css") 'text/css'
Check 'GET /js/game.js'          200 (Invoke-Http GET "$b/js/game.js") 'javascript'
Check 'GET /nope.txt (negative)' 404 (Invoke-Http GET "$b/nope.txt")
foreach ($d in 'easy', 'medium', 'hard') {
    Check "POST /api/new-game?difficulty=$d" 200 (Invoke-Http POST "$b/api/new-game?difficulty=$d" '') 'New game started'
}
Check 'POST /api/new-game (no param)'          200 (Invoke-Http POST "$b/api/new-game" '') 'New game started'
Check 'POST /api/new-game?difficulty=bogus'    400 (Invoke-Http POST "$b/api/new-game?difficulty=bogus" '') 'Invalid difficulty'
$null = Invoke-Http POST "$b/api/new-game?difficulty=easy" ''
Check 'POST /api/guess 25 (easy, first guess)' 200 (Invoke-Http POST "$b/api/guess" '25') '"attempts":1'
Check 'POST /api/guess 51 (outside easy range)' 400 (Invoke-Http POST "$b/api/guess" '51') 'between 1 and 50'
Check 'POST /api/guess abc (invalid)'          400 (Invoke-Http POST "$b/api/guess" 'abc') 'valid number'
Check 'GET /api/guess (wrong method)'          405 (Invoke-Http GET "$b/api/guess")
$null = Invoke-Http POST "$b/api/new-game" ''

if ($script:fail -eq 0) { Write-Host 'SMOKE RESULT: ALL PASSED'; exit 0 }
Write-Host "SMOKE RESULT: $($script:fail) FAILED"
exit 1
