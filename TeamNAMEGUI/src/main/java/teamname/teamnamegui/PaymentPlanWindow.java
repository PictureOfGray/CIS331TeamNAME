package teamname.teamnamegui;

import java.time.LocalDate;
import java.util.List;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose Payment plans and the amortization table (Part 1 + Part 3).
 *          Choose a buyer, click an item they won, and the saved plan is recalled automatically.
 *          Change the terms and click "Save & Recalculate" to store the new plan and redraw the table.
 *          "Extra monthly payment" is a what-if: it changes the table but isn't stored.
 */
public class PaymentPlanWindow {

    public static void show(User preselectedBuyer) {
        Stage stage = new Stage();
        stage.setTitle("EZAuction - Payment Plans");

        // buyer + the items they've won
        ComboBox<User> buyerBox = new ComboBox<>();
        buyerBox.setPromptText("Choose a buyer");
        buyerBox.setPrefWidth(200);
        ListView<PaymentPlan> saleList = new ListView<>();
        saleList.setPrefHeight(110);
        saleList.setPlaceholder(new Label("This buyer hasn't won any auctions yet."));

        // plan terms
        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().setAll("Standard", "Accelerated");
        ComboBox<Integer> termBox = new ComboBox<>();
        termBox.getItems().setAll(12, 24, 36);
        TextField rateField = new TextField();
        rateField.setPrefWidth(70);
        Label yearlyLabel = new Label();
        DatePicker startPicker = new DatePicker();
        TextField extraField = new TextField("0.00");
        extraField.setPrefWidth(70);
        Label amountLabel = new Label();
        Label summaryLabel = new Label();
        summaryLabel.setWrapText(true);
        summaryLabel.setMinHeight(Region.USE_PREF_SIZE);   // never cut the summary off
        summaryLabel.setStyle("-fx-font-weight: bold;");

        // TableView displays one model object per row. Ui.column() supplies each
        // TableColumn's title, value extractor, and preferred width.
        TableView<AmortizationRow> table = new TableView<>();
        Ui.addColumns(table,
                Ui.column("Month", r -> String.valueOf(r.getMonth()), 55),
                Ui.column("Due Date", r -> r.getDueDate().format(Ui.DATE), 90),
                Ui.column("Starting Balance", r -> Ui.money(r.getStartingBalance()), 130),
                Ui.column("Interest", r -> Ui.money(r.getInterest()), 85),
                Ui.column("Principal", r -> Ui.money(r.getPrincipal()), 85),
                Ui.column("Payment", r -> Ui.money(r.getPayment()), 85),
                Ui.column("Remaining Balance", r -> Ui.money(r.getRemainingBalance()), 160));
        table.setPlaceholder(new Label("Choose a buyer and a won item to see the payment schedule."));
        VBox.setVgrow(table, Priority.ALWAYS);

        // A Runnable is an event callback that performs work and can be invoked
        // by multiple input controls. It redraws the table from the form values.
        Runnable recalculate = () -> {
            PaymentPlan plan = saleList.getSelectionModel().getSelectedItem();
            Double ratePercent = Ui.parseMoney(rateField.getText());
            Double extra = Ui.parseMoney(extraField.getText());
            if (plan == null || ratePercent == null || extra == null || termBox.getValue() == null
                    || startPicker.getValue() == null) {
                table.getItems().clear();
                summaryLabel.setText("");
                return;
            }
            double monthlyRate = ratePercent / 100;
            int months = termBox.getValue();
            yearlyLabel.setText(String.format("(about %.2f%% per year)", ratePercent * 12));
            List<AmortizationRow> rows = Amortization.buildSchedule(plan.getPrice(), monthlyRate, months,
                    extra, startPicker.getValue());
            table.getItems().setAll(rows);

            double minimum = Amortization.minimumPayment(plan.getPrice(), monthlyRate, months);
            double totalPaid = 0;
            double totalInterest = 0;
            for (AmortizationRow r : rows) {
                totalPaid += r.getPayment();
                totalInterest += r.getInterest();
            }
            String summary = "Minimum payment: " + Ui.money(minimum) + " per month.   "
                    + "You pay: " + Ui.money(minimum + extra) + " per month.\n"
                    + "Paid off in " + rows.size() + " months.   "
                    + "Total paid: " + Ui.money(totalPaid) + " (interest " + Ui.money(totalInterest) + ").";
            if (extra > 0) {
                summary += "\nPaying " + Ui.money(extra) + " extra saves " + (months - rows.size())
                        + " month(s) and about " + Ui.money(minimum * months - totalPaid) + ".";
            }
            if (!plan.hasSavedPlan()) {
                summary += "\nThis plan is NOT saved yet. Click \"Save & Recalculate\" to save it.";
            }
            summaryLabel.setText(summary);
        };

        // JavaFX properties notify listeners when a ListView selection changes.
        // This listener copies a selected plan's saved values into the controls.
        final int[] shownSaleID = {-1};
        saleList.getSelectionModel().selectedItemProperty().addListener((obs, old, plan) -> {
            if (plan == null) {
                shownSaleID[0] = -1;
                amountLabel.setText("");
                recalculate.run();
                return;
            }
            if (plan.getSaleID() != shownSaleID[0]) {
                shownSaleID[0] = plan.getSaleID();
                amountLabel.setText(plan.getItemTitle() + ", won for " + Ui.money(plan.getPrice()));
                typeBox.setValue(plan.getPlanType());
                termBox.setValue(plan.getTermMonths());
                rateField.setText(String.format("%.2f", plan.getMonthlyRate() * 100));
                startPicker.setValue(plan.getStartDate());
            }
            recalculate.run();
        });

        Runnable loadSales = () -> {
            User buyer = buyerBox.getValue();
            if (buyer == null) {
                saleList.getItems().clear();
                return;
            }
            PaymentPlan selected = saleList.getSelectionModel().getSelectedItem();
            List<PaymentPlan> plans = DataStore.getPlansForBuyer(buyer);
            saleList.getItems().setAll(plans);
            PaymentPlan toSelect = plans.isEmpty() ? null : plans.get(0);
            if (selected != null) {
                for (PaymentPlan p : plans) {
                    if (p.getSaleID() == selected.getSaleID()) {
                        toSelect = p;
                    }
                }
            }
            if (toSelect != null) {
                saleList.getSelectionModel().select(toSelect);
            }
        };
        buyerBox.valueProperty().addListener((obs, old, buyer) -> loadSales.run());

        Runnable refresh = () -> {
            Ui.reloadCombo(buyerBox, DataStore.getUsersWithWins(), User::getUserID);
            loadSales.run();
        };
        refresh.run();
        if (preselectedBuyer != null) {
            Ui.selectByID(buyerBox, preselectedBuyer.getUserID(), User::getUserID);
        }
        DataStore.addChangeListener(refresh);
        stage.setOnHidden(e -> DataStore.removeChangeListener(refresh));

        // Typing a new extra payment / rate updates the table right away (what-if)
        extraField.setOnAction(e -> recalculate.run());
        rateField.setOnAction(e -> recalculate.run());
        termBox.setOnAction(e -> recalculate.run());
        startPicker.setOnAction(e -> recalculate.run());

        // save
        Button saveBtn = new Button("Save & Recalculate");
        saveBtn.setDefaultButton(true);
        saveBtn.setOnAction(e -> {
            PaymentPlan plan = saleList.getSelectionModel().getSelectedItem();
            Double ratePercent = Ui.parseMoney(rateField.getText());
            Double extra = Ui.parseMoney(extraField.getText());
            if (plan == null) {
                Ui.error("Choose a buyer and click the item the plan is for.");
                return;
            }
            if (ratePercent == null || ratePercent < 0 || ratePercent > 5) {
                Ui.error("Monthly interest must be a number from 0 to 5 (percent per month).");
                return;
            }
            if (extra == null || extra < 0) {
                Ui.error("Extra monthly payment must be 0 or more.");
                return;
            }
            if (typeBox.getValue() == null || termBox.getValue() == null || startPicker.getValue() == null) {
                Ui.error("Please fill in the plan type, length and start date.");
                return;
            }
            plan.setPlanType(typeBox.getValue());
            plan.setTermMonths(termBox.getValue());
            plan.setMonthlyRate(ratePercent / 100);
            plan.setStartDate(startPicker.getValue());
            DataStore.savePlan(plan);   // the window refreshes itself after saving
            recalculate.run();
            Ui.info("Payment plan saved for " + plan.getBuyerName() + ".");
        });

        // layout
        HBox top = new HBox(10, new Label("Buyer:"), buyerBox);
        top.setAlignment(Pos.CENTER_LEFT);

        GridPane form = Ui.formGrid();
        form.setVgap(8);
        form.setPadding(Insets.EMPTY);
        form.addRow(0, new Label("Financing:"), amountLabel);
        form.addRow(1, new Label("Plan type:"), typeBox);
        form.addRow(2, new Label("Length (months):"), termBox);
        form.addRow(3, new Label("Interest (% per month):"), new HBox(8, rateField, yearlyLabel));
        form.addRow(4, new Label("Start date:"), startPicker);
        form.addRow(5, new Label("Extra monthly payment ($):"),
                new HBox(8, extraField, new Label("(what-if, press Enter to update)")));
        form.add(saveBtn, 1, 6);

        VBox root = new VBox(10, top, new Label("Items this buyer won"), saleList, form,
                summaryLabel, table);
        root.setPadding(new Insets(12));

        // setScene installs the complete Node hierarchy in this window. show()
        // makes the Stage visible; dimensions below apply only to this Scene.
        stage.setScene(new Scene(root, 760, 720));
        stage.show();
        if (preselectedBuyer != null && buyerBox.getValue() == null) {
            Ui.info(preselectedBuyer.getFullName() + " hasn't won any auctions yet, so there's nothing to finance.");
        }
    }
}