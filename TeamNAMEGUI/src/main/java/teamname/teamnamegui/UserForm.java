package teamname.teamnamegui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @disclaimer AI-ASSISTED (Claude): drafted with AI help; the team reviewed it, simplified to our class level, tested it, and adapted it.
 * @purpose Form for creating and editing users (be they buyers, sellers, or admins).
 */
public class UserForm {

    private User existing;        // null when creating a new user
    private String presetRole;    // role chosen ahead of time for a new user
    private User savedUser = null; // the user that was saved (stays null if Cancel was clicked)

    private Stage stage = new Stage();
    private ComboBox<String> cmboRole = new ComboBox<>();
    private TextField txtFirst = new TextField();
    private TextField txtLast = new TextField();
    private TextField txtUsername = new TextField();
    private TextField txtEmail = new TextField();
    private TextField txtPhone = new TextField();
    private Button btnSave = new Button("Save");
    private Button btnCancel = new Button("Cancel");

    // Constructor
    public UserForm(User existing, String presetRole) {
        this.existing = existing;
        this.presetRole = presetRole;
    }

    // Opens the form and waits until it closes.
    // Returns the saved user, or null if nothing was saved.
    public User showAndWait() {
        cmboRole.getItems().addAll(DataStore.getRoleNames());
        txtPhone.setPromptText("10 digits, optional");

        // populates depending if we're creating or editing
        if (existing == null) {
            cmboRole.setValue(presetRole);
            stage.setTitle("New User");
        } else {
            cmboRole.setValue(existing.getRoleName());
            txtFirst.setText(existing.getFirstName());
            txtLast.setText(existing.getLastName());
            txtUsername.setText(existing.getUsername());
            txtEmail.setText(existing.getEmail());
            txtPhone.setText(existing.getPhone());
            stage.setTitle("Edit User");
        }

        // sets up the window with all the forms for the info required
        GridPane pane = new GridPane();
        pane.setHgap(10);
        pane.setVgap(10);
        pane.setPadding(new Insets(15));
        pane.add(new Label("Role:"), 0, 0);
        pane.add(cmboRole, 1, 0);
        pane.add(new Label("First name:"), 0, 1);
        pane.add(txtFirst, 1, 1);
        pane.add(new Label("Last name:"), 0, 2);
        pane.add(txtLast, 1, 2);
        pane.add(new Label("Username:"), 0, 3);
        pane.add(txtUsername, 1, 3);
        pane.add(new Label("Email:"), 0, 4);
        pane.add(txtEmail, 1, 4);
        pane.add(new Label("Phone:"), 0, 5);
        pane.add(txtPhone, 1, 5);
        pane.add(new HBox(10, btnSave, btnCancel), 1, 6);

        btnSave.setOnAction(e -> save());
        btnCancel.setOnAction(e -> stage.close());

        stage.setScene(new Scene(pane, 380, 320));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
        return savedUser;
    }

    // Saves new user data
    private void save() {
        String role = cmboRole.getValue();
        String first = txtFirst.getText().trim();
        String last = txtLast.getText().trim();
        String username = txtUsername.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().replace("-", "").replace(" ", "").replace("(", "").replace(")", "");

        // error checking
        if (role == null) {
            Ui.error("Please choose a role.");
            return;
        }
        if (first.isEmpty() || last.isEmpty() || first.length() > 40 || last.length() > 40) {
            Ui.error("First and last name are required (up to 40 characters each).");
            return;
        }
        if (username.isEmpty() || username.length() > 30) {
            Ui.error("Username is required (up to 30 characters).");
            return;
        }
        if (!email.contains("@") || email.length() > 100) {
            Ui.error("Please enter a valid email address.");
            return;
        }
        if (phone.length() > 10) {
            Ui.error("Phone number can have at most 10 digits.");
            return;
        }

        // actual saving here
        int userID = 0;   // 0 = new user; the database picks the real UserID
        if (existing != null) {
            userID = existing.getUserID();
        }
        User user = new User(userID, role, username, first, last, email, phone);

        // If the username or email is already taken, the database refuses it (UNIQUE columns),
        // runDBQuery shows the message, and the form stays open so it can be fixed.
        if (DataStore.saveUser(user)) {
            savedUser = user;
            stage.close();
        }
    }
}