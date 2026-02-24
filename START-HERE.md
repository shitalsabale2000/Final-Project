# 🎯 INSTANT START GUIDE

## What You Have Now ✅

✅ .NET 10 SDK installed on your MacBook  
✅ Docker with SQL Server 2022 ready  
✅ Complete .NET Web API with 16 endpoints  
✅ Complete React Frontend  
✅ All packages installed  
✅ Database schema ready  
✅ Automation scripts ready  

---

## 🚀 Start Your Application (3 Commands!)

### Step 1️⃣: Open Terminal

```bash
cd /Users/suraj.dilipjadhav/repos/dotnet-project
```

### Step 2️⃣: Setup Everything (First Time Only)

```bash
./setup-complete.sh
```

⏱️ **Wait 1-2 minutes** - This will:
- ✅ Check all installations
- ✅ Start SQL Server in Docker
- ✅ Create database and tables
- ✅ Install all dependencies

### Step 3️⃣: Start the Application

```bash
./start-all.sh
```

This opens 2 new terminal windows:
- **Terminal 1**: API Server (https://localhost:7001)
- **Terminal 2**: React Frontend (http://localhost:3000)

---

## 🌐 Open Your Browser

After both servers start (wait ~30 seconds):

### Main Application
```
http://localhost:3000
```

### API Documentation (Swagger)
```
https://localhost:7001/swagger
```

---

## 🎮 Try It Out!

### 1. Register a New Account

1. Go to http://localhost:3000
2. Click **"Register"**
3. Fill in:
   - Name: **Your Name**
   - Email: **your@email.com**
   - Password: **Password123!**
   - Role: **Farmer** (or Trader/Buyer)
4. Click **Register**

✅ You'll be logged in automatically!

### 2. Or Use Admin Account

```
Email: admin@eagritrade.com
Password: Admin@123
```

---

## 🛑 Stop the Application

When you're done:

```bash
./stop-all.sh
```

Or press `Ctrl+C` in each terminal window.

---

## 🔄 Restart Later

Next time you want to run the app:

```bash
cd /Users/suraj.dilipjadhav/repos/dotnet-project
./start-all.sh
```

**That's it!** No need to run setup again.

---

## 📚 Need More Help?

### Quick Reference
- **Full Documentation**: `README.md`
- **Detailed Guide**: `QUICKSTART.md`
- **Project Summary**: `PROJECT-SUMMARY.md`

### Common Issues

**Problem: Docker not running**
- **Solution**: Open Docker Desktop app first

**Problem: Port already in use**
```bash
# Kill process on port 5000
lsof -ti:5000 | xargs kill -9

# Kill process on port 7001
lsof -ti:7001 | xargs kill -9
```

**Problem: SQL Server won't start**
```bash
# Restart Docker container
docker restart sqlserver2022
```

---

## 🎯 What You Can Do

### As a Farmer 👨‍🌾
- ✅ List your agricultural products
- ✅ Set prices and quantities
- ✅ Receive and manage bids
- ✅ Process orders

### As a Buyer/Trader 🛒
- ✅ Browse all available products
- ✅ Place bids on products
- ✅ Create and track orders
- ✅ View order history

### As Admin 👔
- ✅ Manage all users
- ✅ View all transactions
- ✅ Monitor system activity

---

## 📊 System Overview

```
┌─────────────────────────────────────┐
│   http://localhost:3000             │
│   React Frontend (Your UI)          │
└─────────────────────────────────────┘
              ↓ API Calls
┌─────────────────────────────────────┐
│   https://localhost:7001            │
│   .NET Web API (Your Backend)       │
└─────────────────────────────────────┘
              ↓ Database
┌─────────────────────────────────────┐
│   localhost:1433                    │
│   SQL Server (Your Database)        │
└─────────────────────────────────────┘
```

---

## ⚡ Quick Command Reference

```bash
# Setup (first time only)
./setup-complete.sh

# Start application
./start-all.sh

# Stop application
./stop-all.sh

# Start SQL Server only
docker start sqlserver2022

# Stop SQL Server only
docker stop sqlserver2022

# View SQL Server logs
docker logs sqlserver2022

# Check what's running
docker ps
```

---

## 🎉 You're All Set!

Your complete E-AgriTrade system is ready to use!

**Next**: Open http://localhost:3000 and start exploring! 🚀

---

**Need Help?** Check `QUICKSTART.md` or `README.md` for detailed information.
