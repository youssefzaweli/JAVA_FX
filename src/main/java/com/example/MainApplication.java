package com.example;

import com.example.entity.User;
import com.example.service.UserSession;
import com.example.util.DemoUserSeeder;
import com.example.util.SchemaMigrator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApplication extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Keep DB schema aligned with desktop app entity names.
            SchemaMigrator.migrateAll();

            // ── Inject a hardcoded test user — no login screen needed ──────
            injectTestUser();
            // Seed additional users for challenge sharing demos.
            DemoUserSeeder.seedIfMissing();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/MainView.fxml"));
            Parent root = loader.load();

            com.example.controllers.MainController controller = loader.getController();
            controller.setPrimaryStage(primaryStage);

            Scene scene = new Scene(root, 460, 460);
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());

            primaryStage.setTitle("MindForge — Community Module");
            primaryStage.setScene(scene);
            primaryStage.setResizable(true);
            primaryStage.setMaximized(true);
            primaryStage.centerOnScreen();
            primaryStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                    javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Startup Error");
            alert.setHeaderText("Failed to start");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            System.exit(1);
        }
    }

    /**
     * Creates an in-memory admin test user and sets it as the current session user.
     * No database lookup — works even if the DB is empty.
     * The user id=1 is used so FK references work if a real user with id=1 exists.
     */
    private void injectTestUser() {
        User testUser = new User();
        testUser.setId(1);
        testUser.setUsername("admin");
        testUser.setEmail("admin@mindforge.com");
        testUser.setPassword("admin");
        testUser.setFirstName("Admin");
        testUser.setLastName("User");
        testUser.setRoles("[\"ROLE_ADMIN\",\"ROLE_USER\"]");
        UserSession.getInstance().setCurrentUser(testUser); }
       /* User testUser = new User();
        testUser.setId(2);
        testUser.setUsername("alice");
        testUser.setEmail("alice@mindforge.com");
        testUser.setPassword("alice123");
        testUser.setFirstName("Alice");
        testUser.setLastName("Johnson");
        testUser.setRoles("[\"ROLE_USER\"]");
        UserSession.getInstance().setCurrentUser(testUser);
    }*/

    public static void main(String[] args) {
        System.setProperty("prism.lcdtext", "false");
        launch(args);
    }
}
