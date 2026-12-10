package teamname.teamnamegui;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @purpose One bid (one row of the Bid table), plus the bidder's name from a JOIN
 *          so we show "Tyler User" instead of a BuyerID number.
 */
public class Bid {

    private int bidID;
    private int itemID;
    private int buyerID;
    private double amount;
    private String bidTime;     // when the bid was placed, as text from the database
    private String buyerName;   // from the JOIN with User_Account

    public Bid(int bidID, int itemID, int buyerID, double amount, String bidTime, String buyerName) {
        this.bidID = bidID;
        this.itemID = itemID;
        this.buyerID = buyerID;
        this.amount = amount;
        this.bidTime = bidTime;
        this.buyerName = buyerName;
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

    public String getBidTime() {
        return bidTime;
    }

    public String getBuyerName() {
        return buyerName;
    }

    // Column titles that line up with toString() below
    public static String header() {
        return String.format("%-22s %10s   %s", "Bidder", "Amount", "Time");
    }

    // One line in a ListView
    @Override
    public String toString() {
        return String.format("%-22s %10s   %s", buyerName, Ui.money(amount), bidTime);
    }
}