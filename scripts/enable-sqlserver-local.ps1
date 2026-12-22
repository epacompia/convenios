$ErrorActionPreference = 'Stop'

$principal = New-Object Security.Principal.WindowsPrincipal([Security.Principal.WindowsIdentity]::GetCurrent())
if (-not $principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)) {
    Write-Host "Este script debe ejecutarse como Administrador." -ForegroundColor Red
    exit 1
}

$instance = (Get-ItemProperty 'HKLM:\SOFTWARE\Microsoft\Microsoft SQL Server\Instance Names\SQL').MSSQLSERVER
if (-not $instance) {
    Write-Host "No se encontro la instancia MSSQLSERVER." -ForegroundColor Red
    exit 1
}
$regRoot = "HKLM:\SOFTWARE\Microsoft\Microsoft SQL Server\$instance\MSSQLServer"
$tcp = Join-Path $regRoot 'SuperSocketNetLib\Tcp'

Write-Host "Instancia detectada: $instance"
Write-Host "Habilitando protocolo TCP/IP..."
Set-ItemProperty -Path $tcp -Name Enabled -Value 1
Get-ChildItem $tcp | Where-Object { $_.PSChildName -like 'IP*' } | ForEach-Object {
    Set-ItemProperty -Path $_.PSPath -Name Enabled -Value 1
}
$ipAll = Join-Path $tcp 'IPAll'
Set-ItemProperty -Path $ipAll -Name TcpPort -Value '1433'
Set-ItemProperty -Path $ipAll -Name TcpDynamicPorts -Value ''

Write-Host "Habilitando modo mixto (SQL Server + Windows)..."
Set-ItemProperty -Path $regRoot -Name LoginMode -Value 2

Write-Host "Reiniciando servicio MSSQLSERVER..."
Restart-Service -Name MSSQLSERVER -Force

Write-Host "Esperando puerto 1433..."
$ok = $false
for ($i = 0; $i -lt 30; $i++) {
    Start-Sleep -Seconds 1
    if (Test-NetConnection -ComputerName 127.0.0.1 -Port 1433 -WarningAction SilentlyContinue -InformationLevel Quiet) {
        $ok = $true
        break
    }
}

if ($ok) {
    Write-Host "OK: SQL Server escucha en localhost:1433 (modo mixto habilitado)." -ForegroundColor Green
} else {
    Write-Host "ADVERTENCIA: el puerto 1433 no respondio. Revisa SQL Server Configuration Manager." -ForegroundColor Yellow
    exit 2
}
