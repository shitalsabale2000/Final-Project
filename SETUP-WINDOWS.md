# E-AgriTrade Project Setup Guide for Windows

This guide will help you set up and run the E-AgriTrade platform on Windows with both .NET and Java Spring Boot backends.

## Project Structure

```
dotnet-project/
├── eagritrade-frontend/     # React Frontend (Port 3000)
├── EAgriTradeAPI/           # .NET Backend (Port 5125)
└── eagritrade-springboot/   # Java Spring Boot Backend (Port 5125)
```

**Note:** Both backends use the same port (5125). Run only one backend at a time!

---

## Prerequisites

### 1. Node.js and npm
- Download and install from: https://nodejs.org/ (LTS version recommended)
- Verify installation:
  ```cmd
  node --version
  npm --version
  ```

### 2. .NET SDK (for .NET Backend)
- Download and install .NET 8.0 SDK from: https://dotnet.microsoft.com/download
- Verify installation:
  ```cmd
  dotnet --version
  ```

### 3. Java JDK (for Spring Boot Backend)
- Download and install Java JDK 17 or higher from: https://adoptium.net/ or https://www.oracle.com/java/technologies/downloads/
- Verify installation:
  ```cmd
  java -version
  javac -version
  ```

### 4. Maven (for Spring Boot Backend)
- Download from: https://maven.apache.org/download.cgi
- Extract to `C:\Program Files\apache-maven-3.x.x`
- Add to PATH: `C:\Program Files\apache-maven-3.x.x\bin`
- Verify installation:
  ```cmd
  mvn -version
  ```

### 5. MySQL Database (for Spring Boot Backend)
- Download and install MySQL 8.0+ from: https://dev.mysql.com/downloads/installer/
- During installation:
  - Set root password (remember this!)
  - Keep default port 3306
- Or use MySQL Workbench for easier management

---

## Database Setup

### ⚠️ IMPORTANT: Database Information

**Both backends have SEPARATE databases:**

| Backend | Database | Auto-Created? | Location |
|---------|----------|---------------|----------|
| **.NET** | SQLite | ✅ Yes | `EAgriTradeAPI/EAgriTrade.db` file |
| **Java** | MySQL | ❌ No - Manual setup required | MySQL Server |

**Data is NOT shared between backends!** Each has its own users, products, orders, etc.

---

### MySQL Setup (Required for Spring Boot Backend Only)

**Skip this section if you only want to run the .NET backend.**

#### Option 1: Using MySQL Command Line

1. Open MySQL Command Line Client (from Start Menu)
2. Enter your root password
3. Run these commands:

```sql
CREATE DATABASE eagritrade_db;

CREATE USER 'eagritrade_user'@'localhost' IDENTIFIED BY 'eagritrade_password';

GRANT ALL PRIVILEGES ON eagritrade_db.* TO 'eagritrade_user'@'localhost';

FLUSH PRIVILEGES;

USE eagritrade_db;

-- Verify database is created
SHOW DATABASES;
```

#### Option 2: Using MySQL Workbench

1. Open MySQL Workbench
2. Connect to your local MySQL server
3. Click on "Create Schema" icon
4. Name it: `eagritrade_db`
5. Click Apply

Then run this SQL:
```sql
CREATE USER 'eagritrade_user'@'localhost' IDENTIFIED BY 'eagritrade_password';
GRANT ALL PRIVILEGES ON eagritrade_db.* TO 'eagritrade_user'@'localhost';
FLUSH PRIVILEGES;
```

**Note:** If you want to use different credentials, update the file:
`eagritrade-springboot/src/main/resources/application.properties`

#### Automatic Table Creation

Both backends automatically create tables on first startup:
- **.NET**: Uses Entity Framework migrations
- **Java**: Uses Hibernate with `spring.jpa.hibernate.ddl-auto=update`

**Tables created automatically:**
- `users` - User accounts
- `products` - Farmer products
- `bids` - Buyer bids
- `orders` - Purchase orders
- `email_otps` - OTP verification codes

#### Database Seeding

Both backends automatically create a default admin account on first run:

**Admin Account (Both Backends):**
- Email: `admin@eagritrade.com`
- Password: `Admin@123`
- Role: Admin

---

## Running the Frontend (React)

### First Time Setup

1. Open Command Prompt or PowerShell
2. Navigate to the frontend folder:
   ```cmd
   cd path\to\dotnet-project\eagritrade-frontend
   ```

3. Install dependencies:
   ```cmd
   npm install
   ```

### Starting the Frontend

```cmd
npm start
```

- The app will open at: http://localhost:3000
- Keep this terminal window open
- To stop: Press `Ctrl + C`

---

## Running the .NET Backend (SQLite Database)

### First Time Setup

1. Open a NEW Command Prompt or PowerShell window
2. Navigate to the .NET backend folder:
   ```cmd
   cd path\to\dotnet-project\EAgriTradeAPI
   ```

3. Restore dependencies:
   ```cmd
   dotnet restore
   ```

4. Apply database migrations (creates SQLite database automatically):
   ```cmd
   dotnet ef database update
   ```

### Starting the .NET Backend

```cmd
dotnet run
```

- Backend runs at: http://localhost:5125
- Keep this terminal window open
- To stop: Press `Ctrl + C`

### Default .NET Admin Account
- Email: `admin@eagritrade.com`
- Password: `Admin@123`

---

## Running the Java Spring Boot Backend (MySQL Database)

### First Time Setup

1. **Ensure MySQL is running** (check Services or Task Manager)

2. Open a NEW Command Prompt or PowerShell window

3. Navigate to the Spring Boot folder:
   ```cmd
   cd path\to\dotnet-project\eagritrade-springboot
   ```

4. **IMPORTANT:** Verify MySQL connection settings in:
   `src\main\resources\application.properties`
   
   Should contain:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/eagritrade_db
   spring.datasource.username=eagritrade_user
   spring.datasource.password=eagritrade_password
   ```

5. Clean and compile:
   ```cmd
   mvn clean compile
   ```

### Starting the Spring Boot Backend

```cmd
mvn spring-boot:run
```

- Backend runs at: http://localhost:5125
- First run takes longer (downloads dependencies)
- Tables are created automatically on first startup
- Keep this terminal window open
- To stop: Press `Ctrl + C`

### Default Java Admin Account
- Email: `admin@eagritrade.com`
- Password: `Admin@123`

---

## Testing the Setup

### 1. Test Frontend
- Open browser: http://localhost:3000
- Should see E-AgriTrade home page

### 2. Test Backend (whichever you're running)

**Test with Browser:**
- Go to: http://localhost:5125/api/Products
- Should see JSON response (empty array or products list)

**Test with curl (if installed):**
```cmd
curl http://localhost:5125/api/Products
```

**Test with PowerShell:**
```powershell
Invoke-WebRequest -Uri http://localhost:5125/api/Products
```

### 3. Test Login
1. Go to http://localhost:3000/login
2. Use admin credentials:
   - Email: `admin@eagritrade.com`
   - Password: `Admin@123`
3. Should redirect to home page with admin menu

---

## Switching Between Backends

### To Switch from .NET to Java:

1. Stop .NET backend: Press `Ctrl + C` in .NET terminal
2. Start Java backend:
   ```cmd
   cd path\to\dotnet-project\eagritrade-springboot
   mvn spring-boot:run
   ```
3. Refresh the frontend browser (Ctrl + F5)
4. **Note:** You may need to logout and login again

### To Switch from Java to .NET:

1. Stop Java backend: Press `Ctrl + C` in Java terminal
2. Start .NET backend:
   ```cmd
   cd path\to\dotnet-project\EAgriTradeAPI
   dotnet run
   ```
3. Refresh the frontend browser (Ctrl + F5)
4. **Note:** You may need to logout and login again

**Important:** The databases are separate:
- .NET uses SQLite (file: `EAgriTrade.db` in EAgriTradeAPI folder)
- Java uses MySQL (`eagritrade_db` database)

Each has separate user accounts and data!

---

## Database Management

### Viewing Your Data

#### .NET Backend (SQLite)

**Option 1: Using DB Browser for SQLite**
1. Download from: https://sqlitebrowser.org/
2. Open the file: `EAgriTradeAPI/EAgriTrade.db`
3. Browse tables: users, products, bids, orders, etc.

**Option 2: Using VS Code Extension**
1. Install "SQLite" extension in VS Code
2. Right-click `EAgriTrade.db` → Open Database
3. View tables in the SQLite Explorer panel

#### Java Backend (MySQL)

**Using MySQL Workbench:**
1. Open MySQL Workbench
2. Connect to localhost
3. Click on `eagritrade_db` database
4. View tables: users, products, bids, orders, etc.

**Using Command Line:**
```cmd
mysql -u eagritrade_user -p
-- Enter password: eagritrade_password

USE eagritrade_db;
SHOW TABLES;
SELECT * FROM users;
SELECT * FROM products;
```

### Resetting the Database

#### .NET Backend
```cmd
cd EAgriTradeAPI
# Delete the database file
del EAgriTrade.db

# Recreate with migrations
dotnet ef database update
```

#### Java Backend
```sql
-- In MySQL Command Line or Workbench
DROP DATABASE eagritrade_db;
CREATE DATABASE eagritrade_db;
GRANT ALL PRIVILEGES ON eagritrade_db.* TO 'eagritrade_user'@'localhost';
```

Then restart Spring Boot - tables will be recreated automatically.

### Adding Sample Data

Both backends create an admin account automatically. To add more test data:

1. **Register test users** through the frontend (http://localhost:3000/register)
   - Create a Farmer account
   - Create a Buyer account

2. **Login as Farmer** and add products

3. **Login as Buyer** and place bids

4. **Or use API directly:**

```cmd
# Register a farmer
curl -X POST http://localhost:5125/api/Auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Test Farmer\",\"email\":\"farmer@test.com\",\"password\":\"Test@123\",\"role\":\"Farmer\",\"phone\":\"1234567890\",\"address\":\"Farm Address\"}"

# Register a buyer
curl -X POST http://localhost:5125/api/Auth/register ^
  -H "Content-Type: application/json" ^
  -d "{\"name\":\"Test Buyer\",\"email\":\"buyer@test.com\",\"password\":\"Test@123\",\"role\":\"Buyer\",\"phone\":\"9876543210\",\"address\":\"Buyer Address\"}"
```

### Database Schema Changes

If you modify the models/entities:

**.NET Backend:**
```cmd
# Create a new migration
dotnet ef migrations add MigrationName

# Apply to database
dotnet ef database update
```

**Java Backend:**
- Tables are automatically updated on startup (due to `ddl-auto=update`)
- For production, change to `ddl-auto=validate` and use Flyway/Liquibase

---

## Common Issues and Solutions

### Frontend Issues

**Issue:** `npm: command not found`
- **Solution:** Install Node.js and restart your terminal

**Issue:** Port 3000 already in use
- **Solution:** Find and stop the process:
  ```cmd
  netstat -ano | findstr :3000
  taskkill /PID <PID_NUMBER> /F
  ```

### .NET Backend Issues

**Issue:** `dotnet: command not found`
- **Solution:** Install .NET SDK and restart terminal

**Issue:** Port 5125 already in use
- **Solution:** Find and stop the process:
  ```cmd
  netstat -ano | findstr :5125
  taskkill /PID <PID_NUMBER> /F
  ```

**Issue:** Database error
- **Solution:** Delete `EAgriTrade.db` file and run:
  ```cmd
  dotnet ef database update
  ```

### Java Spring Boot Issues

**Issue:** `mvn: command not found`
- **Solution:** 
  1. Install Maven
  2. Add Maven bin folder to PATH
  3. Restart terminal

**Issue:** `JAVA_HOME not set`
- **Solution:**
  1. Find Java installation: `C:\Program Files\Java\jdk-17.x.x`
  2. Set environment variable:
     ```cmd
     setx JAVA_HOME "C:\Program Files\Java\jdk-17.x.x"
     ```
  3. Restart terminal

**Issue:** MySQL connection error
- **Solution:**
  1. Verify MySQL is running (Services.msc → MySQL80)
  2. Check credentials in `application.properties`
  3. Test MySQL connection:
     ```cmd
     mysql -u eagritrade_user -p
     ```

**Issue:** Port 5125 already in use
- **Solution:** Stop other backend or find process:
  ```cmd
  netstat -ano | findstr :5125
  taskkill /PID <PID_NUMBER> /F
  ```

**Issue:** Table creation failed
- **Solution:**
  1. Drop and recreate database:
     ```sql
     DROP DATABASE eagritrade_db;
     CREATE DATABASE eagritrade_db;
     ```
  2. Restart Spring Boot

**Issue:** Long startup time
- **Solution:** First run downloads dependencies (5-10 minutes), subsequent runs are faster

---

## API Endpoints (Both Backends)

### Authentication
- POST `/api/Auth/register` - Register new user
- POST `/api/Auth/login` - Login
- POST `/api/Auth/send-otp` - Send OTP
- POST `/api/Auth/verify-otp` - Verify OTP

### Products
- GET `/api/Products` - Get all products
- GET `/api/Products/{id}` - Get product by ID
- POST `/api/Products` - Create product (Farmer only)
- PUT `/api/Products/{id}` - Update product
- DELETE `/api/Products/{id}` - Delete product

### Bids
- GET `/api/Bids/my-bids` - Get buyer's bids
- GET `/api/Bids/farmer/my-bids` - Get farmer's bids
- POST `/api/Bids` - Create bid (Buyer only)
- PUT `/api/Bids/{id}/status` - Accept/Reject bid (Farmer only)

### Orders
- GET `/api/Orders/my-orders` - Get user's orders
- POST `/api/Orders` - Create order
- PUT `/api/Orders/{id}/status` - Update order status

### Payment
- POST `/api/Payment/initiate` - Initiate payment
- POST `/api/Payment/complete` - Complete payment
- GET `/api/Payment/pending-payments` - Get pending payments

### Admin (Admin role only)
- GET `/api/Admin/users` - List all users
- GET `/api/Admin/products` - List all products
- GET `/api/Admin/orders` - List all orders
- GET `/api/Admin/bids` - List all bids
- GET `/api/Admin/statistics` - Dashboard statistics

---

## User Roles

### Admin
- Manage all users, products, orders, bids
- View statistics dashboard
- Cannot be deleted by other admins

### Farmer
- Create and manage products
- View and accept/reject bids on their products
- View orders for their products
- Track sales

### Buyer
- Browse products
- Place bids on products
- Make direct purchases
- Complete payments
- Track orders

---

## Development Notes

### Backend Compatibility
Both backends have identical APIs. The frontend works with both seamlessly.

**Differences:**
- .NET uses SQLite (embedded database file)
- Java uses MySQL (requires MySQL server)
- Data is NOT shared between backends

### Frontend Changes
Recent updates ensure compatibility with both backends:
- Handles both PascalCase (.NET) and camelCase (Java) responses
- Authentication persists on page refresh
- Normalized data structures

### Database Seeding
Both backends automatically create an admin account on first run:
- Email: `admin@eagritrade.com`
- Password: `Admin@123`

---

## Project Sharing Checklist

Send your friend these files/folders:

### Required:
- ✅ `eagritrade-frontend/` - React frontend
- ✅ `EAgriTradeAPI/` - .NET backend
- ✅ `eagritrade-springboot/` - Java backend
- ✅ `SETUP-WINDOWS.md` - This setup guide

### Exclude (large/generated files):
- ❌ `eagritrade-frontend/node_modules/`
- ❌ `eagritrade-frontend/build/`
- ❌ `EAgriTradeAPI/bin/`
- ❌ `EAgriTradeAPI/obj/`
- ❌ `EAgriTradeAPI/EAgriTrade.db` (will be created)
- ❌ `eagritrade-springboot/target/`
- ❌ `eagritrade-springboot/.mvn/`

Your friend will:
1. Extract the project folder
2. Follow this guide step-by-step
3. Install prerequisites
4. Set up MySQL (for Java backend)
5. Run npm install, dotnet restore, or mvn clean compile
6. Start the components

---

## Quick Start Commands (Summary)

### Start All Components:

**Terminal 1 - Frontend:**
```cmd
cd eagritrade-frontend
npm install
npm start
```

**Terminal 2 - .NET Backend:**
```cmd
cd EAgriTradeAPI
dotnet restore
dotnet ef database update
dotnet run
```

**OR Terminal 2 - Java Backend:**
```cmd
cd eagritrade-springboot
mvn clean compile
mvn spring-boot:run
```

Access the app at: http://localhost:3000

---

## Support

If you encounter issues:

1. Check the "Common Issues and Solutions" section
2. Verify all prerequisites are installed
3. Ensure MySQL is running (for Java backend)
4. Check that ports 3000 and 5125 are not in use
5. Try restarting terminals after installing software
6. Check application logs in the terminal windows

---

## Security Notes

- Default passwords are for development only
- Change admin password after first login
- Use strong passwords in production
- MySQL credentials should be changed for production
- JWT tokens expire after 24 hours

---

**Last Updated:** February 1, 2026

**Compatible With:**
- Windows 10/11
- Node.js 18+
- .NET 8.0
- Java 17+
- Maven 3.6+
- MySQL 8.0+
