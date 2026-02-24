# E-AgriTrade Project - Quick Start Guide

## 📦 From ZIP to Running Application

Follow these steps to get the E-AgriTrade platform running on your Windows computer.

---

## Step 1: Extract the ZIP File

1. **Locate the ZIP file:** `eagritrade-project-20260201.zip`
2. **Right-click** on the ZIP file
3. **Select** "Extract All..."
4. **Choose location:** `C:\Projects\` (or any folder you prefer)
5. **Click** "Extract"

You should now have: `C:\Projects\eagritrade-project-20260201\`

---

## Step 2: Install Prerequisites

### 2.1 Install Node.js (Required for Frontend)

1. Go to: https://nodejs.org/
2. Download the **LTS version** (recommended)
3. Run the installer
4. Click "Next" through all steps (keep defaults)
5. **Restart your computer** after installation

**Verify installation:**
```cmd
node --version
npm --version
```

---

## Step 3: Choose Your Backend

You have **two backend options**. Choose ONE to start with:

### ✅ Option A: .NET Backend (EASIER - Recommended for first try)
- No database setup needed
- Uses SQLite (file-based)
- Faster to get started

### ✅ Option B: Java Backend (More setup required)
- Requires MySQL installation
- Requires Java JDK and Maven
- More production-like

**Let's start with .NET (easier):**

---

## Step 4A: Setup .NET Backend (Recommended)

### 4A.1 Install .NET SDK

1. Go to: https://dotnet.microsoft.com/download
2. Download **.NET 8.0 SDK** (not Runtime)
3. Run the installer
4. **Restart your terminal/command prompt**

**Verify installation:**
```cmd
dotnet --version
```

### 4A.2 Setup the Database

Open **Command Prompt** or **PowerShell**:

```cmd
cd C:\Projects\eagritrade-project-20260201\EAgriTradeAPI
dotnet restore
dotnet ef database update
```

This creates the SQLite database automatically!

---

## Step 5: Start the Application (.NET Backend)

### Terminal 1 - Start Backend

```cmd
cd C:\Projects\eagritrade-project-20260201\EAgriTradeAPI
dotnet run
```

**Wait until you see:** "Now listening on: http://localhost:5125"

✅ **Backend is running!** Keep this window open.

---

### Terminal 2 - Start Frontend

Open a **NEW** Command Prompt window:

```cmd
cd C:\Projects\eagritrade-project-20260201\eagritrade-frontend
npm install
```

**This will take 2-5 minutes** (downloads packages). Wait for it to complete.

Then start the frontend:

```cmd
npm start
```

**Wait until you see:** "Compiled successfully!"

Your browser will automatically open to: http://localhost:3000

✅ **Frontend is running!**

---

## Step 6: Test the Application

### 6.1 Login with Admin Account

1. On the homepage, click **"Login"**
2. Enter credentials:
   - **Email:** `admin@eagritrade.com`
   - **Password:** `Admin@123`
3. Click **"Login"**

You should be logged in and see the admin menu!

### 6.2 Create Test Accounts

1. Click **"Logout"**
2. Click **"Register"**
3. Create a **Farmer** account:
   - Name: `Test Farmer`
   - Email: `farmer@test.com`
   - Password: `Test@123`
   - Role: **Farmer**
   - Phone: `1234567890`
   - Address: `Farm Address`
4. Click **"Register"**

Repeat to create a **Buyer** account with different email.

### 6.3 Test Features

**As Farmer:**
- Go to "Add Product"
- Create a product (tomatoes, wheat, etc.)
- View in "My Products"

**As Buyer:**
- Browse products on homepage
- Click on a product
- Place a bid
- View in "My Orders"

---

## Step 7: Stopping the Application

### Stop Frontend
- Go to the terminal running `npm start`
- Press: **Ctrl + C**
- Type: `Y` and press Enter

### Stop Backend
- Go to the terminal running `dotnet run`
- Press: **Ctrl + C**

---

## Alternative: Step 4B - Setup Java Backend (Advanced)

**Skip this if you're using .NET backend above.**

### 4B.1 Install Java JDK

1. Go to: https://adoptium.net/
2. Download **JDK 17** or newer
3. Run installer
4. Note the installation path: `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot\`

**Set JAVA_HOME:**
1. Search Windows for "Environment Variables"
2. Click "Environment Variables"
3. Under "System variables", click "New"
4. Variable name: `JAVA_HOME`
5. Variable value: `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot\`
6. Click OK

**Verify:**
```cmd
java -version
```

### 4B.2 Install Maven

1. Go to: https://maven.apache.org/download.cgi
2. Download "Binary zip archive"
3. Extract to: `C:\Program Files\apache-maven-3.9.x`
4. Add to PATH:
   - Search "Environment Variables"
   - Edit "Path" variable
   - Add: `C:\Program Files\apache-maven-3.9.x\bin`
5. **Restart terminal**

**Verify:**
```cmd
mvn -version
```

### 4B.3 Install MySQL

1. Go to: https://dev.mysql.com/downloads/installer/
2. Download **MySQL Installer**
3. Run installer, choose "Developer Default"
4. During setup:
   - Set root password: `root123` (remember this!)
   - Keep port: `3306`
   - Create database:

```cmd
# Open MySQL Command Line Client (from Start menu)
# Enter root password

CREATE DATABASE eagritrade_db;
CREATE USER 'eagritrade_user'@'localhost' IDENTIFIED BY 'eagritrade_password';
GRANT ALL PRIVILEGES ON eagritrade_db.* TO 'eagritrade_user'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

**Or use the SQL script:**
```cmd
cd C:\Projects\eagritrade-project-20260201\eagritrade-springboot
mysql -u root -p < database-setup.sql
```

### 4B.4 Start Java Backend

**Terminal 1 - Backend:**
```cmd
cd C:\Projects\eagritrade-project-20260201\eagritrade-springboot
mvn clean compile
mvn spring-boot:run
```

**First run takes 5-10 minutes** (downloads dependencies). Be patient!

**Terminal 2 - Frontend:**
```cmd
cd C:\Projects\eagritrade-project-20260201\eagritrade-frontend
npm install
npm start
```

---

## Quick Reference Commands

### Check if services are running

**Backend:**
- Open browser: http://localhost:5125/api/Products
- Should see JSON (empty array or products list)

**Frontend:**
- Open browser: http://localhost:3000
- Should see E-AgriTrade homepage

### Restart Everything

1. Stop both terminals (Ctrl + C in each)
2. Start backend first, wait for "listening" message
3. Start frontend second, wait for "Compiled successfully"

---

## Common Issues

### "npm: command not found"
- Install Node.js
- Restart terminal
- Verify: `node --version`

### "dotnet: command not found"
- Install .NET SDK
- Restart terminal
- Verify: `dotnet --version`

### "Port 3000 is already in use"
```cmd
# Find the process
netstat -ano | findstr :3000
# Kill it (replace <PID> with the number shown)
taskkill /PID <PID> /F
```

### "Port 5125 is already in use"
```cmd
netstat -ano | findstr :5125
taskkill /PID <PID> /F
```

### Frontend shows "Network Error"
- Make sure backend is running first
- Check backend URL: http://localhost:5125/api/Products
- If nothing appears, restart backend

### MySQL won't start (Java backend)
- Open Services (services.msc)
- Find "MySQL80" service
- Right-click → Start
- Or restart computer

---

## File Structure After Extraction

```
eagritrade-project-20260201/
│
├── eagritrade-frontend/          ← React Frontend
│   ├── src/
│   ├── public/
│   └── package.json
│
├── EAgriTradeAPI/                ← .NET Backend
│   ├── Controllers/
│   ├── Models/
│   ├── DTOs/
│   └── EAgriTradeAPI.csproj
│
├── eagritrade-springboot/        ← Java Backend
│   ├── src/
│   ├── pom.xml
│   ├── database-setup.sql        ← MySQL setup script
│   └── README.md
│
├── SETUP-WINDOWS.md              ← Detailed setup guide
├── README.md                     ← Project overview
└── QUICK-START.md                ← This file!
```

---

## Default Login Credentials

**Admin Account (Both backends):**
- Email: `admin@eagritrade.com`
- Password: `Admin@123`

**Note:** The admin account is created automatically when you first start each backend!

---

## Next Steps

1. **Read SETUP-WINDOWS.md** for detailed documentation
2. **Explore the application** with different user roles:
   - Admin - Manage everything
   - Farmer - Add products, accept bids
   - Buyer - Browse, bid, purchase
3. **Try switching backends:**
   - Stop current backend (Ctrl + C)
   - Start the other backend
   - Refresh browser (Ctrl + F5)
   - Logout and login again

---

## Summary

✅ **Minimum to get started:**
1. Extract ZIP
2. Install Node.js
3. Install .NET SDK
4. Run `dotnet ef database update`
5. Start backend: `dotnet run`
6. Start frontend: `npm install` then `npm start`
7. Login at http://localhost:3000

🎉 **Enjoy E-AgriTrade!**

---

**Need more help?** 
- See **SETUP-WINDOWS.md** for troubleshooting
- Check **README.md** for API documentation
- Email the admin for support

**Happy Trading! 🌾**
