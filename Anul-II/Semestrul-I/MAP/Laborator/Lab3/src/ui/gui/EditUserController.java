package ui.gui;

import domain.User;
import domain.validator.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import repository.RepositoryException;
import service.ServiceException;
import service.UserServiceImpl;

/**
 * Form used both for adding (user == null) and editing a user, like EditMessageTaskController.
 * The ID is never editable: it is generated on add and kept on edit.
 */
public class EditUserController {
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;

    private UserServiceImpl service;
    private User user;   // null = add mode

    /** Creates the controller; called by FXMLLoader. */
    public EditUserController() {}

    /**
     * Receives the service and the user to edit, after the FXML was loaded.
     * @param service the user service
     * @param user the selected user, or null to add a new one
     */
    public void setService(UserServiceImpl service, User user) {
        this.service = service;
        this.user = user;
        if (user != null) {
            firstNameField.setText(user.getFirstName());
            lastNameField.setText(user.getLastName());
        }
    }

    @FXML
    private void onSave() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        try {
            if (user == null) {
                service.addUser(firstName, lastName);
            } else {
                User changed = new User(firstName, lastName);
                changed.setId(user.getID());
                service.updateUser(changed);
            }
        } catch (ValidationException e) {
            MessageAlert.showErrorMessage(window(), "Date invalide", e.getMessage());
            return;
        } catch (RepositoryException e) {
            MessageAlert.showErrorMessage(window(), "Eroare la baza de date", e.getMessage());
            return;
        } catch (ServiceException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(window(), "Operatie invalida", e.getMessage());
            return;
        }
        // the table is refreshed by the Observer: the service notified the main controller
        window().close();
    }

    @FXML
    private void onCancel() {
        window().close();
    }

    private Stage window() {
        return (Stage) firstNameField.getScene().getWindow();
    }
}
