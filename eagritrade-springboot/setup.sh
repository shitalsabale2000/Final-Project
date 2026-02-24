#!/bin/bash

echo "🚀 E-AgriTrade Spring Boot Setup Script"
echo "========================================"

# Check Java
echo "✓ Checking Java..."
if command -v java &> /dev/null; then
    java -version
else
    echo "❌ Java not found. Please install Java 17+"
    exit 1
fi

# Check Maven
echo "✓ Checking Maven..."
if command -v mvn &> /dev/null; then
    mvn -version
else
    echo "❌ Maven not found. Please install Maven 3.6+"
    exit 1
fi

# Check MySQL
echo "✓ Checking MySQL..."
if command -v mysql &> /dev/null; then
    echo "MySQL found"
else
    echo "⚠️  MySQL not found. Installing..."
    brew install mysql
    brew services start mysql
fi

# Create database
echo "📊 Creating database..."
mysql -u root -p -e "CREATE DATABASE IF NOT EXISTS eagritrade_db;"

echo ""
echo "✅ Setup complete!"
echo ""
echo "Next steps:"
echo "1. Update src/main/resources/application.properties with your MySQL password"
echo "2. Update Gmail credentials in application.properties"
echo "3. Run: mvn clean install"
echo "4. Run: mvn spring-boot:run"
echo ""
