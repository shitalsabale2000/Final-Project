# 🌾 E-AgriTrade Platform - Windows Setup Guide

## What You'll Get

A complete agricultural trading platform with Admin, Farmer, and Buyer roles.

## ⚡ Prerequisites (Install These First)

### 1. Install .NET SDK
- Visit: https://dotnet.microsoft.com/download
- Download: **.NET 8.0 SDK** (or latest)
- Run installer → Default settings → Done
- Verify in Command Prompt:
  ```
  dotnet --version
  ```

### 2. Install Node.js
- Visit: https://nodejs.org/
- Download: **20.x LTS** version
- Run installer → Default settings → Done
- Verify in Command Prompt:
  ```
  node --version
  npm --version
  ```

### 3. Install Visual Studio Code
- Visit: https://code.visualstudio.com/
- Download Windows version
- Install with default settings

## 📦 Setup Steps

1. **Extract the ZIP** to `C:\Projects\dotnet-project\`

2. **Open in VS Code**
   - Open Visual Studio Code
   - File → Open Folder
   - Select `C:\Projects\dotnet-project`

3. **Open Terminal in VS Code**
   - Press `` Ctrl + ` `` or View → Terminal

4. **Start Backend** (First Terminal)
   ```bash
   cd EAgriTradeAPI
   dotnet restore
   dotnet run
   ```
   Wait for: "Now listening on: http://localhost:5125"

5. **Start Frontend** (New Terminal - Click + button)
   ```bash
   cd eagritrade-frontend
   npm install
   npm start
   ```
   Browser opens automatically to http://localhost:3000

## 🎉 You're Done!

Login as Admin:
- Email: `admin@eagritrade.com`
- Password: `Admin@123`

Or register a new Farmer/Buyer account!

## 📚 Need Help?

Open `SETUP_INSTRUCTIONS.md` for:
- Detailed troubleshooting
- API documentation
- Feature guides
- Common issues

## 🚀 Quick Start Script

**Even Easier:** Double-click `QUICK_START.bat` in the project folder!

(Make sure you installed .NET SDK and Node.js first)

---

**Having issues?** Check `SETUP_INSTRUCTIONS.md` for complete troubleshooting guide.
