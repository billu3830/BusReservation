package application;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class Login {
    
    @FXML private AnchorPane mainsection;
    @FXML private AnchorPane aboutsection;
    @FXML private AnchorPane contactsection;
    @FXML private AnchorPane adminloginsection;
    @FXML private AnchorPane usersection;
    
    @FXML private TextField adminusername;
    @FXML private PasswordField adminpassword;
    @FXML private TextField txtuser;
    @FXML private PasswordField userpassword;
    
    @FXML
    private void handleAdminLogin() {
        mainsection.setVisible(false);
        adminloginsection.setVisible(true);
    }
    
    @FXML
    private void handleUserLogin() {
        mainsection.setVisible(false);
        usersection.setVisible(true);
    }
    
    @FXML
    private void handleDesplayAbout() {
        mainsection.setVisible(false);
        aboutsection.setVisible(true);
    }
    
    @FXML
    private void handleDesplayContact() {
        mainsection.setVisible(false);
        contactsection.setVisible(true);
    }
    
    @FXML
    private void handleBack() {
        mainsection.setVisible(true);
        aboutsection.setVisible(false);
        contactsection.setVisible(false);
        adminloginsection.setVisible(false);
        usersection.setVisible(false);
    }
    
    @FXML
    private void handleAdminSignIn() {
        String username = adminusername.getText();
        String password = adminpassword.getText();
        
        // Simple validation
        if ("admin".equals(username) && "admin123".equals(password)) {
            try {
                Parent root = FXMLLoader.load(getClass().getResource("AdminBoard.fxml"));
                Stage stage = (Stage) adminusername.getScene().getWindow();
                stage.setScene(new Scene(root, 900, 700)); // Adjusted for AdminBoard size
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Login Failed");
            alert.setHeaderText("Invalid Credentials");
            alert.setContentText("Please check your username and password.");
            alert.showAndWait();
        }
    }
    
    @FXML
    private void handleSignIn() {
        String username = txtuser.getText();
        String password = userpassword.getText();
        
        // Simple validation
        if (!username.isEmpty() && !password.isEmpty()) {
            try {
                Parent root = FXMLLoader.load(getClass().getResource("UserBoard.fxml"));
                Stage stage = (Stage) txtuser.getScene().getWindow();
                stage.setScene(new Scene(root, 900, 700)); // Adjusted for UserBoard size
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Login Failed");
            alert.setHeaderText("Missing Information");
            alert.setContentText("Please enter both username and password.");
            alert.showAndWait();
        }
    }
    
    @FXML
    private void initialize() {
        // Set initial visibility
        mainsection.setVisible(true);
        aboutsection.setVisible(false);
        contactsection.setVisible(false);
        adminloginsection.setVisible(false);
        usersection.setVisible(false);
    }
}