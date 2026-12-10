package teamname.teamnamegui;

import java.time.LocalDate;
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
 * @purpose GUI for payment plans and amortization table
 */
public class PaymentPlanWindow {

    private User preselectedBuyer;   // buyer to show first (can be null)

    private Stage stage = new Stage();
    private ComboBox<User> cmboBuyer = new ComboBox<>();
    private ListView<PaymentPlan> lstSales = new ListView<>();
    private ComboBox<String> cmboType = new ComboBox<>();
    private ComboBox<Integer> cmboTerm = new ComboBox<>();
    private TextField txtRate = new TextField();
    private DatePicker dateStart = new DatePicker();
    private TextField txtExtra = new TextField("0.00");
    private Button btnShow = new Button("Show Table");
    private Button btnSave = new Button("Save & Show Table");
    private TextArea txtaTable = new TextArea();

    // Constructor
    public PaymentPlanWindow(User preselectedBuyer) {
        this.preselectedBuyer = preselectedBuyer;
    }

    public void show() {
        // header and various info at the top of the window
        cmboBuyer.setPromptText("Choose a buyer");
        cmboBuyer.setPrefWidth(200);
        cmboBuyer.getItems().addAll(DataStore.getUsersByRole("Buyer"));
        lstSales.setPrefHeight(100);
        cmboType.getItems().addAll("Standard", "Accelerated");
        cmboTerm.getItems().addAll(12, 24, 36);
        txtRate.setPrefWidth(70);
        txtExtra.setPrefWidth(70);
        txtaTable.setEditable(false);
        Ui.useMonospace(txtaTable);

        HBox top = new HBox(10, new Label("Buyer:"), cmboBuyer);
        top.setAlignment(Pos.CENTER_LEFT);

        // this is for the window that you can put all the payment information in
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(8);
        form.add(new Label("Plan type:"), 0, 0);
        form.add(cmboType, 1, 0);
        form.add(new Label("Length (months):"), 0, 1);
        form.add(cmboTerm, 1, 1);
        form.add(new Label("Interest (% per month):"), 0, 2);
        form.add(new HBox(8, txtRate, new Label("e.g. 0.5 = 0.5% per month = about 6% per year")), 1, 2);
        form.add(new Label("Start date:"), 0, 3);
        form.add(dateStart, 1, 3);
        form.add(new Label("Extra monthly payment ($):"), 0, 4);
        form.add(new HBox(8, txtExtra, new Label("(what-if, not saved)")), 1, 4);
        form.add(new HBox(10, btnSave, btnShow), 1, 5);

        VBox pane = new VBox(10, top, new Label("Items this buyer won (click one)"), lstSales, form, txtaTable);
        VBox.setVgrow(txtaTable, Priority.ALWAYS);
        pane.setPadding(new Insets(12));

        // event handling
        cmboBuyer.setOnAction(e -> loadSales());
        lstSales.setOnMouseClicked(e -> fillForm());
        btnShow.setOnAction(e -> showTable());
        btnSave.setOnAction(e -> save());

        // Select the buyer this window was opened for (e.g. the winner of an auction)
        if (preselectedBuyer != null) {
            for (int i = 0; i < cmboBuyer.getItems().size(); i++) {
                User user = cmboBuyer.getItems().get(i);
                if (user.getUserID() == preselectedBuyer.getUserID()) {
                    cmboBuyer.setValue(user);
                }
            }
        }
        loadSales();

        stage.setTitle("EZAuction - Payment Plans");
        stage.setScene(new Scene(pane, 820, 720));
        stage.show();
    }

    // Lists the items the chosen buyer won, keeping the same one selected
    private void loadSales() {
        int selectedSaleID = 0;
        if (lstSales.getSelectionModel().getSelectedItem() != null) {
            selectedSaleID = lstSales.getSelectionModel().getSelectedItem().getSaleID();
        }

        lstSales.getItems().clear();
        txtaTable.clear();
        User buyer = cmboBuyer.getValue();
        if (buyer == null) {
            return;
        }

        lstSales.getItems().addAll(DataStore.getPlansForBuyer(buyer));
        if (lstSales.getItems().isEmpty()) {
            txtaTable.setText(buyer.getFullName() + " hasn't won any auctions yet, so there is nothing to finance.");
            return;
        }
        
        lstSales.getSelectionModel().select(0);   // first one, unless we find the one that was selected
        for (int i = 0; i < lstSales.getItems().size(); i++) {
            PaymentPlan plan = lstSales.getItems().get(i);
            if (plan.getSaleID() == selectedSaleID) {
                lstSales.getSelectionModel().select(plan);
            }
        }
        fillForm();
    }

    // Copies the selected plan's saved values into the form, then shows the table
    private void fillForm() {
        PaymentPlan plan = lstSales.getSelectionModel().getSelectedItem();
        if (plan == null) {
            return;
        }
        cmboType.setValue(plan.getPlanType());
        cmboTerm.setValue(plan.getTermMonths());
        txtRate.setText(String.format("%.2f", plan.getMonthlyRate() * 100));
        dateStart.setValue(LocalDate.parse(plan.getStartDate()));
        showTable();
    }

    // Checks the form. Returns true if everything is filled in correctly.
    private boolean formIsValid() {
        // only returns true if these error checks fail (which is good, don't think too hard about it)
        if (lstSales.getSelectionModel().getSelectedItem() == null) {
            Ui.error("Choose a buyer and click the item the plan is for.");
            return false;
        }
        double ratePercent = Ui.parseMoney(txtRate.getText());
        if (ratePercent < 0 || ratePercent > 5) {
            Ui.error("Interest must be a number from 0 to 5 (percent per month).");
            return false;
        }
        if (Ui.parseMoney(txtExtra.getText()) < 0) {
            Ui.error("Extra monthly payment must be 0 or more.");
            return false;
        }
        if (cmboType.getValue() == null || cmboTerm.getValue() == null || dateStart.getValue() == null) {
            Ui.error("Please fill in the plan type, length and start date.");
            return false;
        }
        return true;
    }

    // Builds the amortization table from what is in the form right now
    private void showTable() {
        if (!formIsValid()) {
            return;
        }

        PaymentPlan plan = lstSales.getSelectionModel().getSelectedItem();
        double monthlyRate = Ui.parseMoney(txtRate.getText()) / 100;   // 0.5 (%) -> 0.005
        double extra = Ui.parseMoney(txtExtra.getText());

        String table = Amortization.buildTable(plan.getPrice(), monthlyRate, cmboTerm.getValue(),
                extra, dateStart.getValue().toString());
        if (plan.getPlanID() == 0) {
            table = "** This plan is NOT saved yet. Click \"Save & Show Table\" to save it. **\n\n" + table;
        }
        txtaTable.setText(table);
    }

    // Saves the plan to the database (be that a new plan or an update), then re-displays the table
    private void save() {
        if (!formIsValid()) {
            return;
        }
        
        PaymentPlan plan = lstSales.getSelectionModel().getSelectedItem();
        plan.setPlanType(cmboType.getValue());
        plan.setTermMonths(cmboTerm.getValue());
        plan.setMonthlyRate(Ui.parseMoney(txtRate.getText()) / 100);
        plan.setStartDate(dateStart.getValue().toString());

        if (DataStore.savePlan(plan)) {
            Ui.info("Payment plan saved for " + cmboBuyer.getValue().getFullName() + ".");
            loadSales();   // reload from the database so the list shows it is saved
        }
    }
}