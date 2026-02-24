# E-AgriTrade Platform

A modern agricultural trading platform connecting farmers and buyers with bidding and payment capabilities.

## 🚀 Quick Links

- **[Windows Setup Guide](SETUP-WINDOWS.md)** - Complete setup instructions for Windows
- **Frontend**: React 19.2.3 (Port 3000)
- **Backend Option 1**: .NET 8.0 with SQLite (Port 5125)
- **Backend Option 2**: Java Spring Boot 3.2 with MySQL (Port 5125)

## 📁 Project Structure

```
dotnet-project/
├── eagritrade-frontend/     # React Frontend
├── EAgriTradeAPI/           # .NET Backend (SQLite)
├── eagritrade-springboot/   # Java Spring Boot Backend (MySQL)
├── SETUP-WINDOWS.md         # Windows setup guide
└── README.md               # This file
```

## 📋 Prerequisites

- **Node.js** 18+ and npm (for Frontend)
- **For .NET Backend**: .NET SDK 8.0
- **For Java Backend**: JDK 17+, Maven 3.6+, MySQL 8.0+

## 🚀 Quick Start Guide

### 1. Start SQL Server Database

```bash
# Start Docker Desktop first, then run:
docker run -e "ACCEPT_EULA=Y" -e "MSSQL_SA_PASSWORD=YourStrong@Passw0rd" \
   -p 1433:1433 --name sqlserver2022 --hostname sqlserver2022 \
   -d mcr.microsoft.com/mssql/server:2022-latest
```

**Note:** Keep Docker Desktop running whenever you want to use the database.

To stop the database:
```bash
docker stop sqlserver2022
```

To restart the database:
```bash
docker start sqlserver2022
```

### 2. Create Database and Run Migrations

```bash
cd EAgriTradeAPI

# Install EF Core tools if not already installed
dotnet tool install --global dotnet-ef

# Create initial migration
dotnet ef migrations add InitialCreate

# Apply migration to create database and tables
dotnet ef database update
```

### 3. Run the API

```bash
cd EAgriTradeAPI
dotnet run
```

The API will be available at:
- HTTPS: https://localhost:7001
- HTTP: http://localhost:5000
- Swagger UI: https://localhost:7001/swagger

### 4. Setup React Frontend

```bash
cd /Users/suraj.dilipjadhav/repos/dotnet-project
npx create-react-app eagritrade-frontend
cd eagritrade-frontend
npm install axios react-router-dom
npm start
```

The React app will run at: http://localhost:3000

## 📊 Database Schema

### Tables Created:
1. **Users** - Admin, Farmers, Traders/Buyers
2. **Products** - Agricultural products listed by farmers
3. **Bids** - Bidding system for products
4. **Orders** - Order management
5. **Notifications** - System notifications

### Default Admin Account:
- Email: admin@eagritrade.com
- Password: Admin@123

## 🔑 API Endpoints

### Authentication
- `POST /api/Auth/register` - Register new user
- `POST /api/Auth/login` - Login

### Products
- `GET /api/Products` - Get all products (Public)
- `GET /api/Products/{id}` - Get product by ID
- `GET /api/Products/farmer/my-products` - Get farmer's products (Farmer only)
- `POST /api/Products` - Create product (Farmer only)
- `PUT /api/Products/{id}` - Update product (Farmer only)
- `DELETE /api/Products/{id}` - Delete product (Farmer/Admin)

### Bids
- `GET /api/Bids/product/{productId}` - Get bids for product (Farmer only)
- `GET /api/Bids/my-bids` - Get my bids (Buyer/Trader)
- `POST /api/Bids` - Create bid (Buyer/Trader)
- `PUT /api/Bids/{id}/status` - Accept/Reject bid (Farmer only)

### Orders
- `GET /api/Orders/my-orders` - Get my orders
- `GET /api/Orders/{id}` - Get order by ID
- `POST /api/Orders` - Create order (Buyer/Trader)
- `PUT /api/Orders/{id}/status` - Update order status

## 🛠️ Technology Stack

### Backend
- .NET 10.0
- Entity Framework Core 10.0
- SQL Server 2022
- JWT Authentication
- BCrypt for password hashing

### Frontend (To be created)
- React 18
- Axios for API calls
- React Router for navigation

## 📁 Project Structure

```
dotnet-project/
├── EAgriTradeAPI/
│   ├── Controllers/
│   │   ├── AuthController.cs
│   │   ├── ProductsController.cs
│   │   ├── BidsController.cs
│   │   └── OrdersController.cs
│   ├── Data/
│   │   └── ApplicationDbContext.cs
│   ├── DTOs/
│   │   ├── AuthDtos.cs
│   │   ├── ProductDtos.cs
│   │   ├── BidDtos.cs
│   │   └── OrderDtos.cs
│   ├── Models/
│   │   ├── User.cs
│   │   ├── Product.cs
│   │   ├── Bid.cs
│   │   ├── Order.cs
│   │   └── Notification.cs
│   ├── Services/
│   │   └── TokenService.cs
│   ├── appsettings.json
│   └── Program.cs
└── eagritrade-frontend/ (to be created)
```

## 🔧 Configuration

The connection string and JWT settings are in `appsettings.json`:

```json
{
  "ConnectionStrings": {
    "DefaultConnection": "Server=localhost,1433;Database=EAgriTradeDB;User Id=sa;Password=YourStrong@Passw0rd;..."
  },
  "Jwt": {
    "Key": "YourSuperSecretKeyThatIsAtLeast32CharactersLong!",
    "Issuer": "EAgriTradeAPI",
    "Audience": "EAgriTradeClient"
  }
}
```

## 📝 User Roles

1. **Admin** - Manage users, monitor system
2. **Farmer** - List products, manage bids, fulfill orders
3. **Trader/Buyer** - Browse products, place bids, create orders

## 🐛 Troubleshooting

### Database Connection Issues
1. Ensure Docker Desktop is running
2. Check if SQL Server container is running: `docker ps`
3. Verify connection string in appsettings.json

### Migration Issues
```bash
# Remove existing migrations
rm -rf Migrations/

# Create new migration
dotnet ef migrations add InitialCreate

# Update database
dotnet ef database update
```

### Port Already in Use
If ports 5000 or 7001 are in use, update `Properties/launchSettings.json`

## 📖 Next Steps

1. ✅ Database and API are ready
2. ⏳ Create React frontend components
3. ⏳ Implement authentication in React
4. ⏳ Create product listing and bidding UI
5. ⏳ Add order management interface

## 🤝 Testing the API

Use Swagger UI at https://localhost:7001/swagger to test all endpoints.

### Example: Register a Farmer
```json
POST /api/Auth/register
{
  "name": "John Farmer",
  "email": "john@farmer.com",
  "password": "Password123!",
  "role": "Farmer",
  "phone": "1234567890",
  "address": "Farm Address"
}
```

### Example: Login
```json
POST /api/Auth/login
{
  "email": "john@farmer.com",
  "password": "Password123!"
}
```

Copy the returned token and use it in Swagger by clicking "Authorize" and entering:
```
Bearer <your-token-here>
```

## 📞 Support

For issues or questions, refer to:
- .NET Documentation: https://docs.microsoft.com/dotnet
- Entity Framework Core: https://docs.microsoft.com/ef/core
- React Documentation: https://react.dev
