package teamname.teamnamegui;

import java.time.LocalDate;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose One item up for auction (a row of the Item table).
 *          It also holds a few values the JOIN queries look up for display:
 *          the seller's name, the category name, the highest bid and who placed it.
 */
public class Item {

    // ----- columns of the Item table -----
    private int itemID;            // 0 = new item, not saved yet
    private int sellerID;
    private int categoryID;
    private String title;
    private String description;
    private double startingPrice;
    private LocalDate closeDate;
    private String status;         // "OPEN" or "CLOSED"

    // ----- display values filled in by JOIN queries -----
    private String sellerName = "";
    private String categoryName = "";
    private double highBid;
    private int bidCount;
    private String highBidderName = "";

    public Item(int itemID, int sellerID, int categoryID, String title, String description,
                double startingPrice, LocalDate closeDate, String status) {
        this.itemID = itemID;
        this.sellerID = sellerID;
        this.categoryID = categoryID;
        this.title = title;
        this.description = description;
        this.startingPrice = startingPrice;
        this.closeDate = closeDate;
        this.status = status;
    }

    // Used by DataStore after the JOIN query to store the looked-up values
    public void setDisplayInfo(String sellerName, String categoryName, double highBid,
                               int bidCount, String highBidderName) {
        this.sellerName = sellerName == null ? "" : sellerName;
        this.categoryName = categoryName == null ? "" : categoryName;
        this.highBid = highBid;
        this.bidCount = bidCount;
        this.highBidderName = highBidderName == null ? "" : highBidderName;
    }

    // The price right now: the highest bid, or the starting price if nobody has bid yet
    public double getCurrentPrice() {
        return bidCount > 0 ? highBid : startingPrice;
    }

    public boolean isOpen() {
        return "OPEN".equalsIgnoreCase(status);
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
        return description == null ? "" : description;
    }

    public double getStartingPrice() {
        return startingPrice;
    }

    public LocalDate getCloseDate() {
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

    public String getHighBidderName() {
        return bidCount > 0 ? highBidderName : "(no bids)";
    }

    public void setItemID(int itemID) {
        this.itemID = itemID;
    }

    @Override
    public String toString() {
        return title;
    }
}