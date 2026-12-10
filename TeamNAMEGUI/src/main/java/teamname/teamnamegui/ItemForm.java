package teamname.teamnamegui;

import java.time.LocalDate;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose ONE form for both creating and editing an item (code reuse).
 *          Pass existing = null to create a new item for this seller, or an existing item to edit it.
 */
public class ItemForm {

    public static void show(Item existing, User seller) {
        Stage stage = new Stage();
        // APPLICATION_MODAL is JavaFX's way of keeping this child window open
        // until the user saves or cancels, before other windows can be used.
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(existing == null ? "New Item" : "Edit Item");

        TextField titleField = new TextField();
        TextArea descArea = new TextArea();
        descArea.setPrefRowCount(4);
        descArea.setWrapText(true);
        ComboBox<Category> categoryBox = new ComboBox<>();
        categoryBox.getItems().setAll(DataStore.getCategories());
        categoryBox.setPromptText("Choose a category");
        TextField priceField = new TextField();
        priceField.setPromptText("e.g. 10.00");
        DatePicker closePicker = new DatePicker(LocalDate.now().plusDays(7));

        // Editing: fill the form with the item's current values
        if (existing != null) {
            titleField.setText(existing.getTitle());
            descArea.setText(existing.getDescription());
            Ui.selectByID(categoryBox, existing.getCategoryID(), Category::getCategoryID);
            priceField.setText(String.format("%.2f", existing.getStartingPrice()));
            closePicker.setValue(existing.getCloseDate());
        }

        Button saveBtn = new Button("Save");
        saveBtn.setDefaultButton(true);
        Button cancelBtn = new Button("Cancel");
        cancelBtn.setOnAction(e -> stage.close());

        saveBtn.setOnAction(e -> {
            // check the input (replaces the console's validation loops)
            String title = titleField.getText().trim();
            String desc = descArea.getText().trim();
            Category category = categoryBox.getValue();
            Double price = Ui.parseMoney(priceField.getText());
            LocalDate closeDate = closePicker.getValue();

            if (title.isEmpty() || title.length() > 100) {
                Ui.error("Item name is required (up to 100 characters).");
                return;
            }
            if (desc.length() > 1000) {
                Ui.error("Description can be at most 1000 characters.");
                return;
            }
            if (category == null) {
                Ui.error("Please choose a category.");
                return;
            }
            if (price == null || price <= 0) {
                Ui.error("Starting price must be a number greater than 0.");
                return;
            }
            if (closeDate == null) {
                Ui.error("Please choose a closing date.");
                return;
            }
            if (existing == null && closeDate.isBefore(LocalDate.now())) {
                Ui.error("The closing date can't be in the past.");
                return;
            }

            // ID 0 = new item (the database assigns the ID); otherwise keep the item's own ID
            Item item = new Item(
                    existing == null ? 0 : existing.getItemID(),
                    existing == null ? seller.getUserID() : existing.getSellerID(),
                    category.getCategoryID(), title, desc, price, closeDate,
                    existing == null ? "OPEN" : existing.getStatus());
            DataStore.saveItem(item);
            stage.close();
        });

        GridPane form = Ui.formGrid();
        // GridPane.addRow places controls in a labeled form row; column 0 is
        // labels and column 1 is the input created by Ui.formGrid().
        form.addRow(0, new Label("Item name:"), titleField);
        form.addRow(1, new Label("Description:"), descArea);
        form.addRow(2, new Label("Category:"), categoryBox);
        form.addRow(3, new Label("Starting price ($):"), priceField);
        form.addRow(4, new Label("Closing date:"), closePicker);
        form.add(new HBox(10, saveBtn, cancelBtn), 1, 5);

        stage.setScene(new Scene(form, 470, 360));
        stage.show();
    }
}