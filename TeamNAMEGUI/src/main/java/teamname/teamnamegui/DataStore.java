package teamname.teamnamegui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose The ONE place the GUI reads and writes data. Every method talks to the
 *          MySQL database in real time (no loading/saving files).
 *          - JOIN queries turn ID numbers into names for display.
 *          - Database inputs are sent separately from the SQL text, so quotes such
 *            as "Sisyphus's" remain ordinary text instead of changing the SQL.
 *          - After any change, every open window is told to refresh (live updates).
 */
public class DataStore {

    // =====================================================================
    //  LIVE UPDATES: windows register a refresh method; we call them all
    //  after anything in the database changes.
    // =====================================================================
    private static final List<Runnable> listeners = new ArrayList<>();

    public static void addChangeListener(Runnable refresh) {
        listeners.add(refresh);
    }

    public static void removeChangeListener(Runnable refresh) {
        listeners.remove(refresh);
    }

    private static void fireChanged() {
        for (Runnable refresh : new ArrayList<>(listeners)) {
            refresh.run();
        }
    }

    // =====================================================================
    //  SMALL HELPERS so each query below is only a few lines
    // =====================================================================

    // Turns one row of a ResultSet into one object
    private interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    // Sends each value to the database separately, in parameter order.
    // This keeps user-entered text such as names and descriptions safe and readable.
    private static void setParams(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object p = params[i];
            if (p == null) {
                ps.setNull(i + 1, Types.INTEGER);
            } else if (p instanceof LocalDate) {
                ps.setDate(i + 1, java.sql.Date.valueOf((LocalDate) p));
            } else {
                ps.setObject(i + 1, p);
            }
        }
    }

    // Runs a SELECT and returns one object per row
    private static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        List<T> results = new ArrayList<>();
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            setParams(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapper.map(rs));
                }
            }
        }
        return results;
    }

    // Runs an UPDATE or DELETE
    private static void update(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = Database.get().prepareStatement(sql)) {
            setParams(ps, params);
            ps.executeUpdate();
        }
    }

    // Runs an INSERT and returns the new AUTO_INCREMENT ID the database made
    private static int insert(String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = Database.get().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setParams(ps, params);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                return 0;
            }
        }
    }

    // Wraps a database error in a message the GUI shows in a pop-up
    private static RuntimeException fail(String action, SQLException ex) {
        return new RuntimeException("Could not " + action + ".\n\nDatabase message: " + ex.getMessage(), ex);
    }

    private static LocalDate toLocalDate(java.sql.Date date) {
        if (date == null) {
            return null;
        }
        return date.toLocalDate();
    }

    // =====================================================================
    //  USERS  (User_Account JOIN Role)
    // =====================================================================
    private static final String USER_SELECT =
            "SELECT u.UserID, r.RoleName, u.Username, u.FirstName, u.LastName, u.Email, u.Phone "
            + "FROM User_Account u JOIN Role r ON u.RoleID = r.RoleID ";

    private static User mapUser(ResultSet rs) throws SQLException {
        return new User(rs.getInt("UserID"), rs.getString("RoleName"), rs.getString("Username"),
                rs.getString("FirstName"), rs.getString("LastName"), rs.getString("Email"),
                rs.getString("Phone"));
    }

    public static List<User> getUsers() {
        try {
            return query(USER_SELECT + "ORDER BY u.FirstName, u.LastName", DataStore::mapUser);
        } catch (SQLException ex) {
            throw fail("load users", ex);
        }
    }

    // roleName is "Buyer", "Seller" or "Admin"
    public static List<User> getUsersByRole(String roleName) {
        try {
            return query(USER_SELECT + "WHERE r.RoleName = ? ORDER BY u.FirstName, u.LastName",
                    DataStore::mapUser, roleName);
        } catch (SQLException ex) {
            throw fail("load " + roleName + " accounts", ex);
        }
    }

    public static User getUser(int userID) {
        try {
            List<User> found = query(USER_SELECT + "WHERE u.UserID = ?", DataStore::mapUser, userID);
            if (found.isEmpty()) {
                return null;
            }
            return found.get(0);
        } catch (SQLException ex) {
            throw fail("load the user", ex);
        }
    }

    // Users who have won at least one auction (they can have payment plans)
    public static List<User> getUsersWithWins() {
        try {
            return query(USER_SELECT
                    + "WHERE u.UserID IN (SELECT b.BuyerID FROM Sale s JOIN Bid b ON s.WinningBidID = b.BidID) "
                    + "ORDER BY u.FirstName, u.LastName", DataStore::mapUser);
        } catch (SQLException ex) {
            throw fail("load buyers with won auctions", ex);
        }
    }

    public static List<String> getRoleNames() {
        try {
            return query("SELECT RoleName FROM Role ORDER BY RoleID", rs -> rs.getString("RoleName"));
        } catch (SQLException ex) {
            throw fail("load roles", ex);
        }
    }

    // Creates a new user (userID 0) or updates an existing one. Same method for both.
    public static void saveUser(User user) {
        try {
            if (user.getUserID() == 0) {
                // PasswordHash is required by the table, but this app has no log-in screen yet
                int newID = insert("INSERT INTO User_Account "
                        + "(RoleID, Username, PasswordHash, FirstName, LastName, Email, Phone) "
                        + "VALUES ((SELECT RoleID FROM Role WHERE RoleName = ?), ?, 'not-set', ?, ?, ?, ?)",
                        user.getRoleName(), user.getUsername(), user.getFirstName(), user.getLastName(),
                        user.getEmail(), user.getPhone());
                user.setUserID(newID);
            } else {
                update("UPDATE User_Account SET RoleID = (SELECT RoleID FROM Role WHERE RoleName = ?), "
                        + "Username = ?, FirstName = ?, LastName = ?, Email = ?, Phone = ? WHERE UserID = ?",
                        user.getRoleName(), user.getUsername(), user.getFirstName(), user.getLastName(),
                        user.getEmail(), user.getPhone(), user.getUserID());
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) { // MySQL code for "duplicate value in a UNIQUE column"
                throw new RuntimeException("That username or email is already used by another account.", ex);
            }
            throw fail("save the user", ex);
        }
        fireChanged();
    }

    // =====================================================================
    //  CATEGORIES
    // =====================================================================
    public static List<Category> getCategories() {
        try {
            return query("SELECT CategoryID, CategoryName, Description FROM Category ORDER BY CategoryName",
                    rs -> new Category(rs.getInt("CategoryID"), rs.getString("CategoryName"),
                            rs.getString("Description")));
        } catch (SQLException ex) {
            throw fail("load categories", ex);
        }
    }

    // =====================================================================
    //  ITEMS (auction listings)
    //  JOINs pull in the seller's name, the category name, and the high bid + bidder.
    // =====================================================================
    private static final String ITEM_SELECT =
            "SELECT i.ItemID, i.SellerID, i.CategoryID, i.Title, i.Description, i.StartingPrice, "
            + "       i.CloseDate, i.ItemStatus, "
            + "       CONCAT(s.FirstName, ' ', s.LastName) AS SellerName, c.CategoryName, "
            + "       hb.HighBid, hb.BidCount, "
            + "       (SELECT CONCAT(u.FirstName, ' ', u.LastName) "
            + "          FROM Bid b2 JOIN User_Account u ON b2.BuyerID = u.UserID "
            + "         WHERE b2.ItemID = i.ItemID "
            + "         ORDER BY b2.BidAmount DESC, b2.BidTime ASC, b2.BidID ASC LIMIT 1) AS HighBidder "
            + "FROM Item i "
            + "JOIN User_Account s ON i.SellerID = s.UserID "
            + "JOIN Category c ON i.CategoryID = c.CategoryID "
            + "LEFT JOIN (SELECT ItemID, MAX(BidAmount) AS HighBid, COUNT(*) AS BidCount "
            + "             FROM Bid GROUP BY ItemID) hb ON hb.ItemID = i.ItemID ";

    private static final String ITEM_ORDER = " ORDER BY i.CloseDate, i.Title";

    private static Item mapItem(ResultSet rs) throws SQLException {
        Timestamp close = rs.getTimestamp("CloseDate");
        LocalDate closeDate = null;
        if (close != null) {
            closeDate = close.toLocalDateTime().toLocalDate();
        }
        Item item = new Item(rs.getInt("ItemID"), rs.getInt("SellerID"), rs.getInt("CategoryID"),
                rs.getString("Title"), rs.getString("Description"),
                rs.getBigDecimal("StartingPrice").doubleValue(),
                closeDate,
                rs.getString("ItemStatus"));
        BigDecimal highBid = rs.getBigDecimal("HighBid");
        double highBidAmount = 0;
        if (highBid != null) {
            highBidAmount = highBid.doubleValue();
        }
        item.setDisplayInfo(rs.getString("SellerName"), rs.getString("CategoryName"),
                highBidAmount, rs.getInt("BidCount"),
                rs.getString("HighBidder"));
        return item;
    }

    private static List<Item> queryItems(String where, String what, Object... params) {
        try {
            return query(ITEM_SELECT + where + ITEM_ORDER, DataStore::mapItem, params);
        } catch (SQLException ex) {
            throw fail("load " + what, ex);
        }
    }

    public static List<Item> getAllItems() {
        return queryItems("", "items");
    }

    public static List<Item> getItemsBySeller(User seller) {
        return queryItems("WHERE i.SellerID = ?", "the seller's items", seller.getUserID());
    }

    // Open items, optionally only in one category (null or "All categories" = every category)
    public static List<Item> getOpenItems(Category category) {
        if (category == null || category.getCategoryID() == 0) {
            return queryItems("WHERE i.ItemStatus = 'OPEN'", "open auctions");
        }
        return queryItems("WHERE i.ItemStatus = 'OPEN' AND i.CategoryID = ?", "open auctions",
                category.getCategoryID());
    }

    // Report: open items whose current price (high bid, or starting price if no bids) is at least minPrice
    public static List<Item> getOpenItemsAtLeast(double minPrice) {
        return queryItems("WHERE i.ItemStatus = 'OPEN' AND COALESCE(hb.HighBid, i.StartingPrice) >= ?",
                "items for sale", minPrice);
    }

    public static Item getItem(int itemID) {
        List<Item> found = queryItems("WHERE i.ItemID = ?", "the item", itemID);
        if (found.isEmpty()) {
            return null;
        }
        return found.get(0);
    }

    // Creates a new item (itemID 0) or updates an existing one. Same method for both.
    public static void saveItem(Item item) {
        try {
            if (item.getItemID() == 0) {
                int newID = insert("INSERT INTO Item "
                        + "(SellerID, CategoryID, Title, Description, StartingPrice, CloseDate, ItemStatus) "
                        + "VALUES (?, ?, ?, ?, ?, ?, 'OPEN')",
                        item.getSellerID(), item.getCategoryID(), item.getTitle(), item.getDescription(),
                        BigDecimal.valueOf(item.getStartingPrice()), item.getCloseDate());
                item.setItemID(newID);
            } else {
                update("UPDATE Item SET CategoryID = ?, Title = ?, Description = ?, StartingPrice = ?, "
                        + "CloseDate = ? WHERE ItemID = ?",
                        item.getCategoryID(), item.getTitle(), item.getDescription(),
                        BigDecimal.valueOf(item.getStartingPrice()), item.getCloseDate(), item.getItemID());
            }
        } catch (SQLException ex) {
            throw fail("save the item", ex);
        }
        fireChanged();
    }

    // =====================================================================
    //  BIDS (Bid JOIN User_Account JOIN Item)
    // =====================================================================
    private static final String BID_SELECT =
            "SELECT b.BidID, b.ItemID, b.BuyerID, b.BidAmount, b.BidTime, "
            + "       CONCAT(u.FirstName, ' ', u.LastName) AS BuyerName, i.Title "
            + "FROM Bid b "
            + "JOIN User_Account u ON b.BuyerID = u.UserID "
            + "JOIN Item i ON b.ItemID = i.ItemID ";

    private static Bid mapBid(ResultSet rs) throws SQLException {
        Timestamp time = rs.getTimestamp("BidTime");
        java.time.LocalDateTime bidTime = null;
        if (time != null) {
            bidTime = time.toLocalDateTime();
        }
        return new Bid(rs.getInt("BidID"), rs.getInt("ItemID"), rs.getInt("BuyerID"),
                rs.getBigDecimal("BidAmount").doubleValue(),
                bidTime,
                rs.getString("BuyerName"), rs.getString("Title"));
    }

    // All bids on one item, highest first
    public static List<Bid> getBidsForItem(Item item) {
        try {
            return query(BID_SELECT + "WHERE b.ItemID = ? ORDER BY b.BidAmount DESC, b.BidTime ASC, b.BidID ASC",
                    DataStore::mapBid, item.getItemID());
        } catch (SQLException ex) {
            throw fail("load bids", ex);
        }
    }

    /*
     * Places a bid. Returns null if it worked, or a message saying why it was refused.
     * Re-reads the item first so two windows can't both "win" with old prices.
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
        try {
            insert("INSERT INTO Bid (BuyerID, ItemID, BidAmount) VALUES (?, ?, ?)",
                    buyer.getUserID(), item.getItemID(),
                    BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP));
        } catch (SQLException ex) {
            throw fail("place the bid", ex);
        }
        fireChanged();
        return null;
    }

    /*
     * Admin closes an auction early: marks the item CLOSED, records which admin closed it,
     * and records the Sale for the highest bid. Returns the winning bid, or null if nobody bid.
     */
    public static Bid closeItem(Item item, User admin) {
        Bid winner;
        try {
            Integer adminID = null;
            if (admin != null) {
                adminID = admin.getUserID();
            }
            update("UPDATE Item SET ItemStatus = 'CLOSED', ClosedByAdminID = ?, ActualCloseDate = NOW() "
                    + "WHERE ItemID = ?", adminID, item.getItemID());

            List<Bid> bids = getBidsForItem(item);  // highest bid is first
            winner = null;
            if (!bids.isEmpty()) {
                winner = bids.get(0);
            }

            if (winner != null) {
                List<Integer> existingSale = query("SELECT SaleID FROM Sale WHERE WinningBidID = ?",
                        rs -> rs.getInt("SaleID"), winner.getBidID());
                if (existingSale.isEmpty()) {
                    insert("INSERT INTO Sale (WinningBidID, SaleDate) VALUES (?, NOW())", winner.getBidID());
                }
            }
        } catch (SQLException ex) {
            throw fail("close the auction", ex);
        }
        fireChanged();
        return winner;
    }

    // =====================================================================
    //  PAYMENT PLANS  (Sale -> winning Bid -> Item and User_Account, LEFT JOIN Payment_Plan)
    // =====================================================================
    private static final String PLAN_SELECT =
            "SELECT s.SaleID, i.Title, b.BidAmount, CONCAT(u.FirstName, ' ', u.LastName) AS BuyerName, "
            + "       p.PlanID, p.PlanType, p.TermMonths, p.MonthlyInterestRate, p.StartDate "
            + "FROM Sale s "
            + "JOIN Bid b ON s.WinningBidID = b.BidID "
            + "JOIN Item i ON b.ItemID = i.ItemID "
            + "JOIN User_Account u ON b.BuyerID = u.UserID "
            + "LEFT JOIN Payment_Plan p ON p.SaleID = s.SaleID ";

    private static PaymentPlan mapPlan(ResultSet rs) throws SQLException {
        // A sale with no plan yet gets default values the user can change
        BigDecimal rate = rs.getBigDecimal("MonthlyInterestRate");
        LocalDate start = toLocalDate(rs.getDate("StartDate"));
        String type = rs.getString("PlanType");
        int term = rs.getInt("TermMonths");

        if (type == null) {
            type = "Standard";
        }
        if (term == 0) {
            term = 12;
        }
        double monthlyRate = 0.005;
        if (rate != null) {
            monthlyRate = rate.doubleValue();
        }
        if (start == null) {
            start = LocalDate.now();
        }

        return new PaymentPlan(rs.getInt("PlanID"), rs.getInt("SaleID"), rs.getString("Title"),
                rs.getString("BuyerName"), rs.getBigDecimal("BidAmount").doubleValue(),
                type, term, monthlyRate, start);
    }

    // Every item this buyer has won, with its payment plan if one is saved
    public static List<PaymentPlan> getPlansForBuyer(User buyer) {
        try {
            return query(PLAN_SELECT + "WHERE b.BuyerID = ? ORDER BY s.SaleDate, i.Title",
                    DataStore::mapPlan, buyer.getUserID());
        } catch (SQLException ex) {
            throw fail("load payment plans", ex);
        }
    }

    // Creates the plan (planID 0) or updates it. Same method for both.
    public static void savePlan(PaymentPlan plan) {
        // MonthlyInterestRate is DECIMAL(5,4), so 0.5% per month is stored as 0.0050
        BigDecimal rate = BigDecimal.valueOf(plan.getMonthlyRate()).setScale(4, RoundingMode.HALF_UP);
        try {
            if (!plan.hasSavedPlan()) {
                int newID = insert("INSERT INTO Payment_Plan (SaleID, PlanType, TermMonths, MonthlyInterestRate, StartDate) "
                        + "VALUES (?, ?, ?, ?, ?)",
                        plan.getSaleID(), plan.getPlanType(), plan.getTermMonths(), rate, plan.getStartDate());
                plan.setPlanID(newID);
            } else {
                update("UPDATE Payment_Plan SET PlanType = ?, TermMonths = ?, MonthlyInterestRate = ?, StartDate = ? "
                        + "WHERE PlanID = ?",
                        plan.getPlanType(), plan.getTermMonths(), rate, plan.getStartDate(), plan.getPlanID());
            }
        } catch (SQLException ex) {
            throw fail("save the payment plan", ex);
        }
        fireChanged();
    }

    // =====================================================================
    //  SALES LEADS  (PotentialSeller LEFT JOIN User_Account for the referrer's name)
    // =====================================================================
    private static final String LEAD_SELECT =
            "SELECT l.PotentialSellerID, l.Name, l.PhoneNumber, l.EmailAddress, l.Notes, l.ReferringUserID, "
            + "       CONCAT(u.FirstName, ' ', u.LastName) AS ReferrerName "
            + "FROM PotentialSeller l LEFT JOIN User_Account u ON l.ReferringUserID = u.UserID ";

    private static PotentialSeller mapLead(ResultSet rs) throws SQLException {
        return new PotentialSeller(rs.getInt("PotentialSellerID"), rs.getString("Name"),
                rs.getString("PhoneNumber"), rs.getString("EmailAddress"), rs.getString("Notes"),
                rs.getInt("ReferringUserID"), rs.getString("ReferrerName"));
    }

    public static List<PotentialSeller> getAllLeads() {
        try {
            return query(LEAD_SELECT + "ORDER BY l.Name", DataStore::mapLead);
        } catch (SQLException ex) {
            throw fail("load sales leads", ex);
        }
    }

    public static List<PotentialSeller> getLeadsForUser(User user) {
        try {
            return query(LEAD_SELECT + "WHERE l.ReferringUserID = ? ORDER BY l.Name",
                    DataStore::mapLead, user.getUserID());
        } catch (SQLException ex) {
            throw fail("load sales leads", ex);
        }
    }

    // Creates a lead (ID 0) or updates it. Same method for both.
    public static void saveLead(PotentialSeller lead) {
        try {
            if (lead.getPotentialSellerID() == 0) {
                // PotentialSellerID has no AUTO_INCREMENT, so the program picks the next number itself
                List<Integer> next = query("SELECT COALESCE(MAX(PotentialSellerID), 0) + 1 AS NextID FROM PotentialSeller",
                        rs -> rs.getInt("NextID"));
                int newID = next.get(0);
                update("INSERT INTO PotentialSeller "
                        + "(PotentialSellerID, Name, PhoneNumber, EmailAddress, Notes, ReferringUserID) "
                        + "VALUES (?, ?, ?, ?, ?, ?)",
                        newID, lead.getName(), lead.getPhoneNumber(), lead.getEmailAddress(), lead.getNotes(),
                        lead.getReferringUserID());
                lead.setPotentialSellerID(newID);
            } else {
                update("UPDATE PotentialSeller SET Name = ?, PhoneNumber = ?, EmailAddress = ?, Notes = ?, "
                        + "ReferringUserID = ? WHERE PotentialSellerID = ?",
                        lead.getName(), lead.getPhoneNumber(), lead.getEmailAddress(), lead.getNotes(),
                        lead.getReferringUserID(), lead.getPotentialSellerID());
            }
        } catch (SQLException ex) {
            throw fail("save the sales lead", ex);
        }
        fireChanged();
    }

    // =====================================================================
    //  PRICE HISTOGRAM (same price groups as Part 2/3), counted over open auctions
    // =====================================================================
    public static final String[] HISTOGRAM_LABELS = {"$0 - $5", "$5 - $10", "$10 - $20", "$20 - $50", "Over $50"};

    public static int[] getPriceHistogram() {
        int[] bins = new int[HISTOGRAM_LABELS.length];
        for (Item item : getOpenItems(null)) {
            double price = item.getCurrentPrice();
            if (price <= 5) {
                bins[0]++;
            } else if (price <= 10) {
                bins[1]++;
            } else if (price <= 20) {
                bins[2]++;
            } else if (price <= 50) {
                bins[3]++;
            } else {
                bins[4]++;
            }
        }
        return bins;
    }

    // Used only by App to check the connection at start-up
    public static void testConnection() throws SQLException {
        Connection conn = Database.get();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM Item")) {
            rs.next();
        }
    }
}