package teamname.teamnamegui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.sql.*;
import java.util.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


/**
 * JavaFX App
 */
public class App extends Application {
    static ResultSet rs;
    static Statement stmt;
    static Connection conn;
    Scanner keyboardIn = new Scanner(System.in);

    @Override
    public void start(Stage stage) {
        var javaVersion = SystemInfo.javaVersion();
        var javafxVersion = SystemInfo.javafxVersion();

        var label = new Label("Hello, JavaFX " + javafxVersion + ", running on Java " + javaVersion + ".");
        var scene = new Scene(new StackPane(label), 640, 480);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
    
    // Copy and paste this method into ALL your project code freely!
    public static void runDBQuery(String query, char queryType)
    {
        /*
        queryType Legend:
        's' - SELECT Query
        'o' - INSERT, UPDATE, DELETE Query
        */
        
        String url      = "jdbc:mysql://localhost:3306/javauser?useSSL=false&serverTimezone=UTC";
        String username = "javauser";
        String password = "javapass";
        
        try 
        {
            
            conn = DriverManager.getConnection(url, username, password);

            if (queryType == 's') // If it is a SELECT query
            {
                stmt = conn.createStatement();
                rs = stmt.executeQuery(query); // Fill the Class level ResultSet
            }
            else  // else it is an INSERT, UPDATE, or DELETE query.
            {
                stmt = conn.createStatement();
                stmt.executeUpdate(query);
                // No results to read!
            }
        
        }
        catch (Exception ex)
        {
            System.out.println(ex.toString());
        }
        
    }

}