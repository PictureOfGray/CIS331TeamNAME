package teamname.teamnamegui;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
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
        return phoneNumber == null ? "" : phoneNumber;
    }

    public String getEmailAddress() {
        return emailAddress == null ? "" : emailAddress;
    }

    public String getNotes() {
        return notes == null ? "" : notes;
    }

    public int getReferringUserID() {
        return referringUserID;
    }

    public String getReferringUserName() {
        return referringUserName == null ? "" : referringUserName;
    }

    public void setPotentialSellerID(int potentialSellerID) {
        this.potentialSellerID = potentialSellerID;
    }
}