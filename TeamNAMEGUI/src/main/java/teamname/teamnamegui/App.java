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
        
        // I really hope this works. Just put this in pre-emptively =======
        String dropTables = "DROP TABLE IF EXISTS payment;\n" +
            "DROP TABLE IF EXISTS payment_plan;\n" +
            "DROP TABLE IF EXISTS sale;\n" +
            "DROP TABLE IF EXISTS bid;\n" +
            "DROP TABLE IF EXISTS item;\n" +
            "DROP TABLE IF EXISTS category;\n" +
            "DROP TABLE IF EXISTS potentialseller;\n" +
            "DROP TABLE IF EXISTS user_account;\n" +
            "DROP TABLE IF EXISTS role;";
        runDBQuery(dropTables, 'o');
        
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
        
        // THEN COMMENT OUT THE ABOVE AND UNCOMMENT AND RUN THESE FOLLOWING LINES. =====
        String insertQuery = "INSERT INTO TESTTABLE (Names,Grades) VALUES ('Suzie',98.5)";
        runDBQuery(insertQuery, 'o'); // No messy main() code. Just call a method!
        
        String selectQuery = "SELECT * FROM TestTable";
        runDBQuery(selectQuery, 's');
        
    }

    public static void main(String[] args) {
        launch();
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