package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.User;
import com.storyverse.client.model.UserDataExport;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.service.DataExportService;
import com.storyverse.client.utils.ThemeManager;
import com.storyverse.client.utils.IconHelper;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.Map;
import java.util.HashMap;
import java.util.regex.Pattern;

/**
 * Comprehensive Settings View with tabbed interface
 * Tabs: Profile, Password, Privacy, Notifications, Application
 */
public class SettingsView extends VBox {
    private final ApiService apiService;
    private final DataExportService dataExportService;
    private String activeTab = "profile";
    private VBox sidebarBox;
    private StackPane contentPane;
    
    private ImageUploadView avatarUpload;
    private TextField displayNameField, usernameField, emailField;
    private TextArea bioTextArea;
    private Label bioCounterLabel;
    
    private PasswordField currentPasswordField, newPasswordField, confirmPasswordField;
    private TextField currentPasswordVisible, newPasswordVisible, confirmPasswordVisible;
    private Button toggleCurrentPasswordBtn, toggleNewPasswordBtn, toggleConfirmPasswordBtn;
    private boolean showCurrentPassword = false, showNewPassword = false, showConfirmPassword = false;
    private ProgressBar passwordStrengthBar;
    private Label passwordStrengthLabel;
    private VBox passwordRequirementsBox;
    
    private RadioButton publicProfileRadio, privateProfileRadio;
    private CheckBox showEmailCheck, allowCommentsCheck, allowRatingsCheck;
    private CheckBox showReadingListCheck, allowFollowersCheck;
    
    private CheckBox notifyCommentsCheck, notifyRatingsCheck;
    private CheckBox notifyFollowersCheck, notifyChapterUpdatesCheck;
    
    private RadioButton lightThemeRadio, darkThemeRadio;
    
    private User currentUser;
    private Map<String, Object> currentSettings;
    
    public SettingsView() {
        super();
        this.apiService = StoryVerseClientApp.getApiService();
        this.dataExportService = new DataExportService(apiService);
        this.setSpacing(15);
        this.setPadding(new Insets(20));
        this.getStyleClass().add("content-pane");
        initializeUI();
        loadSettingsData();
    }
    
    private void initializeUI() {
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Button backButton = new Button("Powrót");
        backButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT, "14"));
        backButton.getStyleClass().add("btn-secondary");
        backButton.setOnAction(e -> handleBackButton());
        
        Label titleLabel = new Label("Ustawienia");
        titleLabel.getStyleClass().add("heading-1");
        titleLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold;");
        
        headerBox.getChildren().addAll(backButton, titleLabel);
        
        HBox mainContainer = new HBox(20);
        mainContainer.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(mainContainer, Priority.ALWAYS);
        
        sidebarBox = new VBox(2);
        sidebarBox.setPrefWidth(200);
        sidebarBox.getStyleClass().add("card");
        sidebarBox.setPadding(new Insets(10));
        createNavigationButtons();
        
        contentPane = new StackPane();
        contentPane.getStyleClass().add("card");
        contentPane.setPadding(new Insets(20));
        HBox.setHgrow(contentPane, Priority.ALWAYS);
        createAllTabs();
        
        mainContainer.getChildren().addAll(sidebarBox, contentPane);
        this.getChildren().addAll(headerBox, mainContainer);
    }
    
    private void handleBackButton() {
        StoryVerseClientApp.showMainView();
    }
    
    private void createNavigationButtons() {
        sidebarBox.getChildren().addAll(
            createNavButton("Profil", "profile"),
            createNavButton("Hasło", "password"),
            createNavButton("Prywatność", "privacy"),
            createNavButton("Powiadomienia", "notifications"),
            createNavButton("Aplikacja", "application"),
            createNavButton("Dane", "data")
        );
    }
    
    private Button createNavButton(String text, String tabId) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(12, 15, 12, 15));
        btn.getStyleClass().add("sidebar-button");
        
        String baseStyle = "-fx-cursor: hand; -fx-font-size: 14px;";
        String activeStyle = "-fx-background-color: #7C3AED; -fx-text-fill: white; -fx-background-radius: 8;";
        String inactiveStyle = "-fx-background-color: transparent;";
        
        btn.setStyle(baseStyle + (tabId.equals(activeTab) ? activeStyle : inactiveStyle));
        btn.setOnAction(e -> switchTab(tabId));
        
        
        return btn;
    }
    
    private void switchTab(String tabId) {
        activeTab = tabId;
        
        sidebarBox.getChildren().forEach(node -> {
            if (node instanceof Button btn) {
                String btnText = btn.getText();
                String btnTabId = btnText.contains("Profil") ? "profile" :
                                 btnText.contains("Hasło") ? "password" :
                                 btnText.contains("Prywatność") ? "privacy" :
                                 btnText.contains("Powiadomienia") ? "notifications" :
                                 btnText.contains("Dane") ? "data" : "application";
                
                String baseStyle = "-fx-cursor: hand; -fx-font-size: 14px;";
                String style = btnTabId.equals(tabId) ? 
                    baseStyle + "-fx-background-color: #7C3AED; -fx-text-fill: white; -fx-background-radius: 8;" :
                    baseStyle + "-fx-background-color: transparent;";
                btn.setStyle(style);
            }
        });
        
        contentPane.getChildren().forEach(node -> {
            node.setVisible(tabId.equals(node.getUserData()));
        });
    }
    
    private void createAllTabs() {
        contentPane.getChildren().addAll(
            wrapInScroll(createProfileTab(), "profile"),
            wrapInScroll(createPasswordTab(), "password", false),
            wrapInScroll(createPrivacyTab(), "privacy", false),
            wrapInScroll(createNotificationsTab(), "notifications", false),
            wrapInScroll(createApplicationTab(), "application", false),
            wrapInScroll(createDataTab(), "data", false)
        );
    }
    
    private ScrollPane wrapInScroll(VBox content, String tabId) {
        return wrapInScroll(content, tabId, true);
    }
    
    private ScrollPane wrapInScroll(VBox content, String tabId, boolean visible) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scroll.setUserData(tabId);
        scroll.setVisible(visible);
        return scroll;
    }
    
    private VBox createProfileTab() {
        VBox tab = new VBox(20);
        tab.setPadding(new Insets(10));
        
        Label title = new Label("Dane profilu");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        VBox avatarSection = new VBox(10);
        Label avatarLabel = new Label("Zdjęcie profilowe");
        avatarLabel.setStyle("-fx-font-weight: bold;");
        avatarUpload = new ImageUploadView(apiService, "avatars", "Wybierz zdjęcie", 5.0, 1.0, 1.0);
        avatarSection.getChildren().addAll(avatarLabel, avatarUpload);
        
        Label displayNameLabel = new Label("Wyświetlana nazwa");
        displayNameLabel.setStyle("-fx-font-weight: bold;");
        displayNameField = new TextField();
        displayNameField.setPromptText("Jak chcesz się nazywać?");
        
        Label usernameLabel = new Label("Nazwa użytkownika");
        usernameLabel.setStyle("-fx-font-weight: bold;");
        usernameField = new TextField();
        usernameField.setPromptText("Nazwa użytkownika");
        usernameField.setEditable(false);
        usernameField.getStyleClass().add("text-field");
        usernameField.setStyle("-fx-opacity: 0.7;");
        
        Label emailLabel = new Label("Adres email");
        emailLabel.setStyle("-fx-font-weight: bold;");
        emailField = new TextField();
        emailField.setPromptText("twoj@email.com");
        emailField.setEditable(true);
        
        Label bioLbl = new Label("Bio");
        bioLbl.setStyle("-fx-font-weight: bold;");
        bioTextArea = new TextArea();
        bioTextArea.setPromptText("Opowiedz coś o sobie...");
        bioTextArea.setPrefRowCount(4);
        bioTextArea.setWrapText(true);
        bioCounterLabel = new Label("0/500 znaków");
        bioCounterLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: gray;");
        
        bioTextArea.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.length() > 500) {
                bioTextArea.setText(oldVal);
            } else {
                bioCounterLabel.setText(newVal.length() + "/500 znaków");
            }
        });
        
        Button saveBtn = new Button("Zapisz profil");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> saveProfile());
        
        tab.getChildren().addAll(title, avatarSection, displayNameLabel, displayNameField, 
            usernameLabel, usernameField, emailLabel, emailField, 
            bioLbl, bioTextArea, bioCounterLabel, saveBtn);
        return tab;
    }
    
    private TextField createLabeledField(String label, String prompt, String hint) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        return field;
    }
    
    private VBox createPasswordTab() {
        VBox tab = new VBox(20);
        tab.setPadding(new Insets(10));
        
        Label title = new Label("Zmiana hasła");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        currentPasswordField = new PasswordField();
        currentPasswordField.setPromptText("Obecne hasło");
        currentPasswordVisible = new TextField();
        currentPasswordVisible.setPromptText("Obecne hasło");
        currentPasswordVisible.setVisible(false);
        currentPasswordVisible.setManaged(false);
        
        newPasswordField = new PasswordField();
        newPasswordField.setPromptText("Nowe hasło");
        newPasswordVisible = new TextField();
        newPasswordVisible.setPromptText("Nowe hasło");
        newPasswordVisible.setVisible(false);
        newPasswordVisible.setManaged(false);
        
        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Potwierdź nowe hasło");
        confirmPasswordVisible = new TextField();
        confirmPasswordVisible.setPromptText("Potwierdź nowe hasło");
        confirmPasswordVisible.setVisible(false);
        confirmPasswordVisible.setManaged(false);
        
        syncPasswordFields();
        
        VBox strengthBox = new VBox(5);
        passwordStrengthBar = new ProgressBar(0);
        passwordStrengthBar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(passwordStrengthBar, Priority.ALWAYS);
        passwordStrengthLabel = new Label("Brak");
        strengthBox.getChildren().addAll(passwordStrengthBar, passwordStrengthLabel);
        
        passwordRequirementsBox = createPasswordRequirements();
        
        newPasswordField.textProperty().addListener((obs, oldVal, newVal) -> updatePasswordStrength(newVal));
        newPasswordVisible.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.equals(newPasswordField.getText())) {
                updatePasswordStrength(newVal);
                newPasswordField.setText(newVal);
            }
        });
        
        Button saveBtn = new Button("Zmień hasło");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> changePassword());
        
        tab.getChildren().addAll(title, 
            new Label("Obecne hasło"), createPasswordBox(currentPasswordField, currentPasswordVisible, "current"),
            new Label("Nowe hasło"), createPasswordBox(newPasswordField, newPasswordVisible, "new"),
            strengthBox,
            new Label("Wymagania:"), passwordRequirementsBox,
            new Label("Potwierdź nowe hasło"), createPasswordBox(confirmPasswordField, confirmPasswordVisible, "confirm"),
            saveBtn);
        return tab;
    }
    
    private HBox createPasswordBox(PasswordField hidden, TextField visible, String type) {
        HBox box = new HBox(5);
        HBox.setHgrow(hidden, Priority.ALWAYS);
        HBox.setHgrow(visible, Priority.ALWAYS);
        Button toggle = new Button("Pokaż");
        toggle.setPrefWidth(100);
        toggle.setOnAction(e -> togglePasswordVisibility(type, hidden, visible, toggle));
        box.getChildren().addAll(hidden, visible, toggle);
        return box;
    }
    
    private void togglePasswordVisibility(String type, PasswordField hidden, TextField visible, Button toggle) {
        boolean show = !visible.isVisible();
        hidden.setVisible(!show);
        hidden.setManaged(!show);
        visible.setVisible(show);
        visible.setManaged(show);
        toggle.setText(show ? "Ukryj" : "Pokaż");
        
        if (type.equals("current")) showCurrentPassword = show;
        else if (type.equals("new")) showNewPassword = show;
        else if (type.equals("confirm")) showConfirmPassword = show;
    }
    
    private void syncPasswordFields() {
        currentPasswordField.textProperty().addListener((obs, oldVal, newVal) -> currentPasswordVisible.setText(newVal));
        currentPasswordVisible.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.equals(currentPasswordField.getText())) currentPasswordField.setText(newVal);
        });
        
        newPasswordField.textProperty().addListener((obs, oldVal, newVal) -> newPasswordVisible.setText(newVal));
        
        confirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> confirmPasswordVisible.setText(newVal));
        confirmPasswordVisible.textProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal.equals(confirmPasswordField.getText())) confirmPasswordField.setText(newVal);
        });
    }
    
    private VBox createPasswordRequirements() {
        VBox box = new VBox(5);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-border-color: #E5E7EB; -fx-border-width: 1; -fx-border-radius: 5;");
        
        box.getChildren().addAll(
            createRequirementLabel("X Minimum 12 znaków", "length"),
            createRequirementLabel("X Co najmniej jedna wielka litera", "uppercase"),
            createRequirementLabel("X Co najmniej jedna mała litera", "lowercase"),
            createRequirementLabel("X Co najmniej jedna cyfra", "digit"),
            createRequirementLabel("X Co najmniej jeden znak specjalny", "special")
        );
        return box;
    }
    
    private Label createRequirementLabel(String text, String requirement) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-text-fill: gray; -fx-font-size: 13px;");
        lbl.setUserData(requirement);
        return lbl;
    }
    
    private void updatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            passwordStrengthBar.setProgress(0);
            passwordStrengthLabel.setText("Brak");
            return;
        }
        
        int strength = 0;
        boolean hasLength = password.length() >= 12;
        boolean hasUppercase = Pattern.compile("[A-Z]").matcher(password).find();
        boolean hasLowercase = Pattern.compile("[a-z]").matcher(password).find();
        boolean hasDigit = Pattern.compile("[0-9]").matcher(password).find();
        boolean hasSpecial = Pattern.compile("[!@#$%^&*(),.?\":{}|<>]").matcher(password).find();
        
        if (hasLength) strength++;
        if (hasUppercase) strength++;
        if (hasLowercase) strength++;
        if (hasDigit) strength++;
        if (hasSpecial) strength++;
        
        passwordRequirementsBox.getChildren().forEach(node -> {
            if (node instanceof Label label) {
                String req = (String) label.getUserData();
                boolean met = (req.equals("length") && hasLength) || 
                             (req.equals("uppercase") && hasUppercase) ||
                             (req.equals("lowercase") && hasLowercase) ||
                             (req.equals("digit") && hasDigit) ||
                             (req.equals("special") && hasSpecial);
                
                String text = label.getText().substring(2);
                label.setText((met ? "V " : "X ") + text);
                label.setStyle("-fx-text-fill: " + (met ? "#10B981" : "gray") + "; -fx-font-size: 13px;");
            }
        });
        
        passwordStrengthBar.setProgress(strength / 5.0);
        String[] labels = {"Brak", "Bardzo słabe", "Słabe", "Średnie", "Silne", "Bardzo silne"};
        String[] colors = {"gray", "#EF4444", "#F59E0B", "#F59E0B", "#10B981", "#10B981"};
        passwordStrengthLabel.setText(labels[strength]);
        passwordStrengthLabel.setStyle("-fx-text-fill: " + colors[strength] + "; -fx-font-weight: bold;");
        passwordStrengthBar.setStyle("-fx-accent: " + colors[strength] + ";");
    }
    
    private VBox createPrivacyTab() {
        VBox tab = new VBox(20);
        tab.setPadding(new Insets(10));
        
        Label title = new Label("Ustawienia prywatności");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label visibilityLabel = new Label("Widoczność profilu:");
        visibilityLabel.setStyle("-fx-font-weight: bold;");
        
        ToggleGroup visibilityGroup = new ToggleGroup();
        
        HBox publicBox = new HBox(5);
        publicBox.setAlignment(Pos.CENTER_LEFT);
        publicProfileRadio = new RadioButton("Publiczny - Każdy może zobaczyć Twój profil");
        publicProfileRadio.setToggleGroup(visibilityGroup);
        publicBox.getChildren().add(publicProfileRadio);
        
        HBox privateBox = new HBox(5);
        privateBox.setAlignment(Pos.CENTER_LEFT);
        privateProfileRadio = new RadioButton("Prywatny - Tylko obserwujący mogą zobaczyć Twój profil");
        privateProfileRadio.setToggleGroup(visibilityGroup);
        privateBox.getChildren().add(privateProfileRadio);
        
        showEmailCheck = new CheckBox("Pokaż email");
        allowCommentsCheck = new CheckBox("Zezwalaj na komentarze");
        allowRatingsCheck = new CheckBox("Zezwalaj na oceny");
        showReadingListCheck = new CheckBox("Pokaż listę lektur");
        allowFollowersCheck = new CheckBox("Zezwalaj na obserwowanie");
        
        Button saveBtn = new Button("Zapisz ustawienia prywatności");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> savePrivacySettings());
        
        tab.getChildren().addAll(title, visibilityLabel, publicBox, privateBox,
            new Separator(), showEmailCheck, allowCommentsCheck, allowRatingsCheck, 
            showReadingListCheck, allowFollowersCheck, saveBtn);
        return tab;
    }
    
    private VBox createNotificationsTab() {
        VBox tab = new VBox(20);
        tab.setPadding(new Insets(10));
        
        Label title = new Label("Powiadomienia");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        HBox bulkActions = new HBox(10);
        Button enableAll = new Button("Włącz wszystkie");
        Button disableAll = new Button("Wyłącz wszystkie");
        enableAll.setOnAction(e -> {
            notifyCommentsCheck.setSelected(true);
            notifyRatingsCheck.setSelected(true);
            notifyFollowersCheck.setSelected(true);
            notifyChapterUpdatesCheck.setSelected(true);
        });
        disableAll.setOnAction(e -> {
            notifyCommentsCheck.setSelected(false);
            notifyRatingsCheck.setSelected(false);
            notifyFollowersCheck.setSelected(false);
            notifyChapterUpdatesCheck.setSelected(false);
        });
        bulkActions.getChildren().addAll(enableAll, disableAll);
        
        notifyCommentsCheck = new CheckBox("Powiadomienia o nowych komentarzach");
        notifyRatingsCheck = new CheckBox("Powiadomienia o nowych ocenach");
        notifyFollowersCheck = new CheckBox("Powiadomienia o nowych obserwujących");
        notifyChapterUpdatesCheck = new CheckBox("Powiadomienia o nowych rozdziałach");
        
        Button saveBtn = new Button("Zapisz ustawienia powiadomień");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> saveNotificationSettings());
        
        tab.getChildren().addAll(title, bulkActions, notifyCommentsCheck, notifyRatingsCheck, 
            notifyFollowersCheck, notifyChapterUpdatesCheck, saveBtn);
        return tab;
    }
    
    private VBox createApplicationTab() {
        VBox tab = new VBox(20);
        tab.setPadding(new Insets(10));
        
        Label title = new Label("Ustawienia aplikacji");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label themeLabel = new Label("Motyw aplikacji:");
        themeLabel.setStyle("-fx-font-weight: bold;");
        
        ToggleGroup themeGroup = new ToggleGroup();
        
        HBox lightBox = new HBox(5);
        lightBox.setAlignment(Pos.CENTER_LEFT);
        lightThemeRadio = new RadioButton("Jasny motyw");
        lightThemeRadio.setToggleGroup(themeGroup);
        lightThemeRadio.setUserData("light");
        lightBox.getChildren().add(lightThemeRadio);
        
        HBox darkBox = new HBox(5);
        darkBox.setAlignment(Pos.CENTER_LEFT);
        darkThemeRadio = new RadioButton("Ciemny motyw");
        darkThemeRadio.setToggleGroup(themeGroup);
        darkThemeRadio.setUserData("dark");
        darkBox.getChildren().add(darkThemeRadio);
        
        themeGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                String theme = (String) newVal.getUserData();
                applyTheme(theme);
            }
        });
        
        Button saveBtn = new Button("Zapisz ustawienia aplikacji");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setOnAction(e -> saveApplicationSettings());
        
        tab.getChildren().addAll(title, themeLabel, lightBox, darkBox, saveBtn);
        return tab;
    }
    
    private void loadSettingsData() {
        new Thread(() -> {
            try {
                currentUser = apiService.getCurrentUser();
                currentSettings = apiService.getSettings();
                
                Platform.runLater(() -> {
                    if (currentUser != null) {
                        if (currentUser.getAvatar() != null) avatarUpload.setImageUrl(currentUser.getAvatar());
                        displayNameField.setText(currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "");
                        usernameField.setText(currentUser.getUsername() != null ? currentUser.getUsername() : "");
                        emailField.setText(currentUser.getEmail() != null ? currentUser.getEmail() : "");
                        bioTextArea.setText(currentUser.getBio() != null ? currentUser.getBio() : "");
                        bioCounterLabel.setText((currentUser.getBio() != null ? currentUser.getBio().length() : 0) + "/500 znaków");
                    }
                    
                    if (currentSettings != null) {
                        String privacy = (String) currentSettings.getOrDefault("privacy", "public_");
                        if ("public_".equals(privacy)) publicProfileRadio.setSelected(true);
                        else privateProfileRadio.setSelected(true);
                        
                        showEmailCheck.setSelected((Boolean) currentSettings.getOrDefault("showEmail", false));
                        allowCommentsCheck.setSelected((Boolean) currentSettings.getOrDefault("allowComments", true));
                        allowRatingsCheck.setSelected((Boolean) currentSettings.getOrDefault("allowRatings", true));
                        showReadingListCheck.setSelected((Boolean) currentSettings.getOrDefault("showReadingList", true));
                        allowFollowersCheck.setSelected((Boolean) currentSettings.getOrDefault("allowFollowers", true));
                        
                        notifyCommentsCheck.setSelected((Boolean) currentSettings.getOrDefault("notifyComments", true));
                        notifyRatingsCheck.setSelected((Boolean) currentSettings.getOrDefault("notifyRatings", true));
                        notifyFollowersCheck.setSelected((Boolean) currentSettings.getOrDefault("notifyFollowers", true));
                        notifyChapterUpdatesCheck.setSelected((Boolean) currentSettings.getOrDefault("notifyChapterUpdates", true));
                        
                        String theme = (String) currentSettings.getOrDefault("theme", "light");
                        if ("light".equals(theme)) lightThemeRadio.setSelected(true);
                        else darkThemeRadio.setSelected(true);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd podczas ładowania ustawień: " + e.getMessage()));
            }
        }).start();
    }
    
    private void saveProfile() {
        new Thread(() -> {
            try {
                Map<String, Object> profileData = new HashMap<>();
                profileData.put("displayName", displayNameField.getText());
                profileData.put("email", emailField.getText());
                profileData.put("bio", bioTextArea.getText());
                String avatarUrl = avatarUpload.getImageUrl();
                if (avatarUrl != null && !avatarUrl.isEmpty()) {
                    profileData.put("avatar", avatarUrl);
                }
                apiService.updateProfile(profileData);
                currentUser = apiService.getCurrentUser();
                Platform.runLater(() -> showSuccess("Profil został zaktualizowany!"));
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd podczas zapisywania profilu: " + e.getMessage()));
            }
        }).start();
    }
    
    private void changePassword() {
        String current = showCurrentPassword ? currentPasswordVisible.getText() : currentPasswordField.getText();
        String newPwd = showNewPassword ? newPasswordVisible.getText() : newPasswordField.getText();
        String confirm = showConfirmPassword ? confirmPasswordVisible.getText() : confirmPasswordField.getText();
        
        if (current.isEmpty() || newPwd.isEmpty() || confirm.isEmpty()) {
            showError("Wszystkie pola hasła są wymagane!");
            return;
        }
        if (!newPwd.equals(confirm)) {
            showError("Nowe hasła nie są zgodne!");
            return;
        }
        if (newPwd.length() < 12) {
            showError("Nowe hasło musi mieć minimum 12 znaków!");
            return;
        }
        
        boolean hasUpper = Pattern.compile("[A-Z]").matcher(newPwd).find();
        boolean hasLower = Pattern.compile("[a-z]").matcher(newPwd).find();
        boolean hasDigit = Pattern.compile("[0-9]").matcher(newPwd).find();
        boolean hasSpecial = Pattern.compile("[!@#$%^&*(),.?\":{}|<>]").matcher(newPwd).find();
        
        if (!hasUpper || !hasLower || !hasDigit || !hasSpecial) {
            showError("Hasło nie spełnia wszystkich wymagań!");
            return;
        }
        
        new Thread(() -> {
            try {
                String encryptedCurrent = com.storyverse.client.utils.PasswordUtils.encryptPassword(current);
                String encryptedNew = com.storyverse.client.utils.PasswordUtils.encryptPassword(newPwd);
                
                apiService.changePassword(encryptedCurrent, encryptedNew);
                Platform.runLater(() -> {
                    showSuccess("Hasło zostało zmienione pomyślnie!");
                    currentPasswordField.clear();
                    newPasswordField.clear();
                    confirmPasswordField.clear();
                    currentPasswordVisible.clear();
                    newPasswordVisible.clear();
                    confirmPasswordVisible.clear();
                    updatePasswordStrength("");
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd podczas zmiany hasła: " + e.getMessage()));
            }
        }).start();
    }
    
    private void savePrivacySettings() {
        new Thread(() -> {
            try {
                Map<String, Object> settings = new HashMap<>();
                settings.put("privacy", publicProfileRadio.isSelected() ? "public_" : "private_");
                settings.put("showEmail", showEmailCheck.isSelected());
                settings.put("allowComments", allowCommentsCheck.isSelected());
                settings.put("allowRatings", allowRatingsCheck.isSelected());
                settings.put("showReadingList", showReadingListCheck.isSelected());
                settings.put("allowFollowers", allowFollowersCheck.isSelected());
                apiService.updateSettings(settings);
                Platform.runLater(() -> showSuccess("Ustawienia prywatności zostały zapisane!"));
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd podczas zapisywania: " + e.getMessage()));
            }
        }).start();
    }
    
    private void saveNotificationSettings() {
        new Thread(() -> {
            try {
                Map<String, Object> settings = new HashMap<>();
                settings.put("notifyComments", notifyCommentsCheck.isSelected());
                settings.put("notifyRatings", notifyRatingsCheck.isSelected());
                settings.put("notifyFollowers", notifyFollowersCheck.isSelected());
                settings.put("notifyChapterUpdates", notifyChapterUpdatesCheck.isSelected());
                apiService.updateSettings(settings);
                Platform.runLater(() -> showSuccess("Ustawienia powiadomień zostały zapisane!"));
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd podczas zapisywania: " + e.getMessage()));
            }
        }).start();
    }
    
    private void saveApplicationSettings() {
        new Thread(() -> {
            try {
                String theme = lightThemeRadio.isSelected() ? "light" : "dark";
                Map<String, Object> settings = new HashMap<>();
                settings.put("theme", theme);
                apiService.updateSettings(settings);
                StoryVerseClientApp.saveThemeToBackend(theme);
                Platform.runLater(() -> showSuccess("Ustawienia aplikacji zostały zapisane!"));
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd podczas zapisywania: " + e.getMessage()));
            }
        }).start();
    }
    
    private void applyTheme(String theme) {
        StoryVerseClientApp.getThemeManager().setTheme(theme);
    }
    
    private VBox createDataTab() {
        VBox tab = new VBox(20);
        tab.setPadding(new Insets(10));
        
        Label title = new Label("Zarządzanie danymi");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        VBox exportBox = new VBox(10);
        Label exportLabel = new Label("Eksport danych");
        exportLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        
        Label exportDesc = new Label(
            "Eksportuj wszystkie swoje dane do pliku JSON. Obejmuje to:\n" +
            "• Profil użytkownika\n" +
            "• Opowiadania\n" +
            "• Bibliotekę\n" +
            "• Ustawienia\n" +
            "• Listę obserwowanych i obserwujących"
        );
        exportDesc.setWrapText(true);
        exportDesc.getStyleClass().add("text-muted");
        
        Button exportButton = new Button("Eksportuj dane");
        exportButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.DOWNLOAD, "14"));
        exportButton.getStyleClass().add("btn-primary");
        exportButton.setOnAction(e -> handleExportData());
        
        exportBox.getChildren().addAll(exportLabel, exportDesc, exportButton);
        
        Separator separator = new Separator();
        
        VBox importBox = new VBox(10);
        Label importLabel = new Label("Import danych");
        importLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        
        Label importDesc = new Label(
            "Importuj dane z pliku JSON. Spowoduje to aktualizację:\n" +
            "• Profilu użytkownika (nazwa wyświetlana, bio)\n" +
            "• Ustawień aplikacji\n" +
            "\nUwaga: Opowiadania i biblioteka nie zostaną automatycznie zaimportowane."
        );
        importDesc.setWrapText(true);
        importDesc.getStyleClass().add("text-muted");
        
        Button importButton = new Button("Importuj dane");
        importButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.UPLOAD, "14"));
        importButton.getStyleClass().add("btn-secondary");
        importButton.setOnAction(e -> handleImportData());
        
        importBox.getChildren().addAll(importLabel, importDesc, importButton);
        
        tab.getChildren().addAll(title, exportBox, separator, importBox);
        return tab;
    }
    
    private void handleExportData() {
        new Thread(() -> {
            try {
                Stage stage = (Stage) this.getScene().getWindow();
                Platform.runLater(() -> {
                    try {
                        dataExportService.exportUserData(stage);
                        showSuccess("Dane zostały pomyślnie wyeksportowane!");
                    } catch (Exception e) {
                        showError("Błąd podczas eksportowania danych: " + e.getMessage());
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
            }
        }).start();
    }
    
    private void handleImportData() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Potwierdzenie importu");
        confirmAlert.setHeaderText("Importowanie danych");
        confirmAlert.setContentText(
            "Import nadpisze twoje obecne ustawienia i dane profilu.\n" +
            "Czy na pewno chcesz kontynuować?"
        );
        ThemeManager.getInstance().applyThemeToDialog(confirmAlert);
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                new Thread(() -> {
                    try {
                        Stage stage = (Stage) this.getScene().getWindow();
                        Platform.runLater(() -> {
                            try {
                                UserDataExport importData = dataExportService.importUserData(stage);
                                if (importData != null) {
                                    dataExportService.applyImportedData(importData);
                                    showSuccess("Dane zostały pomyślnie zaimportowane! Odśwież stronę aby zobaczyć zmiany.");
                                    loadSettingsData();
                                }
                            } catch (Exception e) {
                                showError("Błąd podczas importowania danych: " + e.getMessage());
                            }
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
                    }
                }).start();
            }
        });
    }
    
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText(null);
        alert.setContentText(message);
        ThemeManager.getInstance().applyThemeToDialog(alert);
        alert.showAndWait();
    }
    
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sukces");
        alert.setHeaderText(null);
        alert.setContentText(message);
        ThemeManager.getInstance().applyThemeToDialog(alert);
        alert.showAndWait();
    }
}
