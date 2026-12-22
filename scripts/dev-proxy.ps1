param(
    [string]$EnvFile = ".env"
)

$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

if (-not (Test-Path -LiteralPath $EnvFile)) {
    Write-Host "No existe $EnvFile en $root" -ForegroundColor Red
    exit 1
}

Get-Content -LiteralPath $EnvFile | Where-Object { $_ -match '^\s*[^#].*=' } | ForEach-Object {
    $k, $v = $_ -split '=', 2
    Set-Item -Path "Env:$($k.Trim())" -Value $v.Trim()
}

$env:QUARKUS_PROFILE = 'dev'
$env:PROXY_ENABLED = 'true'
$env:SSL_TRUST_ALL = 'true'

& mvn quarkus:dev
