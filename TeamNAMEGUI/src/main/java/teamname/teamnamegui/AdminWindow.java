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
 * @purpose Admin window
 *          See every auction and its bids, close an auction early (records the winner and the sale),
 *          and open the Users, Reports and Payment Plans windows.
 */
public class AdminWindow {

    private Stage stage = new Stage();
    private ComboBox<User> cmboAdmin = new ComboBox<>();
    private Button btnRefresh = new Button("Refresh");
    private ListView<Item> lstItems = new ListView<>();
    private ListView<Bid> lstBids = new ListView<>();
    private Button btnClose = new Button("Close Selected Auction Early");
    private Button btnUsers = new Button("Users...");
    private Button btnReports = new Button("Reports...");
    private Button btnPlans = new Button("Payment Plans...");

    public void show() {
        cmboAdmin.setPrefWidth(200);
        cmboAdmin.getItems().addAll(DataStore.getUsersByRole("Admin"));
        if (!cmboAdmin.getItems().isEmpty()) {
            cmboAdmin.setValue(cmboAdmin.getItems().get(0));
        }
        lstBids.setPrefHeight(130);

        Label lblItemHeader = new Label(Item.header());
        Label lblBidHeader = new Label(Bid.header());
        Ui.useMonospace(lblItemHeader);
        Ui.useMonospace(lstItems);
        Ui.useMonospace(lblBidHeader);
        Ui.useMonospace(lstBids);

        // all the buttons at the top of the page
        HBox top = new HBox(10, new Label("Acting admin:"), cmboAdmin, btnUsers, btnReports, btnPlans, btnRefresh);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox pane = new VBox(8, top,
                new Label("All auctions (click one to see its bids)"), lblItemHeader, lstItems, btnClose,
                new Label("Bids on the selected auction"), lblBidHeader, lstBids);
        pane.setPadding(new Insets(12));

        // event handling
        lstItems.setOnMouseClicked(e -> loadBids());
        btnRefresh.setOnAction(e -> loadItems());
        btnClose.setOnAction(e -> closeAuction());
        btnUsers.setOnAction(e -> new UsersWindow().show());
        btnReports.setOnAction(e -> new ReportsWindow().show());
        btnPlans.setOnAction(e -> new PaymentPlanWindow(null).show());

        loadItems();

        stage.setTitle("EZAuction - Admin");
        stage.setScene(new Scene(pane, 820, 580));
        stage.show();
    }

    // Loads every open and closed auction
    private void loadItems() {
        int selectedID = 0;
        // this keeps the selected auction still selected
        if (lstItems.getSelectionModel().getSelectedItem() != null) {
            selectedID = lstItems.getSelectionModel().getSelectedItem().getItemID();
        }

        // load all the items
        lstItems.getItems().clear();
        lstItems.getItems().addAll(DataStore.getAllItems());
        for (int i = 0; i < lstItems.getItems().size(); i++) {
            Item item = lstItems.getItems().get(i);
            if (item.getItemID() == selectedID) {
                lstItems.getSelectionModel().select(item);
            }
        }
        loadBids();
    }

    // Load all the bids
    private void loadBids() {
        lstBids.getItems().clear();
        Item item = lstItems.getSelectionModel().getSelectedItem();
        if (item != null) {
            lstBids.getItems().addAll(DataStore.getBidsForItem(item));
        }
    }

    // Admin can close a bid, then announces the winner,
    // and offers to set up the winner's payment plan
    private void closeAuction() {
        Item item = lstItems.getSelectionModel().getSelectedItem();
        // error checking
        if (item == null) {
            Ui.error("Click the auction you want to close.");
            return;
        }
        if (!item.isOpen()) {
            Ui.error("That auction is already closed.");
            return;
        }

        // closing a bid
        if (!Ui.confirm("Close the auction for \"" + item.getTitle() + "\" now? Bidding will end.")) {
            return;
        }

        Bid winner = DataStore.closeItem(item, cmboAdmin.getValue());
        loadItems();

        if (winner == null) {
            Ui.info("Auction closed. Nobody bid, so there is no winner.");
            return;
        }
        // payment plan stuff
        boolean setUpPlan = Ui.confirm("Auction closed!\n\nWINNER: " + winner.getBuyerName()
                + " won \"" + item.getTitle() + "\" for " + Ui.money(winner.getAmount())
                + ".\n\nSet up a payment plan for " + winner.getBuyerName() + " now?");
        if (setUpPlan) {
            new PaymentPlanWindow(DataStore.getUser(winner.getBuyerID())).show();
        }
    }
}