package dtc.ui;

import dtc.core.AppNotification;
import dtc.core.CapsuleManager;
import dtc.core.DashboardStats;
import dtc.core.NotificationListener;
import dtc.core.SortOption;
import dtc.model.Capsule;
import dtc.model.CapsuleState;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * The JavaFX window of the Digital Time Capsule.
 *
 * This class only shows data and takes clicks from the user.
 * All the real rules live in dtc.core.CapsuleManager,
 * so the GUI version and the console version share the same core.
 *
 * Design Pattern: Observer.
 * This window listens to the NotificationCenter.
 * When a capsule is ready soon, or ready now, we show an alert.
 */
public class TimeCapsuleApp extends Application implements NotificationListener {

    // Shared colours and styles for both windows.
    static final String ROOT_STYLE =
            "-fx-background-color: linear-gradient(to bottom right, #090d18, #171126 55%, #0b1020);"
            + "-fx-font-family: 'Segoe UI', Arial, sans-serif;";
    static final String TITLE_STYLE =
            "-fx-font-family: Georgia, 'Times New Roman', serif;"
            + "-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #f3dfae;";
    static final String SUBTITLE_STYLE =
            "-fx-font-size: 14px; -fx-text-fill: #b9b3c9;";
    static final String LABEL_STYLE =
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #e8ddc3;";
    static final String FIELD_STYLE =
            "-fx-background-color: #1b2133; -fx-text-fill: #f5f1e6;"
            + "-fx-prompt-text-fill: #8f8aa3; -fx-background-radius: 12;"
            + "-fx-border-color: #3a3454; -fx-border-radius: 12;"
            + "-fx-padding: 10 14 10 14; -fx-font-size: 14px;";
    static final String GOLD_BUTTON_STYLE =
            "-fx-background-color: linear-gradient(to bottom, #e8c87e, #c99b45);"
            + "-fx-text-fill: #241a08; -fx-font-weight: bold; -fx-font-size: 14px;"
            + "-fx-background-radius: 12; -fx-padding: 10 18 10 18; -fx-cursor: hand;";
    static final String GHOST_BUTTON_STYLE =
            "-fx-background-color: #22283d; -fx-text-fill: #e8ddc3;"
            + "-fx-font-size: 14px; -fx-background-radius: 12;"
            + "-fx-border-color: #454064; -fx-border-radius: 12;"
            + "-fx-padding: 10 18 10 18; -fx-cursor: hand;";

    // How we write dates on the screen.
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // The one manager of all capsules (Singleton).
    private final CapsuleManager manager = CapsuleManager.getInstance();

    // The parts of the window that we update again and again.
    private final Label totalValue = new Label("0");
    private final Label lockedValue = new Label("0");
    private final Label readyValue = new Label("0");
    private final Label openedValue = new Label("0");
    private final Label nextUnlockLabel = new Label();
    private final VBox capsuleListBox = new VBox(14);
    private final TextField searchField = new TextField();
    private final ComboBox<SortOption> sortBox = new ComboBox<>();

    /** Start the window. JavaFX calls this method for us. */
    @Override
    public void start(Stage stage) {
        // Load the capsules from the local data file.
        manager.initStorage(Path.of("capsules.dat"));

        // Observer: ask the NotificationCenter to tell us about new notifications.
        manager.getNotificationCenter().addListener(this);

        // The title block, like the cover of the presentation.
        Label titleLabel = new Label("Digital Time Capsule");
        titleLabel.setStyle(TITLE_STYLE);
        Label subtitleLabel = new Label("A desktop application for letters that wait.");
        subtitleLabel.setStyle(SUBTITLE_STYLE);
        VBox titleBox = new VBox(4, titleLabel, subtitleLabel);

        // Dashboard numbers as four small cards.
        HBox statsBox = new HBox(12,
                makeStat("Total", totalValue, "#f3dfae"),
                makeStat("Locked", lockedValue, "#9db8e8"),
                makeStat("Ready", readyValue, "#e8c87e"),
                makeStat("Opened", openedValue, "#8fe3c0"));
        nextUnlockLabel.setStyle(SUBTITLE_STYLE);

        searchField.setPromptText("Search by title");
        searchField.setStyle(FIELD_STYLE);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        // Every time the user types, we refresh the list.
        searchField.textProperty().addListener((obs, oldText, newText) -> refresh());

        sortBox.getItems().addAll(SortOption.values());
        sortBox.setValue(SortOption.UNLOCK_DATE);
        sortBox.setStyle("-fx-background-color: #e8ddc3; -fx-background-radius: 12; -fx-font-size: 14px;");
        // Show the nice name of each sort option, not the enum name.
        sortBox.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(SortOption option) {
                return option == null ? "" : option.getDisplayName();
            }
            @Override public SortOption fromString(String text) { return null; }
        });
        sortBox.setOnAction(event -> refresh());

        Button createButton = new Button("+  Create New Capsule");
        createButton.setStyle(GOLD_BUTTON_STYLE);
        createButton.setOnAction(event -> {
            // Open the create window. When it finishes, refresh the list.
            new CreateCapsuleWindow(manager, this::refresh).show();
        });

        HBox controls = new HBox(12, searchField, sortBox, createButton);
        controls.setAlignment(Pos.CENTER_LEFT);
        VBox topBox = new VBox(16, titleBox, statsBox, nextUnlockLabel, controls);
        topBox.setPadding(new Insets(26, 28, 18, 28));

        // The middle part: the list of capsule cards, with scrolling.
        capsuleListBox.setPadding(new Insets(6, 28, 28, 28));
        ScrollPane scrollPane = new ScrollPane(capsuleListBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;"
                + "-fx-border-color: transparent;");

        BorderPane root = new BorderPane();
        root.setStyle(ROOT_STYLE);
        root.setTop(topBox);
        root.setCenter(scrollPane);

        stage.setTitle("Digital Time Capsule");
        stage.setScene(new Scene(root, 920, 680));
        stage.setMinWidth(760);
        stage.setMinHeight(560);
        stage.show();

        // First check for notifications, then show the capsules.
        manager.checkNotifications();
        refresh();

        // Timer: every 30 seconds we update the countdowns
        // and check if a capsule became ready.
        Timeline timer = new Timeline(new KeyFrame(Duration.seconds(30), event -> {
            manager.checkNotifications();
            refresh();
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    /** One dashboard card: a big number over a small name. */
    private VBox makeStat(String name, Label value, String colour) {
        value.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: " + colour + ";");
        Label nameLabel = new Label(name);
        nameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #a49ebd;");
        VBox stat = new VBox(2, value, nameLabel);
        stat.setAlignment(Pos.CENTER);
        stat.setPadding(new Insets(12, 22, 12, 22));
        stat.setStyle("-fx-background-color: rgba(255,255,255,0.045);"
                + "-fx-background-radius: 16; -fx-border-color: #383254;"
                + "-fx-border-radius: 16;");
        HBox.setHgrow(stat, Priority.ALWAYS);
        return stat;
    }

    /**
     * Observer method. The NotificationCenter calls this
     * when a capsule will be ready tomorrow, or is ready now.
     * We show the message as an alert window.
     */
    @Override
    public void onNotification(AppNotification notification) {
        // Alerts must run on the JavaFX thread.
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Notification");
            alert.setHeaderText(null);
            alert.setContentText(notification.getMessage());
            styleAlert(alert);
            alert.showAndWait();
            refresh();
        });
    }

    /** Update the dashboard numbers and rebuild the capsule cards. */
    private void refresh() {
        DashboardStats stats = manager.getDashboardStats();
        totalValue.setText(String.valueOf(stats.total()));
        lockedValue.setText(String.valueOf(stats.locked()));
        readyValue.setText(String.valueOf(stats.readyToOpen()));
        openedValue.setText(String.valueOf(stats.opened()));
        nextUnlockLabel.setText(stats.nextUnlock() == null
                ? "No locked capsules waiting."
                : "Next unlock: " + stats.nextUnlock().getTitle()
                        + "  ·  " + stats.nextUnlock().getUnlockAt().format(DATE_FORMAT));
        capsuleListBox.getChildren().clear();

        // Search first if the user typed something, else take all capsules.
        String searchText = searchField.getText();
        List<Capsule> capsules;
        if (searchText == null || searchText.isBlank()) {
            capsules = manager.getCapsules(sortBox.getValue());
        } else {
            capsules = manager.searchByTitle(searchText);
            capsules.sort(sortBox.getValue().comparator());
        }

        if (capsules.isEmpty()) {
            Label empty = new Label("No capsules yet. Create your first letter to the future.");
            empty.setStyle("-fx-font-size: 16px; -fx-text-fill: #a49ebd;"
                    + "-fx-padding: 36; -fx-alignment: center;");
            empty.setMaxWidth(Double.MAX_VALUE);
            capsuleListBox.getChildren().add(empty);
            return;
        }
        for (Capsule capsule : capsules) {
            capsuleListBox.getChildren().add(makeCard(capsule));
        }
    }

    /** Build one card for one capsule: title, type, state, countdown, buttons. */
    private HBox makeCard(Capsule capsule) {
        LocalDateTime now = manager.now();
        CapsuleState state = capsule.getState(now);
        String accent = switch (state) {
            case LOCKED -> "#9db8e8";
            case READY_TO_OPEN -> "#e8c87e";
            case OPENED -> "#8fe3c0";
        };

        Label title = new Label(capsule.getTitle());
        title.setStyle("-fx-font-family: Georgia, serif; -fx-font-size: 20px;"
                + "-fx-font-weight: bold; -fx-text-fill: #f5ecd2;");
        Label badge = new Label(state.getDisplayName());
        badge.setStyle("-fx-background-color: " + accent + "33; -fx-text-fill: " + accent + ";"
                + "-fx-font-size: 12px; -fx-font-weight: bold;"
                + "-fx-background-radius: 20; -fx-padding: 4 12 4 12;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox titleRow = new HBox(12, title, spacer, badge);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        Label info = new Label(
                capsule.getTypeDisplayName()
                + "   ·   Unlock at " + capsule.getUnlockAt().format(DATE_FORMAT));
        info.setStyle("-fx-font-size: 13px; -fx-text-fill: #b9b3c9;");
        Label countdown = new Label(capsule.getCountdownText(now));
        countdown.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + accent + ";");

        // Open button: works only when the capsule is ready or already opened.
        Button openButton = new Button(state == CapsuleState.OPENED ? "Read Again" : "Open Capsule");
        openButton.setStyle(state == CapsuleState.LOCKED ? GHOST_BUTTON_STYLE : GOLD_BUTTON_STYLE);
        openButton.setDisable(state == CapsuleState.LOCKED);
        openButton.setOnAction(event -> openCapsule(capsule));

        // Delete button: the rule says delete only after opening the capsule.
        Button deleteButton = new Button("Delete");
        deleteButton.setStyle(GHOST_BUTTON_STYLE);
        deleteButton.setDisable(state != CapsuleState.OPENED);
        deleteButton.setOnAction(event -> {
            try {
                manager.deleteCapsule(capsule.getId());
                refresh();
            } catch (RuntimeException e) {
                showError(e.getMessage());
            }
        });

        VBox content = new VBox(8, titleRow, info, countdown,
                new HBox(10, openButton, deleteButton));
        content.setPadding(new Insets(16, 18, 16, 6));
        HBox.setHgrow(content, Priority.ALWAYS);

        // A thin coloured line on the left shows the state at a glance.
        Region accentBar = new Region();
        accentBar.setMinWidth(5);
        accentBar.setMaxWidth(5);
        accentBar.setStyle("-fx-background-color: " + accent + "; -fx-background-radius: 4;");

        HBox card = new HBox(14, accentBar, content);
        card.setPadding(new Insets(4, 6, 4, 10));
        card.setStyle("-fx-background-color: rgba(255,255,255,0.05);"
                + "-fx-background-radius: 18; -fx-border-color: #383254;"
                + "-fx-border-radius: 18;");
        return card;
    }

    /**
     * The open flow, step by step:
     * first a welcome message, then the user clicks Continue,
     * and only then we show the content of the capsule.
     */
    private void openCapsule(Capsule capsule) {
        CapsuleManager.OpenResult result;
        try {
            result = manager.openCapsule(capsule.getId());
        } catch (RuntimeException e) {
            showError(e.getMessage());
            return;
        }

        // Step 1: the welcome message.
        Alert welcome = new Alert(Alert.AlertType.INFORMATION);
        welcome.setTitle(capsule.getTitle());
        welcome.setHeaderText(result.welcomeMessage());
        welcome.setContentText("Click Continue to read your capsule.");
        // Rename the OK button to Continue.
        welcome.getButtonTypes().setAll(
                new javafx.scene.control.ButtonType("Continue"));
        styleAlert(welcome);
        welcome.showAndWait();

        // Step 2: the content itself.
        Alert content = new Alert(Alert.AlertType.INFORMATION);
        content.setTitle(capsule.getTitle());
        content.setHeaderText("Your capsule content");
        content.setContentText(result.content());
        styleAlert(content);
        content.showAndWait();

        refresh();
    }

    /** Give every alert the same dark and gold look. */
    static void styleAlert(Alert alert) {
        alert.getDialogPane().setStyle(ROOT_STYLE
                + "-fx-text-fill: #f5f1e6;");
        // The labels and buttons exist only after the alert is shown,
        // so we colour them in onShown, not before.
        alert.setOnShown(event -> {
            alert.getDialogPane().lookupAll(".header-panel").forEach(node ->
                    node.setStyle("-fx-background-color: transparent;"));
            alert.getDialogPane().lookupAll(".label").forEach(node ->
                    node.setStyle("-fx-text-fill: #f5ecd2; -fx-font-size: 14px;"));
            alert.getDialogPane().lookupAll(".button").forEach(node ->
                    node.setStyle(GOLD_BUTTON_STYLE));
        });
    }

    /** Show a simple error message to the user. */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        styleAlert(alert);
        alert.showAndWait();
    }
}
