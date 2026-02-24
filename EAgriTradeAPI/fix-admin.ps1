# E-AgriTrade Admin Fix - Simple Script
# Right-click this file and Run with PowerShell

Write-Host ""
Write-Host "======================================" -ForegroundColor Cyan
Write-Host "  E-AGRITRADE ADMIN FIX" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

# Check correct folder
if (-Not (Test-Path "EAgriTradeAPI.csproj")) {
    Write-Host "ERROR: Not in EAgriTradeAPI folder!" -ForegroundColor Red
    Write-Host "Current: $PWD" -ForegroundColor Yellow
    pause
    exit 1
}

Write-Host "Step 1: Deleting old database..." -ForegroundColor Yellow
if (Test-Path "EAgriTradeDB.db") { Remove-Item "EAgriTradeDB.db" -Force }
if (Test-Path "EAgriTradeDB.db-shm") { Remove-Item "EAgriTradeDB.db-shm" -Force }
if (Test-Path "EAgriTradeDB.db-wal") { Remove-Item "EAgriTradeDB.db-wal" -Force }
Write-Host "  Done" -ForegroundColor Green

Write-Host ""
Write-Host "Step 2: Installing dotnet-ef (if needed)..." -ForegroundColor Yellow
$efCheck = dotnet tool list -g | Select-String "dotnet-ef"
if (-Not $efCheck) {
    dotnet tool install --global dotnet-ef
    Write-Host "  Installed" -ForegroundColor Green
} else {
    Write-Host "  Already installed" -ForegroundColor Green
}

Write-Host ""
Write-Host "Step 3: Creating database..." -ForegroundColor Yellow
dotnet ef database update

Write-Host ""
Write-Host "======================================" -ForegroundColor Green
Write-Host "SUCCESS!" -ForegroundColor Green
Write-Host "======================================" -ForegroundColor Green
Write-Host ""
Write-Host "ADMIN LOGIN:" -ForegroundColor White
Write-Host "  Email:    admin@eagritrade.com" -ForegroundColor Cyan
Write-Host "  Password: Admin@123" -ForegroundColor Cyan
Write-Host ""
Write-Host "NEXT:" -ForegroundColor White
Write-Host "  1. Run: dotnet run" -ForegroundColor Yellow
Write-Host "  2. Start frontend in another terminal" -ForegroundColor Yellow
Write-Host "  3. Login with above credentials" -ForegroundColor Yellow
Write-Host ""
pause