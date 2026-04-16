package com.example.controllers;

import com.example.entity.Claim;
import com.example.entity.Claim.ClaimPriority;
import com.example.entity.Claim.ClaimStatus;
import com.example.entity.User;
import com.example.service.ClaimService;
import com.example.service.UserService;
import com.example.service.UserSession;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Optional;

public class ClaimController {

    public enum Mode { CREATE, MY_TICKETS, ADMIN }

    // ── Table ──────────────────────────────────────────────────────────────
    @FXML private TableView<Claim> claimTable;
    @FXML private TableColumn<Claim, Integer> idColumn;
    @FXML private TableColumn<Claim, String>  titleColumn;
    @FXML private TableColumn<Claim, String>  statusColumn;
    @FXML private TableColumn<Claim, String>  priorityColumn;
    @FXML private TableColumn<Claim, String>  createdByColumn;
    @FXML private TableColumn<Claim, String>  assignedToColumn;
    @FXML private TableColumn<Claim, String>  createdAtColumn;
    @FXML private TableColumn<Claim, Void>    actionsColumn;

    // ── Form ───────────────────────────────────────────────────────────────
    @FXML private Label              screenTitle;
    @FXML private Label              screenSubtitle;
    @FXML private Label              modeBadge;
    @FXML private TextField          titleField;
    @FXML private TextArea           descriptionArea;
    @FXML private ComboBox<ClaimStatus>   statusComboBox;
    @FXML private ComboBox<ClaimPriority> priorityComboBox;
    @FXML private ComboBox<User>     createdByComboBox;
    @FXML private ComboBox<User>     assignedToComboBox;
    @FXML private TextArea           adminNotesArea;
    @FXML private VBox               statusSection;
    @FXML private VBox               formCard;
    @FXML private VBox               sidebarPanel;

    // ── Admin filter bar ───────────────────────────────────────────────────
    @FXML private HBox               filterBar;
    @FXML private TextField          searchField;
    @FXML private ComboBox<ClaimStatus>   filterStatus;
    @FXML private ComboBox<ClaimPriority> filterPriority;
    @FXML private ComboBox<User>     filterAssignee;
    @FXML private Button             searchBtn;
    @FXML private Button             clearFilterBtn;

    // ── Stats bar (admin) ──────────────────────────────────────────────────
    @FXML private HBox   statsBar;
    @FXML private Label  statTotal;
    @FXML private Label  statOpen;
    @FXML private Label  statInProgress;
    @FXML private Label  statResolved;
    @FXML private Label  statClosed;

    // ── Admin-only form fields ─────────────────────────────────────────────
    @FXML private VBox   adminSection;
    @FXML private VBox   createdBySection;

    // ── Buttons ────────────────────────────────────────────────────────────
    @FXML private Button addButton;
    @FXML private Button myTicketsButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;
    @FXML private Button backButton;

    // ── State ──────────────────────────────────────────────────────────────
    private ClaimService claimService;
    private UserService  userService;
    private MainController mainController;
    private ObservableList<Claim> claimList;
    private Integer lastTicketCreatorId;
    private Mode mode = Mode.MY_TICKETS;

    // ── Wiring ─────────────────────────────────────────────────────────────
    public void setMainController(MainController mc) { this.mainController = mc; }

    public void setMode(Mode mode) {
        this.mode = mode;
        applyMode();
    }

    @FXML
    public void initialize() {
        claimService = new ClaimService();
        userService  = new UserService();
        setupTableColumns();
        setupComboBoxes();
        loadUsers();
        styleSidebarNavigation();
        setupTableSelectionListener();
        // mode applied later via setMode(); default load
        applyMode();
    }

    private void styleSidebarNavigation() {
        if (sidebarPanel == null) return;
        for (var n : sidebarPanel.getChildren()) {
            if (!(n instanceof Button b)) continue;
            boolean active = b.getText() != null && b.getText().toLowerCase().contains("community claims");
            applySidebarButtonStyle(b, active ? "active" : "base");
            if (!active) {
                b.setOnMouseEntered(e -> applySidebarButtonStyle(b, "hover"));
                b.setOnMouseExited(e -> applySidebarButtonStyle(b, "base"));
            }
        }
    }

    private void applySidebarButtonStyle(Button b, String mode) {
        if (b == null) return;
        switch (mode) {
            case "active" -> b.setStyle("-fx-background-color: rgba(110, 88, 255, 0.22); -fx-border-color: #6e58ff; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: #dfd6ff; -fx-alignment: CENTER_LEFT; -fx-padding: 10 12; -fx-font-weight: 700;");
            case "hover" -> b.setStyle("-fx-background-color: rgba(79, 141, 249, 0.16); -fx-border-color: #4f8df9; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: #dce7ff; -fx-alignment: CENTER_LEFT; -fx-padding: 10 12;");
            default -> b.setStyle("-fx-background-color: transparent; -fx-text-fill: #c8d3ea; -fx-alignment: CENTER_LEFT; -fx-padding: 10 12; -fx-background-radius: 8;");
        }
    }

    // ── Mode logic ─────────────────────────────────────────────────────────
    private void applyMode() {
        if (screenTitle == null) return; // not yet injected
        User me = UserSession.getInstance().getCurrentUser();

        switch (mode) {
            case CREATE -> {
                screenTitle.setText("Create Support Ticket");
                if (screenSubtitle != null) {
                    screenSubtitle.setText("Submit a support request to the team.");
                    screenSubtitle.setVisible(true);
                    screenSubtitle.setManaged(true);
                }
                if (modeBadge != null) { modeBadge.setVisible(false); modeBadge.setManaged(false); }
                if (sidebarPanel != null) { sidebarPanel.setVisible(false); sidebarPanel.setManaged(false); }
                showActionsColumn(false);
                showClaimTable(false);
                showFilterBar(false);
                showStatsBar(false);
                showAdminSection(false);
                showCreatedBySection(false);
                showStatusSection(false);
                if (formCard != null) { formCard.setVisible(true); formCard.setManaged(true); }
                addButton.setVisible(true); addButton.setManaged(true);
                if (myTicketsButton != null) { myTicketsButton.setVisible(true); myTicketsButton.setManaged(true); myTicketsButton.setDisable(false); }
                updateButton.setVisible(false); updateButton.setManaged(false);
                deleteButton.setVisible(false); deleteButton.setManaged(false);
                if (clearButton != null) { clearButton.setVisible(true); clearButton.setManaged(true); }
                if (clearButton != null) clearButton.setText("Clear");
                if (backButton != null) { backButton.setVisible(true); backButton.setManaged(true); }
                // Pre-fill creator
                if (me != null) { createdByComboBox.setValue(me); createdByComboBox.setDisable(true); }
                if (priorityComboBox != null && priorityComboBox.getValue() == null) priorityComboBox.setValue(ClaimPriority.MEDIUM);
                if (statusComboBox != null && statusComboBox.getValue() == null) statusComboBox.setValue(ClaimStatus.OPEN);
                loadClaims();
            }
            case MY_TICKETS -> {
                screenTitle.setText("My Tickets");
                if (screenSubtitle != null) {
                    screenSubtitle.setText("Tickets you have submitted.");
                    screenSubtitle.setVisible(true);
                    screenSubtitle.setManaged(true);
                }
                if (modeBadge != null) { modeBadge.setVisible(false); modeBadge.setManaged(false); }
                if (sidebarPanel != null) { sidebarPanel.setVisible(false); sidebarPanel.setManaged(false); }
                showActionsColumn(true);
                showClaimTable(true);
                showFilterBar(false);
                showStatsBar(false);
                showAdminSection(false);
                showCreatedBySection(false);
                showStatusSection(false);
                if (formCard != null) { formCard.setVisible(false); formCard.setManaged(false); }
                addButton.setVisible(false); addButton.setManaged(false);
                if (myTicketsButton != null) { myTicketsButton.setVisible(false); myTicketsButton.setManaged(false); }
                updateButton.setVisible(false); updateButton.setManaged(false);
                deleteButton.setVisible(false); deleteButton.setManaged(false);
                if (clearButton != null) { clearButton.setVisible(false); clearButton.setManaged(false); }
                if (clearButton != null) clearButton.setText("Clear");
                if (backButton != null) { backButton.setVisible(true); backButton.setManaged(true); }
                if (me != null) { createdByComboBox.setValue(me); createdByComboBox.setDisable(true); }
                if (priorityComboBox != null && priorityComboBox.getValue() == null) priorityComboBox.setValue(ClaimPriority.MEDIUM);
                if (statusComboBox != null && statusComboBox.getValue() == null) statusComboBox.setValue(ClaimStatus.OPEN);
                loadClaims();
            }
            case ADMIN -> {
                screenTitle.setText("Gestion des Tickets de Support");
                if (screenSubtitle != null) {
                    screenSubtitle.setText("Vue d'administration des demandes de support.");
                    screenSubtitle.setVisible(true);
                    screenSubtitle.setManaged(true);
                }
                if (modeBadge != null) { modeBadge.setVisible(true); modeBadge.setManaged(true); }
                if (sidebarPanel != null) { sidebarPanel.setVisible(true); sidebarPanel.setManaged(true); }
                showActionsColumn(true);
                showClaimTable(true);
                showFilterBar(true);
                showStatsBar(false);
                showAdminSection(true);
                showCreatedBySection(true);
                showStatusSection(true);
                if (formCard != null) { formCard.setVisible(false); formCard.setManaged(false); }
                addButton.setVisible(false); addButton.setManaged(false);
                if (myTicketsButton != null) { myTicketsButton.setVisible(false); myTicketsButton.setManaged(false); }
                updateButton.setVisible(true); updateButton.setManaged(true);
                deleteButton.setVisible(true); deleteButton.setManaged(true);
                if (clearButton != null) {
                    clearButton.setText("Cancel");
                    clearButton.setVisible(true);
                    clearButton.setManaged(true);
                }
                if (backButton != null) { backButton.setVisible(true); backButton.setManaged(true); }
                createdByComboBox.setDisable(false);
                if (filterStatus != null) filterStatus.setValue(null);
                if (filterPriority != null) filterPriority.setValue(null);
                loadClaims();
                refreshStats();
            }
        }
    }

    private void showClaimTable(boolean v) {
        if (claimTable != null) { claimTable.setVisible(v); claimTable.setManaged(v); }
    }

    private void showActionsColumn(boolean v) {
        if (actionsColumn != null) actionsColumn.setVisible(v);
    }

    private void showFilterBar(boolean v)  { if (filterBar    != null) { filterBar.setVisible(v);    filterBar.setManaged(v); } }
    private void showStatsBar(boolean v)   { if (statsBar     != null) { statsBar.setVisible(v);     statsBar.setManaged(v); } }
    private void showAdminSection(boolean v){ if (adminSection != null) { adminSection.setVisible(v); adminSection.setManaged(v); } }
    private void showCreatedBySection(boolean v){ if (createdBySection != null) { createdBySection.setVisible(v); createdBySection.setManaged(v); } }
    private void showStatusSection(boolean v){ if (statusSection != null) { statusSection.setVisible(v); statusSection.setManaged(v); } }

    // ── Table setup ────────────────────────────────────────────────────────
    private void setupTableColumns() {
        claimTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        claimTable.setMinHeight(320);
        claimTable.setRowFactory(tv -> {
            TableRow<Claim> row = new TableRow<>();
            row.setStyle("-fx-background-color: rgba(255,255,255,0.02);");
            row.hoverProperty().addListener((obs, wasHover, isHover) -> {
                if (row.isEmpty() || row.isSelected()) return;
                row.setStyle(isHover
                        ? "-fx-background-color: rgba(110, 88, 255, 0.16);"
                        : "-fx-background-color: rgba(255,255,255,0.02);");
            });
            return row;
        });
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        statusColumn.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatus().name()));
        priorityColumn.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getPriority().name()));
        createdByColumn.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getCreatedBy() != null ? cd.getValue().getCreatedBy().getUsername() : ""));
        assignedToColumn.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getAssignedTo() != null ? cd.getValue().getAssignedTo().getUsername() : "Unassigned"));
        createdAtColumn.setCellValueFactory(cd -> new SimpleStringProperty(
                ValidationUtils.formatDate(cd.getValue().getCreatedAt())));

        if (actionsColumn != null) {
            actionsColumn.setCellFactory(col -> new TableCell<>() {
                private final Button viewBtn = new Button("Voir");
                private final Button editBtn = new Button("Modifier");
                private final Button deleteBtn = new Button("Supprimer");
                private final HBox adminBox = new HBox(6, viewBtn, editBtn);
                private final HBox myTicketsBox = new HBox(6, editBtn, deleteBtn);

                {
                    viewBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #4f8df9; -fx-border-color: #4f8df9; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: 700;");
                    editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #7e56ff; -fx-border-color: #7e56ff; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: 700;");
                    deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #ff6b86; -fx-border-color: #ff6b86; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: 700;");
                    viewBtn.setOnMouseEntered(e -> viewBtn.setStyle("-fx-background-color: rgba(79,141,249,0.16); -fx-text-fill: #87b3ff; -fx-border-color: #62a1ff; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: 700;"));
                    viewBtn.setOnMouseExited(e -> viewBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #4f8df9; -fx-border-color: #4f8df9; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: 700;"));
                    editBtn.setOnMouseEntered(e -> editBtn.setStyle("-fx-background-color: rgba(126,86,255,0.16); -fx-text-fill: #a88dff; -fx-border-color: #8c68ff; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: 700;"));
                    editBtn.setOnMouseExited(e -> editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #7e56ff; -fx-border-color: #7e56ff; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: 700;"));
                    deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-background-color: rgba(255,107,134,0.16); -fx-text-fill: #ff8fa3; -fx-border-color: #ff7a92; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: 700;"));
                    deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #ff6b86; -fx-border-color: #ff6b86; -fx-border-radius: 10; -fx-background-radius: 10; -fx-font-size: 11px; -fx-font-weight: 700;"));
                    viewBtn.setOnAction(e -> {
                        Claim c = getCurrentClaim();
                        showClaimDetails(c);
                    });
                    editBtn.setOnAction(e -> {
                        Claim c = getCurrentClaim();
                        if (mode == Mode.ADMIN) {
                            openAdminEditor(c);
                        } else {
                            openMyTicketEditor(c);
                        }
                    });
                    deleteBtn.setOnAction(e -> {
                        Claim c = getCurrentClaim();
                        if (mode == Mode.ADMIN) {
                            if (!UserSession.getInstance().isAdmin()) return;
                            deleteClaim(c);
                        } else {
                            deleteClaim(c);
                        }
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty) {
                        setGraphic(null);
                        return;
                    }
                    if (mode == Mode.ADMIN) {
                        setGraphic(adminBox);
                    } else if (mode == Mode.MY_TICKETS) {
                        setGraphic(myTicketsBox);
                    } else {
                        setGraphic(null);
                    }
                }

                private Claim getCurrentClaim() {
                    return getTableRow() == null ? null : getTableRow().getItem();
                }
            });
        }

        // Color-code status
        statusColumn.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "OPEN"        -> "-fx-text-fill: #c6b7ff; -fx-font-weight: 700; -fx-background-color: rgba(124,77,255,0.26); -fx-background-radius: 999; -fx-padding: 3 10; -fx-alignment: CENTER;";
                    case "IN_PROGRESS" -> "-fx-text-fill: #8fc4ff; -fx-font-weight: 700; -fx-background-color: rgba(57,132,255,0.24); -fx-background-radius: 999; -fx-padding: 3 10; -fx-alignment: CENTER;";
                    case "RESOLVED"    -> "-fx-text-fill: #8df0b8; -fx-font-weight: 700; -fx-background-color: rgba(39,183,111,0.24); -fx-background-radius: 999; -fx-padding: 3 10; -fx-alignment: CENTER;";
                    case "CLOSED"      -> "-fx-text-fill: #b7c2d3; -fx-font-weight: 700; -fx-background-color: rgba(116,133,161,0.24); -fx-background-radius: 999; -fx-padding: 3 10; -fx-alignment: CENTER;";
                    default -> "";
                });
            }
        });

        // Color-code priority
        priorityColumn.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "CRITICAL" -> "-fx-text-fill: #ffb7c5; -fx-font-weight: 700; -fx-background-color: rgba(218,61,98,0.28); -fx-background-radius: 999; -fx-padding: 3 10; -fx-alignment: CENTER;";
                    case "HIGH"     -> "-fx-text-fill: #ffd0a2; -fx-font-weight: 700; -fx-background-color: rgba(235,125,47,0.28); -fx-background-radius: 999; -fx-padding: 3 10; -fx-alignment: CENTER;";
                    case "MEDIUM"   -> "-fx-text-fill: #ffe89e; -fx-font-weight: 700; -fx-background-color: rgba(225,181,42,0.28); -fx-background-radius: 999; -fx-padding: 3 10; -fx-alignment: CENTER;";
                    case "LOW"      -> "-fx-text-fill: #b9f8c7; -fx-font-weight: 700; -fx-background-color: rgba(58,180,103,0.24); -fx-background-radius: 999; -fx-padding: 3 10; -fx-alignment: CENTER;";
                    default -> "";
                });
            }
        });
    }

    private void setupComboBoxes() {
        statusComboBox.setItems(FXCollections.observableArrayList(ClaimStatus.values()));
        priorityComboBox.setItems(FXCollections.observableArrayList(ClaimPriority.values()));
        if (filterStatus != null) {
            ObservableList<ClaimStatus> statusItems = FXCollections.observableArrayList();
            statusItems.add(null); // null means "Tous"
            statusItems.addAll(ClaimStatus.values());
            filterStatus.setItems(statusItems);
            filterStatus.setConverter(new StringConverter<>() {
                @Override
                public String toString(ClaimStatus object) {
                    return object == null ? "Tous" : object.name();
                }

                @Override
                public ClaimStatus fromString(String string) {
                    if (string == null || string.isBlank() || "Tous".equalsIgnoreCase(string.trim())) {
                        return null;
                    }
                    return ClaimStatus.valueOf(string.trim());
                }
            });
            filterStatus.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(ClaimStatus item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : (item == null ? "Tous" : item.name()));
                }
            });
            filterStatus.getSelectionModel().selectFirst();
        }
        if (filterPriority != null) {
            ObservableList<ClaimPriority> priorityItems = FXCollections.observableArrayList();
            priorityItems.add(null); // null means "Tous"
            priorityItems.addAll(ClaimPriority.values());
            filterPriority.setItems(priorityItems);
            filterPriority.setConverter(new StringConverter<>() {
                @Override
                public String toString(ClaimPriority object) {
                    return object == null ? "Tous" : object.name();
                }

                @Override
                public ClaimPriority fromString(String string) {
                    if (string == null || string.isBlank() || "Tous".equalsIgnoreCase(string.trim())) {
                        return null;
                    }
                    return ClaimPriority.valueOf(string.trim());
                }
            });
            filterPriority.setButtonCell(new ListCell<>() {
                @Override
                protected void updateItem(ClaimPriority item, boolean empty) {
                    super.updateItem(item, empty);
                    setText(empty ? null : (item == null ? "Tous" : item.name()));
                }
            });
            filterPriority.getSelectionModel().selectFirst();
        }
    }

    private void loadUsers() {
        List<User> users = userService.findAll();
        createdByComboBox.setItems(FXCollections.observableArrayList(users));
        assignedToComboBox.setItems(FXCollections.observableArrayList(users));
        if (filterAssignee != null) filterAssignee.setItems(FXCollections.observableArrayList(users));
    }

    private void loadClaims() {
        List<Claim> claims;
        User me = resolveCurrentDbUser();
        User sessionUser = UserSession.getInstance().getCurrentUser();
        String sessionUsername = sessionUser != null ? sessionUser.getUsername() : null;
        String sessionEmail = sessionUser != null ? sessionUser.getEmail() : null;
        Integer creatorId = me != null ? me.getId() : lastTicketCreatorId;
        try {
            if (mode == Mode.ADMIN) {
                claims = claimService.search(null, null, null, null);
            } else {
                claims = claimService.findMyTicketsByIdentity(
                        creatorId,
                        sessionUsername,
                        sessionEmail);
            }
        } catch (Exception e) {
            System.err.println("loadClaims error: " + e.getMessage());
            claims = List.of();
        }
        System.out.println("Claim load: mode=" + mode + ", creatorId=" + creatorId + ", count=" + claims.size());
        claimList = FXCollections.observableArrayList(claims);
        claimTable.setItems(claimList);
    }

    private void setupTableSelectionListener() {
        claimTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, sel) -> { if (sel != null) populateForm(sel); });
    }

    private void populateForm(Claim c) {
        titleField.setText(c.getTitle());
        descriptionArea.setText(c.getDescription() != null ? c.getDescription() : "");
        statusComboBox.setValue(c.getStatus());
        priorityComboBox.setValue(c.getPriority());
        createdByComboBox.setValue(c.getCreatedBy());
        assignedToComboBox.setValue(c.getAssignedTo());
        if (adminNotesArea != null) adminNotesArea.setText(c.getAdminNotes() != null ? c.getAdminNotes() : "");
    }

    private void showClaimDetails(Claim c) {
        if (c == null) return;
        String creator = c.getCreatedBy() != null ? c.getCreatedBy().getUsername() : "N/A";
        String assigned = c.getAssignedTo() != null ? c.getAssignedTo().getUsername() : "Unassigned";
        String when = ValidationUtils.formatDate(c.getCreatedAt());
        String details = "ID: " + c.getId() + "\n"
                + "Title: " + c.getTitle() + "\n"
                + "Status: " + c.getStatus() + "\n"
                + "Priority: " + c.getPriority() + "\n"
                + "Creator: " + creator + "\n"
                + "Assigned: " + assigned + "\n"
                + "Created At: " + when + "\n\n"
                + "Description:\n" + (c.getDescription() != null ? c.getDescription() : "");
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Ticket Details");
        a.setHeaderText("Ticket #" + c.getId());
        a.setContentText(details);
        a.showAndWait();
    }

    private void openAdminEditor(Claim c) {
        if (c == null) return;
        claimTable.getSelectionModel().select(c);
        populateForm(c);
        if (formCard != null) {
            formCard.setVisible(true);
            formCard.setManaged(true);
        }
    }

    private void openMyTicketEditor(Claim c) {
        if (c == null) return;
        if (!canModifyOwnClaim(c)) return;
        claimTable.getSelectionModel().select(c);
        populateForm(c);
        if (formCard != null) {
            formCard.setVisible(true);
            formCard.setManaged(true);
        }
        if (addButton != null) { addButton.setVisible(false); addButton.setManaged(false); }
        if (updateButton != null) { updateButton.setVisible(true); updateButton.setManaged(true); }
        if (deleteButton != null) { deleteButton.setVisible(false); deleteButton.setManaged(false); }
        if (clearButton != null) { clearButton.setVisible(true); clearButton.setManaged(true); }
    }

    // ── CRUD handlers ──────────────────────────────────────────────────────
    @FXML
    public void handleAddButton() {
        if (!validateForm()) return;
        try {
            Claim claim = new Claim();
            claim.setTitle(titleField.getText().trim());
            claim.setDescription(descriptionArea.getText().trim());
            claim.setStatus(statusComboBox.getValue() != null ? statusComboBox.getValue() : ClaimStatus.OPEN);
            claim.setPriority(priorityComboBox.getValue() != null ? priorityComboBox.getValue() : ClaimPriority.MEDIUM);

            // Resolve creator: admin mode uses combobox; otherwise use session user or first DB user
            User creator;
            if (mode == Mode.ADMIN && createdByComboBox.getValue() != null) {
                creator = createdByComboBox.getValue();
            } else {
                creator = resolveDbUser();
            }
            if (creator == null) { showError("No users found in database. Please add a user first."); return; }
            lastTicketCreatorId = creator.getId();
            claim.setCreatedBy(creator);

            if (claimService.existsActiveDuplicateTitle(claim.getTitle(), creator)) {
                showError("A similar active ticket already exists with this title.");
                return;
            }

            if (mode == Mode.ADMIN) {
                claim.setAssignedTo(assignedToComboBox.getValue());
                if (adminNotesArea != null && ValidationUtils.isNotEmpty(adminNotesArea.getText()))
                    claim.setAdminNotes(adminNotesArea.getText().trim());
            }
            claimService.save(claim);
            if (mode != Mode.ADMIN) {
                setMode(Mode.MY_TICKETS);
                if (creator != null) {
                    lastTicketCreatorId = creator.getId();
                }
            }
            loadClaims();
            clearForm();
            if (mode == Mode.ADMIN) refreshStats();
            showSuccess("Ticket created successfully!");
        } catch (Exception e) { showError("Error creating ticket: " + e.getMessage()); }
    }

    /** Resolve current user in DB (id first, then username/email). No fallback to another account. */
    private User resolveDbUser() {
        return resolveCurrentDbUser();
    }

    private User resolveCurrentDbUser() {
        User me = UserSession.getInstance().getCurrentUser();
        if (me == null) return null;

        if (me.getId() > 0) {
            try {
                var found = userService.findById(me.getId());
                if (found.isPresent()) {
                    lastTicketCreatorId = found.get().getId();
                    syncSessionUserIdentity(me, found.get());
                    return found.get();
                }
            } catch (Exception ignored) {}
        }

        try {
            List<User> all = userService.findAll();
            for (User u : all) {
                boolean sameUsername = me.getUsername() != null && u.getUsername() != null
                        && me.getUsername().equalsIgnoreCase(u.getUsername());
                boolean sameEmail = me.getEmail() != null && u.getEmail() != null
                        && me.getEmail().equalsIgnoreCase(u.getEmail());
                if (sameUsername || sameEmail) {
                    lastTicketCreatorId = u.getId();
                    syncSessionUserIdentity(me, u);
                    return u;
                }
            }
        } catch (Exception ignored) {}

        return null;
    }

    private void syncSessionUserIdentity(User sessionUser, User dbUser) {
        if (sessionUser == null || dbUser == null) return;
        try {
            sessionUser.setId(dbUser.getId());
            if (dbUser.getUsername() != null) sessionUser.setUsername(dbUser.getUsername());
            if (dbUser.getEmail() != null) sessionUser.setEmail(dbUser.getEmail());
        } catch (Exception ignored) {
            // Session sync is best-effort; filtering still works via dbUser.
        }
    }

    @FXML
    public void handleUpdateButton() {
        Claim sel = claimTable.getSelectionModel().getSelectedItem();
        if (sel == null) { showError("Select a ticket to update."); return; }
        if (mode == Mode.ADMIN) {
            if (!UserSession.getInstance().isAdmin()) { showError("Only admins can update tickets."); return; }
        } else if (!canModifyOwnClaim(sel)) {
            return;
        }
        if (!validateForm()) return;
        try {
            sel.setTitle(titleField.getText().trim());
            sel.setDescription(descriptionArea.getText().trim());
            sel.setStatus(statusComboBox.getValue() != null ? statusComboBox.getValue() : sel.getStatus());
            sel.setPriority(priorityComboBox.getValue());
            if (mode == Mode.ADMIN) {
                sel.setAssignedTo(assignedToComboBox.getValue());
                if (adminNotesArea != null) sel.setAdminNotes(adminNotesArea.getText().trim());
            }
            claimService.update(sel);
            loadClaims();
            clearForm();
            if (formCard != null) { formCard.setVisible(false); formCard.setManaged(false); }
            if (mode == Mode.ADMIN) refreshStats();
            showSuccess("Ticket updated!");
        } catch (Exception e) { showError("Error updating ticket: " + e.getMessage()); }
    }

    @FXML
    public void handleDeleteButton() {
        Claim sel = claimTable.getSelectionModel().getSelectedItem();
        if (sel == null) { showError("Select a ticket to delete."); return; }
        if (mode == Mode.ADMIN) {
            if (!UserSession.getInstance().isAdmin()) { showError("Only admins can delete tickets."); return; }
        } else if (!canModifyOwnClaim(sel)) {
            return;
        }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Delete this ticket? This cannot be undone.", ButtonType.OK, ButtonType.CANCEL);
        a.setTitle("Confirm Delete");
        a.showAndWait().filter(r -> r == ButtonType.OK).ifPresent(r -> {
            try {
                claimService.deleteById(sel.getId());
                loadClaims(); clearForm(); refreshStats();
                if (formCard != null) { formCard.setVisible(false); formCard.setManaged(false); }
                showSuccess("Ticket deleted.");
            } catch (Exception e) { showError("Error deleting ticket: " + e.getMessage()); }
        });
    }

    @FXML
    public void handleClearButton() {
        clearForm();
        if (mode == Mode.ADMIN && formCard != null) {
            formCard.setVisible(false);
            formCard.setManaged(false);
        }
    }

    @FXML
    public void handleMyTicketsButton() {
        mode = Mode.MY_TICKETS;
        applyMode();
        loadClaims();
    }

    @FXML
    public void handleBackButton() { mainController.showCommunityHub(); }

    // ── Admin search/filter ────────────────────────────────────────────────
    @FXML
    public void handleSearch() {
        String kw = searchField != null ? searchField.getText() : null;
        ClaimStatus st = filterStatus != null ? filterStatus.getValue() : null;
        ClaimPriority pr = filterPriority != null ? filterPriority.getValue() : null;
        User as = filterAssignee != null ? filterAssignee.getValue() : null;
        boolean noFilter = (kw == null || kw.isBlank()) && st == null && pr == null && as == null;
        if (mode == Mode.ADMIN && noFilter) {
            loadClaims();
            return;
        }
        List<Claim> results = claimService.search(kw, st, pr, as);
        claimList = FXCollections.observableArrayList(results);
        claimTable.setItems(claimList);
    }

    @FXML
    public void handleClearFilter() {
        if (searchField   != null) searchField.clear();
        if (filterStatus  != null) filterStatus.setValue(null);
        if (filterPriority!= null) filterPriority.setValue(null);
        if (filterAssignee!= null) filterAssignee.setValue(null);
        loadClaims();
    }

    // ── Stats ──────────────────────────────────────────────────────────────
    private void refreshStats() {
        long total = claimService.countAll();
        long open = claimService.countByStatus(ClaimStatus.OPEN);
        long inProgress = claimService.countByStatus(ClaimStatus.IN_PROGRESS);
        long resolved = claimService.countByStatus(ClaimStatus.RESOLVED);
        long closed = claimService.countByStatus(ClaimStatus.CLOSED);
        if (statTotal != null) statTotal.setText("Total: " + total);
        if (statOpen != null) statOpen.setText("Open: " + open);
        if (statInProgress != null) statInProgress.setText("In Progress: " + inProgress);
        if (statResolved != null) statResolved.setText("Resolved: " + resolved);
        if (statClosed != null) statClosed.setText("Closed: " + closed);
        if (modeBadge != null) modeBadge.setText(inProgress + " en cours");
    }

    // ── Validation ─────────────────────────────────────────────────────────
    private boolean validateForm() {
        if (!ValidationUtils.isNotEmpty(titleField.getText())) { showError("Title is required."); return false; }
        if (!ValidationUtils.isValidLength(titleField.getText(), 3, 150)) { showError("Title must be 3–150 characters."); return false; }
        if (!ValidationUtils.isNotEmpty(descriptionArea.getText())) { showError("Description is required."); return false; }
        if (!ValidationUtils.isValidLength(descriptionArea.getText(), 10, 2000)) { showError("Description must be 10–2000 characters."); return false; }
        if (statusComboBox.getValue() == null) statusComboBox.setValue(ClaimStatus.OPEN);
        if (priorityComboBox.getValue() == null) { showError("Select a priority."); return false; }
        if (adminNotesArea != null && ValidationUtils.isNotEmpty(adminNotesArea.getText())
                && adminNotesArea.getText().length() > 1000) { showError("Admin notes max 1000 characters."); return false; }
        return true;
    }

    private void clearForm() {
        titleField.clear(); descriptionArea.clear();
        statusComboBox.setValue(null); priorityComboBox.setValue(null);
        if (mode != Mode.CREATE && mode != Mode.MY_TICKETS) createdByComboBox.setValue(null);
        assignedToComboBox.setValue(null);
        if (adminNotesArea != null) adminNotesArea.clear();
        claimTable.getSelectionModel().clearSelection();
    }

    private boolean canModifyOwnClaim(Claim sel) {
        if (sel == null) { showError("Select a ticket first."); return false; }
        User me = resolveCurrentDbUser();
        boolean isOwner = me != null && sel.getCreatedBy() != null && sel.getCreatedBy().getId() == me.getId();
        if (!isOwner && !UserSession.getInstance().isAdmin()) {
            showError("You can only modify your own tickets.");
            return false;
        }
        return true;
    }

    private void deleteClaim(Claim c) {
        if (!canModifyOwnClaim(c)) return;
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Delete this ticket? This cannot be undone.", ButtonType.OK, ButtonType.CANCEL);
        a.setTitle("Confirm Delete");
        a.showAndWait().filter(r -> r == ButtonType.OK).ifPresent(r -> {
            try {
                claimService.deleteById(c.getId());
                loadClaims();
                clearForm();
                if (mode == Mode.ADMIN) refreshStats();
                if (formCard != null) { formCard.setVisible(false); formCard.setManaged(false); }
                showSuccess("Ticket deleted.");
            } catch (Exception e) { showError("Error deleting ticket: " + e.getMessage()); }
        });
    }

    private void showSuccess(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle("Success"); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setTitle("Error"); a.setHeaderText("Error"); a.setContentText(msg); a.showAndWait();
    }
}
