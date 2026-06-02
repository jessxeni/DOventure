param(
    [switch]$NoBuild,
    [switch]$Down,
    [switch]$Logs
)

$ErrorActionPreference = "Stop"

if ($Down) {
    Write-Host "Stopping DOventure..." -ForegroundColor Yellow
    docker compose down
    exit 0
}

if ($Logs) {
    docker compose logs -f
    exit 0
}

Write-Host ""
Write-Host "  DOventure Build Script" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan

if (-not $NoBuild) {
    Write-Host ""
    Write-Host "[1/2] Building Maven modules (app + mqtt)..." -ForegroundColor Yellow
    mvn clean package -DskipTests -pl app,mqtt -am
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Maven build failed." -ForegroundColor Red
        exit 1
    }
    Write-Host "Maven build successful." -ForegroundColor Green
}

Write-Host ""
Write-Host "[2/2] Building Docker images and starting services..." -ForegroundColor Yellow
docker compose up --build -d
if ($LASTEXITCODE -ne 0) {
    Write-Host "Docker Compose failed." -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "DOventure is running!" -ForegroundColor Green
Write-Host ""
Write-Host "  Frontend:       http://localhost" -ForegroundColor Cyan
Write-Host "  Backend API:    http://localhost:8080" -ForegroundColor Cyan
Write-Host "  H2 Console:     http://localhost:8080/h2-console" -ForegroundColor Cyan
Write-Host "  MQTT Broker:    localhost:1883" -ForegroundColor Cyan
Write-Host ""
Write-Host "Logs: .\build.ps1 -Logs" -ForegroundColor DarkGray
Write-Host "Stop: .\build.ps1 -Down" -ForegroundColor DarkGray
Write-Host ""
