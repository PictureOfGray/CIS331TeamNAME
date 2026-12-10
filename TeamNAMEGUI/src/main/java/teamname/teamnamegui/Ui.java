package teamname.teamnamegui;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose Small helpers shared by every window: pop-up messages, money/date formatting,
 *          table columns, and reloading lists without losing what the user had selected.
 *          (This replaces all the System.out.println messages from the console version.)
 */
public class Ui {

    private static final NumberFormat MONEY = NumberFormat.getCurrencyInstance(Locale.US);
    public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("MM/dd/yyyy");
    public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("MM/dd/yyyy h:mm a");

    // pop-up messages

    // Alert is JavaFX's standard modal dialog. showAndWait() blocks this window
    // until the user closes the dialog.
    public static void error(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.setTitle("Error");
        alert.showAndWait();
    }

    public static void info(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText(null);
        alert.setTitle("EZAuction");
        alert.showAndWait();
    }

    // Yes/No question. Returns true if the user clicked Yes.
    public static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        alert.setTitle("Please confirm");
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.YES;
    }

    // formatting / parsing
    public static String money(double amount) {
        return MONEY.format(amount);
    }

    // Reads a typed dollar amount like "12.50", "$12.50" or "1,200". Returns null if it isn't a number.
    public static Double parseMoney(String text) {
        try {
            return Double.parseDouble(text.trim().replace("$", "").replace(",", ""));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    // forms

    // GridPane lays out children by row and column. It gives us a two-column form:
    // labels on the left (never cut off) and resizable inputs on the right.
    public static GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        ColumnConstraints labels = new ColumnConstraints();
        labels.setMinWidth(Region.USE_PREF_SIZE);
        ColumnConstraints inputs = new ColumnConstraints();
        inputs.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labels, inputs);
        return grid;
    }

    // tables

    // TableColumn describes how one field appears. cellValueFactory reads a model
    // object for the row and exposes a JavaFX ObservableValue for that cell.
    // The getter chooses the text, for example Item::getTitle.
    public static <T> TableColumn<T, String> column(String title, Function<T, String> getter, double width) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setCellValueFactory(cell -> new SimpleStringProperty(getter.apply(cell.getValue())));
        col.setPrefWidth(width);
        return col;
    }

    @SafeVarargs
    public static <T> void addColumns(TableView<T> table, TableColumn<T, ?>... columns) {
        table.getColumns().addAll(Arrays.asList(columns));
    }

    // Standard table of bids (bidder name, amount, time) used by several windows
    public static TableView<Bid> bidTable() {
        TableView<Bid> table = new TableView<>();
        addColumns(table,
                column("Bidder", Bid::getBuyerName, 180),
                column("Bid Amount", b -> money(b.getAmount()), 110),
                column("Time", b -> b.getBidTime() == null ? "" : b.getBidTime().format(DATE_TIME), 170));
        table.setPlaceholder(new Label("Click an item to see its bids."));
        table.setPrefHeight(150);
        return table;
    }

    // Replaces a table's rows but keeps the same record selected (matched by its ID)
    public static <T> void reload(TableView<T> table, List<T> rows, Function<T, Integer> idOf) {
        T selected = table.getSelectionModel().getSelectedItem();
        Integer selectedID = selected == null ? null : idOf.apply(selected);
        table.getItems().setAll(rows);
        if (selectedID != null) {
            for (T row : rows) {
                if (idOf.apply(row).equals(selectedID)) {
                    table.getSelectionModel().select(row);
                    break;
                }
            }
        }
    }

    // Same idea for drop-down lists
    public static <T> void reloadCombo(ComboBox<T> box, List<T> options, Function<T, Integer> idOf) {
        T current = box.getValue();
        Integer currentID = current == null ? null : idOf.apply(current);
        box.getItems().setAll(options);
        T match = null;
        if (currentID != null) {
            for (T option : options) {
                if (idOf.apply(option).equals(currentID)) {
                    match = option;
                    break;
                }
            }
        }
        box.setValue(match);
    }

    // Selects the option with this ID in a drop-down (used to pre-select a user)
    public static <T> void selectByID(ComboBox<T> box, int id, Function<T, Integer> idOf) {
        for (T option : box.getItems()) {
            if (idOf.apply(option) == id) {
                box.setValue(option);
                return;
            }
        }
    }
}