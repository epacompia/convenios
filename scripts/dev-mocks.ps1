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

$env:QUARKUS_PROFILE = 'dev,mock'
$env:PROXY_ENABLED = 'false'
$env:SSL_TRUST_ALL = 'false'

function Test-Puerto([int]$puerto) {
    try {
        $cliente = New-Object Net.Sockets.TcpClient
        $cliente.Connect('127.0.0.1', $puerto)
        $cliente.Close()
        return $true
    } catch {
        return $false
    }
}

$mockProcess = $null
if (-not (Test-Puerto 8099)) {
    $jar = Join-Path $env:USERPROFILE '.m2\repository\com\github\tomakehurst\wiremock-jre8-standalone\2.35.2\wiremock-jre8-standalone-2.35.2.jar'
    if (-not (Test-Path -LiteralPath $jar)) {
        Write-Host "No se encontro WireMock: $jar" -ForegroundColor Red
        Write-Host "Ejecuta: mvn dependency:get -Dartifact=com.github.tomakehurst:wiremock-jre8-standalone:2.35.2" -ForegroundColor Yellow
        exit 1
    }
    New-Item -ItemType Directory -Force -Path (Join-Path $root 'mocks\classes') | Out-Null
    & javac -cp $jar -d (Join-Path $root 'mocks\classes') `
        (Join-Path $root 'src\main\java\org\canalesCMAC\adapter\out\unsaac\AesCifrado.java') `
        (Join-Path $root 'mocks\MockConveniosServer.java')
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

    $mockProcess = Start-Process -FilePath 'java' `
        -ArgumentList @('-cp', "$jar;$root\mocks\classes", 'MockConveniosServer', '8099') `
        -WorkingDirectory $root `
        -RedirectStandardOutput (Join-Path $root 'mocks\live-mock.out.log') `
        -RedirectStandardError (Join-Path $root 'mocks\live-mock.err.log') `
        -WindowStyle Hidden -PassThru

    $arriba = $false
    for ($i = 0; $i -lt 20; $i++) {
        Start-Sleep -Milliseconds 500
        if (Test-Puerto 8099) { $arriba = $true; break }
    }
    if (-not $arriba) {
        Write-Host "No se pudo levantar los mocks en 8099" -ForegroundColor Red
        if ($mockProcess -and -not $mockProcess.HasExited) { Stop-Process -Id $mockProcess.Id -Force }
        exit 1
    }
    Write-Host "Mocks corriendo en http://localhost:8099" -ForegroundColor Green
} else {
    Write-Host "Mocks ya estan corriendo en http://localhost:8099" -ForegroundColor Green
}

try {
    & mvn quarkus:dev
} finally {
    if ($mockProcess -and -not $mockProcess.HasExited) {
        Stop-Process -Id $mockProcess.Id -Force
    }
}
