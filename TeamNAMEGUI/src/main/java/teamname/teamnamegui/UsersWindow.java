package teamname.teamnamegui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @disclaimer Created with AI assistance used for debugging and implementing error checking.
 * @purpose Users window (opened from the Admin window): see every user,
 *          click one to see their details, create a new user or edit the selected one.
 */
public class UsersWindow {

    private Stage stage = new Stage();
    private ListView<User> lstUsers = new ListView<>();
    private Label lblDetails = new Label("Click a user to see their details.");
    private Button btnNew = new Button("New User...");
    private Button btnEdit = new Button("Edit Selected User...");

    public void show() {
        lstUsers.setPrefWidth(220);

        VBox right = new VBox(10, lblDetails, new HBox(10, btnNew, btnEdit));
        HBox pane = new HBox(15, lstUsers, right);
        pane.setPadding(new Insets(12));

        // event handling
        lstUsers.setOnMouseClicked(e -> showDetails());
        btnNew.setOnAction(e -> {
            new UserForm(null, "Buyer").showAndWait();
            loadUsers();
        });
        btnEdit.setOnAction(e -> {
            User selected = lstUsers.getSelectionModel().getSelectedItem();
            if (selected == null) {
                Ui.error("Click a user in the list first.");
                return;
            }
            new UserForm(selected, "").showAndWait();
            loadUsers();
        });

        loadUsers();

        stage.setTitle("EZAuction - Users");
        stage.setScene(new Scene(pane, 620, 380));
        stage.show();
    }

    private void loadUsers() {
        int selectedID = 0;
        if (lstUsers.getSelectionModel().getSelectedItem() != null) {
            selectedID = lstUsers.getSelectionModel().getSelectedItem().getUserID();
        }
        lstUsers.getItems().clear();
        lstUsers.getItems().addAll(DataStore.getUsers());
        for (int i = 0; i < lstUsers.getItems().size(); i++) {
            User user = lstUsers.getItems().get(i);
            if (user.getUserID() == selectedID) {
                lstUsers.getSelectionModel().select(user);
            }
        }
        showDetails();
    }

    private void showDetails() {
        User user = lstUsers.getSelectionModel().getSelectedItem();
        if (user == null) {
            lblDetails.setText("Click a user to see their details.");
            return;
        }
        lblDetails.setText("Name:      " + user.getFullName() + "\n"
                + "Username:  " + user.getUsername() + "\n"
                + "Role:      " + user.getRoleName() + "\n"
                + "Email:     " + user.getEmail() + "\n"
                + "Phone:     " + user.getPhone());
    }
}