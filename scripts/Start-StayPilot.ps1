# For the extracted StayPilot release. Run in a new PowerShell window.
param([switch]$Check, [switch]$Stop)
$ErrorActionPreference = 'Stop'
Push-Location $PSScriptRoot
$keys = 'DEMO_OWNER','DEMO_KETAN','DEMO_MOHAN','DEMO_NISHA','STAYPILOT_DB_PASSWORD','STAYPILOT_DB_URL','STAYPILOT_DB_PORT'
$saved = @{}
foreach ($key in $keys) { $saved[$key] = [Environment]::GetEnvironmentVariable($key, 'Process') }
try {
    if (!(Test-Path StayPilot.jar)) { throw 'Extract the complete StayPilot archive first.' }
    if (!(Test-Path .env)) {
        if ($Stop) { throw 'No release database configuration found.' }
        @("STAYPILOT_DB_PASSWORD=$([guid]::NewGuid().ToString('N'))",
          "PROJECT_ID=$([guid]::NewGuid().ToString('N'))") | Set-Content .env -Encoding ascii
    }
    $settings = ConvertFrom-StringData (Get-Content .env -Raw)
    if ($settings.PROJECT_ID -notmatch '^[a-f0-9]{32}$' -or $settings.STAYPILOT_DB_PASSWORD -notmatch '^[a-f0-9]{32}$') {
        throw 'Invalid release configuration. Restore the original .env.'
    }
    $project = "staypilot-rc-$($settings.PROJECT_ID)"
    $env:STAYPILOT_DB_PASSWORD = $settings.STAYPILOT_DB_PASSWORD
    # Windows can reserve previously available ports after Docker restarts.
    $env:STAYPILOT_DB_PORT = '0'
    if ($Stop) {
        docker compose -f compose.yaml -p $project stop db
        if ($LASTEXITCODE) { throw 'Could not stop the release database.' }
        return
    }
    docker compose -f compose.yaml -p $project up -d --wait db
    if ($LASTEXITCODE) { throw 'Check Docker Desktop and PostgreSQL startup.' }
    $binding = docker compose -f compose.yaml -p $project port db 5432
    if ($LASTEXITCODE -or $binding -notmatch '^127\.0\.0\.1:([0-9]+)$') {
        throw 'Could not determine the local PostgreSQL port.'
    }
    $env:STAYPILOT_DB_URL = "jdbc:postgresql://127.0.0.1:$($Matches[1])/staypilot"
    . ./scripts/demo.ps1
    $arguments = @('-jar','StayPilot.jar','--spring.profiles.active=demo','--server.port=18090','--server.address=127.0.0.1')
    $origin = 'http://127.0.0.1:18090'
    if (!$Check) {
        Write-Host "After startup open $origin"
        & java @arguments
        if ($LASTEXITCODE) { throw 'Java exited with an error.' }
        return
    }
    $app = Start-Process -FilePath java -ArgumentList $arguments -PassThru -WindowStyle Hidden
    try {
        $deadline = (Get-Date).AddSeconds(120)
        do {
            if ($app.HasExited) { throw 'Demo failed to start. Check Java 21 and port 18090.' }
            if ((Get-Date) -gt $deadline) { throw 'Demo readiness timed out.' }
            Start-Sleep -Milliseconds 500
            try { $status = Invoke-RestMethod "$origin/api/v1/ready" -TimeoutSec 3 }
            catch {
                if ($_.Exception.Response -and [int]$_.Exception.Response.StatusCode -ne 503) { throw }
                $status = $null
            }
        } until ($status.ready)
        $page = Invoke-WebRequest $origin -UseBasicParsing -TimeoutSec 10
        if ($page.Content -notmatch '<app-root>') { throw 'Angular page missing.' }
        $csrf = Invoke-RestMethod "$origin/api/v1/csrf" -SessionVariable session -TimeoutSec 10
        $login = @{ login = 'owner'; password = $env:DEMO_OWNER }
        Invoke-RestMethod "$origin/api/v1/session" -WebSession $session -Method Post -Headers @{'X-CSRF-TOKEN'=$csrf.token} -Body $login -TimeoutSec 10 | Out-Null
        $profile = Invoke-RestMethod "$origin/api/v1/me" -WebSession $session -TimeoutSec 10
        if ($app.HasExited -or $profile.hotels.Count -ne 2) { throw 'Expected two demo hotels.' }
        Write-Host 'PASS - Angular, database readiness and owner access to both hotels.'
    } finally {
        if (!$app.HasExited) { $app.Kill(); $app.WaitForExit() }
    }
} finally {
    foreach ($key in $keys) {
        Set-Item -Path "Env:$key" -Value $saved[$key]
    }
    Pop-Location
}
