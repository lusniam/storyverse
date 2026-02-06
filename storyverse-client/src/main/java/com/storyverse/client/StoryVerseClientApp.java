package com.storyverse.client;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.ui.*;
import com.storyverse.client.model.*;
import com.storyverse.client.utils.CredentialsManager;
import com.storyverse.client.utils.PasswordUtils;
import com.storyverse.client.utils.ThemeManager;
import java.util.Map;

public class StoryVerseClientApp extends Application {

    private static Stage primaryStage;
    private static ApiService apiService;
    private static ThemeManager themeManager;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        apiService = new ApiService();
        themeManager = ThemeManager.getInstance();

        primaryStage.setTitle("StoryVerse - Platforma dla Pisarzy");
        primaryStage.setWidth(1200);
        primaryStage.setHeight(800);
        
        primaryStage.setOnCloseRequest(event -> {
            Platform.exit();
            System.exit(0);
        });

        if (CredentialsManager.hasRememberedCredentials()) {
            attemptAutoLogin();
        } else {
            showHomePage();
        }

        primaryStage.show();
    }
    
    private static void attemptAutoLogin() {
        String savedUsername = CredentialsManager.getSavedUsername();
        String savedPassword = CredentialsManager.getSavedPassword();
        
        if (savedUsername != null && savedPassword != null) {
            VBox loadingBox = new VBox(20);
            loadingBox.setAlignment(Pos.CENTER);
            loadingBox.getStyleClass().add("background");
            
            Label titleLabel = new Label("StoryVerse");
            titleLabel.setStyle("-fx-font-size: 52px; -fx-font-weight: bold; -fx-text-fill: #7c3aed;");
            
            ProgressIndicator progress = new ProgressIndicator();
            progress.setPrefSize(50, 50);
            
            Label statusLabel = new Label("Logowanie...");
            statusLabel.getStyleClass().add("text-muted");
            statusLabel.setStyle("-fx-font-size: 16px;");
            
            loadingBox.getChildren().addAll(titleLabel, progress, statusLabel);
            
            Scene loadingScene = new Scene(loadingBox, 1200, 800);
            loadingScene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
            themeManager.setScene(loadingScene);
            primaryStage.setScene(loadingScene);
            
            new Thread(() -> {
                try {
                    String encryptedPassword = PasswordUtils.encryptPassword(savedPassword);
                    AuthResponse response = apiService.login(savedUsername, encryptedPassword);
                    apiService.setAuthToken(response.getToken());
                    
                    User user = apiService.getUserProfile(response.getUsername());
                    apiService.setCurrentUser(user);
                    
                    javafx.application.Platform.runLater(() -> showMainView());
                } catch (Exception e) {
                    CredentialsManager.clearCredentials();
                    javafx.application.Platform.runLater(() -> {
                        showLoginView();
                        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                            javafx.scene.control.Alert.AlertType.WARNING);
                        alert.setTitle("Automatyczne logowanie nie powiodło się");
                        alert.setHeaderText(null);
                        alert.setContentText("Sesja wygasła. Proszę zalogować się ponownie.");
                        ThemeManager.getInstance().applyThemeToDialog(alert);
                        alert.show();
                    });
                }
            }).start();
        } else {
            showHomePage();
        }
    }

    public static void showHomePage() {
        HomePage homePage = new HomePage();
        Scene scene = new Scene(homePage.getView(), 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void showLoginView() {
        LoginView loginView = new LoginView();
        Scene scene = new Scene(loginView.getView(), 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void showMainView() {
        MainView mainView = new MainView();
        Scene scene = new Scene(mainView.getView(), 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
        loadUserSettings();
    }

    public static void showStoryFormView() {
        showStoryFormView(null);
    }

    public static void showStoryFormView(Story story) {
        StoryFormView storyFormView = new StoryFormView(story);
        Scene scene = new Scene(storyFormView, 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void showChapterFormView(String storyId) {
        showChapterFormView(storyId, null);
    }

    public static void showChapterFormView(String storyId, Chapter chapter) {
        ChapterFormView chapterFormView = new ChapterFormView(storyId, chapter);
        Scene scene = new Scene(chapterFormView, 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void showStoryDetailView(Story story) {
        StoryDetailView storyDetailView = new StoryDetailView(story);
        Scene scene = new Scene(storyDetailView, 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void showChapterReadView(Chapter chapter, String storyId) {
        ChapterReadView chapterReadView = new ChapterReadView(chapter, storyId);
        Scene scene = new Scene(chapterReadView, 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void showLibraryView() {
        LibraryView libraryView = new LibraryView();
        Scene scene = new Scene(libraryView, 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void showNotificationsView() {
        NotificationsView notificationsView = new NotificationsView();
        Scene scene = new Scene(notificationsView, 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void showProfileView() {
        showProfileView(null);
    }

    public static void showProfileView(String username) {
        ProfileView profileView = new ProfileView(username);
        Scene scene = new Scene(profileView, 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void showSettingsView() {
        SettingsView settingsView = new SettingsView();
        Scene scene = new Scene(settingsView, 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void showBrowseView() {
        BrowseView browseView = new BrowseView();
        Scene scene = new Scene(browseView, 1200, 800);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void showAdminPanelView() {
        if (apiService.getCurrentUser() == null || !apiService.getCurrentUser().getRole().equals("admin")) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Brak dostępu");
            alert.setHeaderText(null);
            alert.setContentText("Tylko administratorzy mają dostęp do tego panelu.");
            alert.showAndWait();
            return;
        }
        
        AdminPanelView adminPanelView = new AdminPanelView();
        Scene scene = new Scene(adminPanelView, 1400, 900);
        scene.getStylesheets().add(StoryVerseClientApp.class.getResource("/styles/app-styles.css").toExternalForm());
        themeManager.setScene(scene);
        primaryStage.setScene(scene);
    }

    public static void logout() {
        apiService.setAuthToken(null);
        apiService.setCurrentUser(null);
        showHomePage();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static ApiService getApiService() {
        return apiService;
    }
    
    public static ThemeManager getThemeManager() {
        return themeManager;
    }
    
    /**
     * Load user settings from backend and apply them
     */
    private static void loadUserSettings() {
        if (apiService.getCurrentUser() == null) {
            return;
        }

        new Thread(() -> {
            try {
                Map<String, Object> settings = apiService.getSettings();
                javafx.application.Platform.runLater(() -> {
                    themeManager.loadFromBackendSettings(settings);
                });
            } catch (Exception e) {
            }
        }).start();
    }
    
    /**
     * Save theme setting to backend
     */
    public static void saveThemeToBackend(String theme) {
        if (apiService.getCurrentUser() == null) {
            return;
        }

        new Thread(() -> {
            try {
                Map<String, Object> settings = new java.util.HashMap<>();
                settings.put("theme", theme);
                apiService.updateSettings(settings);
            } catch (Exception e) {
            }
        }).start();
    }

    public static void applyUserPreferences(Scene scene) {
        if (apiService.getCurrentUser() == null) {
            return;
        }

        new Thread(() -> {
            try {
                User.UserPreferences prefs = apiService.getPreferences();
                javafx.application.Platform.runLater(() -> {
                    switch(prefs.getTheme()) {
                        case "light" -> scene.getRoot().setStyle("-fx-base: white;");
                        case "dark" -> scene.getRoot().setStyle("-fx-base: #2b2b2b;");
                        case "auto" -> {
                        }
                    }

                    double fontSize = switch (prefs.getFontSize()) {
                        case "small" -> 12.0;
                        case "medium" -> 14.0;
                        case "large" -> 16.0;
                        case "xlarge" -> 18.0;
                        default -> 14.0;
                    };
                    scene.getRoot().setStyle(scene.getRoot().getStyle() + 
                        String.format("-fx-font-size: %.0fpx;", fontSize));
                });
            } catch (Exception e) {
            }
        }).start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
