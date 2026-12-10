package teamname.teamnamegui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler
 *          Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose Admin window, one tab for each of these jobs:
 *          Close an auction early,
 *          Create/edit Users
 *          Generate Reports as seen in previous prototypes.
 */
public class AdminWindow {

    public static void show() {
        // Stage represents this window. A separate Stage can be displayed while
        // the rest of the application remains open.
        Stage stage = new Stage();
        stage.setTitle("EZAuction - Admin");

        // AUCTIONS TAB
        // ComboBox is an editable-choice control whose getValue() is the selected object.
        ComboBox<User> adminBox = new ComboBox<>();
        adminBox.setPromptText("(no admin chosen)");
        adminBox.setPrefWidth(200);

        TableView<Item> itemTable = new TableView<>();
        Ui.addColumns(itemTable,
                Ui.column("Item", Item::getTitle, 160),
                Ui.column("Category", Item::getCategoryName, 85),
                Ui.column("Seller", Item::getSellerName, 115),
                Ui.column("Current Price", i -> Ui.money(i.getCurrentPrice()), 108),
                Ui.column("High Bidder", Item::getHighBidderName, 115),
                Ui.column("Bids", i -> String.valueOf(i.getBidCount()), 45),
                Ui.column("Closes", i -> i.getCloseDate() == null ? "" : i.getCloseDate().format(Ui.DATE), 85),
                Ui.column("Status", Item::getStatus, 65));
        VBox.setVgrow(itemTable, Priority.ALWAYS);

        TableView<Bid> bidTable = Ui.bidTable();
        // JavaFX property listeners run when a table's selected row changes.
        // The selectedItemProperty observable keeps the bid table in sync.
        itemTable.getSelectionModel().selectedItemProperty().addListener((obs, old, item) -> {
            if (item == null) {
                bidTable.getItems().clear();
            } else {
                bidTable.getItems().setAll(DataStore.getBidsForItem(item));
            }
        });

        Button closeBtn = new Button("Close Selected Auction Early");
        closeBtn.setOnAction(e -> {
            Item item = itemTable.getSelectionModel().getSelectedItem();
            // edge cases
            if (item == null) {
                Ui.error("Click the auction you want to close.");
                return;
            }
            if (!item.isOpen()) {
                Ui.error("That auction is already closed.");
                return;
            }

            if (!Ui.confirm("Close the auction for \"" + item.getTitle() + "\" now? Bidding will end.")) {
                return;
            }
            Bid winner = DataStore.closeItem(item, adminBox.getValue());
            if (winner == null) {
                Ui.info("Auction closed. No bids, so no winner.");
                return;
            }
            // Offer to set up the bid winner's payment plan right away (like Part 3 did)
            if (Ui.confirm("Auction closed!\n\nWINNER: " + winner.getBuyerName() + " " + item.getTitle()
                    + " for " + Ui.money(winner.getAmount()) + ".\n\nSet up a payment plan for "
                    + winner.getBuyerName() + " now?")) {
                PaymentPlanWindow.show(DataStore.getUser(winner.getBuyerID()));
            }
        });

        Button plansBtn = new Button("Payment Plans");
        plansBtn.setOnAction(e -> PaymentPlanWindow.show(null));

        HBox adminRow = new HBox(10, new Label("Acting admin:"), adminBox);
        adminRow.setAlignment(Pos.CENTER_LEFT);
        VBox auctionsPane = new VBox(8, adminRow, new Label("All auctions"), itemTable,
                new HBox(10, closeBtn, plansBtn), new Label("Bids on the selected auction"), bidTable);
        auctionsPane.setPadding(new Insets(10));

        // USERS TAB
        // set up the table of users
        TableView<User> userTable = new TableView<>();
        Ui.addColumns(userTable,
                Ui.column("Name", User::getFullName, 160),
                Ui.column("Username", User::getUsername, 110),
                Ui.column("Role", User::getRoleName, 70),
                Ui.column("Email", User::getEmail, 190),
                Ui.column("Phone", User::getPhone, 100));
        VBox.setVgrow(userTable, Priority.ALWAYS);

        Button newUserBtn = new Button("New User...");
        newUserBtn.setOnAction(e -> UserForm.show(null, "Buyer", null));

        Button editUserBtn = new Button("Edit Selected User...");
        editUserBtn.setOnAction(e -> {
            User selected = userTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                Ui.error("Click a user in the table first.");
                return;
            }
            UserForm.show(selected, selected.getRoleName(), null);
        });

        VBox usersPane = new VBox(8, userTable, new HBox(10, newUserBtn, editUserBtn));
        usersPane.setPadding(new Insets(10));


        // REPORTS
        // REPORT 1: CURRENT LIVE AUCTIONS
        TableView<Item> liveTable = new TableView<>();
        Ui.addColumns(liveTable,
                Ui.column("Item", Item::getTitle, 160),
                Ui.column("Description", Item::getDescription, 220),
                Ui.column("Seller", Item::getSellerName, 115),
                Ui.column("Current Highest Bid", i -> Ui.money(i.getCurrentPrice()), 125),
                Ui.column("High Bidder", Item::getHighBidderName, 115),
                Ui.column("Closes", i -> i.getCloseDate() == null ? "" : i.getCloseDate().format(Ui.DATE), 85));
        VBox.setVgrow(liveTable, Priority.ALWAYS);

        VBox livePane = new VBox(8, new Label("Every auction that is still open"), liveTable);
        livePane.setPadding(new Insets(10));

        //  REPORT 2: ITEMS FOR SALE AT OR ABOVE CHOSEN PRICE
        TextField minPriceField = new TextField("0.00");
        minPriceField.setPrefWidth(90);
        Button runBtn = new Button("Run Report");

        // table of all the items that meet price criteria
        TableView<Item> priceTable = new TableView<>();
        Ui.addColumns(priceTable,
                Ui.column("Item", Item::getTitle, 180),
                Ui.column("Category", Item::getCategoryName, 100),
                Ui.column("Seller", Item::getSellerName, 130),
                Ui.column("Current Price", i -> Ui.money(i.getCurrentPrice()), 110),
                Ui.column("Closes", i -> i.getCloseDate() == null ? "" : i.getCloseDate().format(Ui.DATE), 90));
        priceTable.setPlaceholder(new Label("No open items at or above that price."));
        VBox.setVgrow(priceTable, Priority.ALWAYS);
        
        // small function that actually runs the report
        Runnable runPriceReport = () -> {
            Double min = Ui.parseMoney(minPriceField.getText());
            if (min == null || min < 0) {
                Ui.error("Please enter a price of 0 or more.");
                return;
            }
            Ui.reload(priceTable, DataStore.getOpenItemsAtLeast(min), Item::getItemID);
        };
        runBtn.setOnAction(e -> runPriceReport.run());
        minPriceField.setOnAction(e -> runPriceReport.run()); // pressing Enter also runs it
        
        HBox filterRow = new HBox(8, new Label("Show open items whose current price is at least $"),
                minPriceField, runBtn);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        
        VBox pricePane = new VBox(8, filterRow, priceTable);
        pricePane.setPadding(new Insets(10));

        //  LIVE REFRESH OF EVERY TAB
        Runnable refresh = () -> {
            // Ui.reload... replaces ObservableList values while preserving matching
            // database records and the user's current selection when possible.
            Ui.reloadCombo(adminBox, DataStore.getUsersByRole("Admin"), User::getUserID);
            Ui.reload(itemTable, DataStore.getAllItems(), Item::getItemID);
            Ui.reload(userTable, DataStore.getUsers(), User::getUserID);
            Ui.reload(liveTable, DataStore.getOpenItems(null), Item::getItemID);
            Double min = Ui.parseMoney(minPriceField.getText());
            Ui.reload(priceTable, DataStore.getOpenItemsAtLeast(min == null ? 0 : min), Item::getItemID);
            // refresh the bids of the selected auction too
            Item selected = itemTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                bidTable.getItems().setAll(DataStore.getBidsForItem(selected));
            }
        };
        refresh.run();

        if (!adminBox.getItems().isEmpty()) {
            adminBox.setValue(adminBox.getItems().get(0));
        }
        
        DataStore.addChangeListener(refresh);
        stage.setOnHidden(e -> DataStore.removeChangeListener(refresh));

        // Displays the tabs
        TabPane tabs = new TabPane(
                new Tab("Auctions", auctionsPane),
                new Tab("Users", usersPane),
                new Tab("Report: Live Auctions", livePane),
                new Tab("Report: Items For Sale", pricePane));
        // TabPane is a container of Tab Nodes. UNAVAILABLE prevents users from
        // closing tabs that the window requires.
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        stage.setScene(new Scene(tabs, 900, 620));
        stage.show();
    }
}