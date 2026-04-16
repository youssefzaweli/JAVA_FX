package com.example.controllers;

import com.example.entity.User;
import com.example.service.UserService;
import com.example.service.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.util.Optional;

public class LoginController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    private Stage primaryStage;
    private UserService userService;

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    @FXML
    public void initialize() {
        userService = new UserService();
        errorLabel.setText("");
    }

    @FXML
    public void handleLogin() {
        String input    = usernameField.getText().trim();
        String password = passwordField.getText();

        if (input.isEmpty())    { errorLabel.setText("Username or email is required."); return; }
        if (password.isEmpty()) { errorLabel.setText("Password is required."); return; }

        // Try to find user by username first, then by email
        Optional<User> found = Optional.empty();
        try {
            found = userService.findByUsername(input);
            if (found.isEmpty()) {
                found = userService.findByEmail(input);
            }
        } catch (Exception e) {
            errorLabel.setText("DB error: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        if (found.isEmpty()) {
            errorLabel.setText("No account found for: " + input);
            return;
        }

        User user = found.get();
        String storedPassword = user.getPassword();

        if (storedPassword == null || storedPassword.isBlank()) {
            errorLabel.setText("Account has no password configured.");
            return;
        }

        boolean ok = verifyPassword(password, storedPassword);
        if (!ok) {
            errorLabel.setText("Wrong password.");
            return;
        }

        UserSession.getInstance().setCurrentUser(user);
        navigateToMain();
    }

    /**
     * Verifies a plaintext password against a stored hash.
     * Supports: BCrypt ($2y$, $2a$, $2b$), plain text.
     */
    private boolean verifyPassword(String plain, String stored) {
        if (stored.startsWith("$2y$") || stored.startsWith("$2a$") || stored.startsWith("$2b$")) {
            String normalized = stored.replace("$2y$", "$2a$");
            return BCrypt.checkpw(plain, normalized);
        }
        // Argon2 — not supported without native lib
        if (stored.startsWith("$argon2")) {
            errorLabel.setText("Argon2 hashed passwords are not supported. Please use a bcrypt account.");
            return false;
        }
        // Plain text fallback
        return plain.equals(stored);
    }

    private void navigateToMain() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/MainView.fxml"));
            Parent root = loader.load();
            MainController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 420, 420);
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.setTitle("MindForge");
            primaryStage.setResizable(true);
        } catch (IOException e) {
            errorLabel.setText("Error loading main view: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
