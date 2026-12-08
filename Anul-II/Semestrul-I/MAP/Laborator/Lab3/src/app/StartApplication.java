package app;

import config.ConfigLoader;
import config.ConfigurationException;
import domain.CererePrietenie;
import domain.validator.CererePrietenieValidator;
import domain.validator.FriendshipValidator;
import domain.validator.UserValidator;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import repository.FriendshipRepository;
import repository.Repository;
import repository.RepositoryException;
import repository.UserRepository;
import repository.factory.RepositoryFactory;
import service.CererePrietenieService;
import service.FriendshipService;
import service.UserServiceImpl;
import ui.gui.MainController;
import ui.gui.MessageAlert;

import java.io.IOException;

/**
 * JavaFX entry point: builds the repositories (through the factory) and the services,
 * then gives the services to the main controller through a setter.
 */
public class StartApplication extends Application {
    /** Creates the application; called by JavaFX. */
    public StartApplication() {}

    /**
     * Builds the services, loads the main window and shows it.
     * @param stage the main window, created by JavaFX
     * @throws IOException if main-view.fxml cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        UserServiceImpl userService;
        FriendshipService friendshipService;
        CererePrietenieService requestService;
        try {
            RepositoryFactory factory = new RepositoryFactory(ConfigLoader.load());
            UserRepository userRepo = factory.createUserRepository(new UserValidator());
            FriendshipRepository friendshipRepo = factory.createFriendshipRepository(new FriendshipValidator());
            Repository<Long, CererePrietenie> requestRepo =
                    factory.createFriendRequestRepository(new CererePrietenieValidator());
            userService = new UserServiceImpl(userRepo, friendshipRepo);
            friendshipService = new FriendshipService(userRepo, friendshipRepo);
            requestService = new CererePrietenieService(userRepo, friendshipRepo, requestRepo);
        } catch (ConfigurationException | RepositoryException e) {
            MessageAlert.showMessage(null, Alert.AlertType.ERROR, "Pornire esuata", e.getMessage());
            Platform.exit();
            return;
        }

        FXMLLoader loader = new FXMLLoader(MainController.class.getResource("main-view.fxml"));
        stage.setScene(new Scene(loader.load()));
        MainController controller = loader.getController();
        controller.setServices(userService, friendshipService, requestService);
        stage.setTitle("Retea de socializare");
        stage.show();
    }
}
