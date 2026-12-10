package teamname.teamnamegui;

import java.time.LocalDate;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @disclaimer AI-ASSISTED (Claude): drafted with AI help; the team reviewed it, asked for it to be simplified to our class level, tested it, and adapted it.
 * @purpose ONE form for both creating and editing an item (good code reuse).
 *          new ItemForm(null, seller)  -> empty form, Save creates a new item for that seller.
 *          new ItemForm(item, seller)  -> form filled in, Save updates that item.
 */
public class ItemForm {

    // The item being edited (null when creating a new one) and its seller
    private Item existing;
    private User seller;

    // Controls (same style as Dr. E's InventoryFX: declared at the top of the class)
    private Stage stage = new Stage();
    private TextField txtTitle = new TextField();
    private TextArea txtDescription = new TextArea();
    private ComboBox<Category> cmboCategory = new ComboBox<>();
    private TextField txtPrice = new TextField();
    private DatePicker dateClose = new DatePicker();
    private Button btnSave = new Button("Save");
    private Button btnCancel = new Button("Cancel");

    public ItemForm(Item existing, User seller) {
        this.existing = existing;
        this.seller = seller;
    }

    // Opens the form and WAITS until it closes, so the window that opened it
    // can reload its list right afterwards.
    public void showAndWait() {
        txtDescription.setPrefRowCount(4);
        txtDescription.setPrefColumnCount(25);   // not too wide, so the labels on the left fit
        txtDescription.setWrapText(true);
        cmboCategory.getItems().addAll(DataStore.getCategories());
        txtPrice.setPromptText("e.g. 10.00");
        dateClose.setValue(LocalDate.now().plusDays(7));   // default: one week from today

        // Editing: fill the form with the item's current values
        if (existing != null) {
            txtTitle.setText(existing.getTitle());
            txtDescription.setText(existing.getDescription());
            txtPrice.setText(String.format("%.2f", existing.getStartingPrice()));
            dateClose.setValue(LocalDate.parse(existing.getCloseDate()));
            for (int i = 0; i < cmboCategory.getItems().size(); i++) {
                Category category = cmboCategory.getItems().get(i);
                if (category.getCategoryID() == existing.getCategoryID()) {
                    cmboCategory.setValue(category);
                }
            }
        }

        GridPane pane = new GridPane();
        pane.setHgap(10);
        pane.setVgap(10);
        pane.setPadding(new Insets(15));
        pane.add(new Label("Item name:"), 0, 0);
        pane.add(txtTitle, 1, 0);
        pane.add(new Label("Description:"), 0, 1);
        pane.add(txtDescription, 1, 1);
        pane.add(new Label("Category:"), 0, 2);
        pane.add(cmboCategory, 1, 2);
        pane.add(new Label("Starting price ($):"), 0, 3);
        pane.add(txtPrice, 1, 3);
        pane.add(new Label("Closing date:"), 0, 4);
        pane.add(dateClose, 1, 4);
        pane.add(new HBox(10, btnSave, btnCancel), 1, 5);

        btnSave.setOnAction(e -> save());
        btnCancel.setOnAction(e -> stage.close());

        if (existing == null) {
            stage.setTitle("New Item");
        } else {
            stage.setTitle("Edit Item");
        }
        stage.setScene(new Scene(pane, 540, 360));
        stage.initModality(Modality.APPLICATION_MODAL);   // must finish this form before using other windows
        stage.showAndWait();
    }

    // Checks what was typed (this replaces Part 3's console validation loops), then saves
    private void save() {
        String title = txtTitle.getText().trim();
        String description = txtDescription.getText().trim();
        Category category = cmboCategory.getValue();
        double price = Ui.parseMoney(txtPrice.getText());
        LocalDate closeDate = dateClose.getValue();

        if (title.isEmpty() || title.length() > 100) {
            Ui.error("Item name is required (up to 100 characters).");
            return;
        }
        if (description.length() > 1000) {
            Ui.error("Description can be at most 1000 characters.");
            return;
        }
        if (category == null) {
            Ui.error("Please choose a category.");
            return;
        }
        if (price <= 0) {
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

        Item item;
        if (existing == null) {
            // ID 0 = new item. The database picks the real ItemID (AUTO_INCREMENT).
            item = new Item(0, seller.getUserID(), category.getCategoryID(), title, description,
                    price, closeDate.toString(), "OPEN");
        } else {
            // Keep the item's own ID, seller and status
            item = new Item(existing.getItemID(), existing.getSellerID(), category.getCategoryID(), title,
                    description, price, closeDate.toString(), existing.getStatus());
        }

        if (DataStore.saveItem(item)) {
            stage.close();
        }
        // If saving failed, runDBQuery already showed the error and the form stays open
    }
}