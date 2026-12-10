package teamname.teamnamegui;

import java.util.ArrayList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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
 * @purpose Seller window: choose a seller by name, see their items and the bids on each,
 *          create a new item or edit the selected one. No IDs are ever shown or typed.
 */
public class SellerWindow {

    public static void show() {
        // Each window has its own Stage. Controls and layout Nodes are added to
        // a Scene and then attached to this Stage with setScene(...).
        Stage stage = new Stage();
        stage.setTitle("EZAuction - Seller");

        // choose which seller you are
        ComboBox<User> sellerBox = new ComboBox<>();
        sellerBox.setPromptText("Choose a seller");
        sellerBox.setPrefWidth(200);
        Button newSellerBtn = new Button("New Seller...");
        newSellerBtn.setOnAction(e -> UserForm.show(null, "Seller",
                saved -> Ui.selectByID(sellerBox, saved.getUserID(), User::getUserID)));

        // this seller's items
        TableView<Item> itemTable = new TableView<>();
        Ui.addColumns(itemTable,
                Ui.column("Item", Item::getTitle, 170),
                Ui.column("Category", Item::getCategoryName, 90),
                Ui.column("Starting Price", i -> Ui.money(i.getStartingPrice()), 110),
                Ui.column("Current Price", i -> Ui.money(i.getCurrentPrice()), 110),
                Ui.column("High Bidder", Item::getHighBidderName, 130),
                Ui.column("Closes", i -> i.getCloseDate() == null ? "" : i.getCloseDate().format(Ui.DATE), 90),
                Ui.column("Status", Item::getStatus, 70));
        itemTable.setPlaceholder(new Label("Choose a seller to see their items."));
        VBox.setVgrow(itemTable, Priority.ALWAYS);

        // bids on the selected item (associated records)
        TableView<Bid> bidTable = Ui.bidTable();
        itemTable.getSelectionModel().selectedItemProperty().addListener((obs, old, item) -> {
            if (item == null) {
                bidTable.getItems().clear();
            } else {
                bidTable.getItems().setAll(DataStore.getBidsForItem(item));
            }
        });

        // reloading from the database
        Runnable loadItems = () -> {
            User seller = sellerBox.getValue();
            Ui.reload(itemTable, seller == null ? new ArrayList<>() : DataStore.getItemsBySeller(seller),
                    Item::getItemID);
        };
        sellerBox.valueProperty().addListener((obs, old, seller) -> loadItems.run());

        Runnable refresh = () -> {
            Ui.reloadCombo(sellerBox, DataStore.getUsersByRole("Seller"), User::getUserID);
            loadItems.run();
        };
        refresh.run();
        // DataStore listener callbacks refresh JavaFX controls after database changes.
        // Remove the listener when the Stage closes to avoid updating a hidden window.
        DataStore.addChangeListener(refresh);                               // live updates
        stage.setOnHidden(e -> DataStore.removeChangeListener(refresh));

        // buttons
        Button newItemBtn = new Button("New Item...");
        newItemBtn.setOnAction(e -> {
            if (sellerBox.getValue() == null) {
                Ui.error("Choose a seller first.");
                return;
            }
            ItemForm.show(null, sellerBox.getValue());
        });

        Button editItemBtn = new Button("Edit Selected Item...");
        editItemBtn.setOnAction(e -> {
            Item selected = itemTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                Ui.error("Click an item in the table first.");
                return;
            }
            ItemForm.show(selected, sellerBox.getValue());
        });

        HBox top = new HBox(10, new Label("Seller:"), sellerBox, newSellerBtn);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox root = new VBox(10,
                top,
                new Label("Items for sale"), itemTable,
                new HBox(10, newItemBtn, editItemBtn),
                new Label("Bids on the selected item"), bidTable);
        root.setPadding(new Insets(12));

        stage.setScene(new Scene(root, 800, 560));
        stage.show();
    }
}