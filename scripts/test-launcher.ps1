# Exercise the launcher's npm selection without starting Docker or Java.
$ErrorActionPreference = 'Stop'
$result = & (Join-Path $PSScriptRoot 'run.ps1') -CheckToolsOnly
if ($LASTEXITCODE -ne 0 -or !($result -match '^npm [0-9]+\.')) {
    throw 'Launcher failed to resolve npm'
}
$result
