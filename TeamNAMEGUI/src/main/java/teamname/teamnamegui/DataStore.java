package teamname.teamnamegui;

import java.util.ArrayList;

/**
 * The ONE place the GUI gets and saves data.
 * For now everything lives in ArrayLists (like Part 3).
 * Later the SQL team replaces the insides of these methods with SQL,
 * and none of the screens have to change.
 */
public class DataStore {

    private static final ArrayList<Item> items = new ArrayList<>();
    private static final ArrayList<Auction> auctions = new ArrayList<>();
    private static final ArrayList<User> users = new ArrayList<>();
    private static final ArrayList<PotentialSeller> leads = new ArrayList<>();
    private static final ArrayList<Bid> bids = new ArrayList<>();

    // Test data so the screens have something to show
    static {
        users.add(new User(1, "Juli Sorenson", null));
        users.add(new User(2, "Bob Sacramento", null));

        items.add(new Item(1, "Baseball Card", "1952 Topps, good condition"));
        items.add(new Item(2, "Vintage Lamp", "Brass desk lamp from the 1940s"));

        // (auctionID, itemID, currentBid, winningBuyerID, dateOpened, closingDate, open)
        auctions.add(new Auction(1, 1, 4.60, 2, "12-01-2026", "12-20-2026", true));
        auctions.add(new Auction(2, 2, 25.00, -1, "12-05-2026", "12-31-2026", true));

        bids.add(new Bid(1, 1, 1, 4.50));
        bids.add(new Bid(2, 1, 2, 4.60));

        leads.add(new PotentialSeller(1, "Sam Lee", "555-1234", "sam@email.com",
                "Has a coin collection to sell", 1));
    }

    // ================= ITEMS =================
    public static ArrayList<Item> getItems() {
        return items;
    }

    public static Item findItem(int itemID) {
        for (Item item : items) {
            if (item.getItemID() == itemID) {
                return item;
            }
        }
        return null;
    }

    public static int nextItemID() {
        int next = 1;
        for (Item item : items) {
            if (item.getItemID() >= next) {
                next = item.getItemID() + 1;
            }
        }
        return next;
    }

    // Adds a new item, OR replaces the old one if the ID already exists (create AND edit)
    public static void saveItem(Item item) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getItemID() == item.getItemID()) {
                items.set(i, item);
                return;
            }
        }
        items.add(item);
    }

    // ================= AUCTIONS =================
    public static ArrayList<Auction> getAuctions() {
        return auctions;
    }

    // NOTE: in our Part 3 code, getClosedStatus() returns TRUE when the auction is OPEN
    public static ArrayList<Auction> getOpenAuctions() {
        ArrayList<Auction> open = new ArrayList<>();
        for (Auction a : auctions) {
            if (a.getClosedStatus()) {
                open.add(a);
            }
        }
        return open;
    }

    public static int nextAuctionID() {
        int next = 1;
        for (Auction a : auctions) {
            if (a.getAuctionID() >= next) {
                next = a.getAuctionID() + 1;
            }
        }
        return next;
    }

    public static void saveAuction(Auction auction) {
        if (!auctions.contains(auction)) {
            auctions.add(auction);
        }
    }

    // ================= USERS =================
    public static ArrayList<User> getUsers() {
        return users;
    }

    public static User findUser(int userID) {
        for (User u : users) {
            if (u.getUserID() == userID) {
                return u;
            }
        }
        return null;
    }

    public static int nextUserID() {
        int next = 1;
        for (User u : users) {
            if (u.getUserID() >= next) {
                next = u.getUserID() + 1;
            }
        }
        return next;
    }

    public static void saveUser(User user) {
        if (!users.contains(user)) {
            users.add(user);
        }
    }

    // ================= BIDS =================
    public static ArrayList<Bid> getBidsForAuction(Auction auction) {
        ArrayList<Bid> result = new ArrayList<>();
        for (Bid b : bids) {
            if (b.getAuctionID() == auction.getAuctionID()) {
                result.add(b);
            }
        }
        return result;
    }

    // Returns false if the bid isn't higher than the current bid
    public static boolean placeBid(Auction auction, User user, double amount) {
        if (amount <= auction.getCurrentBid()) {
            return false;
        }
        int nextBidID = 1;
        for (Bid b : bids) {
            if (b.getBidID() >= nextBidID) {
                nextBidID = b.getBidID() + 1;
            }
        }
        bids.add(new Bid(nextBidID, auction.getAuctionID(), user.getUserID(), amount));
        auction.setCurrentBid(amount);
        auction.setWinningBuyerID(user.getUserID());
        return true;
    }

    // ================= SALES LEADS =================
    public static ArrayList<PotentialSeller> getLeads() {
        return leads;
    }

    public static ArrayList<PotentialSeller> getLeadsForUser(User user) {
        ArrayList<PotentialSeller> result = new ArrayList<>();
        for (PotentialSeller lead : leads) {
            if (lead.getReferringUserID() == user.getUserID()) {
                result.add(lead);
            }
        }
        return result;
    }

    public static int nextLeadID() {
        int next = 1;
        for (PotentialSeller lead : leads) {
            if (lead.getPotentialSellerID() >= next) {
                next = lead.getPotentialSellerID() + 1;
            }
        }
        return next;
    }

    public static void saveLead(PotentialSeller lead) {
        if (!leads.contains(lead)) {
            leads.add(lead);
        }
    }
}