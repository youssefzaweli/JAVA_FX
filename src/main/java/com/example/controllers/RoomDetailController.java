package com.example.controllers;

import com.example.service.UserSession;
import com.example.virtualrooms.dao.ChatMessageDAO;
import com.example.virtualrooms.dao.VirtualRoomDAO;
import com.example.entity.ChatMessage;
import com.example.entity.VirtualRoom;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class RoomDetailController {

    @FXML private Label roomNameLabel;
    @FXML private Label roomDescriptionLabel;
    @FXML private Label roomSubjectLabel;
    @FXML private Label roomStatusLabel;
    @FXML private Label roomCreatorLabel;
    @FXML private Label roomCreatedAtLabel;
    @FXML private Label roomCapacityLabel;

    @FXML private ListView<String> participantsListView;
    @FXML private VBox messagesVBox;
    @FXML private ScrollPane messagesScrollPane;

    @FXML private TextField messageField;
    @FXML private Button sendButton;
    @FXML private Button leaveRoomButton;
    @FXML private Button backButton;

    private final VirtualRoomDAO roomDAO = new VirtualRoomDAO();
    private final ChatMessageDAO messageDAO = new ChatMessageDAO();

    private MainController mainController;
    private int roomId;
    private Timeline refreshTimeline;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    public void setRoom(int roomId) {
        this.roomId = roomId;
        loadRoomData();
        startAutoRefresh();
    }

    @FXML
    public void initialize() {
        sendButton.setOnAction(e -> handleSendMessage());
    }

    @FXML
    private void handleSendMessage() {
        String content = messageField.getText() != null ? messageField.getText().trim() : "";
        if (content.isBlank()) {
            return;
        }

        int currentUserId = getCurrentUserId();
        if (currentUserId <= 0) {
            showAlert(Alert.AlertType.WARNING, "Chat", "Vous devez être connecté.");
            return;
        }

        if (!roomDAO.isUserParticipant(roomId, currentUserId)) {
            showAlert(Alert.AlertType.WARNING, "Chat", "Seuls les participants peuvent envoyer des messages.");
            return;
        }

        messageDAO.insert(roomId, currentUserId, content);
        messageField.clear();
        loadMessages();
    }

    @FXML
    private void handleLeaveRoom() {
        int currentUserId = getCurrentUserId();
        if (currentUserId <= 0) {
            showAlert(Alert.AlertType.WARNING, "Salle", "Vous devez être connecté.");
            return;
        }
        roomDAO.leaveRoom(roomId, currentUserId);
        showAlert(Alert.AlertType.INFORMATION, "Salle", "Vous avez quitté la salle.");
        handleBack();
    }

    @FXML
    private void handleBack() {
        stopAutoRefresh();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/RoomsView.fxml"));
            Parent root = loader.load();
            RoomsController controller = loader.getController();
            controller.setMainController(mainController);

            Stage stage = mainController != null ? mainController.getPrimaryStage() : (Stage) backButton.getScene().getWindow();
            Scene scene = new Scene(root, 1100, 760);
            scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("Virtual Rooms — MindForge");
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation", "Could not return to rooms: " + e.getMessage());
        }
    }

    private void loadRoomData() {
        Optional<VirtualRoom> roomOpt = roomDAO.findById(roomId, getCurrentUserId());
        if (roomOpt.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Salle", "Salle introuvable.");
            return;
        }
        VirtualRoom room = roomOpt.get();

        roomNameLabel.setText(room.getName());
        roomDescriptionLabel.setText(room.getDescription() == null || room.getDescription().isBlank() ? "-" : room.getDescription());
        roomSubjectLabel.setText(room.getSubject() == null || room.getSubject().isBlank() ? "-" : room.getSubject());
        roomStatusLabel.setText(room.getStatusLabel());
        roomCreatorLabel.setText(room.getCreatorName() == null || room.getCreatorName().isBlank() ? "Unknown" : room.getCreatorName());
        roomCreatedAtLabel.setText(room.getCreatedAt() != null ? room.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) : "-");
        roomCapacityLabel.setText(room.getCapacityLabel());

        loadParticipants(room);
        loadMessages();
    }

    private void loadParticipants(VirtualRoom room) {
        int me = getCurrentUserId();
        List<VirtualRoomDAO.ParticipantInfo> participants = roomDAO.findParticipants(roomId);
        List<String> rows = participants.stream().map(p -> {
            String suffix = "";
            if (room.getCreatorId() != null && room.getCreatorId() == p.getUserId()) {
                suffix += " [Creator]";
            }
            if (p.getUserId() == me) {
                suffix += " [You]";
            }
            return p.getDisplayName() + suffix;
        }).toList();
        participantsListView.getItems().setAll(rows);
    }

    private void loadMessages() {
        List<ChatMessage> messages = messageDAO.findByRoom(roomId);
        messagesVBox.getChildren().clear();

        int me = getCurrentUserId();
        for (ChatMessage msg : messages) {
            boolean mine = msg.getSender() != null && msg.getSender().getId() == me;
            HBox row = new HBox();
            row.setAlignment(mine ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);

            VBox bubble = new VBox(2);
            bubble.getStyleClass().add("chat-bubble");
            bubble.getStyleClass().add(mine ? "chat-bubble-me" : "chat-bubble-other");

            Label sender = new Label(msg.getSender() != null && msg.getSender().getUsername() != null ? msg.getSender().getUsername() : "Unknown");
            sender.getStyleClass().add("chat-sender");
            Label content = new Label(msg.getContent());
            content.setWrapText(true);
            content.getStyleClass().add("chat-content");
            Label time = new Label(msg.getCreatedAt() != null
                    ? msg.getCreatedAt().format(DateTimeFormatter.ofPattern("HH:mm"))
                    : "");
            time.getStyleClass().add("chat-time");

            bubble.getChildren().addAll(sender, content, time);
            row.getChildren().add(bubble);
            messagesVBox.getChildren().add(row);
        }

        messagesScrollPane.layout();
        messagesScrollPane.setVvalue(1.0);
    }

    private void startAutoRefresh() {
        stopAutoRefresh();
        refreshTimeline = new Timeline(new KeyFrame(Duration.seconds(3), e -> loadMessages()));
        refreshTimeline.setCycleCount(Timeline.INDEFINITE);
        refreshTimeline.play();
    }

    private void stopAutoRefresh() {
        if (refreshTimeline != null) {
            refreshTimeline.stop();
            refreshTimeline = null;
        }
    }

    private int getCurrentUserId() {
        var user = UserSession.getInstance().getCurrentUser();
        return user != null ? user.getId() : -1;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
