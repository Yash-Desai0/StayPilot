# Verify the packaged launcher with Docker and Java test doubles.
$ErrorActionPreference = 'Stop'
$work = New-Item -ItemType Directory -Path (Join-Path ([IO.Path]::GetTempPath()) ("StayPilot-" + [guid]::NewGuid()))
$previous = $env:STAYPILOT_DB_URL
try {
    Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'Start-StayPilot.ps1') -Destination $work.FullName
    New-Item -ItemType File -Path (Join-Path $work.FullName 'StayPilot.jar') | Out-Null
    New-Item -ItemType Directory -Path (Join-Path $work.FullName 'scripts') | Out-Null
    New-Item -ItemType File -Path (Join-Path $work.FullName 'scripts/demo.ps1') | Out-Null
    function docker {
        if ($env:STAYPILOT_DB_PORT -ne '0') { throw 'The launcher still requires a fixed database port.' }
        if ($args -contains 'port') { Write-Output '127.0.0.1:41432' }
        Set-Variable -Name LASTEXITCODE -Scope 1 -Value 0
    }
    $calls = [System.Collections.Generic.List[string]]::new()
    function java {
        $calls.Add($env:STAYPILOT_DB_URL)
        Set-Variable -Name LASTEXITCODE -Scope 1 -Value 0
    }
    & (Join-Path $work.FullName 'Start-StayPilot.ps1')
    if ($calls.Count -ne 1 -or $calls[0] -ne 'jdbc:postgresql://127.0.0.1:41432/staypilot') { throw 'Java did not receive the Docker mapping.' }
    if ($env:STAYPILOT_DB_URL -ne $previous) { throw 'Launcher failed to restore the caller environment.' }
    Write-Output 'PASS - Docker selects the port and the launcher restores the environment.'
} finally {
    foreach ($name in '.env','StayPilot.jar','Start-StayPilot.ps1','scripts/demo.ps1','scripts') {
        $item = Join-Path $work.FullName $name
        if (Test-Path -LiteralPath $item) { Remove-Item -LiteralPath $item }
    }
    Remove-Item -LiteralPath $work.FullName
}
