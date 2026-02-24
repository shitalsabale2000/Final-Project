#!/bin/bash

echo "========================================="
echo "Stopping E-AgriTrade System"
echo "========================================="
echo ""

# Stop SQL Server
if docker ps --format '{{.Names}}' | grep -q "^sqlserver2022$"; then
    echo "⚙️  Stopping SQL Server..."
    docker stop sqlserver2022
    echo "✅ SQL Server stopped"
else
    echo "ℹ️  SQL Server is not running"
fi

# Kill dotnet and node processes (be careful with this)
echo ""
echo "⚙️  Stopping API and Frontend processes..."

# Find and kill dotnet processes for this project
pkill -f "dotnet run" 2>/dev/null && echo "✅ API server stopped" || echo "ℹ️  No API server running"

# Find and kill node processes for react
pkill -f "react-scripts start" 2>/dev/null && echo "✅ Frontend stopped" || echo "ℹ️  No frontend running"

echo ""
echo "✅ All services stopped"
echo ""
