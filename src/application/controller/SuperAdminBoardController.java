package application.controller;

import application.database.DatabaseHandler;
import application.model.User;
import application.ValidationUtils;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class SuperAdminBoardController {

    @FXML
    private TextField adminNameTf;
    @FXML
    private TextField adminEmailTf;
    @FXML
    private TextField adminUserTf;
    @FXML
    private PasswordField adminPassTf;

    @FXML
    private TableView<User> adminTableView;
    @FXML
    private TableColumn<User, String> nameCol;
    @FXML
    private TableColumn<User, String> emailCol;
    @FXML
    private TableColumn<User, String> usernameCol;
    @FXML
    private TableColumn<User, String> roleCol;

    @FXML
    private void initialize() {
        nameCol.setCellValueFactory(cell -> cell.getValue().fullNameProperty());
        emailCol.setCellValueFactory(cell -> cell.getValue().emailProperty());
        usernameCol.setCellValueFactory(cell -> cell.getValue().usernameProperty());
        roleCol.setCellValueFactory(cell -> cell.getValue().roleProperty());
        loadAdmins();

        // Modern Real-time Visual Feedback
        addValidationListener(adminEmailTf, ValidationUtils::isValidEmail);
        addValidationListener(adminNameTf, name -> name != null && name.trim().length() >= 2);
        addValidationListener(adminPassTf, ValidationUtils::isValidPassword);
        addValidationListener(adminUserTf, user -> user != null && !user.trim().isEmpty());
    }

    private void addValidationListener(TextField field, java.util.function.Predicate<String> validator) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            updateStyle(field, validator.test(newVal));
        });
    }

    private void updateStyle(TextField field, boolean isValid) {
        if (field.getText().isEmpty()) {
            field.setStyle("");
        } else if (isValid) {
            field.setStyle("-fx-border-color: #20dfae; -fx-border-width: 2px; -fx-border-radius: 5px;");
        } else {
            field.setStyle("-fx-border-color: #f44336; -fx-border-width: 2px; -fx-border-radius: 5px;");
        }
    }

    private void loadAdmins() {
        ObservableList<User> admins = DatabaseHandler.getAllAdmins();
        adminTableView.setItems(admins);
    }

    @FXML
    private void handleAddAdmin() {
        String name = adminNameTf.getText().trim();
        String email = adminEmailTf.getText().trim();
        String username = adminUserTf.getText().trim();
        String password = adminPassTf.getText().trim();

        if (name.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please fill all fields.");
            return;
        }

        // Apply Validations
        email = email.trim();
        name = ValidationUtils.capitalize(name.trim());

        if (!ValidationUtils.isValidEmail(email)) {
            showAlert("Error", "Please enter a valid email address.");
            return;
        }

        if (DatabaseHandler.isUserExists(email)) {
            showAlert("Error", "Email already exists.");
            return;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            showAlert("Error", "Password must be between 6 and 8 characters.");
            return;
        }

        User user = new User(username, password, "admin", email, name);
        if (DatabaseHandler.registerUser(user)) {
            showAlert("Success", "Admin added successfully.");
            loadAdmins();
            adminNameTf.clear();
            adminEmailTf.clear();
            adminUserTf.clear();
            adminPassTf.clear();
        } else {
            showAlert("Error", "Failed to add admin.");
        }
    }

    @FXML
    private void handleDeleteAdmin() {
        User selected = adminTableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Error", "Please select an admin to delete.");
            return;
        }
        DatabaseHandler.deleteUser(selected.getUsername());
        loadAdmins();
        showAlert("Success", "Admin deleted.");
    }

    @FXML
    private void handleLogout() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/view/Login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) adminUserTf.getScene().getWindow();
            stage.setTitle("Bus Reservation System");
            stage.setScene(new Scene(root, 900, 700));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.show();
    }
}
