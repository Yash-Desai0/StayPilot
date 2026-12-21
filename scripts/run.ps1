# Run from the StayPilot checkout using PowerShell.
param([switch]$CheckToolsOnly, [switch]$VerifyOnly, [ValidateRange(1024,65535)][int]$DbPort = 55432)
$ErrorActionPreference = 'Stop'
$originalPath = $env:Path
$saved = @{}
foreach ($key in 'DEMO_OWNER','DEMO_KETAN','DEMO_MOHAN','DEMO_NISHA','STAYPILOT_DB_PASSWORD','STAYPILOT_DB_URL','STAYPILOT_DB_PORT') {
    $saved[$key] = [Environment]::GetEnvironmentVariable($key, 'Process')
}
Push-Location
try {
Set-Location (Join-Path $PSScriptRoot '..')
$npmCli = Join-Path $PWD '.tools/node_modules/npm/bin/npm-cli.js'
if (Test-Path '.tools/node_modules/node/bin/node.exe') {
    $env:Path = "$PWD\.tools\node_modules\node\bin;$env:Path"
}
function Invoke-StayPilotNpm {
    if (Test-Path -LiteralPath $npmCli) {
        # The nested npm.cmd assumes a global Node installation layout.
        & node $npmCli @args
    } else {
        & npm.cmd @args
    }
}
if ((node -p "process.versions.node.split('.')[0]") -ne '24') {
    throw 'Use Node 24. See README.md.'
}
$npmVersion = Invoke-StayPilotNpm --version
if ($LASTEXITCODE) { throw 'Could not start npm.' }
Write-Output "npm $npmVersion"
if ($CheckToolsOnly) { return }
if (!(Test-Path frontend/package-lock.json) -or !(Test-Path backend/mvnw.cmd)) {
    throw 'Missing components. Run git submodule update --init --recursive.'
}
if (!(Test-Path .env)) {
    Set-Content .env ("STAYPILOT_DB_PASSWORD=" + [guid]::NewGuid().ToString('N')) -Encoding ascii
}
$line = Get-Content .env | Where-Object { $_ -match '^STAYPILOT_DB_PASSWORD=.' } | Select-Object -First 1
if (!$line) { throw 'Missing STAYPILOT_DB_PASSWORD in .env' }
$env:STAYPILOT_DB_PASSWORD = $line.Split('=',2)[1]
$env:STAYPILOT_DB_PORT = "$DbPort"
$env:STAYPILOT_DB_URL = "jdbc:postgresql://127.0.0.1:$DbPort/staypilot"
docker compose up -d --wait db
if ($LASTEXITCODE) { throw "Check Docker Desktop and port $DbPort." }
Set-Location frontend
if ($VerifyOnly -or !(Test-Path 'node_modules/@angular/cli')) {
    Invoke-StayPilotNpm ci --prefer-offline --no-audit --no-fund
    if ($LASTEXITCODE) { throw 'Frontend install failed' }
}
if ($VerifyOnly) {
    # PowerShell consumes a bare -- at a function boundary.
    node node_modules/@angular/cli/bin/ng.js test --watch=false
    if ($LASTEXITCODE) { throw 'Angular tests failed' }
}
Invoke-StayPilotNpm run build
if ($LASTEXITCODE) { throw 'Frontend build failed' }
Set-Location ../backend
.\mvnw.cmd -B -ntp clean verify
if ($LASTEXITCODE) { throw 'Backend verification failed' }
. ../scripts/demo.ps1
if ($VerifyOnly) {
    Set-Location ..
    node --test scripts/readiness.test.mjs
    if ($LASTEXITCODE) { throw 'Readiness tests failed' }
    node scripts/smoke.mjs --demo
    if ($LASTEXITCODE) { throw 'Packaged demo failed' }
    Set-Location frontend
    node node_modules/@playwright/test/cli.js test --timeout=75000 --reporter=list
    if ($LASTEXITCODE) { throw 'Browser verification failed' }
    return
}
java -jar target/staypilot-0.1.0-SNAPSHOT.jar --spring.profiles.active=demo
if ($LASTEXITCODE) { throw 'Demo server exited with an error' }
} finally {
    foreach ($key in $saved.Keys) {
        [Environment]::SetEnvironmentVariable($key, $saved[$key], 'Process')
    }
    $env:Path = $originalPath
    Pop-Location
}
