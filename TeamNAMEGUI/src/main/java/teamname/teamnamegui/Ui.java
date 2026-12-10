package teamname.teamnamegui;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @purpose Small helper methods that every window uses.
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

    // Converts decimals to String representations of money. For example, 1234.5 becomes "$1,234.50"
    public static String money(double amount) {
        return String.format("$%,.2f", amount);
    }

    // Converts String representation of money to decimal. Returns -1 if it isn't a number.
    public static double parseMoney(String text) {
        try {
            return Double.parseDouble(text.trim().replace("$", "").replace(",", ""));
        } catch (NumberFormatException ex) {
            return -1;
        }
    }

    // Sets font to be monospaced so String.format columns line up
    public static void useMonospace(Node control) {
        control.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 13px;");
    }
}