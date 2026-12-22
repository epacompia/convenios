$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$jar = Join-Path $env:USERPROFILE '.m2\repository\com\github\tomakehurst\wiremock-jre8-standalone\2.35.2\wiremock-jre8-standalone-2.35.2.jar'
$src = Join-Path $root 'mocks\MockConveniosServer.java'
$cripto = Join-Path $root 'src\main\java\org\canalesCMAC\adapter\out\unsaac\AesCifrado.java'
$classes = Join-Path $root 'mocks\classes'

if (-not (Test-Path $jar)) {
    Write-Host "No se encontro el jar de WireMock: $jar" -ForegroundColor Red
    Write-Host "Ejecuta: mvn dependency:get -Dartifact=com.github.tomakehurst:wiremock-jre8-standalone:2.35.2" -ForegroundColor Yellow
    exit 1
}

New-Item -ItemType Directory -Force -Path $classes | Out-Null
javac -cp $jar -d $classes $cripto $src
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Mocks de los 12 convenios en http://localhost:8099" -ForegroundColor Green
java -cp "$jar;$classes" MockConveniosServer 8099
