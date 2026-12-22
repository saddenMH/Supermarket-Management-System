
CREATE DATABASE IF NOT EXISTS nishan_supermarket;
USE nishan_supermarket;


-- Branches
CREATE TABLE Branches (
    BranchID INT AUTO_INCREMENT PRIMARY KEY,
    Name VARCHAR(100) NOT NULL,
    Location VARCHAR(200)
);

-- Categories
CREATE TABLE Categories (
    CategoryID INT AUTO_INCREMENT PRIMARY KEY,
    CategoryName VARCHAR(100) NOT NULL,
    Description TEXT
);


-- Suppliers
CREATE TABLE Suppliers (
    SupplierID INT AUTO_INCREMENT PRIMARY KEY,
    Name VARCHAR(100) NOT NULL,
    Phone VARCHAR(20),
    Address VARCHAR(200)
);


-- Warehouse
CREATE TABLE Warehouse (
    WarehouseID INT AUTO_INCREMENT PRIMARY KEY,
    Location VARCHAR(200),
    Name VARCHAR(100) NOT NULL,
    BranchID INT,
    FOREIGN KEY (BranchID)
        REFERENCES Branches(BranchID)
);


-- Products
CREATE TABLE Products (
    ProductID INT AUTO_INCREMENT PRIMARY KEY,
    Name VARCHAR(150) NOT NULL,
    Price DECIMAL(10,2) NOT NULL,
    CategoryID INT,
    SupplierID INT,
    QuantityPerUnit VARCHAR(50),
    Discontinued TINYINT(1) DEFAULT 0,
    FOREIGN KEY (CategoryID)
        REFERENCES Categories(CategoryID),
    FOREIGN KEY (SupplierID)
        REFERENCES Suppliers(SupplierID)
);

-- Product Batch
CREATE TABLE Product_Batch (
    BatchID INT AUTO_INCREMENT PRIMARY KEY,
    
    ProductID INT NOT NULL,
    SupplierID INT,
    ManufactureDate DATE,
    ExpiryDate DATE,
    UnitCost DECIMAL(10,2),
    BatchQuantity INT DEFAULT 0,

    FOREIGN KEY (ProductID)
        REFERENCES Products(ProductID),

    FOREIGN KEY (SupplierID)
        REFERENCES Suppliers(SupplierID)
);


-- Inventory
CREATE TABLE Inventory (
    InventoryID INT AUTO_INCREMENT PRIMARY KEY,
    BatchID INT NOT NULL,
    WarehouseID INT NOT NULL,
    QuantityOnHand INT DEFAULT 0,
    MinStockLevel INT DEFAULT 0,
    UnitsInStock INT DEFAULT 0,
    ReorderLevel INT DEFAULT 0,
    FOREIGN KEY (BatchID)
        REFERENCES Product_Batch(BatchID),

    FOREIGN KEY (WarehouseID)
        REFERENCES Warehouse(WarehouseID)
);


-- Customers
CREATE TABLE Customer (
    CustomerID INT AUTO_INCREMENT PRIMARY KEY,
    Name VARCHAR(100) NOT NULL,
    Phone VARCHAR(20)
);


-- Workers
CREATE TABLE Workers (
    WorkerID INT AUTO_INCREMENT PRIMARY KEY,
    Name VARCHAR(100) NOT NULL,
    Role VARCHAR(50),
    Salary DECIMAL(10,2),
    HireDate DATE,
    Phone VARCHAR(20),
    BranchID INT,
    FOREIGN KEY (BranchID) REFERENCES Branches(BranchID)
);

-- Sales
CREATE TABLE Sales (
    SalesID INT AUTO_INCREMENT PRIMARY KEY,
    SaleDate DATE NOT NULL,
    CustomerID INT,
    WorkerID INT,
    BranchID INT,
    TotalAmount DECIMAL(10,2),
    FOREIGN KEY (CustomerID) REFERENCES Customer(CustomerID),
    FOREIGN KEY (WorkerID) REFERENCES Workers(WorkerID),
    FOREIGN KEY (BranchID) REFERENCES Branches(BranchID)
);


-- Sales Details
CREATE TABLE Sales_Details (
    SalesID INT NOT NULL,
    ProductID INT NOT NULL,
    Quantity INT NOT NULL,
    UnitPrice DECIMAL(10,2),
    Discount DECIMAL(10,2) DEFAULT 0,
    LineTotal DECIMAL(10,2),
	SaleDate date DEFAULT '1-1-2026',
	PRIMARY KEY (SalesID, ProductID),
    FOREIGN KEY (SalesID) REFERENCES Sales(SalesID),
    FOREIGN KEY (ProductID) REFERENCES Products(ProductID)
);

-- Payments
CREATE TABLE Payments (
    PaymentID INT AUTO_INCREMENT PRIMARY KEY,
    SalesID INT NOT NULL,
    PaymentDate DATE,
    Amount DECIMAL(10,2),
    Method VARCHAR(50),
    FOREIGN KEY (SalesID) REFERENCES Sales(SalesID)
);

-- Purchases
CREATE TABLE Purchases (
    PurchasesID INT AUTO_INCREMENT PRIMARY KEY,
    PurchaseDate DATE,
    SupplierID INT,
    TotalCost DECIMAL(10,2),
    Location VARCHAR(200),
    Status VARCHAR(50),
    FOREIGN KEY (SupplierID) REFERENCES Suppliers(SupplierID)
);

-- Purchase Details
CREATE TABLE Purchase_Details (
    PurchasesID INT NOT NULL,
   BatchtID INT NOT NULL,
    Quantity INT,
    UnitCost DECIMAL(10,2),
    LineTotal DECIMAL(10,2),
	PRIMARY KEY (PurchasesID, BatchtID),
    FOREIGN KEY (PurchasesID) REFERENCES Purchases(PurchasesID),
    FOREIGN KEY (BatchtID) REFERENCES Product_Batch(BatchtID)
);

-- Bakery Production
CREATE TABLE BakeryProduction (
    ProductionID INT AUTO_INCREMENT PRIMARY KEY,
    ProductID INT NOT NULL,
    ProductionDate DATE,
    Quantity INT,
    EstimatedDemand INT,
    WasteQuantity INT DEFAULT 0,
    FOREIGN KEY (ProductID) REFERENCES Products(ProductID)
);


-- Alerts
CREATE TABLE Alerts (
    AlertID INT AUTO_INCREMENT PRIMARY KEY,
    BranchID INT,
    WarehouseID INT,
    ProductID INT,
    AlertDate DATE,
    Message TEXT,
    BatchID INT,
    AlertType VARCHAR(100),
    FOREIGN KEY (BranchID) REFERENCES Branches(BranchID),
    FOREIGN KEY (WarehouseID) REFERENCES Warehouse(WarehouseID),
    FOREIGN KEY (ProductID) REFERENCES Products(ProductID),
    FOREIGN KEY (BatchtID) REFERENCES Product_Batch(BatchtID)
);


-- Warehouse Transfers
CREATE TABLE Warehouse_Transfers (
    TransferID INT AUTO_INCREMENT PRIMARY KEY,
    FromWarehouseID INT,
    ToWarehouseID INT,
    TransferDate DATE,
    MovementType VARCHAR(50),
    BatchID INT ,
    FOREIGN KEY (BatchtID) REFERENCES Product_Batch(BatchtID),
    FOREIGN KEY (FromWarehouseID) REFERENCES Warehouse(WarehouseID),
    FOREIGN KEY (ToWarehouseID) REFERENCES Warehouse(WarehouseID)
);

-- Stock Movement
CREATE TABLE Stock_Movement (
    MovementID INT AUTO_INCREMENT PRIMARY KEY,
    BatchID INT,
    WarehouseID INT,
    WorkerID INT,
    MovementType VARCHAR(50),
    Quantity INT,
    MovementDate DATE,
    FOREIGN KEY (BatchID) REFERENCES Product_Batch(BatchID),
    FOREIGN KEY (WarehouseID) REFERENCES Warehouse(WarehouseID),
    FOREIGN KEY (WorkerID)REFERENCES Workers(WorkerID)
);

-- SAMPLE DATA

INSERT INTO Branches (Name, Location)
VALUES
('Main Branch', 'Ramallah / AL-Tira - Birzeit');



INSERT INTO Categories (CategoryName, Description)
VALUES
('Bakery', 'Freshly baked goods'),
('Dairy', 'Milk products'),
('Beverages', 'Drinks'),
('Snacks', 'Snack products');



INSERT INTO Suppliers (Name, Phone, Address)
VALUES
('Al-Amal Bakery Supplies', '0599000001', 'Ramallah'),
('Fresh Farm Co.', '0599000002', 'Birzeit'),
('National Beverages', '0599000003', 'Nablus');



INSERT INTO Warehouse (Location, Name, BranchID)
VALUES
('Ramallah / AL-Tira', 'Main Warehouse', 1);


INSERT INTO Workers
(Name, Role, Salary, HireDate, Phone, BranchID)
VALUES
('Ahmad Haddad', 'Manager', 3500, '2022-01-15', '0591000001', 1),
('Sara Khalil', 'Cashier', 2000, '2023-03-10', '0591000002', 1),
('Omar Nasser', 'Baker', 2200, '2023-06-01', '0591000003', 1);



INSERT INTO Products
(Name, Price, CategoryID, SupplierID, QuantityPerUnit)
VALUES
('Whole Wheat Bread', 3.50, 1, 1, '1 piece'),
('Croissant', 2.00, 1, 1, '1 piece'),
('Milk 1L', 4.00, 2, 2, '1 bottle');

INSERT INTO Product_Batch
(ProductID, SupplierID, ManufactureDate, ExpiryDate,
 UnitCost, BatchQuantity)
VALUES
(1, 1, '2026-06-01', '2026-06-10', 2.00, 100),

(2, 1, '2026-06-01', '2026-06-07', 1.00, 80),

(3, 2, '2026-06-01', '2026-07-01', 3.00, 60);

INSERT INTO Inventory
(BatchID, WarehouseID, QuantityOnHand,
 MinStockLevel, UnitsInStock, ReorderLevel)
VALUES
(1, 1, 100, 20, 100, 20),

(2, 1, 80, 15, 80, 15),

(3, 1, 60, 10, 60, 10);