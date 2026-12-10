package teamname.teamnamegui;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @purpose One item up for auction (one row of the Item table).
 *          It also holds a few values our JOIN query looks up for display:
 *          the seller's name, the category name, the highest bid and how many bids there are.
 */
public class Item {

    // ----- columns of the Item table -----
    private int itemID;            // 0 = new item, not saved yet (the database picks the real ID)
    private int sellerID;
    private int categoryID;
    private String title;
    private String description;
    private double startingPrice;
    private String closeDate;      // "YYYY-MM-DD"
    private String status;         // "OPEN" or "CLOSED"

    // ----- extra values filled in by the JOIN query -----
    private String sellerName = "";
    private String categoryName = "";
    private double highBid = 0;
    private int bidCount = 0;

    public Item(int itemID, int sellerID, int categoryID, String title, String description,
                double startingPrice, String closeDate, String status) {
        this.itemID = itemID;
        this.sellerID = sellerID;
        this.categoryID = categoryID;
        this.title = title;
        this.description = description;
        this.startingPrice = startingPrice;
        this.closeDate = closeDate;
        this.status = status;
    }

    // DataStore calls this after the JOIN query to store the looked-up values
    public void setDisplayInfo(String sellerName, String categoryName, double highBid, int bidCount) {
        this.sellerName = sellerName;
        this.categoryName = categoryName;
        this.highBid = highBid;
        this.bidCount = bidCount;
    }

    // The price right now: the highest bid, or the starting price if nobody has bid yet
    public double getCurrentPrice() {
        if (bidCount > 0) {
            return highBid;
        }
        return startingPrice;
    }

    public boolean isOpen() {
        return status.equalsIgnoreCase("OPEN");
    }

    public int getItemID() {
        return itemID;
    }

    public int getSellerID() {
        return sellerID;
    }

    public int getCategoryID() {
        return categoryID;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public double getStartingPrice() {
        return startingPrice;
    }

    public String getCloseDate() {
        return closeDate;
    }

    public String getStatus() {
        return status;
    }

    public String getSellerName() {
        return sellerName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public int getBidCount() {
        return bidCount;
    }

    // Column titles that line up with toString() below
    public static String header() {
        return String.format("%-26s %-8s %10s %5s   %-10s  %s", "Item", "Category", "Price", "Bids", "Closes", "Status");
    }

    // One line in a ListView. String.format pads each value so the columns line up
    // (same idea as Dr. E's displayInventory() in InventoryFX).
    @Override
    public String toString() {
        return String.format("%-26s %-8s %10s %5d   %-10s  %s",
                title, categoryName, Ui.money(getCurrentPrice()), bidCount, closeDate, status);
    }
}