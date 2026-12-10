package teamname.teamnamegui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose Sales leads: choose a user to see the potential sellers they referred
 *          (or tick "everyone"), add a new lead, or edit the selected one.
 */
public class LeadsWindow {

    public static void show() {
        // Create a window (Stage), then build the controls and layout that make
        // up its Scene.
        Stage stage = new Stage();
        stage.setTitle("EZAuction - Potential Seller Leads");

        ComboBox<User> userBox = new ComboBox<>();
        userBox.setPromptText("Choose a user");
        userBox.setPrefWidth(200);
        CheckBox allBox = new CheckBox("Show leads from everyone");

        TableView<PotentialSeller> leadTable = new TableView<>();
        Ui.addColumns(leadTable,
                Ui.column("Name", PotentialSeller::getName, 140),
                Ui.column("Phone", PotentialSeller::getPhoneNumber, 105),
                Ui.column("Email", PotentialSeller::getEmailAddress, 170),
                Ui.column("Notes", PotentialSeller::getNotes, 260),
                Ui.column("Referred By", PotentialSeller::getReferringUserName, 120));
        leadTable.setPlaceholder(new Label("No leads to show. Choose a user, or tick \"Show leads from everyone\"."));
        VBox.setVgrow(leadTable, Priority.ALWAYS);

        Runnable loadLeads = () -> {
            if (allBox.isSelected()) {
                Ui.reload(leadTable, DataStore.getAllLeads(), PotentialSeller::getPotentialSellerID);
            } else if (userBox.getValue() != null) {
                Ui.reload(leadTable, DataStore.getLeadsForUser(userBox.getValue()),
                        PotentialSeller::getPotentialSellerID);
            } else {
                leadTable.getItems().clear();
            }
        };
        userBox.valueProperty().addListener((obs, old, user) -> loadLeads.run());
        allBox.selectedProperty().addListener((obs, old, checked) -> loadLeads.run());

        Runnable refresh = () -> {
            Ui.reloadCombo(userBox, DataStore.getUsers(), User::getUserID);
            loadLeads.run();
        };
        refresh.run();
        // Register a refresh callback for database changes and unregister it when
        // the Stage closes; otherwise the callback could remain active indefinitely.
        DataStore.addChangeListener(refresh);
        stage.setOnHidden(e -> DataStore.removeChangeListener(refresh));

        Button newBtn = new Button("New Lead...");
        newBtn.setOnAction(e -> LeadForm.show(null, userBox.getValue()));
        Button editBtn = new Button("Edit Selected Lead...");
        editBtn.setOnAction(e -> {
            PotentialSeller selected = leadTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                Ui.error("Click a lead in the table first.");
                return;
            }
            LeadForm.show(selected, null);
        });

        HBox top = new HBox(10, new Label("Referred by:"), userBox, allBox);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox root = new VBox(10, top, leadTable, new HBox(10, newBtn, editBtn));
        root.setPadding(new Insets(12));

        stage.setScene(new Scene(root, 840, 480));
        stage.show();
    }
}