--  NISHAN SUPERMARKET – DATABASE QUERIES
--   6.1  Basic  Queries          (15 queries)
--   6.2  Advanced Queries with Joins,  Aggregation & Filtering  (10 queries)
--   Section 3: Reset + Reseed Sample Data

SET SQL_SAFE_UPDATES = 0;
USE nishan_supermarket;

--  6.1  BASIC CRUD QUERIES (15 queries)
-- 1.1 Get all products
SELECT ProductID, Name, Price, CategoryID, SupplierID
FROM Products;

-- 1.2 Insert a product
INSERT INTO Products(Name, Price, CategoryID, SupplierID)
VALUES('Fresh Croissant', 2.50, 1, 1);

-- 1.3 Update a product
UPDATE Products
SET Name='Fresh Baguette Demo', Price=3.75
WHERE Name='Fresh Croissant';

-- 1.4 Delete a product
DELETE FROM Products WHERE Name='Fresh Baguette Demo';


-- 1.5 Get all inventory records
SELECT ProductID, WarehouseID, Quantity, MinStockLevel, LastUpdated
FROM Inventory;

-- 1.6 Insert / upsert inventory record
INSERT INTO Inventory(ProductID, WarehouseID, Quantity, MinStockLevel)
VALUES(1, 1, 50, 20)
ON DUPLICATE KEY UPDATE
    Quantity      = VALUES(Quantity),
    MinStockLevel = VALUES(MinStockLevel);


-- 1.7 Get all bakery production records
SELECT ProductionID, ProductID, ProductionDate, Quantity, EstimatedDemand, WasteQuantity
FROM BakeryProduction;

-- 1.8 Get all sales (joined with line items)
SELECT s.SalesID, s.SaleDate, s.CustomerID, s.WorkerID,
       si.ProductID, si.Quantity, s.TotalAmount
FROM Sales s
JOIN Sales_Info si ON s.SalesID = si.SalesID;

-- 1.9 Get all alerts, newest first
SELECT AlertID, ProductID, WarehouseID, AlertDate, Message
FROM Alerts
ORDER BY AlertID DESC;

-- 1.10 Check if a low-stock alert already exists today for an item
SELECT COUNT(*) FROM Alerts
WHERE ProductID = 1 AND WarehouseID = 1 AND AlertDate = CURDATE();

-- 1.11 Products supplied by each supplier
SELECT s.Name    AS SupplierName,
       c.CategoryName,
       p.Name    AS ProductName,
       p.Price
FROM Products p
JOIN Suppliers s  ON p.SupplierID = s.SupplierID
JOIN Categories c ON p.CategoryID = c.CategoryID
ORDER BY s.Name, c.CategoryName;

-- 1.12 Workers at each branch with salary info
SELECT b.Name    AS BranchName,
       w.Name    AS WorkerName,
       w.Role,
       w.Salary,
       w.HireDate
FROM Workers w
JOIN Branches b ON w.BranchID = b.BranchID
ORDER BY b.Name, w.Name;

-- 1.13 Total revenue vs total purchase cost — estimated profit
SELECT
    (SELECT COALESCE(SUM(TotalAmount), 0) FROM Sales)     AS TotalRevenue,
    (SELECT COALESCE(SUM(TotalCost),   0) FROM Purchases) AS TotalCost,
    (SELECT COALESCE(SUM(TotalAmount), 0) FROM Sales) -
    (SELECT COALESCE(SUM(TotalCost),   0) FROM Purchases) AS EstimatedProfit;

-- 1.14 Products per category with price statistics
SELECT c.CategoryName,
       COUNT(p.ProductID) AS ProductCount,
       AVG(p.Price)       AS AvgPrice,
       MIN(p.Price)       AS MinPrice,
       MAX(p.Price)       AS MaxPrice
FROM Categories c
LEFT JOIN Products p ON c.CategoryID = p.CategoryID
GROUP BY c.CategoryID, c.CategoryName
ORDER BY ProductCount DESC;

-- 1.15 Detailed Q1 2026 sales report
SELECT s.SalesID,
       s.SaleDate,
       c.Name       AS CustomerName,
       w.Name       AS WorkerName,
       p.Name       AS ProductName,
       si.Quantity,
       s.TotalAmount
FROM Sales s
JOIN Customer    c  ON s.CustomerID = c.CustomerID
JOIN Workers     w  ON s.WorkerID   = w.WorkerID
JOIN Sales_Info  si ON s.SalesID    = si.SalesID
JOIN Products    p  ON si.ProductID = p.ProductID
WHERE s.SaleDate BETWEEN '2026-01-01' AND '2026-03-31'
ORDER BY s.SaleDate DESC;


--  6.2  ADVANCED QUERIES WITH JOINS, AGGREGATION & FILTERING
-- 2.1 Daily revenue, full year 2026
SELECT SaleDate, SUM(TotalAmount) AS DailyRevenue
FROM Sales
WHERE SaleDate BETWEEN '2026-01-01' AND '2026-12-31'
GROUP BY SaleDate
ORDER BY SaleDate;

-- 2.2 Top 10 best-selling products by quantity
SELECT p.Name AS ProductName,
       SUM(si.Quantity) AS TotalSold
FROM Sales_Info si
JOIN Products p ON si.ProductID = p.ProductID
GROUP BY p.ProductID, p.Name
ORDER BY TotalSold DESC
LIMIT 10;

-- 2.3 Revenue per product category 
SELECT c.CategoryName,
       SUM(s.TotalAmount) AS TotalRevenue,
       COUNT(DISTINCT s.SalesID) AS NumberOfSales
FROM Sales s
JOIN Sales_Info si ON s.SalesID = si.SalesID
JOIN Products p    ON si.ProductID = p.ProductID
JOIN Categories c  ON p.CategoryID = c.CategoryID
GROUP BY c.CategoryID, c.CategoryName
ORDER BY TotalRevenue DESC;

-- 2.4 Sales performance per worker
SELECT w.Name AS WorkerName,
       COUNT(s.SalesID)   AS NumberOfSales,
       SUM(s.TotalAmount) AS TotalRevenue,
       AVG(s.TotalAmount) AS AvgSaleValue
FROM Sales s
JOIN Workers w ON s.WorkerID = w.WorkerID
GROUP BY w.WorkerID, w.Name
ORDER BY TotalRevenue DESC;

-- 2.5 Inventory stock vs minimum level 
SELECT p.Name        AS ProductName,
       w.Name        AS WarehouseName,
       i.Quantity    AS CurrentStock,
       i.MinStockLevel
FROM Inventory i
JOIN Products p  ON i.ProductID   = p.ProductID
JOIN Warehouse w ON i.WarehouseID = w.WarehouseID
ORDER BY i.Quantity ASC;

-- 2.6 Bakery production vs waste vs demand, with waste % 
SELECT p.Name                  AS ProductName,
       SUM(bp.Quantity)        AS TotalProduced,
       SUM(bp.WasteQuantity)   AS TotalWasted,
       SUM(bp.EstimatedDemand) AS TotalDemand,
       ROUND(
           (SUM(bp.WasteQuantity) / NULLIF(SUM(bp.Quantity), 0)) * 100,
           2
       )                       AS WastePercentage
FROM BakeryProduction bp
JOIN Products p ON bp.ProductID = p.ProductID
GROUP BY p.ProductID, p.Name
ORDER BY TotalProduced DESC;

-- 2.7 Monthly revenue summary 
SELECT DATE_FORMAT(SaleDate, '%Y-%m') AS Month,
       SUM(TotalAmount)               AS MonthlyRevenue,
       COUNT(SalesID)                 AS NumberOfSales
FROM Sales
GROUP BY DATE_FORMAT(SaleDate, '%Y-%m')
ORDER BY Month;

-- 2.8 Average sale value and revenue by branch, ranked 
SELECT br.Name              AS BranchName,
       COUNT(s.SalesID)     AS NumberOfSales,
       SUM(s.TotalAmount)   AS TotalRevenue,
       ROUND(AVG(s.TotalAmount), 2) AS AvgSaleValue
FROM Sales s
JOIN Branches br ON s.BranchID = br.BranchID
GROUP BY br.BranchID, br.Name
ORDER BY TotalRevenue DESC;

-- 2.9 Low stock products, at or below minimum 
SELECT p.Name         AS ProductName,
       w.Name         AS WarehouseName,
       i.Quantity     AS CurrentStock,
       i.MinStockLevel,
       (i.MinStockLevel - i.Quantity) AS Shortage
FROM Inventory i
JOIN Products p  ON i.ProductID   = p.ProductID
JOIN Warehouse w ON i.WarehouseID = w.WarehouseID
WHERE i.Quantity <= i.MinStockLevel
ORDER BY Shortage DESC;

-- 2.10 Bakery production by date, full year 2026 
SELECT bp.ProductionDate,
       p.Name              AS ProductName,
       SUM(bp.Quantity)    AS TotalProduced
FROM BakeryProduction bp
JOIN Products p ON bp.ProductID = p.ProductID
WHERE bp.ProductionDate BETWEEN '2026-01-01' AND '2026-12-31'
GROUP BY bp.ProductionDate, p.ProductID, p.Name
ORDER BY bp.ProductionDate;


--  SECTION 3: reset + RESEED SAMPLE DATA
--  (run this any time we need to restore the clean dataset
USE nishan_supermarket;
SET FOREIGN_KEY_CHECKS = 0;
SET SQL_SAFE_UPDATES   = 0;

DELETE FROM Sales_Info;
DELETE FROM Sales;
DELETE FROM BakeryProduction;
DELETE FROM Inventory;
DELETE FROM Alerts;
DELETE FROM Products;
DELETE FROM Customer;
DELETE FROM Workers;
DELETE FROM Categories;
DELETE FROM Suppliers;
DELETE FROM Branches;
DELETE FROM Warehouse;

ALTER TABLE Branches    AUTO_INCREMENT = 1;
ALTER TABLE Categories  AUTO_INCREMENT = 1;
ALTER TABLE Suppliers   AUTO_INCREMENT = 1;
ALTER TABLE Warehouse   AUTO_INCREMENT = 1;
ALTER TABLE Products    AUTO_INCREMENT = 1;
ALTER TABLE Workers     AUTO_INCREMENT = 1;
ALTER TABLE Customer    AUTO_INCREMENT = 1;
ALTER TABLE Sales       AUTO_INCREMENT = 1;

SET FOREIGN_KEY_CHECKS = 1;
SET SQL_SAFE_UPDATES   = 1;

--  Categories 
INSERT INTO Categories (CategoryID, CategoryName) VALUES
(1,'Bakery'),(2,'Groceries'),(3,'Dairy'),(4,'Meat');

--  Suppliers (Name, Phone, Address — no Email column) 
INSERT INTO Suppliers (SupplierID, Name, Phone, Address) VALUES
(1,'Palestine Bakery Supplies','0599111222','Ramallah'),
(2,'Mediterranean Foods','0599333444','Al-Bireh'),
(3,'Fresh Dairy Co.','0599555666','Birzeit'),
(4,'Quality Meat Suppliers','0599777888','Ramallah');

--  Branches 
INSERT INTO Branches (BranchID, Name, Location) VALUES
(1,'Nishan Supermarket - Ramallah','Ramallah City Center');

--  Warehouse 
INSERT INTO Warehouse (WarehouseID, Name, Location, BranchID) VALUES
(1,'Main Warehouse','Ramallah Industrial Zone',1);

--  Workers 
INSERT INTO Workers (WorkerID, Name, Role, Salary, HireDate, BranchID) VALUES
(1,'Ali Hassan','Cashier',2000.00,'2024-01-01',1),
(2,'Fatima Saleh','Manager',3500.00,'2023-06-01',1),
(3,'Omar Yasser','Stock Clerk',1800.00,'2024-03-15',1);

--  Customer (Name, Phone — no Email column) 
INSERT INTO Customer (CustomerID, Name, Phone) VALUES
(1,'Ahmad Khaled','0599123456'),
(2,'Sara Nasser','0599876543'),
(3,'Mohammad Ali','0599555777');

--  Products 
INSERT INTO Products (ProductID, Name, Price, CategoryID, SupplierID) VALUES
(1,'Baguette',3.50,1,1),
(2,'Croissant',2.00,1,1),
(3,'Sourdough Bread',5.50,1,1),
(4,'Olive Oil (500ml)',8.99,2,2),
(5,'Basmati Rice (1kg)',4.50,2,2),
(6,'Organic Milk (1L)',3.99,3,3),
(7,'Cheddar Cheese (200g)',6.50,3,3),
(8,'Chicken Breast (1kg)',12.00,4,4),
(9,'Beef Mince (500g)',8.50,4,4),
(10,'Chocolate Cake',15.00,1,1);

--  Inventory 
INSERT INTO Inventory (ProductID, WarehouseID, Quantity, MinStockLevel) VALUES
(1,1,45,20),(2,1,30,15),(3,1,15,20),(4,1,50,10),(5,1,60,25),
(6,1,35,15),(7,1,10,15),(8,1,25,20),(9,1,40,15),(10,1,20,10);

--  Sales (Jan–Mar 2026) 
INSERT INTO Sales (SalesID, SaleDate, CustomerID, WorkerID, TotalAmount, BranchID) VALUES
(1,'2026-01-05',1,1,15.50,1),
(2,'2026-01-08',2,1,24.49,1),
(3,'2026-01-12',3,2,8.50,1),
(4,'2026-01-15',1,3,12.00,1),
(5,'2026-01-20',2,1,31.50,1),
(6,'2026-02-02',3,2,22.50,1),
(7,'2026-02-07',1,1,9.99,1),
(8,'2026-02-14',2,3,45.00,1),
(9,'2026-02-21',3,1,18.50,1),
(10,'2026-02-25',1,2,27.00,1),
(11,'2026-03-01',2,1,12.50,1),
(12,'2026-03-05',1,2,33.00,1),
(13,'2026-03-10',3,3,8.50,1),
(14,'2026-03-14',2,1,19.99,1),
(15,'2026-03-18',1,2,28.50,1),
(16,'2026-03-22',3,1,15.00,1);

--  Sales_Info (line items) 
INSERT INTO Sales_Info (SalesID, ProductID, Quantity) VALUES
(1,1,2),(1,4,1),
(2,2,1),(2,5,2),(2,7,1),
(3,1,1),(3,6,1),
(4,8,1),
(5,3,2),(5,9,1),(5,10,1),
(6,10,1),(6,2,3),
(7,4,1),(7,6,1),
(8,5,3),(8,8,2),(8,10,1),
(9,1,2),(9,7,1),(9,9,1),
(10,3,1),(10,4,2),(10,6,2),
(11,2,2),(11,6,2),
(12,3,2),(12,5,2),(12,10,1),
(13,1,1),(13,7,1),
(14,4,1),(14,8,1),(14,9,1),
(15,2,3),(15,10,1),(15,5,1),
(16,1,2),(16,6,2),(16,4,1);

--  BakeryProduction (Mar 2026 sample) 
INSERT INTO BakeryProduction (ProductID, ProductionDate, Quantity, EstimatedDemand, WasteQuantity) VALUES
(1,'2026-03-01',100,90,5),(1,'2026-03-02',100,85,8),(1,'2026-03-03',100,95,3),
(2,'2026-03-01',80,70,10),(2,'2026-03-02',80,75,5),(2,'2026-03-03',80,65,12),
(3,'2026-03-01',50,45,2),(3,'2026-03-02',50,40,5),(3,'2026-03-03',50,48,1);

