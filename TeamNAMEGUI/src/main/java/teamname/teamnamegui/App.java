package teamname.teamnamegui;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/10/2026
 * @disclaimer AI-ASSISTED (Claude): drafted with AI help; the team reviewed it, asked for it to be simplified to our class level (Dr. E's runDBQuery, Ch. 11 JavaFX), tested it, and adapted it.
 * @purpose Main driver for the GUI-based application: the EZAuction start screen
 *          (replaces Part 3's console login menu). Each button opens that role's window,
 *          and several windows can be open at the same time.
 */
public class App extends Application {

    // TESTING SWITCH: true = wipe the database and refill it with test data every time the app starts.
    // Set this to false before submission (Dr. E builds the database with our .sql files instead).
    private static final boolean RESET_DATABASE_ON_START = true;

    private Label lblTitle = new Label("EZAuction");
    private Label lblStatus = new Label();
    private Button btnSeller = new Button("Seller");
    private Button btnBuyer = new Button("Buyer");
    private Button btnAdmin = new Button("Admin");
    private Button btnLeads = new Button("Refer a Potential Seller");

    @Override
    public void start(Stage stage) {
        lblTitle.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        btnSeller.setPrefWidth(230);
        btnBuyer.setPrefWidth(230);
        btnAdmin.setPrefWidth(230);
        btnLeads.setPrefWidth(230);

        VBox pane = new VBox(12, lblTitle, new Label("Who are you?"),
                btnSeller, btnBuyer, btnAdmin, btnLeads, lblStatus);
        pane.setAlignment(Pos.CENTER);
        pane.setPadding(new Insets(30));

        // Each button opens a new window (a new Stage)
        btnSeller.setOnAction(e -> new SellerWindow().show());
        btnBuyer.setOnAction(e -> new BuyerWindow().show());
        btnAdmin.setOnAction(e -> new AdminWindow().show());
        btnLeads.setOnAction(e -> new LeadsWindow().show());

        stage.setTitle("EZAuction");
        stage.setScene(new Scene(pane, 400, 400));
        stage.show();

        // Check the database connection right away so problems are obvious
        boolean connected = DataStore.runDBQuery("SELECT 1", 's');
        if (connected) {
            if (RESET_DATABASE_ON_START) {
                DatabaseSetup.resetAndFill();
            }
            lblStatus.setText("Connected to the database.");
        } else {
            lblStatus.setText("NOT connected to the database. Is MySQL running?");
        }
    }

    public static void main(String[] args) {
        launch();
    }
}