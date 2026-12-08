package ui.gui;

import domain.FriendRequestStatus;
import domain.User;
import domain.validator.ValidationException;
import dto.CerereDTO;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;
import repository.RepositoryException;
import service.CererePrietenieService;
import service.FriendshipService;
import service.ServiceException;
import service.UserServiceImpl;
import util.events.EntityChangeEvent;
import util.observer.Observer;
import util.paging.Page;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller of the main window: paged users table (CRUD) and, for the selected (current) user,
 * the paged friends table, the received friend requests and sending a new request.
 * It observes the services and reloads its ObservableLists after every change.
 */
public class MainController implements Observer<EntityChangeEvent> {
    private static final int USERS_PAGE_SIZE = 5;
    private static final int FRIENDS_PAGE_SIZE = 3;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Long> userIdColumn;
    @FXML private TableColumn<User, String> firstNameColumn;
    @FXML private TableColumn<User, String> lastNameColumn;
    @FXML private Button editButton;
    @FXML private Button deleteButton;
    @FXML private Button usersPreviousButton;
    @FXML private Button usersNextButton;
    @FXML private Label usersPageLabel;

    @FXML private Label currentUserLabel;
    @FXML private TableView<User> friendsTable;
    @FXML private TableColumn<User, Long> friendIdColumn;
    @FXML private TableColumn<User, String> friendNameColumn;
    @FXML private Button friendsPreviousButton;
    @FXML private Button friendsNextButton;
    @FXML private Label friendsPageLabel;

    @FXML private TableView<CerereDTO> requestsTable;
    @FXML private TableColumn<CerereDTO, String> requestFromColumn;
    @FXML private TableColumn<CerereDTO, FriendRequestStatus> requestStatusColumn;
    @FXML private TableColumn<CerereDTO, String> requestDateColumn;
    @FXML private Button acceptButton;
    @FXML private Button rejectButton;
    @FXML private ComboBox<User> recipientBox;
    @FXML private Button sendButton;

    private final ObservableList<User> usersModel = FXCollections.observableArrayList();
    private final ObservableList<User> friendsModel = FXCollections.observableArrayList();
    private final ObservableList<CerereDTO> requestsModel = FXCollections.observableArrayList();

    private UserServiceImpl userService;
    private FriendshipService friendshipService;
    private CererePrietenieService requestService;

    private User currentUser;
    private int usersPage = 0;
    private int usersTotalPages = 1;
    private int friendsPage = 0;
    private int friendsTotalPages = 1;

    public MainController() {}

    @FXML
    private void initialize() {
        userIdColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getID()));
        firstNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getFirstName()));
        lastNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLastName()));
        friendIdColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getID()));
        friendNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(fullName(cell.getValue())));
        requestFromColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().fromName()));
        requestStatusColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().status()));
        requestDateColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().date().format(DATE_FORMAT)));

        usersTable.setItems(usersModel);
        friendsTable.setItems(friendsModel);
        requestsTable.setItems(requestsModel);

        var noUserSelected = usersTable.getSelectionModel().selectedItemProperty().isNull();
        editButton.disableProperty().bind(noUserSelected);
        deleteButton.disableProperty().bind(noUserSelected);
        var noRequestSelected = requestsTable.getSelectionModel().selectedItemProperty().isNull();
        acceptButton.disableProperty().bind(noRequestSelected);
        rejectButton.disableProperty().bind(noRequestSelected);
        sendButton.disableProperty().bind(recipientBox.valueProperty().isNull());

        recipientBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(User user) {
                return user == null ? "" : user.getID() + " - " + fullName(user);
            }

            @Override
            public User fromString(String text) {
                return null;
            }
        });

        // the user selected in the table becomes the current user
        usersTable.getSelectionModel().selectedItemProperty().addListener((observable, oldUser, newUser) -> {
            if (newUser != null && !newUser.equals(currentUser)) {
                currentUser = newUser;
                friendsPage = 0;
                loadCurrentUser();
            }
        });
    }

    /**
     * Receives the services from StartApplication, subscribes to them and loads the data.
     * @param userService the user service
     * @param friendshipService the friendship service
     * @param requestService the friend request service
     */
    public void setServices(UserServiceImpl userService, FriendshipService friendshipService,
                            CererePrietenieService requestService) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.requestService = requestService;
        userService.addObserver(this);
        friendshipService.addObserver(this);
        requestService.addObserver(this);
        loadUsers();
        loadCurrentUser();
    }

    /**
     * Reloads everything after a service changed its data.
     * @param event the change made by a service
     */
    @Override
    public void update(EntityChangeEvent event) {
        if (currentUser != null && event.getData() instanceof User changed && changed.equals(currentUser)) {
            currentUser = switch (event.getType()) {
                case DELETE -> null;
                case UPDATE -> changed;
                case ADD -> currentUser;
            };
        }
        loadUsers();
        loadCurrentUser();
    }


    private void loadUsers() {
        try {
            Page<User> page = userService.findAllOnPage(usersPage, USERS_PAGE_SIZE);
            usersTotalPages = totalPages(page.getTotalNumberOfElements(), USERS_PAGE_SIZE);
            if (usersPage >= usersTotalPages) {   // e.g. the last user of the last page was deleted
                usersPage = usersTotalPages - 1;
                page = userService.findAllOnPage(usersPage, USERS_PAGE_SIZE);
            }
            usersModel.setAll(toList(page.getElementsOnPage()));
            usersPageLabel.setText("Pagina " + (usersPage + 1) + " din " + usersTotalPages);
            usersPreviousButton.setDisable(usersPage == 0);
            usersNextButton.setDisable(usersPage == usersTotalPages - 1);
            recipientBox.getItems().setAll(toList(userService.findAll()));
        } catch (RepositoryException e) {
            MessageAlert.showErrorMessage(window(), "Eroare la baza de date", e.getMessage());
        } catch (ServiceException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(window(), "Operatie invalida", e.getMessage());
        }
    }

    @FXML
    private void onUsersPrevious() {
        if (usersPage > 0) {
            usersPage--;
            loadUsers();
        }
    }

    @FXML
    private void onUsersNext() {
        if (usersPage < usersTotalPages - 1) {
            usersPage++;
            loadUsers();
        }
    }

    @FXML
    private void onAddUser() {
        openEditWindow(null, "Adauga utilizator");
    }

    @FXML
    private void onEditUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            openEditWindow(selected, "Modifica utilizator");
        }
    }

    @FXML
    private void onDeleteUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (!MessageAlert.confirm(window(), "Stergere utilizator",
                "Stergi utilizatorul " + fullName(selected) + " (id " + selected.getID() + ")?\n"
                        + "Se sterg si prieteniile si cererile lui.")) {
            return;
        }
        run(() -> userService.deleteUser(selected.getID()), "Stergere esuata");
    }

    private void openEditWindow(User user, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(MainController.class.getResource("edit-user-view.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            EditUserController controller = loader.getController();
            controller.setService(userService, user);
            dialog.initOwner(window());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle(title);
            dialog.setResizable(false);
            dialog.showAndWait();
        } catch (IOException e) {
            MessageAlert.showErrorMessage(window(), "Eroare", "Fereastra nu poate fi deschisa: " + e.getMessage());
        }
    }


    private void loadCurrentUser() {
        if (currentUser == null) {
            currentUserLabel.setText("Selecteaza un utilizator din tabel");
            friendsModel.clear();
            requestsModel.clear();
            friendsPageLabel.setText("");
            friendsPreviousButton.setDisable(true);
            friendsNextButton.setDisable(true);
            recipientBox.setDisable(true);
            return;
        }
        recipientBox.setDisable(false);
        currentUserLabel.setText("Utilizator curent: " + fullName(currentUser) + " (id " + currentUser.getID() + ")");
        try {
            Page<User> page = friendshipService.findFriendsOnPage(currentUser.getID(), friendsPage, FRIENDS_PAGE_SIZE);
            friendsTotalPages = totalPages(page.getTotalNumberOfElements(), FRIENDS_PAGE_SIZE);
            if (friendsPage >= friendsTotalPages) {
                friendsPage = friendsTotalPages - 1;
                page = friendshipService.findFriendsOnPage(currentUser.getID(), friendsPage, FRIENDS_PAGE_SIZE);
            }
            friendsModel.setAll(toList(page.getElementsOnPage()));
            friendsPageLabel.setText("Pagina " + (friendsPage + 1) + " din " + friendsTotalPages);
            friendsPreviousButton.setDisable(friendsPage == 0);
            friendsNextButton.setDisable(friendsPage == friendsTotalPages - 1);
            requestsModel.setAll(requestService.findReceived(currentUser.getID()));
            recipientBox.getItems().setAll(recipientBox.getItems().stream()
                    .filter(user -> !user.equals(currentUser))
                    .collect(Collectors.toList()));
        } catch (RepositoryException e) {
            MessageAlert.showErrorMessage(window(), "Eroare la baza de date", e.getMessage());
        } catch (ServiceException | IllegalArgumentException e) {
            MessageAlert.showErrorMessage(window(), "Operatie invalida", e.getMessage());
        }
    }

    @FXML
    private void onFriendsPrevious() {
        if (friendsPage > 0) {
            friendsPage--;
            loadCurrentUser();
        }
    }

    @FXML
    private void onFriendsNext() {
        if (friendsPage < friendsTotalPages - 1) {
            friendsPage++;
            loadCurrentUser();
        }
    }

    @FXML
    private void onSendRequest() {
        User recipient = recipientBox.getValue();
        if (currentUser == null || recipient == null) return;
        run(() -> requestService.sendRequest(currentUser.getID(), recipient.getID()), "Cererea nu a fost trimisa");
    }

    @FXML
    private void onAccept() {
        respond(true);
    }

    @FXML
    private void onReject() {
        respond(false);
    }

    private void respond(boolean accept) {
        CerereDTO selected = requestsTable.getSelectionModel().getSelectedItem();
        if (currentUser == null || selected == null) return;
        run(() -> requestService.respond(selected.id(), currentUser.getID(), accept), "Raspuns esuat");
    }

    private void run(Runnable action, String header) {
        try {
            action.run();
        } catch (ValidationException e) {
            MessageAlert.showErrorMessage(window(), header, "Date invalide: " + e.getMessage());
        } catch (RepositoryException e) {
            MessageAlert.showErrorMessage(window(), header, "Eroare la baza de date: " + e.getMessage());
        } catch (IllegalArgumentException | ServiceException e) {
            MessageAlert.showErrorMessage(window(), header, e.getMessage());
        }
    }

    private static int totalPages(int totalElements, int pageSize) {
        return Math.max(1, (totalElements + pageSize - 1) / pageSize);
    }

    private static <T> List<T> toList(Iterable<T> elements) {
        List<T> list = new ArrayList<>();
        elements.forEach(list::add);
        return list;
    }

    private static String fullName(User user) {
        return user.getFirstName() + " " + user.getLastName();
    }

    private Window window() {
        return usersTable.getScene() == null ? null : usersTable.getScene().getWindow();
    }
}
