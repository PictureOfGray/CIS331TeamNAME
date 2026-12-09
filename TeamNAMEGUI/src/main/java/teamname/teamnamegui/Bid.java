package teamname.teamnamegui;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 11/8/2026
 * @purpose One bid placed by one user on one auction. (Needed so we can show every bidder, not just the highest one.)
 * @disclaimer 
 */
public class Bid {

    private int bidID;
    private int auctionID;
    private int userID;
    private double amount;

    public Bid(int bidID, int auctionID, int userID, double amount) {
        this.bidID = bidID;
        this.auctionID = auctionID;
        this.userID = userID;
        this.amount = amount;
    }

    public int getBidID() { return bidID; }
    public int getAuctionID() { return auctionID; }
    public int getUserID() { return userID; }
    public double getAmount() { return amount; }
}