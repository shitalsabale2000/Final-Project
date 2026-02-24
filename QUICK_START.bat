@echo off
echo ================================================
echo E-AgriTrade Platform - Quick Start Script
echo ================================================
echo.

REM Check if .NET is installed
echo Checking for .NET SDK...
dotnet --version >nul 2>&1
if errorlevel 1 (
    echo ERROR: .NET SDK not found!
    echo Please install .NET SDK from: https://dotnet.microsoft.com/download
    echo.
    pause
    exit /b 1
)
echo ✓ .NET SDK found

REM Check if Node.js is installed
echo Checking for Node.js...
node --version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Node.js not found!
    echo Please install Node.js from: https://nodejs.org/
    echo.
    pause
    exit /b 1
)
echo ✓ Node.js found

echo.
echo ================================================
echo Starting Backend API...
echo ================================================
cd EAgriTradeAPI
start cmd /k "dotnet run"
cd ..

echo Waiting 5 seconds for backend to start...
timeout /t 5 /nobreak >nul

echo.
echo ================================================
echo Starting Frontend...
echo ================================================
cd eagritrade-frontend
start cmd /k "npm start"
cd ..

echo.
echo ================================================
echo Both servers are starting!
echo ================================================
echo.
echo Backend API: http://localhost:5125
echo Frontend: http://localhost:3000
echo Swagger API Docs: http://localhost:5125/swagger
echo.
echo Admin Login:
echo   Email: admin@eagritrade.com
echo   Password: Admin@123
echo.
echo Press any key to exit this window...
echo (Keep the other terminal windows open!)
pause >nul
