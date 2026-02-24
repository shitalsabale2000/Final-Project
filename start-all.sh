#!/bin/bash

echo "========================================="
echo "Starting E-AgriTrade System"
echo "========================================="
echo ""

# Check if SQL Server is running
if ! docker ps --format '{{.Names}}' | grep -q "^sqlserver2022$"; then
    echo "⚙️  Starting SQL Server..."
    docker start sqlserver2022
    sleep 5
fi

echo "✅ SQL Server is running"
echo ""

# Open new terminal for API
echo "🚀 Starting API Server in new terminal..."
osascript -e 'tell app "Terminal" to do script "cd '"$PWD"'/EAgriTradeAPI && dotnet run"'

# Wait a bit for API to start
sleep 3

# Open new terminal for React
echo "🚀 Starting React Frontend in new terminal..."
osascript -e 'tell app "Terminal" to do script "cd '"$PWD"'/eagritrade-frontend && npm start"'

echo ""
echo "========================================="
echo "✅ Application Started!"
echo "========================================="
echo ""
echo "🌐 URLs:"
echo "   API: https://localhost:7001"
echo "   Swagger: https://localhost:7001/swagger"
echo "   Frontend: http://localhost:3000"
echo ""
echo "💡 Check the new terminal windows for logs"
echo ""
