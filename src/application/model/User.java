package application.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class User {
    private final StringProperty username; // Keeping for display/legacy or just map to Name? Let's keep username as a
                                           // display name or ID
    private final StringProperty password;
    private final StringProperty role;
    private final StringProperty email;
    private final StringProperty fullName;

    public User(String username, String password, String role, String email, String fullName) {
        this.username = new SimpleStringProperty(username);
        this.password = new SimpleStringProperty(password);
        this.role = new SimpleStringProperty(role);
        this.email = new SimpleStringProperty(email);
        this.fullName = new SimpleStringProperty(fullName);
    }

    // Legacy constructor for backward compatibility if needed, or remove?
    // Let's overload it or update calls. Attempting generic constructor update.
    public User(String username, String password, String role) {
        this(username, password, role, "", "");
    }

    public String getUsername() {
        return username.get();
    }

    public void setUsername(String username) {
        this.username.set(username);
    }

    public StringProperty usernameProperty() {
        return username;
    }

    public String getPassword() {
        return password.get();
    }

    public void setPassword(String password) {
        this.password.set(password);
    }

    public StringProperty passwordProperty() {
        return password;
    }

    public String getRole() {
        return role.get();
    }

    public void setRole(String role) {
        this.role.set(role);
    }

    public StringProperty roleProperty() {
        return role;
    }

    public String getEmail() {
        return email.get();
    }

    public void setEmail(String email) {
        this.email.set(email);
    }

    public StringProperty emailProperty() {
        return email;
    }

    public String getFullName() {
        return fullName.get();
    }

    public void setFullName(String fullName) {
        this.fullName.set(fullName);
    }

    public StringProperty fullNameProperty() {
        return fullName;
    }
}
