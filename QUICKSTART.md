# 🚀 QUICK START GUIDE - E-AgriTrade System

This guide will help you run the E-AgriTrade system on your MacBook.

## ✅ What's Already Installed

- ✅ .NET 10 SDK
- ✅ Docker (SQL Server)
- ✅ Node.js & npm
- ✅ All NuGet packages
- ✅ All npm packages
- ✅ Complete .NET API
- ✅ Complete React Frontend

## 🎯 Quick Start (3 Easy Steps)

### Option 1: Automated Setup (Recommended)

```bash
cd /Users/suraj.dilipjadhav/repos/dotnet-project
./setup-complete.sh
```

This will:
1. ✅ Verify all prerequisites
2. ✅ Start SQL Server in Docker
3. ✅ Create database and tables
4. ✅ Install all dependencies

After setup completes, run:

```bash
./start-all.sh
```

This will open 2 new terminal windows:
- Terminal 1: .NET API Server
- Terminal 2: React Frontend

### Option 2: Manual Setup

#### Step 1: Start SQL Server

**First, open Docker Desktop app, then:**

```bash
cd /Users/suraj.dilipjadhav/repos/dotnet-project

# Start SQL Server container
docker run -e "ACCEPT_EULA=Y" -e "MSSQL_SA_PASSWORD=YourStrong@Passw0rd" \
   -p 1433:1433 --name sqlserver2022 --hostname sqlserver2022 \
   -d mcr.microsoft.com/mssql/server:2022-latest
```

**Wait 30 seconds for SQL Server to start**

#### Step 2: Create Database

```bash
cd EAgriTradeAPI

# Create database migration
dotnet ef migrations add InitialCreate

# Apply migration to create database
dotnet ef database update
```

#### Step 3: Run the Application

**Terminal 1 - API Server:**
```bash
cd /Users/suraj.dilipjadhav/repos/dotnet-project/EAgriTradeAPI
dotnet run
```

**Terminal 2 - React Frontend:**
```bash
cd /Users/suraj.dilipjadhav/repos/dotnet-project/eagritrade-frontend
npm start
```

## 🌐 Access the Application

Once both servers are running:

- **React Frontend**: http://localhost:3000
- **API Server**: https://localhost:7001
- **API Documentation (Swagger)**: https://localhost:7001/swagger

## 👤 Default Admin Account

```
Email: admin@eagritrade.com
Password: Admin@123
```

## 📝 How to Use the Application

### 1. Register a New User

1. Go to http://localhost:3000
2. Click "Register"
3. Fill in the form:
   - Name: Your name
   - Email: your.email@example.com
   - Password: YourPassword123!
   - Role: Choose "Farmer" or "Trader"
   - Phone & Address (optional)
4. Click Register

### 2. Login

1. Click "Login"
2. Enter your email and password
3. Click Login

### 3. Test the API (Using Swagger)

1. Go to https://localhost:7001/swagger
2. Click on "POST /api/Auth/login"
3. Click "Try it out"
4. Enter:
```json
{
  "email": "admin@eagritrade.com",
  "password": "Admin@123"
}
```
5. Copy the returned token
6. Click "Authorize" button at top
7. Enter: `Bearer <your-token>`
8. Now you can test all other endpoints!

## 🛑 Stop the Application

### Option 1: Automated Stop

```bash
./stop-all.sh
```

### Option 2: Manual Stop

**Stop servers:** Press `Ctrl+C` in each terminal

**Stop SQL Server:**
```bash
docker stop sqlserver2022
```

## 🔄 Restart the Application

If Docker Desktop is already running and SQL Server container exists:

```bash
# Start SQL Server
docker start sqlserver2022

# Start API (Terminal 1)
cd EAgriTradeAPI && dotnet run

# Start Frontend (Terminal 2)
cd eagritrade-frontend && npm start
```

Or use the quick script:
```bash
./start-all.sh
```

## 🐛 Troubleshooting

### Problem: "Cannot connect to Docker"
**Solution:** Start Docker Desktop application first

### Problem: "Port 5000 or 7001 already in use"
**Solution:** Stop any existing processes:
```bash
lsof -ti:5000 | xargs kill -9
lsof -ti:7001 | xargs kill -9
```

### Problem: "Database connection failed"
**Solution:**
1. Check if SQL Server is running: `docker ps`
2. If not, start it: `docker start sqlserver2022`
3. Wait 10 seconds and try again

### Problem: "Migrations failed"
**Solution:** Delete and recreate migrations:
```bash
cd EAgriTradeAPI
rm -rf Migrations/
dotnet ef migrations add InitialCreate
dotnet ef database update
```

### Problem: "npm start" shows errors
**Solution:** Reinstall dependencies:
```bash
cd eagritrade-frontend
rm -rf node_modules package-lock.json
npm install
npm start
```

## 📊 Database Information

- **Server**: localhost,1433
- **Database Name**: EAgriTradeDB
- **Username**: sa
- **Password**: YourStrong@Passw0rd

### Tables Created:
1. **Users** - All system users (Admin, Farmers, Traders/Buyers)
2. **Products** - Agricultural products listed by farmers
3. **Bids** - Bidding system for products
4. **Orders** - Order management and tracking
5. **Notifications** - System notifications

## 📱 API Endpoints

### Authentication
- `POST /api/Auth/register` - Register new user
- `POST /api/Auth/login` - User login

### Products
- `GET /api/Products` - Get all products
- `GET /api/Products/{id}` - Get product details
- `GET /api/Products/farmer/my-products` - Get farmer's products
- `POST /api/Products` - Create new product (Farmer only)
- `PUT /api/Products/{id}` - Update product (Farmer only)
- `DELETE /api/Products/{id}` - Delete product (Farmer/Admin only)

### Bids
- `GET /api/Bids/product/{productId}` - Get bids for a product (Farmer only)
- `GET /api/Bids/my-bids` - Get my bids (Buyer/Trader only)
- `POST /api/Bids` - Place a bid (Buyer/Trader only)
- `PUT /api/Bids/{id}/status` - Accept/Reject bid (Farmer only)

### Orders
- `GET /api/Orders/my-orders` - Get all my orders
- `GET /api/Orders/{id}` - Get order details
- `POST /api/Orders` - Create new order (Buyer/Trader only)
- `PUT /api/Orders/{id}/status` - Update order status

## 🔐 User Roles

### Admin
- Manage all users
- View all transactions
- Delete any content

### Farmer
- List agricultural products
- Set prices and quantities
- View and respond to bids
- Manage orders for their products

### Trader/Buyer
- Browse all products
- Place bids on products
- Create orders
- Track order status

## 💾 Database Commands

```bash
# View all containers
docker ps -a

# View running containers only
docker ps

# Start SQL Server
docker start sqlserver2022

# Stop SQL Server
docker stop sqlserver2022

# View SQL Server logs
docker logs sqlserver2022

# Remove container (database will be lost)
docker rm sqlserver2022

# Connect to SQL Server (if you have sqlcmd installed)
sqlcmd -S localhost,1433 -U sa -P 'YourStrong@Passw0rd'
```

## 📁 Project Structure

```
dotnet-project/
├── EAgriTradeAPI/                 # .NET Web API
│   ├── Controllers/               # API Controllers
│   ├── Data/                      # Database Context
│   ├── DTOs/                      # Data Transfer Objects
│   ├── Models/                    # Database Models
│   ├── Services/                  # Business Logic
│   ├── appsettings.json          # Configuration
│   └── Program.cs                # Entry Point
│
├── eagritrade-frontend/           # React Frontend
│   ├── public/                    # Static files
│   ├── src/
│   │   ├── contexts/             # React Context (Auth)
│   │   ├── pages/                # React Pages
│   │   ├── services/             # API Services
│   │   ├── App.js                # Main App
│   │   └── App.css               # Styles
│   └── package.json              # npm dependencies
│
├── README.md                      # Full Documentation
├── QUICKSTART.md                 # This file
├── setup-complete.sh             # Automated setup script
├── setup-database.sh             # Database setup script
├── start-all.sh                  # Start all services
└── stop-all.sh                   # Stop all services
```

## 🎓 Next Steps

1. ✅ **Register as a Farmer**
   - Create products
   - Set prices
   - Manage inventory

2. ✅ **Register as a Buyer/Trader**
   - Browse products
   - Place bids
   - Create orders

3. ✅ **Test the Bidding System**
   - Buyer places bid
   - Farmer accepts/rejects bid

4. ✅ **Test Order Management**
   - Create orders
   - Track order status
   - Update payment status

## 📞 Need Help?

Check the main README.md for detailed information about:
- System architecture
- Complete API documentation
- Development guidelines
- Advanced configuration

## 🎉 That's It!

You now have a fully functional AgriTech trading platform running locally!

### Quick Reference Card:

```bash
# First time setup
./setup-complete.sh

# Start application
./start-all.sh

# Stop application
./stop-all.sh

# Manual start API
cd EAgriTradeAPI && dotnet run

# Manual start Frontend
cd eagritrade-frontend && npm start
```

Happy coding! 🚜🌾
