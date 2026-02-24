-- E-AgriTrade MySQL Database Setup Script
-- Run this script to create the database and user for the Java Spring Boot backend

-- ============================================
-- STEP 1: Create Database
-- ============================================

CREATE DATABASE IF NOT EXISTS eagritrade_db;

-- ============================================
-- STEP 2: Create User (if not exists)
-- ============================================

-- Note: This may fail if user already exists - that's OK!
CREATE USER IF NOT EXISTS 'eagritrade_user'@'localhost' IDENTIFIED BY 'eagritrade_password';

-- ============================================
-- STEP 3: Grant Permissions
-- ============================================

GRANT ALL PRIVILEGES ON eagritrade_db.* TO 'eagritrade_user'@'localhost';
FLUSH PRIVILEGES;

-- ============================================
-- STEP 4: Verify Setup
-- ============================================

-- Use the database
USE eagritrade_db;

-- Show that we're in the right database
SELECT DATABASE() AS current_database;

-- Show granted privileges
SHOW GRANTS FOR 'eagritrade_user'@'localhost';

-- ============================================
-- NOTES
-- ============================================

-- Tables will be created automatically when you start Spring Boot!
-- 
-- Tables that will be created:
-- - users (Admin, Farmer, Buyer accounts)
-- - products (Farmer products)
-- - bids (Buyer bids on products)
-- - orders (Purchase orders)
-- - email_otps (OTP verification codes)
--
-- Default admin account will be created automatically:
-- Email: admin@eagritrade.com
-- Password: Admin@123
--
-- Connection details for Spring Boot:
-- URL: jdbc:mysql://localhost:3306/eagritrade_db
-- Username: eagritrade_user
-- Password: eagritrade_password
--
-- These are configured in:
-- eagritrade-springboot/src/main/resources/application.properties

-- ============================================
-- OPTIONAL: Reset Database (USE WITH CAUTION!)
-- ============================================

-- Uncomment the lines below if you want to completely reset:
-- WARNING: This will delete ALL data!
--
-- DROP DATABASE IF EXISTS eagritrade_db;
-- DROP USER IF EXISTS 'eagritrade_user'@'localhost';
--
-- Then run this script again to recreate.

-- ============================================
-- SUCCESS MESSAGE
-- ============================================

SELECT 'Database setup completed successfully! You can now start the Spring Boot backend.' AS status;
