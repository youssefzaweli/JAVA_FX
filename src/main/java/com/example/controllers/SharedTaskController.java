package com.example.controllers;

import com.example.entity.SharedTask;
import com.example.entity.SharedTask.TaskCategory;
import com.example.entity.SharedTask.TaskDifficulty;
import com.example.entity.SharedTask.TaskStatus;
import com.example.entity.User;
import com.example.service.SharedTaskService;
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
import javafx.stage.FileChooser;

import java.awt.Desktop;
import java.io.File;
import java.util.List;
import java.util.Optional;

public class SharedTaskController {

    public enum Mode { SEND, INBOX, OUTBOX }

    // ── Table ──────────────────────────────────────────────────────────────
    @FXML private TableView<SharedTask>          taskTable;
    @FXML private TableColumn<SharedTask, Integer> idColumn;
    @FXML private TableColumn<SharedTask, String>  titleColumn;
    @FXML private TableColumn<SharedTask, String>  statusColumn;
    @FXML private TableColumn<SharedTask, String>  categoryColumn;
    @FXML private TableColumn<SharedTask, String>  difficultyColumn;
    @FXML private TableColumn<SharedTask, String>  sharedByColumn;
    @FXML private TableColumn<SharedTask, String>  sharedWithColumn;
    @FXML private TableColumn<SharedTask, String>  createdAtColumn;
    @FXML private TableColumn<SharedTask, Void>    actionsColumn;

    // ── Form ───────────────────────────────────────────────────────────────
    @FXML private Label                    screenTitle;
    @FXML private TextField                titleField;
    @FXML private TextArea                 descriptionArea;
    @FXML private ComboBox<TaskStatus>     statusComboBox;
    @FXML private ComboBox<TaskCategory>   categoryComboBox;
    @FXML private ComboBox<TaskDifficulty> difficultyComboBox;
    @FXML private ComboBox<User>           sharedByComboBox;
    @FXML private ComboBox<User>           sharedWithComboBox;
    @FXML private Label                    attachmentLabel;
    @FXML private Button                   chooseFileButton;

    // ── Filter bar ─────────────────────────────────────────────────────────
    @FXML private HBox                     filterBar;
    @FXML private ComboBox<TaskStatus>     filterStatus;
    @FXML private ComboBox<TaskCategory>   filterCategory;
    @FXML private Button                   filterBtn;
    @FXML private Button                   clearFilterBtn;

    // ── Respond section (inbox only) ───────────────────────────────────────
    @FXML private HBox   respondBar;
    @FXML private Button acceptBtn;
    @FXML private Button rejectBtn;

    // ── Send form section ──────────────────────────────────────────────────
    @FXML private VBox   sendSection;
    @FXML private VBox   receivedDetailsSection;
    @FXML private Label  receivedTitleValue;
    @FXML private Label  receivedFromValue;
    @FXML private Label  receivedStatusValue;
    @FXML private Label  receivedCategoryValue;
    @FXML private Label  receivedDifficultyValue;
    @FXML private Label  receivedDateValue;
    @FXML private TextArea receivedDescriptionArea;
    @FXML private Label  receivedAttachmentValue;
    @FXML private Button openAttachmentButton;

    // ── Buttons ────────────────────────────────────────────────────────────
    @FXML private Button addButton;
    @FXML private Button sentChallengesButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button clearButton;
    @FXML private Button backButton;

    // ── State ──────────────────────────────────────────────────────────────
    private SharedTaskService taskService;
    private UserService       userService;
    private MainController    mainController;
    private ObservableList<SharedTask> taskList;
    private String selectedFilePath;
    private Integer lastSenderId;
    private Mode mode = Mode.SEND;

    public void setMainController(MainController mc) { this.mainController = mc; }

    public void setMode(Mode mode) {
        this.mode = mode;
        applyMode();
    }

    @FXML
    public void initialize() {
        taskService = new SharedTaskService();
        userService = new UserService();
        setupTableColumns();
        setupComboBoxes();
        loadUsers();
        setupTableSelectionListener();
        applyMode();
    }

    // ── Mode logic ─────────────────────────────────────────────────────────
    private void applyMode() {
        if (screenTitle == null) return;
        User me = UserSession.getInstance().getCurrentUser();

        switch (mode) {
            case SEND -> {
                screenTitle.setText("Créer un défi");
                showSendSection(true);
                showReceivedDetails(false);
                showRespondBar(false);
                showFilterBar(false);
                showTaskTable(false);
                showActionsColumn(false);
                addButton.setVisible(true); addButton.setManaged(true);
                updateButton.setVisible(false); updateButton.setManaged(false);
                deleteButton.setVisible(false); deleteButton.setManaged(false);
                if (me != null) { sharedByComboBox.setValue(me); sharedByComboBox.setDisable(true); }
                statusComboBox.setValue(TaskStatus.PENDING);
                statusComboBox.setDisable(true);
                if (categoryComboBox.getValue() == null) categoryComboBox.setValue(TaskCategory.TECH_SKILLS);
                if (difficultyComboBox.getValue() == null) difficultyComboBox.setValue(TaskDifficulty.MEDIUM);
                loadTasks();
            }
            case INBOX -> {
                screenTitle.setText("Défis reçus");
                showSendSection(false);
                showReceivedDetails(true);
                showRespondBar(true);
                showFilterBar(true);
                showTaskTable(true);
                showActionsColumn(false);
                addButton.setVisible(false); addButton.setManaged(false);
                updateButton.setVisible(false); updateButton.setManaged(false);
                deleteButton.setVisible(false); deleteButton.setManaged(false);
                clearReceivedDetails();
                loadTasks();
            }
            case OUTBOX -> {
                screenTitle.setText("Défis envoyés - Modifier / Supprimer");
                showSendSection(true);
                showReceivedDetails(false);
                showRespondBar(false);
                showFilterBar(true);
                showTaskTable(true);
                showActionsColumn(true);
                taskTable.getItems().clear();
                addButton.setVisible(false); addButton.setManaged(false);
                updateButton.setVisible(true); updateButton.setManaged(true);
                deleteButton.setVisible(true); deleteButton.setManaged(true);
                if (me != null) { sharedByComboBox.setValue(me); sharedByComboBox.setDisable(true); }
                statusComboBox.setValue(TaskStatus.PENDING);
                statusComboBox.setDisable(true);
                if (filterStatus != null) filterStatus.setValue(null);
                if (filterCategory != null) filterCategory.setValue(null);
                if (clearButton != null) { clearButton.setVisible(true); clearButton.setManaged(true); }
                loadTasks();
            }
        }
    }

    private void showSendSection(boolean v)  { if (sendSection  != null) { sendSection.setVisible(v);  sendSection.setManaged(v); } }
    private void showReceivedDetails(boolean v) { if (receivedDetailsSection != null) { receivedDetailsSection.setVisible(v); receivedDetailsSection.setManaged(v); } }
    private void showRespondBar(boolean v)   { if (respondBar   != null) { respondBar.setVisible(v);   respondBar.setManaged(v); } }
    private void showFilterBar(boolean v)    { if (filterBar    != null) { filterBar.setVisible(v);    filterBar.setManaged(v); } }
    private void showTaskTable(boolean v)    { if (taskTable    != null) { taskTable.setVisible(v);    taskTable.setManaged(v); } }
    private void showActionsColumn(boolean v) { if (actionsColumn != null) { actionsColumn.setVisible(v); } }

    // ── Table setup ────────────────────────────────────────────────────────
    private void setupTableColumns() {
        taskTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        statusColumn.setCellValueFactory(cd -> new SimpleStringProperty(cd.getValue().getStatus().name()));
        categoryColumn.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getCategory() != null ? cd.getValue().getCategory().name() : ""));
        difficultyColumn.setCellValueFactory(cd -> new SimpleStringProperty(
                cd.getValue().getDifficulty() != null ? cd.getValue().getDifficulty().name() : "—"));
        sharedByColumn.setCellValueFactory(cd -> new SimpleStringProperty(
            safeUserTableText(cd.getValue().getSharedBy())));
        sharedWithColumn.setCellValueFactory(cd -> new SimpleStringProperty(
            safeUserTableText(cd.getValue().getSharedWith())));
        createdAtColumn.setCellValueFactory(cd -> new SimpleStringProperty(
                ValidationUtils.formatDate(cd.getValue().getCreatedAt())));

        if (actionsColumn != null) {
            actionsColumn.setCellFactory(col -> new TableCell<>() {
                private final Button modifyButton = new Button("Modifier");
                private final Button deleteButtonRow = new Button("Supprimer");
                private final HBox box = new HBox(8, modifyButton, deleteButtonRow);

                {
                    modifyButton.getStyleClass().add("module-main-action");
                    deleteButtonRow.getStyleClass().add("danger-button");

                    modifyButton.setOnAction(e -> {
                        SharedTask sel = getCurrentRowTask();
                        if (!canEditSentTask(sel)) return;
                        taskTable.getSelectionModel().select(sel);
                        populateForm(sel);
                        showSuccess("Challenge loaded for editing.");
                    });

                    deleteButtonRow.setOnAction(e -> {
                        SharedTask sel = getCurrentRowTask();
                        if (!canDeleteSentTask(sel)) return;
                        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Delete this challenge?", ButtonType.OK, ButtonType.CANCEL);
                        a.showAndWait().filter(r -> r == ButtonType.OK).ifPresent(r -> {
                            try {
                                taskService.deleteById(sel.getId());
                                loadTasks();
                                clearForm();
                                showSuccess("Deleted.");
                            } catch (Exception ex) {
                                showError("Error: " + ex.getMessage());
                            }
                        });
                    });
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || mode != Mode.OUTBOX) {
                        setGraphic(null);
                        return;
                    }
                    SharedTask sel = getCurrentRowTask();
                    boolean editable = isEditableSentTask(sel);
                    boolean deletable = isDeletableSentTask(sel);
                    modifyButton.setDisable(!editable);
                    deleteButtonRow.setDisable(!deletable);
                    setGraphic(box);
                }

                private SharedTask getCurrentRowTask() {
                    return getTableRow() == null ? null : getTableRow().getItem();
                }
            });
        }

        // Badge-style status coloring
        statusColumn.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "PENDING"   -> "-fx-text-fill: #fd7e14; -fx-font-weight: bold;";
                    case "ACCEPTED"  -> "-fx-text-fill: #28a745; -fx-font-weight: bold;";
                    case "REJECTED"  -> "-fx-text-fill: #dc3545; -fx-font-weight: bold;";
                    case "COMPLETED" -> "-fx-text-fill: #007bff; -fx-font-weight: bold;";
                    default -> "";
                });
            }
        });

        // Difficulty badge
        difficultyColumn.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "HARD"   -> "-fx-text-fill: #dc3545; -fx-font-weight: bold;";
                    case "MEDIUM" -> "-fx-text-fill: #fd7e14; -fx-font-weight: bold;";
                    case "EASY"   -> "-fx-text-fill: #28a745;";
                    default -> "";
                });
            }
        });
    }

    private void setupComboBoxes() {
        statusComboBox.setItems(FXCollections.observableArrayList(TaskStatus.values()));
        categoryComboBox.setItems(FXCollections.observableArrayList(TaskCategory.values()));
        difficultyComboBox.setItems(FXCollections.observableArrayList(TaskDifficulty.values()));
        if (filterStatus   != null) filterStatus.setItems(FXCollections.observableArrayList(TaskStatus.values()));
        if (filterCategory != null) filterCategory.setItems(FXCollections.observableArrayList(TaskCategory.values()));

        configureUserComboBox(sharedByComboBox);
        configureUserComboBox(sharedWithComboBox);
    }

    private void configureUserComboBox(ComboBox<User> comboBox) {
        if (comboBox == null) return;

        comboBox.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatUserForDisplay(item));
            }
        });

        comboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(User item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : formatUserForDisplay(item));
            }
        });
    }

    private String formatUserForDisplay(User user) {
        return (user.getEmail() != null && !user.getEmail().isBlank())
            ? user.getEmail()
            : "no-email";
    }

    /** Safe text for TableView cells even if User is a detached/lazy proxy. */
    private String safeUserTableText(User user) {
        if (user == null) return "";
        try {
            if (user.getEmail() != null && !user.getEmail().isBlank()) {
                return user.getEmail();
            }
            if (user.getUsername() != null && !user.getUsername().isBlank()) {
                return user.getUsername();
            }
        } catch (Exception ignored) {
            // Detached proxy access can fail outside session; fallback to identifier.
        }
        try {
            return "user#" + user.getId();
        } catch (Exception ignored) {
            return "user";
        }
    }

    private void loadUsers() {
        List<User> users = userService.findAll();
        sharedByComboBox.setItems(FXCollections.observableArrayList(users));
        sharedWithComboBox.setItems(FXCollections.observableArrayList(users));

        // In send mode, preselect a recipient when possible so send works out of the box.
        if (mode == Mode.SEND) {
            User me = UserSession.getInstance().getCurrentUser();
            User preferred = users.stream()
                    .filter(u -> me == null || u.getId() != me.getId())
                    .findFirst()
                    .orElse(users.isEmpty() ? null : users.get(0));
            if (preferred != null) {
                sharedWithComboBox.setValue(preferred);
            }
        }
    }

    private void loadTasks() {
        Integer meId = resolveCurrentDbUserId();
        User sessionUser = UserSession.getInstance().getCurrentUser();
        String sessionUsername = sessionUser != null ? sessionUser.getUsername() : null;
        String sessionEmail = sessionUser != null ? sessionUser.getEmail() : null;
        List<SharedTask> tasks;
        try {
            tasks = switch (mode) {
                case INBOX -> (meId != null) ? taskService.findInboxByUserId(meId, null) : List.of();
                case SEND, OUTBOX -> taskService.findOutboxByIdentity(meId, sessionUsername, sessionEmail, null);
            };
        } catch (Exception e) {
            System.err.println("loadTasks error: " + e.getMessage());
            tasks = List.of();
        }
        System.out.println("SharedTask load: mode=" + mode + ", userId=" + meId + ", count=" + tasks.size());
        taskList = FXCollections.observableArrayList(tasks);
        taskTable.setItems(taskList);
    }

    private void setupTableSelectionListener() {
        taskTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, sel) -> {
                    if (sel == null) {
                        clearReceivedDetails();
                        return;
                    }
                    populateForm(sel);
                    updateReceivedDetails(sel);
                });
    }

    private void populateForm(SharedTask t) {
        if (titleField == null || descriptionArea == null) return;
        titleField.setText(t.getTitle());
        descriptionArea.setText(t.getDescription() != null ? t.getDescription() : "");
        statusComboBox.setValue(t.getStatus());
        categoryComboBox.setValue(t.getCategory());
        difficultyComboBox.setValue(t.getDifficulty());
        sharedByComboBox.setValue(t.getSharedBy());
        sharedWithComboBox.setValue(t.getSharedWith());
        if (t.getAttachment() != null && !t.getAttachment().isBlank()) {
            attachmentLabel.setText("📎 " + new File(t.getAttachment()).getName());
            selectedFilePath = t.getAttachment();
        } else {
            attachmentLabel.setText("No attachment");
            selectedFilePath = null;
        }
    }

    private void updateReceivedDetails(SharedTask t) {
        if (receivedDetailsSection == null) return;
        receivedTitleValue.setText("Titre: " + safeText(t.getTitle()));
        receivedFromValue.setText("Expéditeur: " + safeUserTableText(t.getSharedBy()));
        receivedStatusValue.setText("Statut: " + (t.getStatus() != null ? t.getStatus().name() : "-"));
        receivedCategoryValue.setText("Catégorie: " + (t.getCategory() != null ? t.getCategory().name() : "-"));
        receivedDifficultyValue.setText("Difficulté: " + (t.getDifficulty() != null ? t.getDifficulty().name() : "-"));
        receivedDateValue.setText("Envoyé le: " + ValidationUtils.formatDate(t.getCreatedAt()));
        receivedDescriptionArea.setText(safeText(t.getDescription()));

        String attachment = t.getAttachment();
        if (attachment != null && !attachment.isBlank()) {
            receivedAttachmentValue.setText("Pièce jointe: " + new File(attachment).getName());
            openAttachmentButton.setDisable(false);
        } else {
            receivedAttachmentValue.setText("Pièce jointe: Aucune");
            openAttachmentButton.setDisable(true);
        }

        boolean pending = t.getStatus() == TaskStatus.PENDING;
        acceptBtn.setDisable(!pending);
        rejectBtn.setDisable(!pending);
    }

    private void clearReceivedDetails() {
        if (receivedDetailsSection == null) return;
        receivedTitleValue.setText("Titre: -");
        receivedFromValue.setText("Expéditeur: -");
        receivedStatusValue.setText("Statut: -");
        receivedCategoryValue.setText("Catégorie: -");
        receivedDifficultyValue.setText("Difficulté: -");
        receivedDateValue.setText("Envoyé le: -");
        receivedDescriptionArea.setText("");
        receivedAttachmentValue.setText("Pièce jointe: Aucune");
        openAttachmentButton.setDisable(true);
        if (acceptBtn != null) acceptBtn.setDisable(true);
        if (rejectBtn != null) rejectBtn.setDisable(true);
    }

    private String safeText(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    @FXML
    public void handleOpenAttachment() {
        SharedTask sel = taskTable.getSelectionModel().getSelectedItem();
        if (sel == null || sel.getAttachment() == null || sel.getAttachment().isBlank()) {
            showError("No attachment for this challenge.");
            return;
        }

        try {
            File file = new File(sel.getAttachment());
            if (!file.exists()) {
                showError("Attachment file not found: " + file.getAbsolutePath());
                return;
            }
            if (!Desktop.isDesktopSupported()) {
                showError("Desktop open is not supported on this system.");
                return;
            }
            Desktop.getDesktop().open(file);
        } catch (Exception e) {
            showError("Cannot open attachment: " + e.getMessage());
        }
    }

    // ── CRUD handlers ──────────────────────────────────────────────────────
    @FXML
    public void handleAddButton() {
        if (!validateSendForm()) return;
        try {
            SharedTask task = new SharedTask();
            task.setTitle(titleField.getText().trim());
            task.setDescription(ValidationUtils.isNotEmpty(descriptionArea.getText()) ? descriptionArea.getText().trim() : null);
            task.setStatus(TaskStatus.PENDING);
            task.setCategory(categoryComboBox.getValue());
            task.setDifficulty(difficultyComboBox.getValue());

            // Resolve sender from DB
            User sender = resolveDbUser();
            if (sender == null) { showError("No users found in database."); return; }
            lastSenderId = sender.getId();
            task.setSharedBy(sender);
            task.setSharedWith(sharedWithComboBox.getValue());

            if (taskService.existsPendingDuplicate(task.getTitle(), sender, task.getSharedWith())) {
                showError("A pending challenge with the same title already exists for this recipient.");
                return;
            }

            if (selectedFilePath != null) task.setAttachment(selectedFilePath);
            SharedTask saved = taskService.save(task);

            // Defensive check: ensure the inserted row is immediately readable.
            if (saved == null || saved.getId() <= 0 || taskService.findById(saved.getId()).isEmpty()) {
                showError("Save reported success, but challenge was not confirmed in database.");
                return;
            }

            setMode(Mode.OUTBOX);
            loadTasks();
            clearForm();
            showSuccess("Challenge sent! Saved in table 'shared_task' with ID " + saved.getId() + ".");
        } catch (Exception e) { showError("Error sending challenge: " + e.getMessage()); }
    }

    /** Returns current DB user. No fallback to a different account. */
    private User resolveDbUser() {
        return resolveCurrentDbUser();
    }

    /** Resolve logged user against DB without falling back to another account. */
    private User resolveCurrentDbUser() {
        User sessionUser = UserSession.getInstance().getCurrentUser();
        if (sessionUser == null) return null;

        try {
            if (sessionUser.getId() > 0) {
                var byId = userService.findById(sessionUser.getId());
                if (byId.isPresent()) return byId.get();
            }

            List<User> users = userService.findAll();
            for (User u : users) {
                boolean sameUsername = sessionUser.getUsername() != null
                        && u.getUsername() != null
                        && sessionUser.getUsername().equalsIgnoreCase(u.getUsername());
                boolean sameEmail = sessionUser.getEmail() != null
                        && u.getEmail() != null
                        && sessionUser.getEmail().equalsIgnoreCase(u.getEmail());
                if (sameUsername || sameEmail) {
                    return u;
                }
            }
        } catch (Exception ignored) {
            return null;
        }

        return null;
    }

    private Integer resolveCurrentDbUserId() {
        User u = resolveCurrentDbUser();
        if (u != null) {
            lastSenderId = u.getId();
            return u.getId();
        }
        return lastSenderId;
    }

    @FXML
    public void handleDeleteButton() {
        SharedTask sel = taskTable.getSelectionModel().getSelectedItem();
        if (!canDeleteSentTask(sel)) return;
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, "Delete this challenge?", ButtonType.OK, ButtonType.CANCEL);
        a.showAndWait().filter(r -> r == ButtonType.OK).ifPresent(r -> {
            try { taskService.deleteById(sel.getId()); loadTasks(); clearForm(); showSuccess("Deleted."); }
            catch (Exception e) { showError("Error: " + e.getMessage()); }
        });
    }

    @FXML
    public void handleUpdateButton() {
        SharedTask sel = taskTable.getSelectionModel().getSelectedItem();
        if (!canEditSentTask(sel)) return;
        if (!validateSendForm()) return;

        try {
            sel.setTitle(titleField.getText().trim());
            sel.setDescription(ValidationUtils.isNotEmpty(descriptionArea.getText()) ? descriptionArea.getText().trim() : null);
            sel.setCategory(categoryComboBox.getValue());
            sel.setDifficulty(difficultyComboBox.getValue());
            sel.setSharedWith(sharedWithComboBox.getValue());
            if (selectedFilePath != null) {
                sel.setAttachment(selectedFilePath);
            }
            taskService.update(sel);
            loadTasks();
            clearForm();
            showSuccess("Challenge updated!");
        } catch (Exception e) {
            showError("Error updating challenge: " + e.getMessage());
        }
    }

    @FXML
    public void handleAccept() { respond(TaskStatus.ACCEPTED); }

    @FXML
    public void handleReject() { respond(TaskStatus.REJECTED); }

    private void respond(TaskStatus response) {
        SharedTask sel = taskTable.getSelectionModel().getSelectedItem();
        if (sel == null) { showError("Select a challenge to respond to."); return; }
        User me = UserSession.getInstance().getCurrentUser();
        if (me == null || sel.getSharedWith() == null || sel.getSharedWith().getId() != me.getId()) {
            if (!UserSession.getInstance().isAdmin()) { showError("Only the recipient can respond."); return; }
        }
        if (sel.getStatus() != TaskStatus.PENDING) { showError("This challenge has already been answered."); return; }
        try {
            taskService.respond(sel.getId(), response);
            loadTasks(); clearForm();
            showSuccess("Challenge " + response.name().toLowerCase() + "!");
        } catch (Exception e) { showError("Error: " + e.getMessage()); }
    }

    @FXML
    public void handleFilter() {
        Integer meId = resolveCurrentDbUserId();
        User sessionUser = UserSession.getInstance().getCurrentUser();
        String sessionUsername = sessionUser != null ? sessionUser.getUsername() : null;
        String sessionEmail = sessionUser != null ? sessionUser.getEmail() : null;
        TaskStatus st = filterStatus != null ? filterStatus.getValue() : null;
        TaskCategory cat = filterCategory != null ? filterCategory.getValue() : null;
        List<SharedTask> results = switch (mode) {
            case INBOX  -> (meId != null) ? taskService.findInboxByUserId(meId, st)  : List.of();
            case SEND, OUTBOX -> taskService.findOutboxByIdentity(meId, sessionUsername, sessionEmail, st);
        };
        if (cat != null) results = results.stream().filter(t -> t.getCategory() == cat).toList();
        taskList = FXCollections.observableArrayList(results);
        taskTable.setItems(taskList);
    }

    @FXML
    public void handleClearFilter() {
        if (filterStatus   != null) filterStatus.setValue(null);
        if (filterCategory != null) filterCategory.setValue(null);
        loadTasks();
    }

    @FXML
    public void handleChooseFileButton() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choose Attachment");
        fc.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                new FileChooser.ExtensionFilter("Documents", "*.pdf", "*.doc", "*.docx", "*.txt"),
                new FileChooser.ExtensionFilter("All Files", "*.*"));
        File f = fc.showOpenDialog(null);
        if (f != null) {
            if (f.length() > 10 * 1024 * 1024) { showError("File too large (max 10 MB)."); return; }
            selectedFilePath = f.getAbsolutePath();
            attachmentLabel.setText("📎 " + f.getName());
        }
    }

    @FXML
    public void handleSentChallengesButton() {
        setMode(Mode.OUTBOX);
        loadTasks();
    }

    @FXML
    public void handleClearButton() { clearForm(); }

    @FXML
    public void handleBackButton() { mainController.showCommunityHub(); }

    // Validation
    private boolean validateSendForm() {
        if (!ValidationUtils.isNotEmpty(titleField.getText())) { showError("Title is required."); return false; }
        if (!ValidationUtils.isValidLength(titleField.getText(), 3, 150)) { showError("Title must be 3–150 characters."); return false; }
        if (!ValidationUtils.isNotEmpty(descriptionArea.getText())) { showError("Description is required."); return false; }
        if (!ValidationUtils.isValidLength(descriptionArea.getText(), 10, 2000)) { showError("Description must be 10–2000 characters."); return false; }
        if (categoryComboBox.getValue() == null) {
            categoryComboBox.setValue(TaskCategory.TECH_SKILLS);
        }

        if (sharedWithComboBox.getValue() == null) {
            User me = UserSession.getInstance().getCurrentUser();
            User fallback = sharedWithComboBox.getItems().stream()
                    .filter(u -> me == null || u.getId() != me.getId())
                    .findFirst()
                    .orElse(sharedWithComboBox.getItems().isEmpty() ? null : sharedWithComboBox.getItems().get(0));
            if (fallback != null) {
                sharedWithComboBox.setValue(fallback);
            }
        }

        if (sharedWithComboBox.getValue() == null) { showError("Select a recipient."); return false; }
        User me = UserSession.getInstance().getCurrentUser();
        if (me != null && sharedWithComboBox.getValue() != null
                && sharedWithComboBox.getValue().getId() == me.getId()) {
            long recipientsCount = sharedWithComboBox.getItems() == null ? 0 : sharedWithComboBox.getItems().size();
            if (recipientsCount > 1) {
                showError("You cannot send a challenge to yourself.");
                return false;
            }
        }
        return true;
    }

    private void clearForm() {
        titleField.clear(); descriptionArea.clear();
        statusComboBox.setValue(mode == Mode.SEND || mode == Mode.OUTBOX ? TaskStatus.PENDING : null);
        categoryComboBox.setValue(mode == Mode.SEND ? TaskCategory.TECH_SKILLS : null);
        difficultyComboBox.setValue(mode == Mode.SEND ? TaskDifficulty.MEDIUM : null);

        User me = UserSession.getInstance().getCurrentUser();
        User preferred = sharedWithComboBox.getItems() == null ? null : sharedWithComboBox.getItems().stream()
            .filter(u -> me == null || u.getId() != me.getId())
            .findFirst()
            .orElse(sharedWithComboBox.getItems().isEmpty() ? null : sharedWithComboBox.getItems().get(0));
        sharedWithComboBox.setValue(preferred);

        attachmentLabel.setText("No attachment"); selectedFilePath = null;
        taskTable.getSelectionModel().clearSelection();
    }

    private boolean canEditSentTask(SharedTask sel) {
        if (!isEditableSentTask(sel)) {
            if (sel == null) { showError("Select a challenge to update."); }
            else if (!isOwnedByCurrentUser(sel)) { showError("You can only update your own challenges."); }
            else { showError("Only pending challenges can be updated."); }
            return false;
        }
        return true;
    }

    private boolean canDeleteSentTask(SharedTask sel) {
        if (!isDeletableSentTask(sel)) {
            if (sel == null) { showError("Select a challenge to delete."); }
            else if (!isOwnedByCurrentUser(sel)) { showError("You can only delete your own challenges."); }
            else { showError("You can only delete pending challenges you sent."); }
            return false;
        }
        return true;
    }

    private boolean isEditableSentTask(SharedTask sel) {
        return sel != null && (isOwnedByCurrentUser(sel) || UserSession.getInstance().isAdmin())
                && (sel.getStatus() == TaskStatus.PENDING || UserSession.getInstance().isAdmin());
    }

    private boolean isDeletableSentTask(SharedTask sel) {
        return sel != null && (isOwnedByCurrentUser(sel) || UserSession.getInstance().isAdmin())
                && (sel.getStatus() == TaskStatus.PENDING || UserSession.getInstance().isAdmin());
    }

    private boolean isOwnedByCurrentUser(SharedTask sel) {
        User me = UserSession.getInstance().getCurrentUser();
        return me != null && sel != null && sel.getSharedBy() != null && sel.getSharedBy().getId() == me.getId();
    }

    private void showSuccess(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle("Success"); a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR); a.setTitle("Error"); a.setHeaderText("Error"); a.setContentText(msg); a.showAndWait();
    }
}
