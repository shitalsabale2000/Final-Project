# Email OTP Setup Guide

## ✅ What's Been Added

Email OTP authentication has been added to your E-AgriTrade project with:
- 6-digit OTP generation
- Email sending via Gmail SMTP
- OTP verification before login
- OTP expiration (5 minutes)
- Beautiful HTML email templates

## 📧 Gmail Setup (Required)

### Step 1: Create/Use Gmail Account
You can use:
- Your personal Gmail
- Create a new dummy Gmail account (recommended for testing)

### Step 2: Enable App Password in Gmail

**IMPORTANT:** You need an App Password (not your regular Gmail password)

1. Go to your Google Account: https://myaccount.google.com/
2. Click **Security** (left sidebar)
3. Under "How you sign in to Google", click **2-Step Verification**
   - If not enabled, enable it first
4. Scroll down and click **App passwords**
5. Select:
   - App: **Mail**
   - Device: **Other (Custom name)** - Enter "E-AgriTrade"
6. Click **Generate**
7. Copy the 16-character password (format: xxxx xxxx xxxx xxxx)

### Step 3: Update appsettings.json

Open `/EAgriTradeAPI/appsettings.json` and update:

```json
"EmailSettings": {
  "FromEmail": "your-email@gmail.com",
  "FromName": "E-AgriTrade",
  "SmtpHost": "smtp.gmail.com",
  "SmtpPort": "587",
  "SmtpUsername": "your-email@gmail.com",
  "SmtpPassword": "xxxx xxxx xxxx xxxx"
}
```

Replace:
- `your-email@gmail.com` with your Gmail address (both FromEmail and SmtpUsername)
- `xxxx xxxx xxxx xxxx` with the 16-character app password you generated

## 🔐 New API Endpoints

### 1. Send OTP
**POST** `/api/Auth/send-otp`

Request:
```json
{
  "email": "buyer@test.com"
}
```

Response:
```json
{
  "message": "OTP sent successfully to your email"
}
```

### 2. Verify OTP & Login
**POST** `/api/Auth/verify-otp`

Request:
```json
{
  "email": "buyer@test.com",
  "otpCode": "123456",
  "password": "buyer123"
}
```

Response:
```json
{
  "userId": 9,
  "name": "Test Buyer",
  "email": "buyer@test.com",
  "role": "Buyer",
  "token": "eyJhbGc..."
}
```

## 🧪 Testing

### Using Swagger (http://localhost:5125/swagger)

1. **Send OTP:**
   - Go to `/api/Auth/send-otp`
   - Click "Try it out"
   - Enter email: `buyer@test.com`
   - Click "Execute"
   - Check your email for the OTP

2. **Verify OTP:**
   - Go to `/api/Auth/verify-otp`
   - Click "Try it out"
   - Enter:
     - email: `buyer@test.com`
     - otpCode: `123456` (from email)
     - password: `buyer123`
   - Click "Execute"
   - You'll get the JWT token

### Using cURL

```bash
# Send OTP
curl -X POST http://localhost:5125/api/Auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{"email":"buyer@test.com"}'

# Verify OTP (replace 123456 with actual OTP from email)
curl -X POST http://localhost:5125/api/Auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"email":"buyer@test.com","otpCode":"123456","password":"buyer123"}'
```

## 📱 Email Templates Included

Your OTP emails will look professional with:
- ✅ Branded header (E-AgriTrade)
- ✅ Large, easy-to-read OTP code
- ✅ Expiration notice (5 minutes)
- ✅ Responsive design
- ✅ Professional footer

## 🔄 OTP Flow

1. User enters email on login page
2. System sends 6-digit OTP to email
3. User receives email with OTP
4. User enters OTP + password
5. System verifies OTP and password
6. User is logged in with JWT token

## 🎯 OTP Features

- **6-digit random code** (100000-999999)
- **5-minute expiration** for security
- **One-time use** - OTP marked as used after verification
- **Auto-cleanup** - Old unused OTPs deleted when new one requested
- **Email validation** - User must exist in database

## 🚀 Next Steps

1. Update `appsettings.json` with your Gmail credentials
2. Restart the backend: `dotnet run`
3. Test with Swagger or cURL
4. Integrate OTP login in your React frontend

## ⚠️ Important Notes

- **Never commit** your real Gmail password to Git
- Use `.gitignore` to exclude `appsettings.json` (already done)
- App passwords are safer than regular passwords
- For production, consider using SendGrid, AWS SES, or similar services

## 📊 Database

New table `EmailOtps` created with:
- OtpId (Primary Key)
- Email
- OtpCode
- CreatedAt
- ExpiresAt
- IsUsed
- UsedAt
- Purpose

## 🎉 Ready!

Your email OTP system is fully set up. Just add your Gmail credentials and start testing!
