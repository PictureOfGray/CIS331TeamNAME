package teamname.teamnamegui;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @purpose A sales lead: someone who might become a seller, referred by an existing user.
 *          Matches the PotentialSeller table, plus the referring user's name from a JOIN.
 */
public class PotentialSeller {

    private int potentialSellerID;   // 0 = new lead, not saved yet
    private String name;
    private String phoneNumber;
    private String emailAddress;
    private String notes;
    private int referringUserID;
    private String referringUserName;

    public PotentialSeller(int potentialSellerID, String name, String phoneNumber, String emailAddress,
                           String notes, int referringUserID, String referringUserName) {
        this.potentialSellerID = potentialSellerID;
        this.name = name;
        this.phoneNumber = phoneNumber;
        this.emailAddress = emailAddress;
        this.notes = notes;
        this.referringUserID = referringUserID;
        this.referringUserName = referringUserName;
    }

    public int getPotentialSellerID() {
        return potentialSellerID;
    }

    public String getName() {
        return name;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public String getNotes() {
        return notes;
    }

    public int getReferringUserID() {
        return referringUserID;
    }

    public String getReferringUserName() {
        return referringUserName;
    }

    // Column titles that line up with toString() below
    public static String header() {
        return String.format("%-18s %-13s %-22s %-14s %s", "Name", "Phone", "Email", "Referred By", "Notes");
    }

    // One line in a ListView
    @Override
    public String toString() {
        return String.format("%-18s %-13s %-22s %-14s %s",
                name, phoneNumber, emailAddress, referringUserName, notes);
    }
}