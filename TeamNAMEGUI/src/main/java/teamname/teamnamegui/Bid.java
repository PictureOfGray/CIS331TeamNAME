package teamname.teamnamegui;

import java.time.LocalDateTime;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose Class definition for one row of a Bid table (i.e. one bid), plus the bidder's name and the
 *          item title from JOIN queries, which prevents showing ID numbers.
 */
public class Bid {

    private int bidID;
    private int itemID;
    private int buyerID;
    private double amount;
    private LocalDateTime bidTime;
    private String buyerName;   // from JOIN with User_Account
    private String itemTitle;   // from JOIN with Item

    public Bid(int bidID, int itemID, int buyerID, double amount, LocalDateTime bidTime,
               String buyerName, String itemTitle) {
        this.bidID = bidID;
        this.itemID = itemID;
        this.buyerID = buyerID;
        this.amount = amount;
        this.bidTime = bidTime;
        this.buyerName = buyerName;
        this.itemTitle = itemTitle;
    }

    public int getBidID() {
        return bidID;
    }

    public int getItemID() {
        return itemID;
    }

    public int getBuyerID() {
        return buyerID;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getBidTime() {
        return bidTime;
    }

    public String getBuyerName() {
        return buyerName;
    }

    public String getItemTitle() {
        return itemTitle;
    }
}