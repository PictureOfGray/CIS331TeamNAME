package GUI;

import javafx.application.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.stage.*;
import javafx.scene.layout.*;
import java.sql.*;
import java.util.*;
import javafx.geometry.Pos;
import javafx.scene.text.Font;

public class App extends Application {
// ASSUMPTIONS FOR THIS FILE:
// Your DB is called "inventory"
// You are using "javauser" and "javapass" for your schema username and pass.

    // Your "inventory" db table has columns of ITEMNAME, ITEMDESCRIPTION,
            // ITEMCOST , ITEMQTY // Add these as class-level data fields in your application class
            // Class Data Field Level Variables

    static ResultSet rs; // Class level results of Query. Readable Anywhere!
    static Statement stmt;
    static Connection conn;
    static Scanner keyboardIn = new Scanner(System.in);
    Label lblItemName = new Label("Item Name:");
    Label lblItemDesc = new Label("Item Description:");
    Label lblItemCost = new Label("Item Cost:");
    Label lblItemQty = new Label("Item Quantity:");
    TextField txtItemName = new TextField();
    TextField txtItemDesc = new TextField();
    TextField txtItemCost = new TextField();
    TextField txtItemQty = new TextField();
    Button btnAddItem = new Button("Add Item ->");
    Button btnSaveEdits = new Button("Save Edits -> ");
    ComboBox<String> cmboItems = new ComboBox();
    TextArea txtaInventory = new TextArea();

    @Override
    public void start(Stage stage) {
        GridPane primaryPane = new GridPane();
        primaryPane.setAlignment(Pos.CENTER);
        txtaInventory.setFont(Font.font("Monospaced", 14));
        txtaInventory.setMinWidth(700);
        primaryPane.add(lblItemName, 0, 0);
        primaryPane.add(lblItemDesc, 0, 1);
        primaryPane.add(lblItemCost, 0, 2);
        primaryPane.add(lblItemQty, 0, 3);
        primaryPane.add(txtItemName, 1, 0);
        primaryPane.add(txtItemDesc, 1, 1);
        primaryPane.add(txtItemCost, 1, 2);
        primaryPane.add(txtItemQty, 1, 3);
        primaryPane.add(txtaInventory, 2, 0, 1, 5);
        primaryPane.add(btnAddItem, 0, 4, 2, 1);
        primaryPane.add(cmboItems, 0, 5, 2, 1);
        primaryPane.add(btnSaveEdits, 0, 6, 2, 1);
        Scene primaryScene = new Scene(primaryPane, 1100, 300);
        stage.setScene(primaryScene);
        stage.show();
// Runs when the application first launches
// as does all code in start()
        displayInventory();
        populateItemCombo();
// Event Registration method .setOnAction() of Button class
// using a lambda expression to represent the event handling object.
        btnAddItem.setOnAction(e -> {
            String itemName = txtItemName.getText();
            String itemDesc = txtItemDesc.getText();
            double itemCost = Double.valueOf(txtItemCost.getText());
            int itemQty = Integer.valueOf(txtItemQty.getText());
            String sqlQuery = "INSERT INTO INVENTORY "
                    + "(ITEMNAME,ITEMDESCRIPTION,ITEMCOST,ITEMQTY) "
                    + "VALUES ('"
                    + itemName + "','"
                    + itemDesc + "',"
                    + itemCost + ","
                    + itemQty + ")";
            runDBQuery(sqlQuery, 'o');
            displayInventory();
            txtItemName.clear();
            txtItemDesc.clear();
            txtItemCost.clear();
            txtItemQty.clear();
        });
        cmboItems.setOnAction(e -> {
            runDBQuery("SELECT * FROM INVENTORY WHERE ITEMNAME='"
                    + cmboItems.getValue()
                    + "'", 's');
            try {
                while (rs.next()) {
                    txtItemName.setText(rs.getString(1));
                    txtItemDesc.setText(rs.getString(2));
                    txtItemCost.setText(Float.toString(rs.getFloat(3)));
                    txtItemQty.setText(Integer.toString(rs.getInt(4)));
                }
            } catch (Exception ex) {
                txtaInventory.appendText(ex.toString());
            }
        });
        btnSaveEdits.setOnAction(e -> {
            String updateQuery = "UPDATE INVENTORY SET ITEMNAME='"
                    + txtItemName.getText()
                    + "',ITEMDESCRIPTION='" + txtItemDesc.getText()
                    + "',ITEMCOST=" + txtItemCost.getText()
                    + ",ITEMQTY=" + txtItemQty.getText()
                    + " WHERE ITEMNAME='" + txtItemName.getText() + "'";
            runDBQuery(updateQuery, 'o');
            displayInventory();
            populateItemCombo();
            txtItemName.clear();
            txtItemDesc.clear();
            txtItemCost.clear();
            txtItemQty.clear();
        });
    }

    public static void main(String[] args) {
        launch();
    }

    public void populateItemCombo() {
        cmboItems.getItems().clear();
        runDBQuery("SELECT * FROM INVENTORY", 's');
        try {
            while (rs.next()) {
                cmboItems.getItems().add(rs.getString(1));
            }
        } catch (Exception ex) {
            txtaInventory.clear();
            txtaInventory.appendText(ex.toString());
        }
    }

    public void displayInventory() {
        runDBQuery("SELECT * from INVENTORY", 's');
        txtaInventory.clear();
        try {
            while (rs.next()) {
                txtaInventory.appendText(
                        String.format("%-20s%-30s$%10.2f%10d\n",
                                rs.getString(1),
                                rs.getString(2),
                                rs.getFloat(3),
                                rs.getInt(4)));
            }
        } catch (Exception ex) {
            txtaInventory.clear();
            txtaInventory.appendText(ex.toString());
        }
    }

    public void runDBQuery(String query, char queryType) {
        /*
queryType Legend:
's' - SELECT Query
'o' - INSERT, UPDATE, DELETE Query
         */
        String url
                = "jdbc:mysql://localhost:3306/javauser?useSSL=false&serverTimezone=UTC";
        String username = "javauser";
        String password = "javapass";
        try {
            conn = DriverManager.getConnection(url, username, password);
            if (queryType == 's') // If it is a SELECT query
            {
                stmt = conn.createStatement();
                rs = stmt.executeQuery(query); // Fill the Class level ResultSet
            } else // else it is an INSERT, UPDATE, or DELETE query.
            {
                stmt = conn.createStatement();
                stmt.executeUpdate(query);
// No results to read!
            }
        } catch (Exception ex) {
            txtaInventory.appendText(ex.toString());
        }
    }
}
