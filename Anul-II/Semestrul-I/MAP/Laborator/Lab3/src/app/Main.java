package app;

import javafx.application.Application;

/** Separate launcher: lets the app run from the IDE without JavaFX module-path setup. */
public class Main {
    /** Creates the launcher. */
    public Main() {}

    /**
     * Starts the JavaFX application.
     * @param args command-line arguments, passed to JavaFX
     */
    public static void main(String[] args) {
        Application.launch(StartApplication.class, args);
    }
}
