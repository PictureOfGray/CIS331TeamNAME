package teamname.teamnamegui;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * @authors Dorian Crawford, Laura Elmore, Daniel Haddadin, Mason Noufal, Tyler Ryu, Qiuxuan Xiong, Yuyao Yang
 * @date 12/9/2026
 * @purpose Opens (and re-uses) the one connection to our MySQL database.
 *          Same settings as the SQL team's original runDBQuery method.
 */
public class Database {

    private static final String URL = "jdbc:mysql://localhost:3306/javauser?useSSL=false&serverTimezone=UTC";
    private static final String USERNAME = "javauser";
    private static final String PASSWORD = "javapass";

    private static Connection conn;

    // Returns the open connection, opening it the first time (or if it dropped)
    public static Connection get() throws SQLException {
        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
        }
        return conn;
    }

    // Called when the app closes
    public static void close() {
        try {
            if (conn != null) {
                conn.close();
            }
        } catch (SQLException ex) {
            // closing anyway, nothing else to do
        }
    }
}