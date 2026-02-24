-- E-AgriTrade Database Schema
-- This file is for reference only. The database is created automatically via Entity Framework migrations.

-- Database: EAgriTradeDB
-- SQL Server 2022

-- =================================================================
-- Table: Users
-- Description: Stores all users (Admin, Farmers, Traders/Buyers)
-- =================================================================
CREATE TABLE Users (
    UserId INT PRIMARY KEY IDENTITY(1,1),
    Name NVARCHAR(100) NOT NULL,
    Email NVARCHAR(100) NOT NULL UNIQUE,
    PasswordHash NVARCHAR(255) NOT NULL,
    Role NVARCHAR(20) NOT NULL CHECK (Role IN ('Admin', 'Farmer', 'Trader', 'Buyer')),
    Phone NVARCHAR(15),
    Address NVARCHAR(255),
    CreatedAt DATETIME2 NOT NULL DEFAULT GETUTCDATE(),
    UpdatedAt DATETIME2,
    IsActive BIT NOT NULL DEFAULT 1,
    INDEX IX_Users_Email (Email)
);

-- =================================================================
-- Table: Products
-- Description: Agricultural products listed by farmers
-- =================================================================
CREATE TABLE Products (
    ProductId INT PRIMARY KEY IDENTITY(1,1),
    Name NVARCHAR(200) NOT NULL,
    Description NVARCHAR(1000),
    Category NVARCHAR(50) NOT NULL,
    Price DECIMAL(10, 2) NOT NULL,
    Quantity INT NOT NULL,
    Unit NVARCHAR(50),
    IsAvailable BIT NOT NULL DEFAULT 1,
    ImageUrl NVARCHAR(255),
    CreatedAt DATETIME2 NOT NULL DEFAULT GETUTCDATE(),
    UpdatedAt DATETIME2,
    FarmerId INT NOT NULL,
    FOREIGN KEY (FarmerId) REFERENCES Users(UserId)
);

-- =================================================================
-- Table: Bids
-- Description: Bidding system for products
-- =================================================================
CREATE TABLE Bids (
    BidId INT PRIMARY KEY IDENTITY(1,1),
    BidAmount DECIMAL(10, 2) NOT NULL,
    Quantity INT NOT NULL,
    Status NVARCHAR(20) NOT NULL DEFAULT 'Pending' CHECK (Status IN ('Pending', 'Accepted', 'Rejected')),
    Message NVARCHAR(500),
    CreatedAt DATETIME2 NOT NULL DEFAULT GETUTCDATE(),
    UpdatedAt DATETIME2,
    ProductId INT NOT NULL,
    BuyerId INT NOT NULL,
    FOREIGN KEY (ProductId) REFERENCES Products(ProductId),
    FOREIGN KEY (BuyerId) REFERENCES Users(UserId)
);

-- =================================================================
-- Table: Orders
-- Description: Order management and tracking
-- =================================================================
CREATE TABLE Orders (
    OrderId INT PRIMARY KEY IDENTITY(1,1),
    Quantity INT NOT NULL,
    TotalAmount DECIMAL(10, 2) NOT NULL,
    Status NVARCHAR(20) NOT NULL DEFAULT 'Pending' CHECK (Status IN ('Pending', 'Confirmed', 'Shipped', 'Delivered', 'Cancelled')),
    PaymentStatus NVARCHAR(20) NOT NULL DEFAULT 'Pending' CHECK (PaymentStatus IN ('Pending', 'Completed', 'Failed')),
    TransactionId NVARCHAR(100),
    ShippingAddress NVARCHAR(500),
    OrderDate DATETIME2 NOT NULL DEFAULT GETUTCDATE(),
    DeliveryDate DATETIME2,
    UpdatedAt DATETIME2,
    ProductId INT NOT NULL,
    BuyerId INT NOT NULL,
    BidId INT,
    FOREIGN KEY (ProductId) REFERENCES Products(ProductId),
    FOREIGN KEY (BuyerId) REFERENCES Users(UserId),
    FOREIGN KEY (BidId) REFERENCES Bids(BidId)
);

-- =================================================================
-- Table: Notifications
-- Description: System notifications for users
-- =================================================================
CREATE TABLE Notifications (
    NotificationId INT PRIMARY KEY IDENTITY(1,1),
    Title NVARCHAR(100) NOT NULL,
    Message NVARCHAR(500) NOT NULL,
    Type NVARCHAR(20) NOT NULL CHECK (Type IN ('Bid', 'Order', 'Payment', 'System')),
    IsRead BIT NOT NULL DEFAULT 0,
    CreatedAt DATETIME2 NOT NULL DEFAULT GETUTCDATE(),
    UserId INT NOT NULL,
    FOREIGN KEY (UserId) REFERENCES Users(UserId)
);

-- =================================================================
-- Default Admin User (Password: Admin@123)
-- =================================================================
INSERT INTO Users (Name, Email, PasswordHash, Role, Phone, Address, IsActive)
VALUES (
    'Admin User',
    'admin@eagritrade.com',
    '$2a$11$encrypted_password_hash_here', -- BCrypt hash of 'Admin@123'
    'Admin',
    '1234567890',
    'Admin Office',
    1
);

-- =================================================================
-- Sample Data (Optional - for testing)
-- =================================================================

-- Sample Farmer
INSERT INTO Users (Name, Email, PasswordHash, Role, Phone, Address, IsActive)
VALUES (
    'John Farmer',
    'john@farmer.com',
    '$2a$11$sample_hash', -- Password123!
    'Farmer',
    '9876543210',
    'Farm Road, Village',
    1
);

-- Sample Trader
INSERT INTO Users (Name, Email, PasswordHash, Role, Phone, Address, IsActive)
VALUES (
    'Mike Trader',
    'mike@trader.com',
    '$2a$11$sample_hash', -- Password123!
    'Trader',
    '8765432109',
    'Market Street, City',
    1
);

-- Sample Products
INSERT INTO Products (Name, Description, Category, Price, Quantity, Unit, IsAvailable, FarmerId)
VALUES 
    ('Organic Wheat', 'Premium quality organic wheat', 'Grains', 2500.00, 100, 'Quintal', 1, 2),
    ('Fresh Tomatoes', 'Farm fresh tomatoes', 'Vegetables', 30.00, 500, 'kg', 1, 2),
    ('Basmati Rice', 'Aged basmati rice', 'Grains', 5000.00, 50, 'Quintal', 1, 2);

-- =================================================================
-- Useful Queries
-- =================================================================

-- Get all active products with farmer details
SELECT 
    p.ProductId, p.Name, p.Description, p.Category, 
    p.Price, p.Quantity, p.Unit, p.IsAvailable,
    u.Name AS FarmerName, u.Email AS FarmerEmail
FROM Products p
INNER JOIN Users u ON p.FarmerId = u.UserId
WHERE p.IsAvailable = 1;

-- Get all bids for a product
SELECT 
    b.BidId, b.BidAmount, b.Quantity, b.Status, b.Message,
    b.CreatedAt,
    u.Name AS BuyerName,
    p.Name AS ProductName
FROM Bids b
INNER JOIN Users u ON b.BuyerId = u.UserId
INNER JOIN Products p ON b.ProductId = p.ProductId
WHERE b.ProductId = 1
ORDER BY b.CreatedAt DESC;

-- Get all orders for a buyer
SELECT 
    o.OrderId, o.Quantity, o.TotalAmount, o.Status, 
    o.PaymentStatus, o.OrderDate,
    p.Name AS ProductName,
    u.Name AS SellerName
FROM Orders o
INNER JOIN Products p ON o.ProductId = p.ProductId
INNER JOIN Users u ON p.FarmerId = u.UserId
WHERE o.BuyerId = 3
ORDER BY o.OrderDate DESC;

-- Get user statistics
SELECT 
    Role,
    COUNT(*) AS TotalUsers,
    SUM(CASE WHEN IsActive = 1 THEN 1 ELSE 0 END) AS ActiveUsers
FROM Users
GROUP BY Role;

-- Get sales statistics
SELECT 
    u.Name AS Farmer,
    COUNT(DISTINCT p.ProductId) AS TotalProducts,
    COUNT(o.OrderId) AS TotalOrders,
    SUM(o.TotalAmount) AS TotalRevenue
FROM Users u
LEFT JOIN Products p ON u.UserId = p.FarmerId
LEFT JOIN Orders o ON p.ProductId = o.ProductId
WHERE u.Role = 'Farmer'
GROUP BY u.UserId, u.Name;
