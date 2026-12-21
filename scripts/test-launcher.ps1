# Exercise the launcher's npm selection without starting Docker or Java.
$ErrorActionPreference = 'Stop'
$before = $env:STAYPILOT_DB_URL
$result = & (Join-Path $PSScriptRoot 'run.ps1') -CheckToolsOnly
if ($before -ne $env:STAYPILOT_DB_URL) { throw 'Tool check changed database environment' }
if ($LASTEXITCODE -ne 0 -or !($result -match '^npm [0-9]+\.')) {
    throw 'Launcher failed to resolve npm'
}
$result
