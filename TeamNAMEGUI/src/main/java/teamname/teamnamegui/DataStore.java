package teamname.teamnamegui;

import java.sql.*;
import java.util.ArrayList;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @purpose The ONE class that talks to the MySQL database. Every window calls these methods.
 *          We work with the database in real time: every save runs an INSERT or UPDATE right away.
 *          All queries go through Dr. E's runDBQuery helper, and JOIN queries turn
 *          ID numbers into names (e.g. a bid shows "Tyler User", not "BuyerID 2").
 */
public class DataStore {

    // Class level, readable anywhere (same as Dr. E's examples)
    static ResultSet rs;
    static Statement stmt;
    static Connection conn;

    /*
     * Dr. E's runDBQuery helper, with three small changes:
     *  1. It opens the connection once and re-uses it. (Opening a brand-new connection
     *     for every query can hit MySQL's limit on open connections during a long demo.)
     *  2. Errors show in a pop-up instead of System.out (Part 4: no console output).
     *  3. It returns true if the query worked and false if it didn't.
     *
     * queryType Legend:
     * 's' - SELECT Query
     * 'o' - INSERT, UPDATE, DELETE Query
     */
    public static boolean runDBQuery(String query, char queryType) {
        String url = "jdbc:mysql://localhost:3306/javauser?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        String username = "javauser";
        String password = "javapass";

        try {
            if (conn == null || conn.isClosed()) {
                conn = DriverManager.getConnection(url, username, password);
            }

            if (queryType == 's') { // If it is a SELECT query
                rs = null;
                stmt = conn.createStatement();
                rs = stmt.executeQuery(query); // Fill the Class level ResultSet
            } else { // else it is an INSERT, UPDATE, or DELETE query.
                stmt = conn.createStatement();
                stmt.executeUpdate(query);
                // No results to read!
            }
            return true;
        } catch (Exception ex) {
            Ui.error("Database problem:\n\n" + ex.getMessage());
            return false;
        }
    }

    /*
     * Puts text inside single quotes for a SQL statement.
     * A single quote inside the text is doubled, which is how SQL writes it,
     * so "Sisyphus's bolder" becomes 'Sisyphus''s bolder' and doesn't break the query.
     * Empty text becomes NULL.
     */
    public static String sqlText(String text) {
        if (text == null || text.isEmpty()) {
            return "NULL";
        }
        return "'" + text.replace("'", "''") + "'";
    }

    // Empty columns come back as null. This turns them into "" so lists don't show the word "null".
    private static String blankIfNull(String text) {
        if (text == null) {
            return "";
        }
        return text;
    }

    // Database dates come back like "2026-12-06 00:00:00". This keeps just "2026-12-06".
    private static String dateOnly(String dateTime) {
        if (dateTime == null) {
            return "";
        }
        if (dateTime.length() > 10) {
            return dateTime.substring(0, 10);
        }
        return dateTime;
    }

    // Bid times come back like "2026-12-10 12:59:09.0". This keeps "2026-12-10 12:59:09".
    private static String dateTimeOnly(String dateTime) {
        if (dateTime == null) {
            return "";
        }
        if (dateTime.length() > 19) {
            return dateTime.substring(0, 19);
        }
        return dateTime;
    }

    // =====================================================================
    //  USERS   (User_Account JOIN Role, so we get the role's name)
    // =====================================================================
    private static final String USER_SELECT =
            "SELECT u.UserID, r.RoleName, u.Username, u.FirstName, u.LastName, u.Email, u.Phone "
            + "FROM User_Account u JOIN Role r ON u.RoleID = r.RoleID ";

    // Runs a user SELECT and turns each row into a User object
    private static ArrayList<User> loadUsers(String query) {
        ArrayList<User> users = new ArrayList<>();
        runDBQuery(query, 's');
        try {
            while (rs.next()) {
                users.add(new User(rs.getInt("UserID"), rs.getString("RoleName"), rs.getString("Username"),
                        rs.getString("FirstName"), rs.getString("LastName"), rs.getString("Email"),
                        rs.getString("Phone")));
            }
        } catch (Exception ex) {
            // runDBQuery already showed the error
        }
        return users;
    }

    public static ArrayList<User> getUsers() {
        return loadUsers(USER_SELECT + "ORDER BY u.FirstName, u.LastName");
    }

    // roleName is "Buyer", "Seller" or "Admin"
    public static ArrayList<User> getUsersByRole(String roleName) {
        return loadUsers(USER_SELECT + "WHERE r.RoleName = " + sqlText(roleName)
                + " ORDER BY u.FirstName, u.LastName");
    }

    public static User getUser(int userID) {
        ArrayList<User> found = loadUsers(USER_SELECT + "WHERE u.UserID = " + userID);
        if (found.isEmpty()) {
            return null;
        }
        return found.get(0);
    }

    public static ArrayList<String> getRoleNames() {
        ArrayList<String> roles = new ArrayList<>();
        runDBQuery("SELECT RoleName FROM Role ORDER BY RoleID", 's');
        try {
            while (rs.next()) {
                roles.add(rs.getString("RoleName"));
            }
        } catch (Exception ex) {
            // runDBQuery already showed the error
        }
        return roles;
    }

    // Creates a new user (userID 0) or updates an existing one. Returns true if it worked.
    public static boolean saveUser(User user) {
        String query;
        if (user.getUserID() == 0) {
            // The database picks the new UserID itself (AUTO_INCREMENT).
            // PasswordHash is required by the table, but our app has no log-in screen.
            query = "INSERT INTO User_Account "
                    + "(RoleID, Username, PasswordHash, FirstName, LastName, Email, Phone) VALUES ("
                    + "(SELECT RoleID FROM Role WHERE RoleName = " + sqlText(user.getRoleName()) + "), "
                    + sqlText(user.getUsername()) + ", 'not-set', "
                    + sqlText(user.getFirstName()) + ", " + sqlText(user.getLastName()) + ", "
                    + sqlText(user.getEmail()) + ", " + sqlText(user.getPhone()) + ")";
        } else {
            query = "UPDATE User_Account SET "
                    + "RoleID = (SELECT RoleID FROM Role WHERE RoleName = " + sqlText(user.getRoleName()) + "), "
                    + "Username = " + sqlText(user.getUsername()) + ", "
                    + "FirstName = " + sqlText(user.getFirstName()) + ", "
                    + "LastName = " + sqlText(user.getLastName()) + ", "
                    + "Email = " + sqlText(user.getEmail()) + ", "
                    + "Phone = " + sqlText(user.getPhone()) + " "
                    + "WHERE UserID = " + user.getUserID();
        }
        return runDBQuery(query, 'o');
    }

    // =====================================================================
    //  CATEGORIES
    // =====================================================================
    public static ArrayList<Category> getCategories() {
        ArrayList<Category> categories = new ArrayList<>();
        runDBQuery("SELECT CategoryID, CategoryName, Description FROM Category ORDER BY CategoryName", 's');
        try {
            while (rs.next()) {
                categories.add(new Category(rs.getInt("CategoryID"), rs.getString("CategoryName"),
                        rs.getString("Description")));
            }
        } catch (Exception ex) {
            // runDBQuery already showed the error
        }
        return categories;
    }

    // =====================================================================
    //  ITEMS (each item is its own auction)
    //  JOIN User_Account -> seller's name.  JOIN Category -> category name.
    //  LEFT JOIN Bid + GROUP BY -> highest bid and number of bids
    //  (LEFT JOIN keeps items that have no bids yet).
    // =====================================================================
    private static final String ITEM_SELECT =
            "SELECT i.ItemID, i.SellerID, i.CategoryID, i.Title, i.Description, i.StartingPrice, "
            + "i.CloseDate, i.ItemStatus, s.FirstName, s.LastName, c.CategoryName, "
            + "MAX(b.BidAmount) AS HighBid, COUNT(b.BidID) AS BidCount "
            + "FROM Item i "
            + "JOIN User_Account s ON i.SellerID = s.UserID "
            + "JOIN Category c ON i.CategoryID = c.CategoryID "
            + "LEFT JOIN Bid b ON b.ItemID = i.ItemID ";

    private static final String ITEM_GROUP_AND_ORDER =
            " GROUP BY i.ItemID, i.SellerID, i.CategoryID, i.Title, i.Description, i.StartingPrice, "
            + "i.CloseDate, i.ItemStatus, s.FirstName, s.LastName, c.CategoryName "
            + "ORDER BY i.CloseDate, i.Title";

    // Runs the item query with a WHERE part (or "" for all items)
    private static ArrayList<Item> loadItems(String where) {
        ArrayList<Item> items = new ArrayList<>();
        runDBQuery(ITEM_SELECT + where + ITEM_GROUP_AND_ORDER, 's');
        try {
            while (rs.next()) {
                Item item = new Item(rs.getInt("ItemID"), rs.getInt("SellerID"), rs.getInt("CategoryID"),
                        rs.getString("Title"), blankIfNull(rs.getString("Description")), rs.getDouble("StartingPrice"),
                        dateOnly(rs.getString("CloseDate")), rs.getString("ItemStatus"));
                item.setDisplayInfo(rs.getString("FirstName") + " " + rs.getString("LastName"),
                        rs.getString("CategoryName"), rs.getDouble("HighBid"), rs.getInt("BidCount"));
                items.add(item);
            }
        } catch (Exception ex) {
            // runDBQuery already showed the error
        }
        return items;
    }

    public static ArrayList<Item> getAllItems() {
        return loadItems("");
    }

    public static ArrayList<Item> getItemsBySeller(User seller) {
        return loadItems("WHERE i.SellerID = " + seller.getUserID());
    }

    // Open items in one category. categoryID 0 means every category.
    public static ArrayList<Item> getOpenItems(int categoryID) {
        if (categoryID == 0) {
            return loadItems("WHERE i.ItemStatus = 'OPEN'");
        }
        return loadItems("WHERE i.ItemStatus = 'OPEN' AND i.CategoryID = " + categoryID);
    }

    public static Item getItem(int itemID) {
        ArrayList<Item> found = loadItems("WHERE i.ItemID = " + itemID);
        if (found.isEmpty()) {
            return null;
        }
        return found.get(0);
    }

    // Creates a new item (itemID 0) or updates an existing one. Returns true if it worked.
    public static boolean saveItem(Item item) {
        String query;
        if (item.getItemID() == 0) {
            query = "INSERT INTO Item "
                    + "(SellerID, CategoryID, Title, Description, StartingPrice, CloseDate, ItemStatus) VALUES ("
                    + item.getSellerID() + ", " + item.getCategoryID() + ", "
                    + sqlText(item.getTitle()) + ", " + sqlText(item.getDescription()) + ", "
                    + item.getStartingPrice() + ", " + sqlText(item.getCloseDate()) + ", 'OPEN')";
        } else {
            query = "UPDATE Item SET "
                    + "CategoryID = " + item.getCategoryID() + ", "
                    + "Title = " + sqlText(item.getTitle()) + ", "
                    + "Description = " + sqlText(item.getDescription()) + ", "
                    + "StartingPrice = " + item.getStartingPrice() + ", "
                    + "CloseDate = " + sqlText(item.getCloseDate()) + " "
                    + "WHERE ItemID = " + item.getItemID();
        }
        return runDBQuery(query, 'o');
    }

    // =====================================================================
    //  BIDS   (Bid JOIN User_Account, so each bid shows the bidder's name)
    // =====================================================================

    // Every bid on one item, highest first
    public static ArrayList<Bid> getBidsForItem(Item item) {
        ArrayList<Bid> bids = new ArrayList<>();
        runDBQuery("SELECT b.BidID, b.ItemID, b.BuyerID, b.BidAmount, b.BidTime, u.FirstName, u.LastName "
                + "FROM Bid b JOIN User_Account u ON b.BuyerID = u.UserID "
                + "WHERE b.ItemID = " + item.getItemID() + " "
                + "ORDER BY b.BidAmount DESC, b.BidTime, b.BidID", 's');
        try {
            while (rs.next()) {
                bids.add(new Bid(rs.getInt("BidID"), rs.getInt("ItemID"), rs.getInt("BuyerID"),
                        rs.getDouble("BidAmount"), dateTimeOnly(rs.getString("BidTime")),
                        rs.getString("FirstName") + " " + rs.getString("LastName")));
            }
        } catch (Exception ex) {
            // runDBQuery already showed the error
        }
        return bids;
    }

    /*
     * Places a bid. Returns "" if it worked, or a message saying why it was refused.
     * It re-reads the item from the database first, so the price it checks is up to date.
     */
    public static String placeBid(Item item, User buyer, double amount) {
        Item current = getItem(item.getItemID());
        if (current == null || !current.isOpen()) {
            return "This auction is closed.";
        }
        if (current.getSellerID() == buyer.getUserID()) {
            return "Sellers can't bid on their own items.";
        }
        if (current.getBidCount() == 0 && amount < current.getStartingPrice()) {
            return "The first bid must be at least the starting price of "
                    + Ui.money(current.getStartingPrice()) + ".";
        }
        if (current.getBidCount() > 0 && amount <= current.getCurrentPrice()) {
            return "Your bid must be higher than the current bid of "
                    + Ui.money(current.getCurrentPrice()) + ".";
        }
        // BidTime fills itself in (the column's DEFAULT is the current time)
        String query = "INSERT INTO Bid (BuyerID, ItemID, BidAmount) VALUES ("
                + buyer.getUserID() + ", " + item.getItemID() + ", " + String.format("%.2f", amount) + ")";
        if (!runDBQuery(query, 'o')) {
            return "The bid could not be saved.";
        }
        return "";
    }

    /*
     * An admin closes an auction early:
     *  1. marks the item CLOSED and records which admin closed it and when,
     *  2. records a Sale for the highest bid.
     * Returns the winning bid, or null if nobody bid.
     */
    public static Bid closeItem(Item item, User admin) {
        String adminID = "NULL";
        if (admin != null) {
            adminID = "" + admin.getUserID();
        }
        runDBQuery("UPDATE Item SET ItemStatus = 'CLOSED', ClosedByAdminID = " + adminID
                + ", ActualCloseDate = NOW() WHERE ItemID = " + item.getItemID(), 'o');

        ArrayList<Bid> bids = getBidsForItem(item);   // highest bid is first
        if (bids.isEmpty()) {
            return null;
        }
        Bid winner = bids.get(0);

        // Only record the sale once
        int existingSales = 0;
        runDBQuery("SELECT COUNT(*) AS SaleCount FROM Sale WHERE WinningBidID = " + winner.getBidID(), 's');
        try {
            if (rs.next()) {
                existingSales = rs.getInt("SaleCount");
            }
        } catch (Exception ex) {
            // runDBQuery already showed the error
        }
        if (existingSales == 0) {
            runDBQuery("INSERT INTO Sale (WinningBidID, SaleDate) VALUES (" + winner.getBidID() + ", NOW())", 'o');
        }
        return winner;
    }

    // =====================================================================
    //  PAYMENT PLANS
    //  Sale -> winning Bid -> Item (title) and the buyer.
    //  LEFT JOIN Payment_Plan keeps won items that don't have a plan yet.
    // =====================================================================
    public static ArrayList<PaymentPlan> getPlansForBuyer(User buyer) {
        ArrayList<PaymentPlan> plans = new ArrayList<>();
        runDBQuery("SELECT s.SaleID, i.Title, b.BidAmount, "
                + "p.PlanID, p.PlanType, p.TermMonths, p.MonthlyInterestRate, p.StartDate "
                + "FROM Sale s "
                + "JOIN Bid b ON s.WinningBidID = b.BidID "
                + "JOIN Item i ON b.ItemID = i.ItemID "
                + "LEFT JOIN Payment_Plan p ON p.SaleID = s.SaleID "
                + "WHERE b.BuyerID = " + buyer.getUserID() + " "
                + "ORDER BY s.SaleDate, i.Title", 's');
        try {
            while (rs.next()) {
                // A won item with no plan yet gets default values the user can change
                String planType = rs.getString("PlanType");
                if (planType == null) {
                    planType = "Standard";
                }
                int termMonths = rs.getInt("TermMonths");
                if (termMonths == 0) {
                    termMonths = 12;
                }
                double monthlyRate = rs.getDouble("MonthlyInterestRate");
                if (rs.getString("MonthlyInterestRate") == null) {
                    monthlyRate = 0.005;
                }
                String startDate = rs.getString("StartDate");
                if (startDate == null) {
                    startDate = java.time.LocalDate.now().toString();
                }
                plans.add(new PaymentPlan(rs.getInt("PlanID"), rs.getInt("SaleID"), rs.getString("Title"),
                        rs.getDouble("BidAmount"), planType, termMonths, monthlyRate, dateOnly(startDate)));
            }
        } catch (Exception ex) {
            // runDBQuery already showed the error
        }
        return plans;
    }

    // Creates the plan (planID 0) or updates it. Returns true if it worked.
    public static boolean savePlan(PaymentPlan plan) {
        // MonthlyInterestRate is DECIMAL(5,4), so 0.5% per month is stored as 0.0050
        String rate = String.format("%.4f", plan.getMonthlyRate());
        String query;
        if (plan.getPlanID() == 0) {
            query = "INSERT INTO Payment_Plan (SaleID, PlanType, TermMonths, MonthlyInterestRate, StartDate) "
                    + "VALUES (" + plan.getSaleID() + ", " + sqlText(plan.getPlanType()) + ", "
                    + plan.getTermMonths() + ", " + rate + ", " + sqlText(plan.getStartDate()) + ")";
        } else {
            query = "UPDATE Payment_Plan SET "
                    + "PlanType = " + sqlText(plan.getPlanType()) + ", "
                    + "TermMonths = " + plan.getTermMonths() + ", "
                    + "MonthlyInterestRate = " + rate + ", "
                    + "StartDate = " + sqlText(plan.getStartDate()) + " "
                    + "WHERE PlanID = " + plan.getPlanID();
        }
        return runDBQuery(query, 'o');
    }

    // =====================================================================
    //  SALES LEADS   (PotentialSeller LEFT JOIN User_Account for the referrer's name)
    // =====================================================================
    private static final String LEAD_SELECT =
            "SELECT l.PotentialSellerID, l.Name, l.PhoneNumber, l.EmailAddress, l.Notes, l.ReferringUserID, "
            + "u.FirstName, u.LastName "
            + "FROM PotentialSeller l LEFT JOIN User_Account u ON l.ReferringUserID = u.UserID ";

    private static ArrayList<PotentialSeller> loadLeads(String query) {
        ArrayList<PotentialSeller> leads = new ArrayList<>();
        runDBQuery(query, 's');
        try {
            while (rs.next()) {
                String referrer = "";
                if (rs.getString("FirstName") != null) {
                    referrer = rs.getString("FirstName") + " " + rs.getString("LastName");
                }
                leads.add(new PotentialSeller(rs.getInt("PotentialSellerID"), rs.getString("Name"),
                        blankIfNull(rs.getString("PhoneNumber")), blankIfNull(rs.getString("EmailAddress")),
                        blankIfNull(rs.getString("Notes")),
                        rs.getInt("ReferringUserID"), referrer));
            }
        } catch (Exception ex) {
            // runDBQuery already showed the error
        }
        return leads;
    }

    public static ArrayList<PotentialSeller> getAllLeads() {
        return loadLeads(LEAD_SELECT + "ORDER BY l.Name");
    }

    public static ArrayList<PotentialSeller> getLeadsForUser(User user) {
        return loadLeads(LEAD_SELECT + "WHERE l.ReferringUserID = " + user.getUserID() + " ORDER BY l.Name");
    }

    // Creates a lead (ID 0) or updates it. Returns true if it worked.
    public static boolean saveLead(PotentialSeller lead) {
        String query;
        if (lead.getPotentialSellerID() == 0) {
            // PotentialSellerID has no AUTO_INCREMENT, so we find the next number ourselves
            int newID = 1;
            runDBQuery("SELECT MAX(PotentialSellerID) AS HighestID FROM PotentialSeller", 's');
            try {
                if (rs.next()) {
                    newID = rs.getInt("HighestID") + 1;
                }
            } catch (Exception ex) {
                // runDBQuery already showed the error
            }
            query = "INSERT INTO PotentialSeller "
                    + "(PotentialSellerID, Name, PhoneNumber, EmailAddress, Notes, ReferringUserID) VALUES ("
                    + newID + ", " + sqlText(lead.getName()) + ", " + sqlText(lead.getPhoneNumber()) + ", "
                    + sqlText(lead.getEmailAddress()) + ", " + sqlText(lead.getNotes()) + ", "
                    + lead.getReferringUserID() + ")";
        } else {
            query = "UPDATE PotentialSeller SET "
                    + "Name = " + sqlText(lead.getName()) + ", "
                    + "PhoneNumber = " + sqlText(lead.getPhoneNumber()) + ", "
                    + "EmailAddress = " + sqlText(lead.getEmailAddress()) + ", "
                    + "Notes = " + sqlText(lead.getNotes()) + ", "
                    + "ReferringUserID = " + lead.getReferringUserID() + " "
                    + "WHERE PotentialSellerID = " + lead.getPotentialSellerID();
        }
        return runDBQuery(query, 'o');
    }
}