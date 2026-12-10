package teamname.teamnamegui;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose Class definition for one row of the User_Account table (plus role name from Role table).
 *          toString() returns the person's name, so drop-down lists shows names.
 */
public class User {

    private int userID;        // 0 = new user, not saved yet (the database assigns the real ID)
    private String roleName;   // "Buyer", "Seller", or "Admin"
    private String username;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;

    public User(int userID, String roleName, String username, String firstName,
                String lastName, String email, String phone) {
        this.userID = userID;
        this.roleName = roleName;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
    }

    public int getUserID() {
        return userID;
    }

    public String getRoleName() {
        return roleName;
    }

    public String getUsername() {
        return username;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
                if (phone == null) {
            return "";
        }
        return phone;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    @Override
    public String toString() {
        return getFullName();
    }
}