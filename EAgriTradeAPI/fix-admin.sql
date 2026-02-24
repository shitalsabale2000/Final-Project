DELETE FROM Users WHERE Email = 'admin@eagritrade.com';
INSERT INTO Users (UserId, Name, Email, PasswordHash, Role, Phone, Address, CreatedAt, IsActive) VALUES (1, 'Admin User', 'admin@eagritrade.com', '$2a$11$eHqZ5EqW3rVZQxH7MKUxV.JxVxJ0VxJ0VxJ0VxJ0VxJ0VxJ0VxJ0e', 'Admin', '1234567890', 'Admin Office', '2026-01-01 00:00:00', 1);
SELECT 'Admin user added successfully';
SELECT UserId, Name, Email, Role FROM Users WHERE Email = 'admin@eagritrade.com';