module teamname.teamnamegui {
    // The controls module provides JavaFX windows, layouts, and controls.
    requires javafx.controls;
    // Exporting this package lets code outside the module access our application classes.
    exports teamname.teamnamegui;
    // Required for the application's JDBC database connection.
    requires java.sql;
}
