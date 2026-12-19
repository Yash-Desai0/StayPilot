# Dot-source inside the local launcher only. Never write credentials to the console.
$demoDir = Join-Path $PSScriptRoot '../private-evidence'
New-Item -ItemType Directory -Force -Path $demoDir | Out-Null
$accounts = Join-Path $demoDir 'demo.env'
if (!(Test-Path $accounts)) {
    foreach ($user in 'OWNER','KETAN','MOHAN','NISHA') {
        Add-Content -Path $accounts -Value ("DEMO_" + $user + "=" + [guid]::NewGuid().ToString('N')) -Encoding ascii
    }
}
foreach ($line in Get-Content $accounts) {
    if ($line -match '^(DEMO_(OWNER|KETAN|MOHAN|NISHA))=([a-f0-9]{32})$') {
        [Environment]::SetEnvironmentVariable($Matches[1], $Matches[3], 'Process')
    }
}
Write-Host 'Local sign-in details are in private-evidence/demo.env. Keep this file private.'
