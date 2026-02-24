# E-AgriTrade Spring Boot Backend

Java Spring Boot backend with MySQL database for the E-AgriTrade platform.

## 📋 Prerequisites

- **Java JDK 17+** (download from https://adoptium.net/)
- **Maven 3.6+** (download from https://maven.apache.org/)
- **MySQL 8.0+** (download from https://dev.mysql.com/downloads/installer/)

## 🗄️ Database Setup

### Quick Setup with SQL Script

1. **Start MySQL Server** (ensure it's running)

2. **Run the setup script:**
   ```cmd
   mysql -u root -p < database-setup.sql
   ```
   Enter your MySQL root password when prompted.

See `database-setup.sql` for details.

### Custom Database Credentials

Edit `src/main/resources/application.properties` to change credentials.

## 🚀 Running the Application

```cmd
# First time (downloads dependencies)
mvn clean compile

# Start the backend
mvn spring-boot:run
```

Application runs on: **http://localhost:5125**

## 🔐 Default Admin Account

- **Email:** admin@eagritrade.com
- **Password:** Admin@123

## 📊 Database Tables

Auto-created on first startup:
- `users` - User accounts
- `products` - Farmer products  
- `bids` - Buyer bids
- `orders` - Purchase orders
- `email_otps` - OTP codes

## 🔧 Troubleshooting

See [SETUP-WINDOWS.md](../SETUP-WINDOWS.md) for complete troubleshooting guide.

---

**Full documentation:** [SETUP-WINDOWS.md](../SETUP-WINDOWS.md)
