/**
 * Social network application: JavaFX GUI over JDBC paged repositories.
 */
module socialnetwork {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    // JavaFX creates StartApplication by reflection
    exports app to javafx.graphics;
    // FXMLLoader creates the controllers and injects the @FXML fields by reflection
    opens ui.gui to javafx.fxml;
}
