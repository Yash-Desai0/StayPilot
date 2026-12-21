# Run after verifying the integrated build. Package only these explicit inputs.
param([string]$BuildRoot = (Join-Path $PSScriptRoot '..'))
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression.FileSystem
$BuildRoot = (Resolve-Path $BuildRoot).Path
$files = [ordered]@{
    'StayPilot.jar' = Join-Path $BuildRoot 'backend/target/staypilot-0.1.0-SNAPSHOT.jar'
    'Angular-licenses.txt' = Join-Path $BuildRoot 'frontend/dist/staypilot/3rdpartylicenses.txt'
    'Start-StayPilot.ps1' = Join-Path $PSScriptRoot 'Start-StayPilot.ps1'
    'scripts/demo.ps1' = Join-Path $PSScriptRoot 'demo.ps1'
    'compose.yaml' = Join-Path $PSScriptRoot '../compose.yaml'
    'README.txt' = Join-Path $PSScriptRoot '../docs/release/README.txt'
}
foreach ($file in $files.Values) {
    if (!(Test-Path -LiteralPath $file -PathType Leaf)) { throw "Missing build input $file" }
}
$dest = New-Item -ItemType Directory -Force -Path (Join-Path $PSScriptRoot '../private-evidence/release')
$path = Join-Path $dest.FullName 'StayPilot-Windows-RC1.zip'
$zip = [IO.Compression.ZipFile]::Open($path, [IO.Compression.ZipArchiveMode]::Create)
try {
    foreach ($file in $files.GetEnumerator()) {
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $file.Value, $file.Key) | Out-Null
    }
} finally {
    $zip.Dispose()
}
Get-FileHash -Algorithm SHA256 -LiteralPath $path
