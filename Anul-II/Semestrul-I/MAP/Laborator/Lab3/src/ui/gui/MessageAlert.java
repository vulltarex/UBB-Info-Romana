package ui.gui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

/** Shows messages, errors and confirmations in dialog windows, owned by the given window. */
public final class MessageAlert {
    private MessageAlert() {}

    /**
     * Shows a message and waits until it is closed.
     * @param owner the window the dialog belongs to, or null
     * @param type information, warning or error
     * @param header the short title of the message
     * @param text the message itself
     */
    public static void showMessage(Window owner, Alert.AlertType type, String header, String text) {
        Alert alert = new Alert(type, text);
        alert.setHeaderText(header);
        if (owner != null) alert.initOwner(owner);
        alert.showAndWait();
    }

    /**
     * Shows an error message.
     * @param owner the window the dialog belongs to, or null
     * @param header what failed
     * @param text the specific error message
     */
    public static void showErrorMessage(Window owner, String header, String text) {
        showMessage(owner, Alert.AlertType.ERROR, header, text);
    }

    /**
     * Asks the user to confirm an action.
     * @param owner the window the dialog belongs to, or null
     * @param header the action to confirm
     * @param text the details
     * @return true only if the user chose Yes
     */
    public static boolean confirm(Window owner, String header, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(header);
        if (owner != null) alert.initOwner(owner);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
