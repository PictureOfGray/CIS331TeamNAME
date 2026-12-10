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
 * @disclaimer AI-ASSISTED (Claude): drafted with AI help; the team reviewed it, simplified it to our class level, tested it, and adapted it.
 * @purpose Buyer window (replaces Part 3's buyer menu).
 *          Click a category to see its open auctions, click an auction to see every bid
 *          (bidders by name), and place a bid. Also opens this buyer's payment plans.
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

        // ----- layout: buyer on top, categories on the left, auctions + bids in the center -----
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

        // ----- event handling -----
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

    private void refresh() {
        loadBuyers();
        loadCategories();
        loadItems();
    }

    // Fills the buyer drop-down, keeping the same buyer selected
    private void loadBuyers() {
        int selectedID = 0;
        if (cmboBuyer.getValue() != null) {
            selectedID = cmboBuyer.getValue().getUserID();
        }
        cmboBuyer.setValue(null);
        cmboBuyer.getItems().clear();
        cmboBuyer.getItems().addAll(DataStore.getUsersByRole("Buyer"));
        for (User user : cmboBuyer.getItems()) {
            if (user.getUserID() == selectedID) {
                cmboBuyer.setValue(user);
            }
        }
    }

    // "All categories" first (ID 0), then every category from the database
    private void loadCategories() {
        int selectedID = 0;
        if (lstCategories.getSelectionModel().getSelectedItem() != null) {
            selectedID = lstCategories.getSelectionModel().getSelectedItem().getCategoryID();
        }
        lstCategories.getItems().clear();
        lstCategories.getItems().add(new Category(0, "All categories", ""));
        lstCategories.getItems().addAll(DataStore.getCategories());
        for (Category category : lstCategories.getItems()) {
            if (category.getCategoryID() == selectedID) {
                lstCategories.getSelectionModel().select(category);
            }
        }
    }

    // Open auctions in the selected category, keeping the same auction selected
    private void loadItems() {
        int categoryID = 0;
        if (lstCategories.getSelectionModel().getSelectedItem() != null) {
            categoryID = lstCategories.getSelectionModel().getSelectedItem().getCategoryID();
        }
        int selectedID = 0;
        if (lstItems.getSelectionModel().getSelectedItem() != null) {
            selectedID = lstItems.getSelectionModel().getSelectedItem().getItemID();
        }
        lstItems.getItems().clear();
        lstItems.getItems().addAll(DataStore.getOpenItems(categoryID));
        for (Item item : lstItems.getItems()) {
            if (item.getItemID() == selectedID) {
                lstItems.getSelectionModel().select(item);
            }
        }
        loadBids();
    }

    // Shows the selected auction's details and every bid on it, bidders by name
    private void loadBids() {
        lstBids.getItems().clear();
        lblDetails.setText("");
        Item item = lstItems.getSelectionModel().getSelectedItem();
        if (item != null) {
            lblDetails.setText(item.getTitle() + ": " + item.getDescription()
                    + "    (Seller: " + item.getSellerName() + ")");
            lstBids.getItems().addAll(DataStore.getBidsForItem(item));
        }
    }

    private void placeBid() {
        User buyer = cmboBuyer.getValue();
        Item item = lstItems.getSelectionModel().getSelectedItem();
        double amount = Ui.parseMoney(txtBid.getText());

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

    private void newBuyer() {
        User saved = new UserForm(null, "Buyer").showAndWait();
        if (saved != null) {
            loadBuyers();
            for (User user : cmboBuyer.getItems()) {
                if (user.getUsername().equals(saved.getUsername())) {
                    cmboBuyer.setValue(user);
                }
            }
        }
    }
}