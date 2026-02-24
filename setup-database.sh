#!/bin/bash

echo "========================================="
echo "E-AgriTrade System - Database Setup"
echo "========================================="
echo ""

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker Desktop first."
    exit 1
fi

echo "✅ Docker is running"
echo ""

# Check if container already exists
if docker ps -a --format '{{.Names}}' | grep -q "^sqlserver2022$"; then
    echo "📦 SQL Server container already exists"
    echo "   Checking status..."
    
    if docker ps --format '{{.Names}}' | grep -q "^sqlserver2022$"; then
        echo "✅ Container is already running"
    else
        echo "⚙️  Starting existing container..."
        docker start sqlserver2022
        echo "✅ Container started"
    fi
else
    echo "📦 Creating new SQL Server container..."
    docker run -e "ACCEPT_EULA=Y" -e "MSSQL_SA_PASSWORD=YourStrong@Passw0rd" \
       -p 1433:1433 --name sqlserver2022 --hostname sqlserver2022 \
       -d mcr.microsoft.com/mssql/server:2022-latest
    
    echo "⏳ Waiting for SQL Server to start (30 seconds)..."
    sleep 30
    echo "✅ SQL Server container created and running"
fi

echo ""
echo "========================================="
echo "Database Connection Details:"
echo "========================================="
echo "Server: localhost,1433"
echo "Database: EAgriTradeDB"
echo "User: sa"
echo "Password: YourStrong@Passw0rd"
echo ""

echo "========================================="
echo "Creating Database and Tables..."
echo "========================================="
echo ""

cd EAgriTradeAPI

# Check if migrations exist
if [ ! -d "Migrations" ]; then
    echo "📝 Creating initial migration..."
    dotnet ef migrations add InitialCreate
    echo "✅ Migration created"
else
    echo "📝 Migrations already exist"
fi

echo ""
echo "🔄 Applying migrations to database..."
dotnet ef database update

if [ $? -eq 0 ]; then
    echo ""
    echo "========================================="
    echo "✅ Database setup completed successfully!"
    echo "========================================="
    echo ""
    echo "Default Admin Account:"
    echo "  Email: admin@eagritrade.com"
    echo "  Password: Admin@123"
    echo ""
    echo "Next steps:"
    echo "  1. Run: cd EAgriTradeAPI && dotnet run"
    echo "  2. Open browser: https://localhost:7001/swagger"
    echo ""
else
    echo ""
    echo "❌ Database update failed. Please check the error messages above."
    exit 1
fi
