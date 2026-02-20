package application.controller;

import application.database.DatabaseHandler;
import application.model.User;
import application.ValidationUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class LoginController {

    @FXML
    private AnchorPane loginForm;
    @FXML
    private AnchorPane signupForm;

    // Login Fields
    @FXML
    private TextField loginEmail;
    @FXML
    private PasswordField loginPassword;

    // SignUp Fields
    @FXML
    private TextField signupFullName;
    @FXML
    private TextField signupEmail;
    @FXML
    private PasswordField signupPassword;
    @FXML
    private PasswordField signupConfirmPassword;

    @FXML
    private void handleLogin() {
        String email = loginEmail.getText().trim();
        String password = loginPassword.getText().trim();

        System.out.println("DEBUG: handleLogin called with Email: " + email + ", Password: " + password);

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Login Error", "Please enter email and password.");
            return;
        }

        String role = DatabaseHandler.validateLogin(email, password);
        System.out.println("DEBUG: validateLogin returned role: " + role);

        if (role != null) {
            System.out.println("DEBUG: Role found. Switching scene...");
            switch (role) {
                case "superadmin":
                    loadScene("SuperAdminBoard.fxml", "Super Admin Dashboard");
                    break;
                case "admin":
                    loadScene("AdminBoard.fxml", "Admin Dashboard");
                    break;
                case "user":
                    UserBoardController.currentUser = email; // Using email as ID
                    loadScene("UserBoard.fxml", "User Dashboard");
                    break;
                default:
                    System.out.println("DEBUG: Unknown role encountered: " + role);
                    showAlert("Login Error", "Unknown role: " + role);
            }
        } else {
            System.out.println("DEBUG: Login failed. Invalid credentials.");
            showAlert("Login Failed", "Invalid Email or Password.");
        }
    }

    @FXML
    private void handleSignUp() {
        System.out.println("DEBUG: handleSignUp called.");
        String fullName = signupFullName.getText();
        String email = signupEmail.getText();
        String password = signupPassword.getText();
        String confirm = signupConfirmPassword.getText();

        if (fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showAlert("Sign Up Error", "Please fill all fields.");
            return;
        }

        // Apply Validations
        email = email.trim();
        fullName = ValidationUtils.capitalize(fullName.trim());

        if (!ValidationUtils.isValidEmail(email)) {
            showAlert("Sign Up Error", "Please enter a valid email address (e.g., user@example.com).");
            signupEmail.requestFocus();
            return;
        }

        if (fullName.length() < 2) {
            showAlert("Sign Up Error", "Full Name is too short.");
            signupFullName.requestFocus();
            return;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            showAlert("Sign Up Error", "Password must be between 6 and 8 characters long.");
            signupPassword.requestFocus();
            return;
        }

        if (!password.equals(confirm)) {
            showAlert("Sign Up Error", "Passwords do not match.");
            return;
        }

        if (DatabaseHandler.isUserExists(email)) {
            showAlert("Sign Up Error", "Email already registered for an account.");
            return;
        }

        // Username is optional or same as email for now
        User newUser = new User(email, password, "user", email, fullName);
        System.out.println("DEBUG: Attempting to register user: " + email);
        if (DatabaseHandler.registerUser(newUser)) {
            System.out.println("DEBUG: Registration successful.");
            showAlert("Success", "Account created! Please login.");
            showLogin(); // Switch back to login
        } else {
            System.out.println("DEBUG: Registration failed (DatabaseHandler returned false).");
            showAlert("Sign Up Error", "Registration failed.");
        }
    }

    @FXML
    private void showSignUp() {
        loginForm.setVisible(false);
        signupForm.setVisible(true);
    }

    @FXML
    private void showLogin() {
        signupForm.setVisible(false);
        loginForm.setVisible(true);
    }

    private void loadScene(String fxmlFile, String title) {
        System.out.println("DEBUG: loadScene called for: " + fxmlFile);
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/application/view/" + fxmlFile));
            Parent root = loader.load();
            Stage stage = (Stage) loginEmail.getScene().getWindow();
            stage.setTitle(title);
            stage.setScene(new Scene(root, 900, 700));
            stage.centerOnScreen();
            System.out.println("DEBUG: loadScene successful for " + fxmlFile);
        } catch (Throwable e) {
            e.printStackTrace();
            System.err.println("CRITICAL ERROR in loadScene: " + e.getMessage());
            Throwable cause = e.getCause();
            String causeMsg = (cause != null) ? cause.getMessage() : "Unknown cause";
            showAlert("Navigation Error",
                    "Failed to load " + title + ".\nError: " + e.getMessage() + "\nCause: " + causeMsg);
        }
    }

    private void showAlert(String title, String message) {
        System.out.println("DEBUG: Showing Alert: " + title + " - " + message);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void initialize() {
        showLogin(); // Default view

        // Modern Real-time Visual Feedback
        addValidationListener(signupEmail, ValidationUtils::isValidEmail);
        addValidationListener(signupFullName, name -> name != null && name.trim().length() >= 2);
        addValidationListener(signupPassword, ValidationUtils::isValidPassword);

        // Confirm password listener
        signupConfirmPassword.textProperty().addListener((obs, oldVal, newVal) -> {
            updateStyle(signupConfirmPassword, newVal.equals(signupPassword.getText()));
        });
    }

    /**
     * Helper to add a validation listener to a control.
     */
    private void addValidationListener(TextField field, java.util.function.Predicate<String> validator) {
        field.textProperty().addListener((obs, oldVal, newVal) -> {
            updateStyle(field, validator.test(newVal));
        });
    }

    private void updateStyle(TextField field, boolean isValid) {
        if (field.getText().isEmpty()) {
            field.setStyle(""); // Default
        } else if (isValid) {
            field.setStyle("-fx-border-color: #20dfae; -fx-border-width: 2px; -fx-border-radius: 5px;"); // Modern Green
        } else {
            field.setStyle("-fx-border-color: #f44336; -fx-border-width: 2px; -fx-border-radius: 5px;"); // Modern Red
        }
    }
}
