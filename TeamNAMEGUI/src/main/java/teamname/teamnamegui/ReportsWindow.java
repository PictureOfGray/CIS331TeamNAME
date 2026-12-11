package teamname.teamnamegui;

import java.util.ArrayList;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler
 *          Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @disclaimer Created with AI assistance used for debugging and implementing
 *             error checking.
 * @purpose Admin reports for live auctions, items for sale, and a live price
 *          histogram.
 */
public class ReportsWindow {

    // The histogram groups each open item's current price into one of these ranges.
    private static final String[] PRICE_BINS = {
            "$0-$5", ">$5-$10", ">$10-$20", ">$20-$50", ">$50-$100", ">$100"
    };

    // JavaFX controls used by the three admin reports.
    private final Stage stage = new Stage();
    private final TextField txtMinPrice = new TextField("0.00");
    private final TextArea txtLiveReport = createReportArea();
    private final TextArea txtForSaleReport = createReportArea();
    private final CategoryAxis priceAxis = new CategoryAxis(FXCollections.observableArrayList(PRICE_BINS));
    private final NumberAxis quantityAxis = new NumberAxis();
    private final XYChart.Series<String, Number> priceSeries = new XYChart.Series<>();
    private final BarChart<String, Number> priceChart = new BarChart<>(priceAxis, quantityAxis);
    private final Tab liveTab = new Tab("Live auctions");
    private final Tab forSaleTab = new Tab("Items for sale");
    private final Tab histogramTab = new Tab("Price histogram");
    // Re-query prices periodically so the chart reflects newly placed bids.
    private final Timeline chartRefresh = new Timeline(
            new KeyFrame(Duration.seconds(3), e -> refreshPriceChart()));

    public void show() {
        // Build each report tab and refresh its contents when the tab is selected.
        liveTab.setClosable(false);
        forSaleTab.setClosable(false);
        histogramTab.setClosable(false);
        liveTab.setContent(createLiveReportPane());
        forSaleTab.setContent(createForSaleReportPane());
        histogramTab.setContent(createHistogramPane());

        TabPane tabs = new TabPane(liveTab, forSaleTab, histogramTab);
        tabs.getSelectionModel().selectedItemProperty().addListener((observable, oldTab, newTab) -> {
            if (newTab == liveTab) {
                liveAuctionsReport();
            } else if (newTab == forSaleTab) {
                itemsForSaleReport();
            } else if (newTab == histogramTab) {
                refreshPriceChart();
            }
        });

        liveAuctionsReport();
        stage.setTitle("EZAuction - Reports");
        stage.setScene(new Scene(tabs, 900, 520));
        // Stop the timer when this window closes so it does not keep refreshing.
        stage.setOnHidden(e -> chartRefresh.stop());
        stage.show();
        chartRefresh.setCycleCount(Timeline.INDEFINITE);
        chartRefresh.play();
    }

    // Shared setup for the read-only text areas used by the reports.
    private static TextArea createReportArea() {
        TextArea report = new TextArea();
        report.setEditable(false);
        Ui.useMonospace(report);
        return report;
    }

    // Adds a refresh button and report area for the grouped live-auctions report.
    private VBox createLiveReportPane() {
        Button btnRefresh = new Button("Refresh");
        btnRefresh.setOnAction(e -> liveAuctionsReport());
        VBox pane = new VBox(10, btnRefresh, txtLiveReport);
        pane.setPadding(new Insets(12));
        VBox.setVgrow(txtLiveReport, Priority.ALWAYS);
        return pane;
    }

    // Adds the minimum-price input for the ungrouped items-for-sale report.
    private VBox createForSaleReportPane() {
        txtMinPrice.setPrefWidth(90);
        Button btnRefresh = new Button("Run report");
        btnRefresh.setOnAction(e -> itemsForSaleReport());
        HBox filters = new HBox(10,
                new Label("Minimum current price: $"), txtMinPrice, btnRefresh);
        filters.setAlignment(Pos.CENTER_LEFT);
        VBox pane = new VBox(10, filters, txtForSaleReport);
        pane.setPadding(new Insets(12));
        VBox.setVgrow(txtForSaleReport, Priority.ALWAYS);
        return pane;
    }

    // Configures a JavaFX bar chart with price ranges on the x-axis and item counts on the y-axis.
    private VBox createHistogramPane() {
        priceChart.setTitle("Open items by current price");
        priceChart.setLegendVisible(false);
        priceChart.setAnimated(false);
        priceChart.setCategoryGap(18);
        priceChart.setBarGap(2);
        priceAxis.setLabel("Current price range");
        priceAxis.setGapStartAndEnd(false);
        quantityAxis.setLabel("Number of items");
        quantityAxis.setLowerBound(0);
        quantityAxis.setMinorTickVisible(false);
        priceSeries.setName("Open items");
        priceChart.getData().add(priceSeries);

        Button btnRefresh = new Button("Refresh chart");
        btnRefresh.setOnAction(e -> refreshPriceChart());
        Label lblUpdates = new Label("Automatically refreshes every 3 seconds.");
        HBox controls = new HBox(12, btnRefresh, lblUpdates);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox pane = new VBox(10, controls, priceChart);
        pane.setPadding(new Insets(12));
        VBox.setVgrow(priceChart, Priority.ALWAYS);
        return pane;
    }

    // Each Item row represents one auction in this application's data model.
    // Display each open auction separately, with its item and current price details.
    private void liveAuctionsReport() {
        ArrayList<Item> openItems = DataStore.getOpenItems(0);
        txtLiveReport.clear();
        txtLiveReport.appendText("LIVE AUCTIONS AND ITEMS FOR SALE\n\n");
        if (openItems.isEmpty()) {
            txtLiveReport.appendText("No live auctions.");
        }
        for (Item item : openItems) {
            txtLiveReport.appendText("Auction #" + item.getItemID() + ": " + item.getTitle() + "\n");
            txtLiveReport.appendText(String.format("  %-26s %-10s %-16s %12s %5s  %s\n",
                    "Item", "Category", "Seller", "Current Price", "Bids", "Closes"));
            txtLiveReport.appendText(String.format("  %-26s %-10s %-16s %12s %5d  %s\n\n",
                    item.getTitle(), item.getCategoryName(), item.getSellerName(),
                    Ui.money(item.getCurrentPrice()), item.getBidCount(), item.getCloseDate()));
        }
        txtLiveReport.appendText(openItems.size() + " live auction(s).");
    }

    // Shows open items whose current price is at least the minimum entered.
    private void itemsForSaleReport() {
        double minimumPrice = Ui.parseMoney(txtMinPrice.getText());
        if (minimumPrice < 0) {
            Ui.error("Please enter a valid non-negative price.");
            return;
        }
        txtForSaleReport.clear();
        txtForSaleReport.appendText("ITEMS FOR SALE (" + Ui.money(minimumPrice) + " AND UP)\n\n");
        txtForSaleReport.appendText(String.format("%-26s %-10s %-16s %14s  %s\n",
                "Item", "Category", "Seller", "Current Price", "Closes"));
        int count = 0;
        // Read all open items, then filter by current price without grouping by auction.
        ArrayList<Item> openItems = DataStore.getOpenItems(0);
        for (Item item : openItems) {
            if (item.getCurrentPrice() >= minimumPrice) {
                txtForSaleReport.appendText(String.format("%-26s %-10s %-16s %14s  %s\n",
                        item.getTitle(), item.getCategoryName(), item.getSellerName(),
                        Ui.money(item.getCurrentPrice()), item.getCloseDate()));
                count++;
            }
        }
        txtForSaleReport.appendText("\n" + count + " item(s) found.");
    }

    // Count open items in each price range, then replace the chart's data with the new totals.
    private void refreshPriceChart() {
        int[] itemCounts = new int[PRICE_BINS.length];
        ArrayList<Item> openItems = DataStore.getOpenItems(0);
        for (Item item : openItems) {
            double price = item.getCurrentPrice();
            // Use ascending upper bounds so each item is counted in exactly one bin.
            if (price <= 5) {
                itemCounts[0]++;
            } else if (price <= 10) {
                itemCounts[1]++;
            } else if (price <= 20) {
                itemCounts[2]++;
            } else if (price <= 50) {
                itemCounts[3]++;
            } else if (price <= 100) {
                itemCounts[4]++;
            } else {
                itemCounts[5]++;
            }
        }

        // Rebuild the series so the chart displays the latest count for every range.
        priceSeries.getData().clear();
        for (int i = 0; i < PRICE_BINS.length; i++) {
            priceSeries.getData().add(new XYChart.Data<>(PRICE_BINS[i], itemCounts[i]));
        }
    }
}
