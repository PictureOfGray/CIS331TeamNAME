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
 * @disclaimer Created with AI assistance used for debugging and implementing error checking.
 * @purpose Form for creating and editing sales leads (potential sellers).
 *          new LeadForm(null, referrer) has empty form with the referring user already chosen.
 *          new LeadForm(lead, null)     has form filled in, and Save updates.
 */
public class LeadForm {

    private PotentialSeller existing;   // null when creating a new lead
    private User referrer;              // pre-selected "referred by" user (can be null)

    private Stage stage = new Stage();
    private ComboBox<User> cmboReferrer = new ComboBox<>();
    private TextField txtName = new TextField();
    private TextField txtPhone = new TextField();
    private TextField txtEmail = new TextField();
    private TextArea txtNotes = new TextArea();
    private Button btnSave = new Button("Save");
    private Button btnCancel = new Button("Cancel");

    public LeadForm(PotentialSeller existing, User referrer) {
        this.existing = existing;
        this.referrer = referrer;
    }

    public void showAndWait() {
        cmboReferrer.getItems().addAll(DataStore.getUsers());
        cmboReferrer.setPromptText("Who referred them?");
        txtNotes.setPrefRowCount(4);
        txtNotes.setPrefColumnCount(25);   // not too wide so labels on the left fit
        txtNotes.setWrapText(true);
        txtNotes.setPromptText("What might they bring to an auction? Specialty items, rarities, asking prices...");

        // Determines which user should be selected in the "Referred by" box
        int referrerID = 0;
        if (existing != null) {
            referrerID = existing.getReferringUserID();
            txtName.setText(existing.getName());
            txtPhone.setText(existing.getPhoneNumber());
            txtEmail.setText(existing.getEmailAddress());
            txtNotes.setText(existing.getNotes());
            stage.setTitle("Edit Sales Lead");
        } else {
            if (referrer != null) {
                referrerID = referrer.getUserID();
            }
            stage.setTitle("New Sales Lead");
        }

        for (int i = 0; i < cmboReferrer.getItems().size(); i++) {
            User user = cmboReferrer.getItems().get(i);
            if (user.getUserID() == referrerID) {
                cmboReferrer.setValue(user);
            }
        }

        // popup for adding potential seller
        GridPane pane = new GridPane();
        pane.setHgap(10);
        pane.setVgap(10);
        pane.setPadding(new Insets(15));
        pane.add(new Label("Referred by:"), 0, 0);
        pane.add(cmboReferrer, 1, 0);
        pane.add(new Label("Name:"), 0, 1);
        pane.add(txtName, 1, 1);
        pane.add(new Label("Phone:"), 0, 2);
        pane.add(txtPhone, 1, 2);
        pane.add(new Label("Email:"), 0, 3);
        pane.add(txtEmail, 1, 3);
        pane.add(new Label("Notes:"), 0, 4);
        pane.add(txtNotes, 1, 4);
        pane.add(new HBox(10, btnSave, btnCancel), 1, 5);

        btnSave.setOnAction(e -> save());
        btnCancel.setOnAction(e -> stage.close());

        stage.setScene(new Scene(pane, 540, 340));
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.showAndWait();
    }

    private void save() {
        User ref = cmboReferrer.getValue();
        String name = txtName.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String notes = txtNotes.getText().trim();

        // error checking
        if (ref == null) {
            Ui.error("Please choose the user who referred this lead.");
            return;
        }
        if (name.isEmpty() || name.length() > 100) {
            Ui.error("Name is required (up to 100 characters).");
            return;
        }
        if (phone.length() > 20 || email.length() > 100 || notes.length() > 255) {
            Ui.error("Phone can be 20 characters, email 100, and notes 255 at most.");
            return;
        }

        int leadID = 0;   // 0 = new lead
        if (existing != null) {
            leadID = existing.getPotentialSellerID();
        }
        PotentialSeller lead = new PotentialSeller(leadID, name, phone, email, notes,
                ref.getUserID(), ref.getFullName());

        if (DataStore.saveLead(lead)) {
            stage.close();
        }
    }
}