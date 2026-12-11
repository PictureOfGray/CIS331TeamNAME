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
 * @purpose Logic for the Seller window
 */
public class SellerWindow {

    private Stage stage = new Stage();
    private ComboBox<User> cmboSeller = new ComboBox<>();
    private Button btnNewSeller = new Button("New Seller...");
    private Button btnRefresh = new Button("Refresh");
    private ListView<Item> lstItems = new ListView<>();
    private Button btnNewItem = new Button("New Item...");
    private Button btnEditItem = new Button("Edit Selected Item...");
    private ListView<Bid> lstBids = new ListView<>();

    public void show() {
        cmboSeller.setPromptText("Choose a seller");
        cmboSeller.setPrefWidth(200);
        lstBids.setPrefHeight(140);

        // Column titles above each list, in the same monospaced font so they line up
        Label lblItemHeader = new Label(Item.header());
        Label lblBidHeader = new Label(Bid.header());
        Ui.useMonospace(lblItemHeader);
        Ui.useMonospace(lstItems);
        Ui.useMonospace(lblBidHeader);
        Ui.useMonospace(lstBids);

        // header with all the buttons
        HBox top = new HBox(10, new Label("Seller:"), cmboSeller, btnNewSeller, btnRefresh);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox pane = new VBox(8, top,
                new Label("Your items for sale (click an auction to see its bids)"), lblItemHeader, lstItems,
                new HBox(10, btnNewItem, btnEditItem),
                new Label("Bids on the selected item"), lblBidHeader, lstBids);
        pane.setPadding(new Insets(12));

        // event handling
        cmboSeller.setOnAction(e -> loadItems());
        lstItems.setOnMouseClicked(e -> loadBids());
        btnRefresh.setOnAction(e -> loadSellers());
        btnNewSeller.setOnAction(e -> newSeller());
        btnNewItem.setOnAction(e -> newItem());
        btnEditItem.setOnAction(e -> editItem());

        loadSellers();

        stage.setTitle("EZAuction - Seller");
        stage.setScene(new Scene(pane, 800, 580));
        stage.show();
    }

    // Fills the seller drop-down from the database, keeping the same seller selected
    private void loadSellers() {
        // same selected seller is saved from sidelining
        int selectedID = 0;
        if (cmboSeller.getValue() != null) {
            selectedID = cmboSeller.getValue().getUserID();
        }

        // actual loading
        cmboSeller.setValue(null);
        cmboSeller.getItems().clear();
        cmboSeller.getItems().addAll(DataStore.getUsersByRole("Seller"));
        for (int i = 0; i < cmboSeller.getItems().size(); i++) {
            User user = cmboSeller.getItems().get(i);
            if (user.getUserID() == selectedID) {
                cmboSeller.setValue(user);
            }
        }
        loadItems();
    }

    // Shows the chosen seller's items, keeping the same item selected
    private void loadItems() {
        // selected item is still selected
        int selectedID = 0;
        if (lstItems.getSelectionModel().getSelectedItem() != null) {
            selectedID = lstItems.getSelectionModel().getSelectedItem().getItemID();
        }
        
        // actual loading
        lstItems.getItems().clear();
        User seller = cmboSeller.getValue();
        if (seller != null) {
            lstItems.getItems().addAll(DataStore.getItemsBySeller(seller));
        }
        for (int i = 0; i < lstItems.getItems().size(); i++) {
            Item item = lstItems.getItems().get(i);
            if (item.getItemID() == selectedID) {
                lstItems.getSelectionModel().select(item);
            }
        }
        loadBids();
    }

    // Shows every bid on the selected item
    private void loadBids() {
        lstBids.getItems().clear();
        Item item = lstItems.getSelectionModel().getSelectedItem();
        if (item != null) {
            lstBids.getItems().addAll(DataStore.getBidsForItem(item));
        }
    }

    // Function for adding a new seller
    private void newSeller() {
        User saved = new UserForm(null, "Seller").showAndWait();
        if (saved != null) {
            loadSellers();
            // select the seller we just created
            for (int i = 0; i < cmboSeller.getItems().size(); i++) {
                User user = cmboSeller.getItems().get(i);
                if (user.getUsername().equals(saved.getUsername())) {
                    cmboSeller.setValue(user);
                }
            }
        }
    }


    // Adds a new item
    private void newItem() {
        if (cmboSeller.getValue() == null) {
            Ui.error("Choose a seller first.");
            return;
        }
        new ItemForm(null, cmboSeller.getValue()).showAndWait();
        loadItems();   // the form has closed, so show the new item
    }

    // Edits an item
    private void editItem() {
        Item selected = lstItems.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Ui.error("Click an item in the list first.");
            return;
        }
        new ItemForm(selected, cmboSeller.getValue()).showAndWait();
        loadItems();
    }
}