# Inicia la aplicacion de reservas.
# MySQL 8 ya esta instalado como el servicio "MySQL80" (inicio automatico con Windows),
# asi que normalmente solo hay que arrancar la aplicacion.

$ErrorActionPreference = 'Continue'

function Puerto-Abierto([int]$puerto) {
    try { return (Test-NetConnection -ComputerName 127.0.0.1 -Port $puerto -InformationLevel Quiet -WarningAction SilentlyContinue) }
    catch { return $false }
}

if (-not (Puerto-Abierto 3306)) {
    Write-Host "MySQL80 no esta corriendo. Intentando iniciarlo..." -ForegroundColor Yellow
    try { Start-Service -Name MySQL80 -ErrorAction Stop } catch { }
    for ($i = 0; $i -lt 30; $i++) {
        Start-Sleep -Seconds 1
        if (Puerto-Abierto 3306) { break }
    }
}

if (-not (Puerto-Abierto 3306)) {
    Write-Host "No se pudo iniciar el servicio MySQL80." -ForegroundColor Red
    Write-Host "Abre 'Servicios' de Windows (services.msc), busca MySQL80 y pulsa Iniciar." -ForegroundColor Yellow
    Write-Host "O reinicia la computadora: MySQL80 arranca solo." -ForegroundColor Yellow
    Read-Host "Presione Enter para salir"
    exit 1
}
Write-Host "MySQL listo en localhost:3306" -ForegroundColor Green

Set-Location $PSScriptRoot
Write-Host "Iniciando la aplicacion... Abra http://localhost:8080 cuando termine de cargar." -ForegroundColor Cyan
Start-Job -ScriptBlock {
    Start-Sleep -Seconds 25
    Start-Process 'http://localhost:8080'
} | Out-Null

mvn -B spring-boot:run
