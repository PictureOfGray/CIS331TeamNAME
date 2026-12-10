package teamname.teamnamegui;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose Buyer Window logic. click a category to see its open auctions, click an auction to see
 *          its bidders (by name), and place a bid. Also opens the buyer's payment plans.
 */
public class BuyerWindow {

    private static final Category ALL = new Category(0, "All categories", "");

    public static void show() {
        // A Stage owns one window and Scene. Closing this Stage hides this window
        // but does not automatically close any other application windows.
        Stage stage = new Stage();
        stage.setTitle("EZAuction - Buyer");

        // Box and buttons for choosing which buyer you are
        ComboBox<User> buyerBox = new ComboBox<>();
        buyerBox.setPromptText("Choose a buyer");
        buyerBox.setPrefWidth(200);
        Button newBuyerBtn = new Button("New Buyer...");
        newBuyerBtn.setOnAction(e -> UserForm.show(null, "Buyer",
                saved -> Ui.selectByID(buyerBox, saved.getUserID(), User::getUserID)));
        Button plansBtn = new Button("My Payment Plans...");
        plansBtn.setOnAction(e -> PaymentPlanWindow.show(buyerBox.getValue()));

        // Item categories are displayed on the left
        ListView<Category> categoryList = new ListView<>();
        categoryList.setPrefWidth(160);

        // Displays all open auctions in the chosen category
        TableView<Item> itemTable = new TableView<>();
        Ui.addColumns(itemTable,
                Ui.column("Item", Item::getTitle, 160),
                Ui.column("Category", Item::getCategoryName, 85),
                Ui.column("Seller", Item::getSellerName, 120),
                Ui.column("Current Price", i -> Ui.money(i.getCurrentPrice()), 108),
                Ui.column("High Bidder", Item::getHighBidderName, 120),
                Ui.column("Bids", i -> String.valueOf(i.getBidCount()), 45),
                Ui.column("Closes", i -> i.getCloseDate() == null ? "" : i.getCloseDate().format(Ui.DATE), 85));
        itemTable.setPlaceholder(new Label("No open auctions in this category."));
        VBox.setVgrow(itemTable, Priority.ALWAYS);

        Label descLabel = new Label();
        descLabel.setWrapText(true);
        TableView<Bid> bidTable = Ui.bidTable();

        // Selection and value properties are observable. Listeners react to
        // changes immediately and update associated JavaFX controls.
        itemTable.getSelectionModel().selectedItemProperty().addListener((obs, old, item) -> {
            if (item == null) {
                descLabel.setText("");
                bidTable.getItems().clear();
            } else {
                descLabel.setText(item.getTitle() + ": " + item.getDescription());
                bidTable.getItems().setAll(DataStore.getBidsForItem(item));
            }
        });

        Runnable loadItems = () -> Ui.reload(itemTable,
                DataStore.getOpenItems(categoryList.getSelectionModel().getSelectedItem()), Item::getItemID);
        categoryList.getSelectionModel().selectedItemProperty().addListener((obs, old, cat) -> loadItems.run());

        // function for refreshing the display
        Runnable refresh = () -> {
            Ui.reloadCombo(buyerBox, DataStore.getUsersByRole("Buyer"), User::getUserID);
            Category selectedCat = categoryList.getSelectionModel().getSelectedItem();
            List<Category> cats = new ArrayList<>();
            cats.add(ALL);
            cats.addAll(DataStore.getCategories());
            categoryList.getItems().setAll(cats);
            if (selectedCat == null) {
                categoryList.getSelectionModel().select(ALL);
            } else {
                for (Category c : cats) {
                    if (c.getCategoryID() == selectedCat.getCategoryID()) {
                        categoryList.getSelectionModel().select(c);
                    }
                }
            }
            loadItems.run();
        };
        refresh.run();
        DataStore.addChangeListener(refresh);
        stage.setOnHidden(e -> DataStore.removeChangeListener(refresh));

        // Logic to place a bid
        TextField bidField = new TextField();
        bidField.setPromptText("e.g. 25.00");
        bidField.setPrefWidth(100);

        Button bidBtn = new Button("Place Bid");
        bidBtn.setDefaultButton(true);
        bidBtn.setOnAction(e -> {
            User buyer = buyerBox.getValue();
            Item item = itemTable.getSelectionModel().getSelectedItem();
            Double amount = Ui.parseMoney(bidField.getText());
            // error checking
            if (buyer == null) {
                Ui.error("Choose which buyer you are at the top first.");
                return;
            }
            if (item == null) {
                Ui.error("Click the auction you want to bid on.");
                return;
            }
            if (amount == null || amount <= 0) {
                Ui.error("Your bid must be a number greater than 0.");
                return;
            }

            // places bid
            String problem = DataStore.placeBid(item, buyer, amount);
            if (problem != null) {
                Ui.error(problem);
            } else {
                bidField.clear();
                Ui.info("Bid placed! " + buyer.getFullName() + " is now the high bidder on \""
                        + item.getTitle() + "\" at " + Ui.money(amount) + ".");
            }
        });

        // layout for view
        HBox top = new HBox(10, new Label("Buyer:"), buyerBox, newBuyerBtn, plansBtn);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 10, 0));

        VBox left = new VBox(6, new Label("Categories"), categoryList);
        VBox.setVgrow(categoryList, Priority.ALWAYS);
        left.setPadding(new Insets(0, 10, 0, 0));

        HBox bidBox = new HBox(8, new Label("Your bid: $"), bidField, bidBtn);
        bidBox.setAlignment(Pos.CENTER_LEFT);
        VBox center = new VBox(8, new Label("Open auctions"), itemTable, descLabel,
                new Label("Bids on the selected auction"), bidTable, bidBox);


        // BorderPane has five regions: top, left, center, right, and bottom.
        // HBox/VBox nodes placed inside those regions arrange child Nodes in rows/columns.
        BorderPane root = new BorderPane();
        root.setTop(top);
        root.setLeft(left);
        root.setCenter(center);
        root.setPadding(new Insets(12));

        stage.setScene(new Scene(root, 960, 600));
        stage.show();
    }
}