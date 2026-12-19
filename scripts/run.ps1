# Run from the StayPilot checkout using PowerShell.
$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
if (Test-Path '.tools/node_modules/node/bin/node.exe') {
    $env:Path = "$PWD\.tools\node_modules\node\bin;$PWD\.tools\node_modules\npm\bin;$env:Path"
}
if ((node -p "process.versions.node.split('.')[0]") -ne '24') {
    throw 'Use Node 24. See README.md.'
}
if (!(Test-Path .env)) {
    Set-Content .env ("STAYPILOT_DB_PASSWORD=" + [guid]::NewGuid().ToString('N')) -Encoding ascii
}
$line = Get-Content .env | Where-Object { $_ -match '^STAYPILOT_DB_PASSWORD=.' } | Select-Object -First 1
if (!$line) { throw 'Missing STAYPILOT_DB_PASSWORD in .env' }
$env:STAYPILOT_DB_PASSWORD = $line.Split('=',2)[1]
$env:STAYPILOT_DB_URL = 'jdbc:postgresql://127.0.0.1:55432/staypilot'
docker compose up -d --wait db
if ($LASTEXITCODE) { throw 'Check Docker Desktop and port 55432.' }
Set-Location frontend
if (!(Test-Path 'node_modules/@angular/cli')) {
    npm.cmd ci
    if ($LASTEXITCODE) { throw 'Frontend install failed' }
}
npm.cmd run build
if ($LASTEXITCODE) { throw 'Frontend build failed' }
Set-Location ../backend
.\mvnw.cmd -B -ntp clean verify
if ($LASTEXITCODE) { throw 'Backend verification failed' }
java -jar target/staypilot-0.1.0-SNAPSHOT.jar
