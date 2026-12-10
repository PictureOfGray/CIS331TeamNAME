package teamname.teamnamegui;

import java.sql.SQLException;
import java.sql.Statement;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose FOR TESTING: wipes the database and rebuilds every table with test data,
 *          so everyone on the team starts from the same data each time the app opens.
 *          (Moved here from App.java. Same tables and data as the SQL team's setup,
 *          plus the PotentialSeller table, one Admin user and one sample sales lead.)
 *          Turn it off in App.java (RESET_DATABASE_ON_START = false) before submission.
 */
public class DatabaseSetup {

    public static void resetAndFill() throws SQLException {
        try (Statement stmt = Database.get().createStatement()) {

            // ----- drop old tables (children first, because of the foreign keys) -----
            stmt.executeUpdate("DROP TABLE IF EXISTS Payment");
            stmt.executeUpdate("DROP TABLE IF EXISTS Payment_Plan");
            stmt.executeUpdate("DROP TABLE IF EXISTS Sale");
            stmt.executeUpdate("DROP TABLE IF EXISTS Bid");
            stmt.executeUpdate("DROP TABLE IF EXISTS Item");
            stmt.executeUpdate("DROP TABLE IF EXISTS Category");
            stmt.executeUpdate("DROP TABLE IF EXISTS PotentialSeller");
            stmt.executeUpdate("DROP TABLE IF EXISTS User_Account");
            stmt.executeUpdate("DROP TABLE IF EXISTS Role");

            // ----- create tables -----
            stmt.executeUpdate("CREATE TABLE Role ("
                    + "RoleID INT AUTO_INCREMENT PRIMARY KEY, "
                    + "RoleName VARCHAR(20) NOT NULL UNIQUE)");

            stmt.executeUpdate("CREATE TABLE Category ("
                    + "CategoryID INT AUTO_INCREMENT PRIMARY KEY, "
                    + "CategoryName VARCHAR(50) NOT NULL UNIQUE, "
                    + "Description VARCHAR(255))");

            stmt.executeUpdate("CREATE TABLE User_Account ("
                    + "UserID INT AUTO_INCREMENT PRIMARY KEY, "
                    + "RoleID INT NOT NULL, "
                    + "Username VARCHAR(30) NOT NULL UNIQUE, "
                    + "PasswordHash VARCHAR(255) NOT NULL, "
                    + "FirstName VARCHAR(40) NOT NULL, "
                    + "LastName VARCHAR(40) NOT NULL, "
                    + "Email VARCHAR(100) NOT NULL UNIQUE, "
                    + "Phone VARCHAR(15), "
                    + "IsActive BOOLEAN NOT NULL DEFAULT TRUE, "
                    + "CreatedDate DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "CONSTRAINT fk_user_role FOREIGN KEY (RoleID) REFERENCES Role(RoleID))");

            stmt.executeUpdate("CREATE TABLE Item ("
                    + "ItemID INT AUTO_INCREMENT PRIMARY KEY, "
                    + "SellerID INT NOT NULL, "
                    + "CategoryID INT NOT NULL, "
                    + "Title VARCHAR(100) NOT NULL, "
                    + "Description VARCHAR(1000), "
                    + "StartingPrice DECIMAL(10,2) NOT NULL, "
                    + "ImagePath VARCHAR(255), "
                    + "ListedDate DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "CloseDate DATETIME NOT NULL, "
                    + "ItemStatus VARCHAR(10) NOT NULL, "
                    + "ClosedByAdminID INT, "
                    + "ActualCloseDate DATETIME, "
                    + "CONSTRAINT fk_item_seller FOREIGN KEY (SellerID) REFERENCES User_Account(UserID), "
                    + "CONSTRAINT fk_item_category FOREIGN KEY (CategoryID) REFERENCES Category(CategoryID), "
                    + "CONSTRAINT fk_item_admin FOREIGN KEY (ClosedByAdminID) REFERENCES User_Account(UserID))");

            stmt.executeUpdate("CREATE TABLE Bid ("
                    + "BidID INT AUTO_INCREMENT PRIMARY KEY, "
                    + "BuyerID INT NOT NULL, "
                    + "ItemID INT NOT NULL, "
                    + "BidAmount DECIMAL(10,2) NOT NULL, "
                    + "BidTime DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "CONSTRAINT fk_bid_buyer FOREIGN KEY (BuyerID) REFERENCES User_Account(UserID), "
                    + "CONSTRAINT fk_bid_item FOREIGN KEY (ItemID) REFERENCES Item(ItemID))");

            stmt.executeUpdate("CREATE TABLE Sale ("
                    + "SaleID INT AUTO_INCREMENT PRIMARY KEY, "
                    + "WinningBidID INT NOT NULL UNIQUE, "
                    + "SaleDate DATETIME NOT NULL, "
                    + "CONSTRAINT fk_sale_winning_bid FOREIGN KEY (WinningBidID) REFERENCES Bid(BidID))");

            stmt.executeUpdate("CREATE TABLE Payment_Plan ("
                    + "PlanID INT AUTO_INCREMENT PRIMARY KEY, "
                    + "SaleID INT NOT NULL UNIQUE, "
                    + "PlanType VARCHAR(12) NOT NULL, "
                    + "TermMonths INT NOT NULL, "
                    + "MonthlyInterestRate DECIMAL(5,4) NOT NULL, "
                    + "StartDate DATE NOT NULL, "
                    + "CONSTRAINT fk_plan_sale FOREIGN KEY (SaleID) REFERENCES Sale(SaleID))");

            stmt.executeUpdate("CREATE TABLE Payment ("
                    + "PaymentID INT AUTO_INCREMENT PRIMARY KEY, "
                    + "PlanID INT NOT NULL, "
                    + "InstallmentNo INT NOT NULL, "
                    + "DueDate DATE NOT NULL, "
                    + "PrincipalDue DECIMAL(10,2) NOT NULL, "
                    + "InterestDue DECIMAL(10,2) NOT NULL, "
                    + "AmountPaid DECIMAL(10,2), "
                    + "PaidDate DATE, "
                    + "CONSTRAINT fk_payment_plan FOREIGN KEY (PlanID) REFERENCES Payment_Plan(PlanID))");

            // Same columns as CreateStatements.sql
            stmt.executeUpdate("CREATE TABLE PotentialSeller ("
                    + "PotentialSellerID INT PRIMARY KEY, "
                    + "Name VARCHAR(100), "
                    + "PhoneNumber VARCHAR(20), "
                    + "EmailAddress VARCHAR(100), "
                    + "Notes VARCHAR(255), "
                    + "ReferringUserID INT)");

            // ----- test data -----
            stmt.executeUpdate("INSERT INTO Role (RoleID, RoleName) VALUES "
                    + "(1, 'Buyer'), (2, 'Seller'), (3, 'Admin')");

            stmt.executeUpdate("INSERT INTO Category (CategoryID, CategoryName, Description) VALUES "
                    + "(1, 'Books', 'Books and literature'), "
                    + "(2, 'Sports', 'Sporting goods'), "
                    + "(3, 'Office', 'Office supplies'), "
                    + "(4, 'Misc', 'Miscellaneous items')");

            stmt.executeUpdate("INSERT INTO User_Account "
                    + "(UserID, RoleID, Username, PasswordHash, FirstName, LastName, Email, Phone, IsActive) VALUES "
                    + "(1, 2, 'Laura', 'hash1', 'Laura', 'User', 'laura@test.com', '5551111111', TRUE), "
                    + "(2, 1, 'Tyler', 'hash2', 'Tyler', 'User', 'tyler@test.com', '5552222222', TRUE), "
                    + "(3, 1, 'Colin', 'hash3', 'Colin', 'User', 'colin@test.com', '5553333333', TRUE), "
                    + "(4, 3, 'Admin', 'hash4', 'Admin', 'User', 'admin@test.com', '5554444444', TRUE)");

            stmt.executeUpdate("INSERT INTO Item "
                    + "(ItemID, SellerID, CategoryID, Title, Description, StartingPrice, ItemStatus, CloseDate) VALUES "
                    + "(1, 1, 4, 'lorem', 'ipsum dolor sit amet', 21.99, 'OPEN', '2026-12-06'), "
                    + "(2, 1, 4, 'Sisyphus''s bolder', 'imagines him happy', 5.00, 'OPEN', '2006-04-05'), "
                    + "(3, 1, 1, 'Where the Sidewalk Ends', 'by Shel Silverstein', 100.79, 'CLOSED', '2001-03-30'), "
                    + "(4, 1, 2, 'Basketball', 'Orange and Round', 10.00, 'OPEN', '2026-11-30'), "
                    + "(5, 1, 3, 'Pen', 'Writing Utensil', 100.00, 'OPEN', '2026-12-01')");

            stmt.executeUpdate("INSERT INTO Bid (BidID, BuyerID, ItemID, BidAmount, BidTime) VALUES "
                    + "(1, 2, 1, 21.99, NOW()), "
                    + "(2, 3, 2, 5.00, NOW()), "
                    + "(3, 2, 3, 100.79, NOW()), "
                    + "(4, 2, 4, 10.00, NOW()), "
                    + "(5, 2, 5, 100.00, NOW())");

            stmt.executeUpdate("INSERT INTO Sale (SaleID, WinningBidID, SaleDate) VALUES "
                    + "(1, 3, '2001-03-30')");

            stmt.executeUpdate("INSERT INTO Payment_Plan "
                    + "(PlanID, SaleID, PlanType, TermMonths, MonthlyInterestRate, StartDate) VALUES "
                    + "(1, 1, 'Standard', 24, 0.0050, '2001-03-30')");

            stmt.executeUpdate("INSERT INTO Payment "
                    + "(PaymentID, PlanID, InstallmentNo, DueDate, PrincipalDue, InterestDue, AmountPaid, PaidDate) VALUES "
                    + "(1, 1, 1, '2001-04-30', 50.00, 6.00, 56.00, '2001-04-30')");

            stmt.executeUpdate("INSERT INTO PotentialSeller "
                    + "(PotentialSellerID, Name, PhoneNumber, EmailAddress, Notes, ReferringUserID) VALUES "
                    + "(1, 'Sam Lee', '555-1234', 'sam@email.com', 'Has a coin collection, a few rare 1800s pieces', 1)");
        }
    }
}