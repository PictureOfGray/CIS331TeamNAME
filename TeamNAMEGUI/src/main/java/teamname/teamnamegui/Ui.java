package teamname.teamnamegui;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @purpose Small helper methods every window uses. Part 4 allows no console output,
 *          so all of Part 3's System.out.println messages became these pop-ups.
 */
public class Ui {

    // Red "X" pop-up for problems
    public static void error(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.setTitle("Error");
        alert.showAndWait();
    }

    // Blue "i" pop-up for messages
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
        alert.showAndWait();
        return alert.getResult() == ButtonType.YES;
    }

    // 1234.5 -> "$1,234.50"
    public static String money(double amount) {
        return String.format("$%,.2f", amount);
    }

    // Reads a typed amount like "12.50" or "$12.50". Returns -1 if it isn't a number.
    public static double parseMoney(String text) {
        try {
            return Double.parseDouble(text.trim().replace("$", "").replace(",", ""));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    // Monospaced font so String.format columns line up (like Dr. E's InventoryFX TextArea)
    public static void useMonospace(Node control) {
        control.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 13px;");
    }
}