package com.example.controllers;

import com.example.service.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.function.Consumer;

public class CommunityHubController {

    @FXML private Label  welcomeLabel;
    @FXML private Button adminTicketsBtn;

    private MainController mainController;
    private Stage primaryStage;

    public void setMainController(MainController mc) {
        this.mainController  = mc;
        this.primaryStage    = mc.getPrimaryStage();
        refreshUI();
    }

    @FXML
    public void initialize() {
        // refreshUI() is called from setMainController after injection
    }

    private void refreshUI() {
        var user = UserSession.getInstance().getCurrentUser();
        if (user != null && welcomeLabel != null) {
            welcomeLabel.setText("Welcome, " + user.getUsername()
                    + (user.isAdmin() ? "  [Admin]" : ""));
        }
        if (adminTicketsBtn != null) {
            boolean admin = UserSession.getInstance().isAdmin();
            adminTicketsBtn.setVisible(admin);
            adminTicketsBtn.setManaged(admin);
        }
    }

    // ── Navigation handlers ────────────────────────────────────────────────

    @FXML public void handleSendChallenge() {
        openSharedTask(SharedTaskController.Mode.SEND, "Send Challenge");
    }

    @FXML public void handleReceivedChallenges() {
        openSharedTask(SharedTaskController.Mode.INBOX, "Received Challenges");
    }

    @FXML public void handleSentChallenges() {
        openSharedTask(SharedTaskController.Mode.OUTBOX, "Sent Challenges");
    }

    @FXML public void handleCreateTicket() {
        openClaim(ClaimController.Mode.CREATE, "Create Support Ticket");
    }

    @FXML public void handleMyTickets() {
        openClaim(ClaimController.Mode.MY_TICKETS, "My Tickets");
    }

    @FXML public void handleAdminTickets() {
        if (!UserSession.getInstance().isAdmin()) return;
        openClaim(ClaimController.Mode.ADMIN, "Manage All Tickets");
    }

    @FXML public void handleVirtualRooms() {
        load("/views/RoomsView.fxml", "Virtual Rooms & Chat", 1100, 760, ctrl -> {
            if (ctrl instanceof RoomsController c) c.setMainController(mainController);
        });
    }

    @FXML public void handleBack() {
        mainController.showMainView();
    }

    // ── Helpers ────────────────────────────────────────────────────────────

    private void openSharedTask(SharedTaskController.Mode mode, String title) {
        load("/views/SharedTaskView.fxml", title, 960, 720, ctrl -> {
            if (ctrl instanceof SharedTaskController c) {
                c.setMainController(mainController);
                c.setMode(mode);
            }
        });
    }

    private void openClaim(ClaimController.Mode mode, String title) {
        load("/views/ClaimView.fxml", title, 980, 740, ctrl -> {
            if (ctrl instanceof ClaimController c) {
                c.setMainController(mainController);
                c.setMode(mode);
            }
        });
    }

    private void load(String fxml, String title, double w, double h, Consumer<Object> setup) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Parent root = loader.load();
            setup.accept(loader.getController());
            Scene scene = new Scene(root, w, h);
            try { scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm()); }
            catch (Exception ignored) {}
            primaryStage.setScene(scene);
            primaryStage.setTitle(title + " — MindForge");
            primaryStage.setResizable(true);
        } catch (IOException e) {
            e.printStackTrace();
            Alert a = new Alert(Alert.AlertType.ERROR);
            a.setTitle("Error"); a.setHeaderText(null);
            a.setContentText("Could not load: " + fxml + "\n" + e.getMessage());
            a.showAndWait();
        }
    }
}
