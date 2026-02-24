#!/bin/bash

echo "========================================="
echo "E-AgriTrade System - Complete Setup"
echo "========================================="
echo ""

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

# Step 1: Check Prerequisites
echo "📋 Step 1: Checking Prerequisites..."
echo ""

# Check .NET
if command -v dotnet &> /dev/null; then
    echo -e "${GREEN}✅ .NET SDK installed:${NC} $(dotnet --version)"
else
    echo -e "${RED}❌ .NET SDK not found${NC}"
    echo "   Please install: brew install --cask dotnet-sdk"
    exit 1
fi

# Check Docker
if command -v docker &> /dev/null; then
    echo -e "${GREEN}✅ Docker installed:${NC} $(docker --version | cut -d' ' -f3)"
else
    echo -e "${RED}❌ Docker not found${NC}"
    echo "   Please install Docker Desktop for Mac"
    exit 1
fi

# Check Node.js
if command -v node &> /dev/null; then
    echo -e "${GREEN}✅ Node.js installed:${NC} $(node --version)"
else
    echo -e "${RED}❌ Node.js not found${NC}"
    echo "   Please install: brew install node"
    exit 1
fi

echo ""
echo "========================================="
echo "🐳 Step 2: Setting up SQL Server"
echo "========================================="
echo ""

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo -e "${RED}❌ Docker is not running${NC}"
    echo "   Please start Docker Desktop and run this script again"
    exit 1
fi

# Check if container exists
if docker ps -a --format '{{.Names}}' | grep -q "^sqlserver2022$"; then
    if docker ps --format '{{.Names}}' | grep -q "^sqlserver2022$"; then
        echo -e "${GREEN}✅ SQL Server container is running${NC}"
    else
        echo -e "${YELLOW}⚙️  Starting SQL Server container...${NC}"
        docker start sqlserver2022
        sleep 10
        echo -e "${GREEN}✅ SQL Server started${NC}"
    fi
else
    echo -e "${YELLOW}⚙️  Creating SQL Server container...${NC}"
    docker run -e "ACCEPT_EULA=Y" -e "MSSQL_SA_PASSWORD=YourStrong@Passw0rd" \
       -p 1433:1433 --name sqlserver2022 --hostname sqlserver2022 \
       -d mcr.microsoft.com/mssql/server:2022-latest
    
    echo -e "${YELLOW}⏳ Waiting for SQL Server to start (30 seconds)...${NC}"
    sleep 30
    echo -e "${GREEN}✅ SQL Server container created${NC}"
fi

echo ""
echo "========================================="
echo "🗄️  Step 3: Creating Database"
echo "========================================="
echo ""

cd EAgriTradeAPI

# Install EF Core tools if not installed
if ! dotnet tool list -g | grep -q "dotnet-ef"; then
    echo -e "${YELLOW}⚙️  Installing Entity Framework Core tools...${NC}"
    dotnet tool install --global dotnet-ef
fi

# Create migration if not exists
if [ ! -d "Migrations" ]; then
    echo -e "${YELLOW}⚙️  Creating database migration...${NC}"
    dotnet ef migrations add InitialCreate
    echo -e "${GREEN}✅ Migration created${NC}"
else
    echo -e "${GREEN}✅ Migrations already exist${NC}"
fi

echo ""
echo -e "${YELLOW}⚙️  Applying migrations to database...${NC}"
dotnet ef database update

if [ $? -eq 0 ]; then
    echo -e "${GREEN}✅ Database created successfully${NC}"
else
    echo -e "${RED}❌ Database creation failed${NC}"
    exit 1
fi

cd ..

echo ""
echo "========================================="
echo "📦 Step 4: Installing Frontend Dependencies"
echo "========================================="
echo ""

cd eagritrade-frontend
echo -e "${YELLOW}⚙️  Installing npm packages...${NC}"
npm install --silent
echo -e "${GREEN}✅ Frontend dependencies installed${NC}"

cd ..

echo ""
echo "========================================="
echo "🎉 Setup Complete!"
echo "========================================="
echo ""
echo -e "${GREEN}✅ All components are ready!${NC}"
echo ""
echo "📝 Default Admin Account:"
echo "   Email: admin@eagritrade.com"
echo "   Password: Admin@123"
echo ""
echo "🚀 To start the application:"
echo ""
echo "   Terminal 1 - API Server:"
echo "   $ cd EAgriTradeAPI && dotnet run"
echo "   Access API: https://localhost:7001"
echo "   Swagger UI: https://localhost:7001/swagger"
echo ""
echo "   Terminal 2 - React Frontend:"
echo "   $ cd eagritrade-frontend && npm start"
echo "   Access App: http://localhost:3000"
echo ""
echo "💡 Quick start script available:"
echo "   $ ./start-all.sh"
echo ""
