package teamname.teamnamegui;

import java.util.ArrayList;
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
 * @purpose The two reports from Part 2/3, shown in a TextArea with String.format
 *          (the same way Dr. E's InventoryFX displays its inventory).
 *          The minimum price we used to type into the console now goes in a TextField.
 */
public class ReportsWindow {

    private Stage stage = new Stage();
    private Button btnLive = new Button("Live Auctions Report");
    private TextField txtMinPrice = new TextField("0.00");
    private Button btnForSale = new Button("Items For Sale Report");
    private TextArea txtaReport = new TextArea();

    public void show() {
        txtMinPrice.setPrefWidth(80);
        txtaReport.setEditable(false);
        Ui.useMonospace(txtaReport);

        HBox buttons = new HBox(10, btnLive, new Label("   Items whose current price is at least $"),
                txtMinPrice, btnForSale);
        buttons.setAlignment(Pos.CENTER_LEFT);
        VBox pane = new VBox(10, buttons, txtaReport);
        VBox.setVgrow(txtaReport, Priority.ALWAYS);
        pane.setPadding(new Insets(12));

        // event handling
        btnLive.setOnAction(e -> liveAuctionsReport());
        btnForSale.setOnAction(e -> itemsForSaleReport());

        liveAuctionsReport();   // show the first report right away

        stage.setTitle("EZAuction - Reports");
        stage.setScene(new Scene(pane, 900, 480));
        stage.show();
    }

    // Report 1: every auction that is still open, with its current highest bid
    private void liveAuctionsReport() {
        ArrayList<Item> openItems = DataStore.getOpenItems(0);
        txtaReport.clear();
        txtaReport.appendText("LIVE AUCTIONS REPORT\n\n");
        txtaReport.appendText(String.format("%-26s %-30s %-16s %12s %5s  %s\n",
                "Item", "Description", "Seller", "Highest Bid", "Bids", "Closes"));
        for (int i = 0; i < openItems.size(); i++) {
            Item item = openItems.get(i);
            txtaReport.appendText(String.format("%-26s %-30s %-16s %12s %5d  %s\n",
                    item.getTitle(), item.getDescription(), item.getSellerName(),
                    Ui.money(item.getCurrentPrice()), item.getBidCount(), item.getCloseDate()));
        }
        txtaReport.appendText("\n" + openItems.size() + " open auction(s).");
    }

    // Report 2: open items whose current price is at least the amount typed in
    private void itemsForSaleReport() {
        double minimumPrice = Ui.parseMoney(txtMinPrice.getText());
        if (minimumPrice < 0) {
            Ui.error("Please enter a valid non-negative price.");
            return;
        }
        txtaReport.clear();
        txtaReport.appendText("ITEMS FOR SALE (" + Ui.money(minimumPrice) + " AND UP)\n\n");
        txtaReport.appendText(String.format("%-26s %-10s %-16s %14s  %s\n",
                "Item", "Category", "Seller", "Current Price", "Closes"));
        int count = 0;
        ArrayList<Item> openItems = DataStore.getOpenItems(0);
        for (int i = 0; i < openItems.size(); i++) {
            Item item = openItems.get(i);
            if (item.getCurrentPrice() >= minimumPrice) {
                txtaReport.appendText(String.format("%-26s %-10s %-16s %14s  %s\n",
                        item.getTitle(), item.getCategoryName(), item.getSellerName(),
                        Ui.money(item.getCurrentPrice()), item.getCloseDate()));
                count++;
            }
        }
        txtaReport.appendText("\n" + count + " item(s) found.");
    }
}