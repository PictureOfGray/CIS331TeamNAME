package teamname.teamnamegui;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose ONE form for creating and editing sales leads (potential sellers).
 *          existing = null creates a new lead; referrer is pre-selected as the referring user.
 */
public class LeadForm {

    public static void show(PotentialSeller existing, User referrer) {
        Stage stage = new Stage();
        // A modal Stage prevents input to its other application windows while
        // the create/edit form remains open.
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(existing == null ? "New Sales Lead" : "Edit Sales Lead");

        ComboBox<User> referrerBox = new ComboBox<>();
        referrerBox.getItems().setAll(DataStore.getUsers());
        referrerBox.setPromptText("Who referred them?");
        TextField nameField = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();
        TextArea notesArea = new TextArea();
        notesArea.setPrefRowCount(4);
        notesArea.setWrapText(true);
        notesArea.setPromptText("What might they bring to an auction? Specialty items, rarities, asking prices...");

        if (existing != null) {
            nameField.setText(existing.getName());
            phoneField.setText(existing.getPhoneNumber());
            emailField.setText(existing.getEmailAddress());
            notesArea.setText(existing.getNotes());
            Ui.selectByID(referrerBox, existing.getReferringUserID(), User::getUserID);
        } else if (referrer != null) {
            Ui.selectByID(referrerBox, referrer.getUserID(), User::getUserID);
        }

        Button saveBtn = new Button("Save");
        saveBtn.setDefaultButton(true);
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> stage.close());

        saveBtn.setOnAction(e -> {
            User ref = referrerBox.getValue();
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            String notes = notesArea.getText().trim();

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

            PotentialSeller lead = new PotentialSeller(
                    existing == null ? 0 : existing.getPotentialSellerID(),
                    name, phone, email, notes, ref.getUserID(), ref.getFullName());
            DataStore.saveLead(lead);
            stage.close();
        });

        GridPane form = Ui.formGrid();
        form.addRow(0, new Label("Referred by:"), referrerBox);
        form.addRow(1, new Label("Name:"), nameField);
        form.addRow(2, new Label("Phone:"), phoneField);
        form.addRow(3, new Label("Email:"), emailField);
        form.addRow(4, new Label("Notes:"), notesArea);
        form.add(new HBox(10, saveBtn, cancelBtn), 1, 5);

        stage.setScene(new Scene(form, 460, 340));
        stage.show();
    }
}