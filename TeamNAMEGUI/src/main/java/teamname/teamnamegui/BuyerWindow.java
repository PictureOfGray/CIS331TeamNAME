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
 * @purpose Buyer window & functions.
 *          Click a category to see its open auctions, click an auction to see every bid
 *          and place a bid. Also opens this buyer's payment plans.
 */
public class BuyerWindow {

    private Stage stage = new Stage();
    private ComboBox<User> cmboBuyer = new ComboBox<>();
    private Button btnNewBuyer = new Button("New Buyer...");
    private Button btnPlans = new Button("My Payment Plans...");
    private Button btnRefresh = new Button("Refresh");
    private ListView<Category> lstCategories = new ListView<>();
    private ListView<Item> lstItems = new ListView<>();
    private Label lblDetails = new Label();
    private ListView<Bid> lstBids = new ListView<>();
    private TextField txtBid = new TextField();
    private Button btnBid = new Button("Place Bid");

    public void show() {
        // header stuff at the top of the window
        cmboBuyer.setPromptText("Choose a buyer");
        cmboBuyer.setPrefWidth(200);
        lstCategories.setPrefWidth(150);
        lstBids.setPrefHeight(130);
        lblDetails.setWrapText(true);
        txtBid.setPromptText("e.g. 25.00");
        txtBid.setPrefWidth(100);

        Label lblItemHeader = new Label(Item.header());
        Label lblBidHeader = new Label(Bid.header());
        Ui.useMonospace(lblItemHeader);
        Ui.useMonospace(lstItems);
        Ui.useMonospace(lblBidHeader);
        Ui.useMonospace(lstBids);

        // layout: buyer on top, item categories on the left, auctions + bids in the center
        HBox top = new HBox(10, new Label("Buyer:"), cmboBuyer, btnNewBuyer, btnPlans, btnRefresh);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 10, 0));

        VBox left = new VBox(6, new Label("Categories"), lstCategories);
        left.setPadding(new Insets(0, 10, 0, 0));

        HBox bidRow = new HBox(8, new Label("Your bid: $"), txtBid, btnBid);
        bidRow.setAlignment(Pos.CENTER_LEFT);
        VBox center = new VBox(6, new Label("Open auctions (click one to see its bids)"), lblItemHeader,
                lstItems, lblDetails, new Label("Bids on the selected auction"), lblBidHeader, lstBids, bidRow);

        BorderPane pane = new BorderPane();
        pane.setTop(top);
        pane.setLeft(left);
        pane.setCenter(center);
        pane.setPadding(new Insets(12));

        // event handling
        lstCategories.setOnMouseClicked(e -> loadItems());
        lstItems.setOnMouseClicked(e -> loadBids());
        btnBid.setOnAction(e -> placeBid());
        btnNewBuyer.setOnAction(e -> newBuyer());
        btnPlans.setOnAction(e -> new PaymentPlanWindow(cmboBuyer.getValue()).show());
        btnRefresh.setOnAction(e -> refresh());

        loadBuyers();
        loadCategories();
        loadItems();

        stage.setTitle("EZAuction - Buyer");
        stage.setScene(new Scene(pane, 1000, 600));
        stage.show();
    }

    // Helper function. Reloads all the data in the window
    private void refresh() {
        loadBuyers();
        loadCategories();
        loadItems();
    }

    // Fills the buyer drop-down, keeping the same buyer selected
    private void loadBuyers() {
        // keeps the same buyer selected before the load
        int selectedID = 0;
        if (cmboBuyer.getValue() != null) {
            selectedID = cmboBuyer.getValue().getUserID();
        }

        // actual loading
        cmboBuyer.setValue(null);
        cmboBuyer.getItems().clear();
        cmboBuyer.getItems().addAll(DataStore.getUsersByRole("Buyer"));
        for (int i = 0; i < cmboBuyer.getItems().size(); i++) {
            User user = cmboBuyer.getItems().get(i);
            if (user.getUserID() == selectedID) {
                cmboBuyer.setValue(user);
            }
        }
    }

    // Loads all categories.
    private void loadCategories() {
        // this is the "all categories" category
        int selectedID = 0;
        if (lstCategories.getSelectionModel().getSelectedItem() != null) {
            selectedID = lstCategories.getSelectionModel().getSelectedItem().getCategoryID();
        }

        // this is the rest of the categories
        lstCategories.getItems().clear();
        lstCategories.getItems().add(new Category(0, "All categories", ""));
        lstCategories.getItems().addAll(DataStore.getCategories());
        for (int i = 0; i < lstCategories.getItems().size(); i++) {
            Category category = lstCategories.getItems().get(i);
            if (category.getCategoryID() == selectedID) {
                lstCategories.getSelectionModel().select(category);
            }
        }
    }

    // Open auctions in the selected category, keeping the same auction selected
    private void loadItems() {
        // all categories
        int categoryID = 0;
        if (lstCategories.getSelectionModel().getSelectedItem() != null) {
            categoryID = lstCategories.getSelectionModel().getSelectedItem().getCategoryID();
        }

        // same item selected as pre-load
        int selectedID = 0;
        if (lstItems.getSelectionModel().getSelectedItem() != null) {
            selectedID = lstItems.getSelectionModel().getSelectedItem().getItemID();
        }

        // actual loading
        lstItems.getItems().clear();
        lstItems.getItems().addAll(DataStore.getOpenItems(categoryID));
        for (int i = 0; i < lstItems.getItems().size(); i++) {
            Item item = lstItems.getItems().get(i);
            if (item.getItemID() == selectedID) {
                lstItems.getSelectionModel().select(item);
            }
        }
        loadBids();
    }

    // Shows the selected auction's details and every bid on it
    private void loadBids() {
        lstBids.getItems().clear();
        lblDetails.setText("");
        Item item = lstItems.getSelectionModel().getSelectedItem();
        if (item != null) {
            lblDetails.setText("Item Info: " + item.getTitle() + ": " + item.getDescription()
                    + "    (Seller: " + item.getSellerName() + ")");
            lstBids.getItems().addAll(DataStore.getBidsForItem(item));
        }
    }

    // Logic for placing a bid on an auction
    private void placeBid() {
        User buyer = cmboBuyer.getValue();
        Item item = lstItems.getSelectionModel().getSelectedItem();
        double amount = Ui.parseMoney(txtBid.getText());

        // error checking
        if (buyer == null) {
            Ui.error("Choose which buyer you are at the top first.");
            return;
        }
        if (item == null) {
            Ui.error("Click the auction you want to bid on.");
            return;
        }
        if (amount <= 0) {
            Ui.error("Your bid must be a number greater than 0.");
            return;
        }

        // bid placement logic, which writes to database
        String problem = DataStore.placeBid(item, buyer, amount);
        if (problem.isEmpty()) {
            txtBid.clear();
            Ui.info("Bid placed! " + buyer.getFullName() + " is now the high bidder on \""
                    + item.getTitle() + "\" at " + Ui.money(amount) + ".");
        } else {
            Ui.error(problem);
        }
        loadItems();   // show the new price and the new bid
    }

    // Logic for making a new buyer
    private void newBuyer() {
        User saved = new UserForm(null, "Buyer").showAndWait();
        if (saved != null) {
            // reloads list of buyers
            loadBuyers();
            for (int i = 0; i < cmboBuyer.getItems().size(); i++) {
                User user = cmboBuyer.getItems().get(i);
                if (user.getUsername().equals(saved.getUsername())) {
                    cmboBuyer.setValue(user);
                }
            }
        }
    }
}