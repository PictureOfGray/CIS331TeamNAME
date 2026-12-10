package teamname.teamnamegui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @disclaimer Created with AI assistance used for debugging and implementing error checking.
 * @purpose GUI for adding potential sellers. Choose a user to see the potential sellers they referred, or tick
 *          "Show leads from everyone". Add a new lead or edit the selected one.
 */
public class LeadsWindow {

    private Stage stage = new Stage();
    private ComboBox<User> cmboUser = new ComboBox<>();
    private CheckBox chkAll = new CheckBox("Show leads from everyone");
    private ListView<PotentialSeller> lstLeads = new ListView<>();
    private Button btnNew = new Button("New Lead...");
    private Button btnEdit = new Button("Edit Selected Lead...");
    private Button btnRefresh = new Button("Refresh");

    public void show() {
        cmboUser.setPromptText("Choose a user");
        cmboUser.setPrefWidth(200);
        cmboUser.getItems().addAll(DataStore.getUsers());

        Label lblHeader = new Label(PotentialSeller.header());
        Ui.useMonospace(lblHeader);
        Ui.useMonospace(lstLeads);

        // this is for the header at top of window
        HBox top = new HBox(10, new Label("Referred by:"), cmboUser, chkAll, btnRefresh);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox pane = new VBox(8, top, lblHeader, lstLeads, new HBox(10, btnNew, btnEdit));
        pane.setPadding(new Insets(12));

        // event handling
        cmboUser.setOnAction(e -> loadLeads());
        chkAll.setOnAction(e -> loadLeads());
        btnRefresh.setOnAction(e -> loadLeads());
        btnNew.setOnAction(e -> {
            new LeadForm(null, cmboUser.getValue()).showAndWait();
            loadLeads();
        });
        btnEdit.setOnAction(e -> {
            PotentialSeller selected = lstLeads.getSelectionModel().getSelectedItem();
            if (selected == null) {
                Ui.error("Click a lead in the list first.");
                return;
            }
            new LeadForm(selected, null).showAndWait();
            loadLeads();
        });

        stage.setTitle("EZAuction - Potential Seller Leads");
        stage.setScene(new Scene(pane, 950, 480));
        stage.show();
    }

    // Helper function to load all the leads
    private void loadLeads() {
        lstLeads.getItems().clear();
        if (chkAll.isSelected()) {
            lstLeads.getItems().addAll(DataStore.getAllLeads());
        } else if (cmboUser.getValue() != null) {
            lstLeads.getItems().addAll(DataStore.getLeadsForUser(cmboUser.getValue()));
        }
    }
}