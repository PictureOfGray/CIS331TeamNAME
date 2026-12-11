
CREATE DATABASE IF NOT EXISTS javauser;

USE javauser;

DROP TABLE IF EXISTS Payment;
DROP TABLE IF EXISTS Payment_Plan;
DROP TABLE IF EXISTS Sale;
DROP TABLE IF EXISTS Bid;
DROP TABLE IF EXISTS Item;
DROP TABLE IF EXISTS Category;
DROP TABLE IF EXISTS PotentialSeller;
DROP TABLE IF EXISTS User_Account;
DROP TABLE IF EXISTS Role;


CREATE TABLE Role (
    RoleID INT AUTO_INCREMENT PRIMARY KEY,
    RoleName VARCHAR(20) NOT NULL UNIQUE
);


CREATE TABLE Category (
    CategoryID INT AUTO_INCREMENT PRIMARY KEY,
    CategoryName VARCHAR(50) NOT NULL UNIQUE,
    Description VARCHAR(255)
);


CREATE TABLE User_Account (
    UserID INT AUTO_INCREMENT PRIMARY KEY,
    RoleID INT NOT NULL,
    Username VARCHAR(30) NOT NULL UNIQUE,
    FirstName VARCHAR(40) NOT NULL,
    LastName VARCHAR(40) NOT NULL,
    Email VARCHAR(100) NOT NULL UNIQUE,
    Phone VARCHAR(15),
    IsActive BOOLEAN NOT NULL DEFAULT TRUE,
    CreatedDate DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_user_role
        FOREIGN KEY (RoleID)
        REFERENCES Role(RoleID)
);


CREATE TABLE Item (
    ItemID INT AUTO_INCREMENT PRIMARY KEY,
    SellerID INT NOT NULL,
    CategoryID INT NOT NULL,
    Title VARCHAR(100) NOT NULL,
    Description VARCHAR(1000),
    StartingPrice DECIMAL(10,2) NOT NULL,
    ImagePath VARCHAR(255),
    ListedDate DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CloseDate DATETIME NOT NULL,
    ItemStatus VARCHAR(10) NOT NULL,
    ClosedByAdminID INT NULL,
    ActualCloseDate DATETIME NULL,

    CONSTRAINT fk_item_seller
        FOREIGN KEY (SellerID)
        REFERENCES User_Account(UserID),

    CONSTRAINT fk_item_category
        FOREIGN KEY (CategoryID)
        REFERENCES Category(CategoryID),

    CONSTRAINT fk_item_admin
        FOREIGN KEY (ClosedByAdminID)
        REFERENCES User_Account(UserID)
);


CREATE TABLE Bid (
    BidID INT AUTO_INCREMENT PRIMARY KEY,
    BuyerID INT NOT NULL,
    ItemID INT NOT NULL,
    BidAmount DECIMAL(10,2) NOT NULL,
    BidTime DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_bid_buyer
        FOREIGN KEY (BuyerID)
        REFERENCES User_Account(UserID),

    CONSTRAINT fk_bid_item
        FOREIGN KEY (ItemID)
        REFERENCES Item(ItemID)
);


CREATE TABLE Sale (
    SaleID INT AUTO_INCREMENT PRIMARY KEY,
    WinningBidID INT NOT NULL UNIQUE,
    SaleDate DATETIME NOT NULL,

    CONSTRAINT fk_sale_winning_bid
        FOREIGN KEY (WinningBidID)
        REFERENCES Bid(BidID)
);


CREATE TABLE Payment_Plan (
    PlanID INT AUTO_INCREMENT PRIMARY KEY,
    SaleID INT NOT NULL UNIQUE,
    PlanType VARCHAR(12) NOT NULL,
    TermMonths INT NOT NULL,
    MonthlyInterestRate DECIMAL(5,4) NOT NULL,
    StartDate DATE NOT NULL,

    CONSTRAINT fk_plan_sale
        FOREIGN KEY (SaleID)
        REFERENCES Sale(SaleID)
);


CREATE TABLE Payment (
    PaymentID INT AUTO_INCREMENT PRIMARY KEY,
    PlanID INT NOT NULL,
    InstallmentNo INT NOT NULL,
    DueDate DATE NOT NULL,
    PrincipalDue DECIMAL(10,2) NOT NULL,
    InterestDue DECIMAL(10,2) NOT NULL,
    AmountPaid DECIMAL(10,2),
    PaidDate DATE,

    CONSTRAINT fk_payment_plan
        FOREIGN KEY (PlanID)
        REFERENCES Payment_Plan(PlanID)
);


CREATE TABLE PotentialSeller (
    PotentialSellerID INT PRIMARY KEY,
    Name VARCHAR(100),
    PhoneNumber VARCHAR(20),
    EmailAddress VARCHAR(100),
    Notes VARCHAR(255),
    ReferringUserID INT
);
