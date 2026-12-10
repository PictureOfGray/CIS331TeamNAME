package teamname.teamnamegui;

import java.util.function.Consumer;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose ONE form for creating and editing users (sellers, buyers and admins).
 *          existing = null creates a new user with "presetRole" already chosen.
 *          onSaved (may be null) receives the saved user, e.g. so a window can select them.
 */
public class UserForm {

    public static void show(User existing, String presetRole, Consumer<User> onSaved) {
        Stage stage = new Stage();
        // APPLICATION_MODAL stops interaction with the application's other windows
        // until this form is closed.
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(existing == null ? "New User" : "Edit User");

        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().setAll(DataStore.getRoleNames());
        roleBox.setValue(existing == null ? presetRole : existing.getRoleName());
        TextField firstField = new TextField();
        TextField lastField = new TextField();
        TextField usernameField = new TextField();
        TextField emailField = new TextField();
        TextField phoneField = new TextField();
        phoneField.setPromptText("10 digits, optional");

        if (existing != null) {
            firstField.setText(existing.getFirstName());
            lastField.setText(existing.getLastName());
            usernameField.setText(existing.getUsername());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone());
        }

        Button saveBtn = new Button("Save");
        saveBtn.setDefaultButton(true);
        Button cancelBtn = new Button("Cancel");
        // setOnAction receives a JavaFX ActionEvent when the button is clicked.
        // stage.close() removes this window and returns control to its owner.
        cancelBtn.setOnAction(e -> stage.close());

        saveBtn.setOnAction(e -> {
            String role = roleBox.getValue();
            String first = firstField.getText().trim();
            String last = lastField.getText().trim();
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().replaceAll("[^0-9]", ""); // keep digits only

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

            User user = new User(existing == null ? 0 : existing.getUserID(), role, username,
                    first, last, email, phone.isEmpty() ? null : phone);
            DataStore.saveUser(user);   // shows an error pop-up and stays open if it fails
            stage.close();
            if (onSaved != null) {
                onSaved.accept(user);
            }
        });

        GridPane form = Ui.formGrid();
        form.addRow(0, new Label("Role:"), roleBox);
        form.addRow(1, new Label("First name:"), firstField);
        form.addRow(2, new Label("Last name:"), lastField);
        form.addRow(3, new Label("Username:"), usernameField);
        form.addRow(4, new Label("Email:"), emailField);
        form.addRow(5, new Label("Phone:"), phoneField);
        form.add(new HBox(10, saveBtn, cancelBtn), 1, 6);

        stage.setScene(new Scene(form, 380, 310));
        stage.show();
    }
}