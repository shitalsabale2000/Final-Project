# E-AgriTrade Platform - Setup Instructions for Windows

## Prerequisites Installation

### 1. Install .NET SDK (Required for Backend)
1. Visit: https://dotnet.microsoft.com/download
2. Download **.NET 8.0 SDK** (or latest LTS version)
3. Run the installer
4. Verify installation by opening **Command Prompt** or **PowerShell**:
   ```bash
   dotnet --version
   ```
   Should show version 8.0 or higher

### 2. Install Node.js (Required for Frontend)
1. Visit: https://nodejs.org/
2. Download **LTS version** (20.x or higher)
3. Run the installer (includes npm)
4. Verify installation:
   ```bash
   node --version
   npm --version
   ```

### 3. Install Visual Studio Code
1. Visit: https://code.visualstudio.com/
2. Download Windows version
3. Install with default settings

### 4. Install VS Code Extensions (Recommended)
Open VS Code and install these extensions:
- **C# Dev Kit** (Microsoft) - for .NET development
- **C#** (Microsoft) - C# language support
- **ESLint** - JavaScript linting
- **Prettier** - Code formatter

## Project Setup

### Step 1: Extract the Project
1. Extract the `dotnet-project.zip` file to a location like:
   ```
   C:\Projects\dotnet-project
   ```
2. Open VS Code
3. Click **File → Open Folder**
4. Select the `dotnet-project` folder

### Step 2: Setup Backend API

1. Open **Terminal** in VS Code (`Ctrl + ~` or View → Terminal)

2. Navigate to backend folder:
   ```bash
   cd EAgriTradeAPI
   ```

3. Restore NuGet packages:
   ```bash
   dotnet restore
   ```

4. Build the project:
   ```bash
   dotnet build
   ```

5. **Database is included!** The SQLite database file `EAgriTradeDB.db` is already in the backend folder with sample data.

6. Run the backend:
   ```bash
   dotnet run
   ```

7. You should see:
   ```
   Now listening on: http://localhost:5125
   ```

8. **Keep this terminal running** - don't close it!

9. Test the API by opening browser: http://localhost:5125/swagger

### Step 3: Setup Frontend

1. Open a **NEW Terminal** in VS Code (Click `+` button in terminal panel)

2. Navigate to frontend folder:
   ```bash
   cd eagritrade-frontend
   ```

3. Install npm packages:
   ```bash
   npm install
   ```
   This will take a few minutes to download all dependencies.

4. Start the frontend:
   ```bash
   npm start
   ```

5. Browser should automatically open to: http://localhost:3000

6. **Keep this terminal running** too!

## Using the Application

### Default Users (Already in Database)

#### Admin User
- **Email:** admin@eagritrade.com
- **Password:** Admin@123
- **Access:** Full platform management, statistics, CRUD operations

#### Test Farmer (if needed, you can register new ones)
- Register at: http://localhost:3000/register
- Select Role: **Farmer**
- Features: Add products, manage bids, manage orders

#### Test Buyer (if needed, you can register new ones)
- Register at: http://localhost:3000/register
- Select Role: **Buyer**
- Features: Browse products, place bids, buy directly, track orders

### Application Features by Role

#### Admin Dashboard
1. Login with admin credentials
2. Click **Dashboard** in navigation
3. Access to:
   - Statistics (8 metrics)
   - User Management (CRUD)
   - Order Management (CRUD)
   - Bid Management (CRUD)
   - Product Management (CRUD)

#### Farmer Workflow
1. Register/Login as Farmer
2. **Add Product**: Fill in product details (name, category, price, quantity, etc.)
3. **My Products**: View and manage your products
4. **Bids**: See all bids on your products, accept/reject them
5. **Orders**: View orders (auto-created when you accept a bid)

#### Buyer Workflow
1. Register/Login as Buyer
2. **Products**: Browse all available products
3. Click **View Details** on any product
4. **Place a Bid**: Enter your bid amount and quantity
5. **Buy Now**: Purchase directly at listed price
6. **My Orders**: Track your orders

## Troubleshooting

### Backend Issues

**Problem:** "Command 'dotnet' not found"
- **Solution:** .NET SDK not installed. Follow Prerequisites Step 1.

**Problem:** Port 5125 already in use
- **Solution:** 
  ```bash
  # Kill the process using port 5125
  netstat -ano | findstr :5125
  taskkill /PID <PID_NUMBER> /F
  ```

**Problem:** Database errors
- **Solution:** The database file is included. If corrupted:
  ```bash
  # Delete and recreate
  del EAgriTradeDB.db
  dotnet ef database update
  ```

### Frontend Issues

**Problem:** "npm command not found"
- **Solution:** Node.js not installed. Follow Prerequisites Step 2.

**Problem:** Port 3000 already in use
- **Solution:** When prompted, press `Y` to run on different port (3001)

**Problem:** "Failed to compile" errors
- **Solution:**
  ```bash
  # Delete node_modules and reinstall
  rmdir /s node_modules
  del package-lock.json
  npm install
  ```

**Problem:** "Cannot connect to API"
- **Solution:** Make sure backend is running on localhost:5125

### Network Issues

**Problem:** CORS errors in browser console
- **Solution:** Backend CORS is configured for localhost:3000, 3001, 5173
  If using different port, update `Program.cs` in backend

## Project Structure

```
dotnet-project/
├── EAgriTradeAPI/              # Backend .NET API
│   ├── Controllers/            # API endpoints
│   ├── Models/                 # Database models
│   ├── Data/                   # Database context
│   ├── DTOs/                   # Data transfer objects
│   ├── EAgriTradeDB.db        # SQLite database (INCLUDED)
│   ├── appsettings.json       # Configuration
│   └── Program.cs             # Application entry point
│
└── eagritrade-frontend/        # React Frontend
    ├── src/
    │   ├── components/         # Reusable components
    │   ├── pages/             # Page components
    │   ├── contexts/          # Authentication context
    │   ├── services/          # API service layer
    │   └── App.js             # Main app component
    ├── public/                # Static assets
    └── package.json           # Dependencies

```

## API Endpoints Overview

### Authentication
- `POST /api/Auth/register` - Register new user (Farmer/Buyer)
- `POST /api/Auth/login` - Login

### Products
- `GET /api/Products` - List all products
- `GET /api/Products/{id}` - Product details
- `POST /api/Products` - Create product (Farmer only)
- `PUT /api/Products/{id}` - Update product (Farmer only)
- `DELETE /api/Products/{id}` - Delete product (Farmer only)

### Bids
- `GET /api/Bids/farmer` - Farmer's received bids
- `GET /api/Bids/my-bids` - Buyer's placed bids
- `POST /api/Bids` - Place bid (Buyer only)
- `PUT /api/Bids/{id}/status` - Accept/Reject bid (Farmer only)

### Orders
- `GET /api/Orders/buyer` - Buyer's orders
- `GET /api/Orders/farmer` - Farmer's orders
- `POST /api/Orders` - Create order
- `PUT /api/Orders/{id}/status` - Update order status

### Admin (Admin role required)
- `GET /api/Admin/statistics` - Platform statistics
- `GET /api/Admin/users` - List all users
- `PUT /api/Admin/users/{id}` - Update user
- `DELETE /api/Admin/users/{id}` - Delete user
- Similar endpoints for orders, bids, products

## Database Schema

### Users Table
- UserId (Primary Key)
- Name, Email, PasswordHash
- Phone, Address
- Role (Admin/Farmer/Buyer)
- IsActive, CreatedAt

### Products Table
- ProductId (Primary Key)
- Name, Description, Category
- Price, Quantity, Unit
- FarmerId (Foreign Key → Users)
- IsAvailable, ImageUrl
- CreatedAt, UpdatedAt

### Bids Table
- BidId (Primary Key)
- ProductId (Foreign Key → Products)
- BuyerId (Foreign Key → Users)
- BidAmount, Quantity
- Status (Pending/Accepted/Rejected)
- Message, CreatedAt

### Orders Table
- OrderId (Primary Key)
- ProductId (Foreign Key → Products)
- BuyerId (Foreign Key → Users)
- Quantity, TotalAmount
- Status (Pending/Confirmed/Shipped/Delivered/Cancelled)
- PaymentStatus, OrderDate, DeliveryDate

### Notifications Table
- NotificationId (Primary Key)
- UserId (Foreign Key → Users)
- Message, IsRead, CreatedAt

## Security Notes

- Passwords are hashed using **BCrypt** (never stored in plain text)
- JWT tokens used for authentication
- Role-based authorization on all protected endpoints
- CORS configured for local development only

## Development Tips

### Running Both Servers Simultaneously
1. Use VS Code's split terminal feature
2. Left terminal: `cd EAgriTradeAPI && dotnet run`
3. Right terminal: `cd eagritrade-frontend && npm start`

### Viewing Database
To view/edit SQLite database:
1. Install VS Code extension: **SQLite Viewer**
2. Right-click `EAgriTradeDB.db` → Open with SQLite Viewer

### API Testing
Use Swagger UI for testing API endpoints:
- Open: http://localhost:5125/swagger
- Test endpoints directly from browser
- See request/response schemas

### Hot Reload
- **Backend:** Auto-reloads on file changes when running `dotnet run`
- **Frontend:** Auto-reloads when you save files

## Common Commands Reference

### Backend Commands
```bash
# Navigate to backend
cd EAgriTradeAPI

# Restore packages
dotnet restore

# Build project
dotnet build

# Run project
dotnet run

# Run with watch (auto-reload)
dotnet watch run

# Create migration (if database changes)
dotnet ef migrations add MigrationName

# Update database
dotnet ef database update
```

### Frontend Commands
```bash
# Navigate to frontend
cd eagritrade-frontend

# Install dependencies
npm install

# Start development server
npm start

# Build for production
npm run build

# Run tests
npm test
```

## Contact & Support

If you encounter any issues:
1. Check the Troubleshooting section above
2. Verify both backend and frontend are running
3. Check browser console (F12) for errors
4. Check terminal output for error messages

## License

This project is for educational purposes.

---

**Happy Coding! 🚀**
