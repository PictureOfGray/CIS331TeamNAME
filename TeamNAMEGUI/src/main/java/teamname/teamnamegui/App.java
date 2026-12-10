package teamname.teamnamegui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.sql.*;
import java.util.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


/**
 * JavaFX App
 */
public class App extends Application {
    static ResultSet rs;
    static Statement stmt;
    static Connection conn;
    Scanner keyboardIn = new Scanner(System.in);

    @Override
    public void start(Stage stage) {
        var javaVersion = SystemInfo.javaVersion();
        var javafxVersion = SystemInfo.javafxVersion();

        var label = new Label("Hello, JavaFX " + javafxVersion + ", running on Java " + javaVersion + ".");
        var scene = new Scene(new StackPane(label), 640, 480);
        stage.setScene(scene);
        stage.show();
        
        
        // comment this out once we don't need it (i.e. before submission)
        createAllTables();
        insertDummyValues();
        
    }

    public static void main(String[] args) {
        launch();
    }
    
    
    // USED FOR TESTING. Sets up all the tables for the database.
    private void createAllTables() {
                
        // I really hope this works. Just put this in pre-emptively =======
        runDBQuery("DROP TABLE IF EXISTS Payment", 'o');
        runDBQuery("DROP TABLE IF EXISTS Payment_Plan", 'o');
        runDBQuery("DROP TABLE IF EXISTS Sale", 'o');
        runDBQuery("DROP TABLE IF EXISTS Bid", 'o');
        runDBQuery("DROP TABLE IF EXISTS Item", 'o');
        runDBQuery("DROP TABLE IF EXISTS Category", 'o');
        runDBQuery("DROP TABLE IF EXISTS User_Account", 'o');
        runDBQuery("DROP TABLE IF EXISTS Role", 'o');
        
        String createRoleTable =
            "CREATE TABLE Role (" +
            "RoleID INT AUTO_INCREMENT PRIMARY KEY, " +
            "RoleName VARCHAR(20) NOT NULL UNIQUE" +
            ")";
        runDBQuery(createRoleTable, 'o');

        String createCategoryTable =
            "CREATE TABLE Category (" +
            "CategoryID INT AUTO_INCREMENT PRIMARY KEY, " +
            "CategoryName VARCHAR(50) NOT NULL UNIQUE, " +
            "Description VARCHAR(255)" +
            ")";
        runDBQuery(createCategoryTable, 'o');

        String createUserAccountTable =
            "CREATE TABLE User_Account (" +
            "UserID INT AUTO_INCREMENT PRIMARY KEY, " +
            "RoleID INT NOT NULL, " +
            "Username VARCHAR(30) NOT NULL UNIQUE, " +
            "PasswordHash VARCHAR(255) NOT NULL, " +
            "FirstName VARCHAR(40) NOT NULL, " +
            "LastName VARCHAR(40) NOT NULL, " +
            "Email VARCHAR(100) NOT NULL UNIQUE, " +
            "Phone VARCHAR(15), " +
            "IsActive BOOLEAN NOT NULL DEFAULT TRUE, " +
            "CreatedDate DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "CONSTRAINT fk_user_role FOREIGN KEY (RoleID) REFERENCES Role(RoleID)" +
            ")";
        runDBQuery(createUserAccountTable, 'o');

        String createItemTable =
            "CREATE TABLE Item (" +
            "ItemID INT AUTO_INCREMENT PRIMARY KEY, " +
            "SellerID INT NOT NULL, " +
            "CategoryID INT NOT NULL, " +
            "Title VARCHAR(100) NOT NULL, " +
            "Description VARCHAR(1000), " +
            "StartingPrice DECIMAL(10,2) NOT NULL, " +
            "ImagePath VARCHAR(255), " +
            "ListedDate DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "CloseDate DATETIME NOT NULL, " +
            "ItemStatus VARCHAR(10) NOT NULL, " +
            "ClosedByAdminID INT, " +
            "ActualCloseDate DATETIME, " +
            "CONSTRAINT fk_item_seller FOREIGN KEY (SellerID) REFERENCES User_Account(UserID), " +
            "CONSTRAINT fk_item_category FOREIGN KEY (CategoryID) REFERENCES Category(CategoryID), " +
            "CONSTRAINT fk_item_admin FOREIGN KEY (ClosedByAdminID) REFERENCES User_Account(UserID)" +
            ")";
        runDBQuery(createItemTable, 'o');

        String createBidTable =
            "CREATE TABLE Bid (" +
            "BidID INT AUTO_INCREMENT PRIMARY KEY, " +
            "BuyerID INT NOT NULL, " +
            "ItemID INT NOT NULL, " +
            "BidAmount DECIMAL(10,2) NOT NULL, " +
            "BidTime DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "CONSTRAINT fk_bid_buyer FOREIGN KEY (BuyerID) REFERENCES User_Account(UserID), " +
            "CONSTRAINT fk_bid_item FOREIGN KEY (ItemID) REFERENCES Item(ItemID)" +
            ")";
        runDBQuery(createBidTable, 'o');

        String createSaleTable =
            "CREATE TABLE Sale (" +
            "SaleID INT AUTO_INCREMENT PRIMARY KEY, " +
            "WinningBidID INT NOT NULL UNIQUE, " +
            "SaleDate DATETIME NOT NULL, " +
            "CONSTRAINT fk_sale_winning_bid FOREIGN KEY (WinningBidID) REFERENCES Bid(BidID)" +
            ")";
        runDBQuery(createSaleTable, 'o');

        String createPaymentPlanTable =
            "CREATE TABLE Payment_Plan (" +
            "PlanID INT AUTO_INCREMENT PRIMARY KEY, " +
            "SaleID INT NOT NULL UNIQUE, " +
            "PlanType VARCHAR(12) NOT NULL, " +
            "TermMonths INT NOT NULL, " +
            "MonthlyInterestRate DECIMAL(5,4) NOT NULL, " +
            "StartDate DATE NOT NULL, " +
            "CONSTRAINT fk_plan_sale FOREIGN KEY (SaleID) REFERENCES Sale(SaleID)" +
            ")";
        runDBQuery(createPaymentPlanTable, 'o');

        String createPaymentTable =
            "CREATE TABLE Payment (" +
            "PaymentID INT AUTO_INCREMENT PRIMARY KEY, " +
            "PlanID INT NOT NULL, " +
            "InstallmentNo INT NOT NULL, " +
            "DueDate DATE NOT NULL, " +
            "PrincipalDue DECIMAL(10,2) NOT NULL, " +
            "InterestDue DECIMAL(10,2) NOT NULL, " +
            "AmountPaid DECIMAL(10,2), " +
            "PaidDate DATE, " +
            "CONSTRAINT fk_payment_plan FOREIGN KEY (PlanID) REFERENCES Payment_Plan(PlanID)" +
            ")";
        runDBQuery(createPaymentTable, 'o');
    }
    
    // USED FOR TESTING. Inserts test data for the database.
    private void insertDummyValues() {
        String insertRoles =
            "INSERT INTO Role (RoleID, RoleName) VALUES " +
            "(1, 'Buyer'), " +
            "(2, 'Seller'), " +
            "(3, 'Admin')";
        runDBQuery(insertRoles, 'o');

        String insertCategories =
            "INSERT INTO Category (CategoryID, CategoryName, Description) VALUES " +
            "(1, 'Books', 'Books and literature'), " +
            "(2, 'Sports', 'Sporting goods'), " +
            "(3, 'Office', 'Office supplies'), " +
            "(4, 'Misc', 'Miscellaneous items')";
        runDBQuery(insertCategories, 'o');

        String insertUsers =
            "INSERT INTO User_Account " +
            "(UserID, RoleID, Username, PasswordHash, FirstName, LastName, Email, Phone, IsActive) VALUES " +
            "(1, 2, 'Laura', 'hash1', 'Laura', 'User', 'laura@test.com', '5551111111', TRUE), " +
            "(2, 1, 'Tyler', 'hash2', 'Tyler', 'User', 'tyler@test.com', '5552222222', TRUE), " +
            "(3, 1, 'Colin', 'hash3', 'Colin', 'User', 'colin@test.com', '5553333333', TRUE)";
        runDBQuery(insertUsers, 'o');

        String insertItems =
            "INSERT INTO Item " +
            "(ItemID, SellerID, CategoryID, Title, Description, StartingPrice, ItemStatus, CloseDate) VALUES " +
            "(1, 1, 4, 'lorem', 'ipsum dolor sit amet', 21.99, 'OPEN', '2026-12-06'), " +
            "(2, 1, 4, 'Sisyphus''s bolder', 'imagines him happy', 5.00, 'OPEN', '2006-04-05'), " +
            "(3, 1, 1, 'Where the Sidewalk Ends', 'by Shel Silverstein', 100.79, 'CLOSED', '2001-03-30'), " +
            "(4, 1, 2, 'Basketball', 'Orange and Round', 10.00, 'OPEN', '2026-11-30'), " +
            "(5, 1, 3, 'Pen', 'Writing Utensil', 100.00, 'OPEN', '2026-12-01')";
        runDBQuery(insertItems, 'o');

        String insertBids =
            "INSERT INTO Bid " +
            "(BidID, BuyerID, ItemID, BidAmount, BidTime) VALUES " +
            "(1, 2, 1, 21.99, NOW()), " +
            "(2, 3, 2, 5.00, NOW()), " +
            "(3, 2, 3, 100.79, NOW()), " +
            "(4, 2, 4, 10.00, NOW()), " +
            "(5, 2, 5, 100.00, NOW())";
        runDBQuery(insertBids, 'o');

        String insertSales =
            "INSERT INTO Sale " +
            "(SaleID, WinningBidID, SaleDate) VALUES " +
            "(1, 3, '2001-03-30')";
        runDBQuery(insertSales, 'o');

        String insertPaymentPlans =
            "INSERT INTO Payment_Plan " +
            "(PlanID, SaleID, PlanType, TermMonths, MonthlyInterestRate, StartDate) VALUES " +
            "(1, 1, 'Standard', 24, 0.0050, '2001-03-30')";
        runDBQuery(insertPaymentPlans, 'o');

        String insertPayments =
            "INSERT INTO Payment " +
            "(PaymentID, PlanID, InstallmentNo, DueDate, PrincipalDue, InterestDue, AmountPaid, PaidDate) VALUES " +
            "(1, 1, 1, '2001-04-30', 50.00, 6.00, 56.00, '2001-04-30')";
        runDBQuery(insertPayments, 'o');
    }
    
    // Copy and paste this method into ALL your project code freely!
    public static void runDBQuery(String query, char queryType)
    {
        /*
        queryType Legend:
        's' - SELECT Query
        'o' - INSERT, UPDATE, DELETE Query
        */
        
        String url      = "jdbc:mysql://localhost:3306/javauser?useSSL=false&serverTimezone=UTC";
        String username = "javauser";
        String password = "javapass";
        
        try 
        {
            
            conn = DriverManager.getConnection(url, username, password);

            if (queryType == 's') // If it is a SELECT query
            {
                stmt = conn.createStatement();
                rs = stmt.executeQuery(query); // Fill the Class level ResultSet
            }
            else  // else it is an INSERT, UPDATE, or DELETE query.
            {
                stmt = conn.createStatement();
                stmt.executeUpdate(query);
                // No results to read!
            }
        
        }
        catch (Exception ex)
        {
            System.out.println(ex.toString());
        }
        
    }

}