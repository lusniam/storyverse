package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.AuthResponse;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.CredentialsManager;
import com.storyverse.client.utils.PasswordUtils;
import com.storyverse.client.utils.ThemeManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class LoginView {

    private VBox view;
    private ApiService apiService;

    public LoginView() {
        this.apiService = StoryVerseClientApp.getApiService();
        createView();
    }

    private void createView() {
        view = new VBox(20);
        view.setAlignment(Pos.CENTER);
        view.setPadding(new Insets(50));

        Label titleLabel = new Label("StoryVerse");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 52));
        titleLabel.setStyle("-fx-text-fill: #7c3aed; -fx-effect: dropshadow(gaussian, rgba(124, 58, 237, 0.3), 10, 0, 0, 2);");

        Label subtitleLabel = new Label("Platforma dla Pisarzy");
        subtitleLabel.setFont(Font.font("System", FontWeight.NORMAL, 20));
        subtitleLabel.getStyleClass().add("text-muted");

        VBox formBox = new VBox(20);
        formBox.setMaxWidth(440);
        formBox.setAlignment(Pos.CENTER);
        formBox.getStyleClass().add("card");
        formBox.setPadding(new Insets(40));

        Label loginLabel = new Label("Zaloguj się do konta");
        loginLabel.setFont(Font.font("System", FontWeight.BOLD, 26));
        loginLabel.getStyleClass().add("text-primary");

        Label descLabel = new Label("Wprowadź swoje dane, aby kontynuować");
        descLabel.getStyleClass().add("text-muted");

        VBox usernameBox = new VBox(8);
        Label usernameLabel = new Label("Nazwa użytkownika lub email");
        usernameLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));
        usernameLabel.getStyleClass().add("text-secondary");
        
        TextField usernameField = new TextField();
        usernameField.setPromptText("Wprowadź nazwę użytkownika lub email");
        usernameField.setPrefHeight(45);
        usernameBox.getChildren().addAll(usernameLabel, usernameField);

        VBox passwordBox = new VBox(8);
        Label passwordLabel = new Label("Hasło");
        passwordLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 13));
        passwordLabel.getStyleClass().add("text-secondary");
        
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Wprowadź hasło");
        passwordField.setPrefHeight(45);
        passwordBox.getChildren().addAll(passwordLabel, passwordField);

        CheckBox rememberMeCheckBox = new CheckBox("Zapamiętaj mnie");
        rememberMeCheckBox.getStyleClass().add("text-secondary");
        rememberMeCheckBox.setStyle("-fx-font-size: 13px;");
        
        if (CredentialsManager.hasRememberedCredentials()) {
            String savedUsername = CredentialsManager.getSavedUsername();
            String savedPassword = CredentialsManager.getSavedPassword();
            
            if (savedUsername != null) {
                usernameField.setText(savedUsername);
            }
            if (savedPassword != null) {
                passwordField.setText(savedPassword);
            }
            rememberMeCheckBox.setSelected(true);
        }

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-card");
        errorLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 13px; -fx-padding: 8 12 8 12;");
        errorLabel.setWrapText(true);
        errorLabel.setVisible(false);
        errorLabel.setMaxWidth(Double.MAX_VALUE);

        Button loginButton = new Button("Zaloguj się");
        loginButton.setPrefWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(48);
        loginButton.getStyleClass().add("btn-primary");
        loginButton.setStyle("-fx-font-size: 15px;");

        HBox registerBox = new HBox(5);
        registerBox.setAlignment(Pos.CENTER);
        Label noAccountLabel = new Label("Nie masz konta?");
        noAccountLabel.getStyleClass().add("text-secondary");
        
        Hyperlink registerLink = new Hyperlink("Zarejestruj się");
        registerLink.setStyle("-fx-font-weight: 600;");
        
        registerBox.getChildren().addAll(noAccountLabel, registerLink);

        loginButton.setOnAction(e -> handleLogin(usernameField, passwordField, rememberMeCheckBox, errorLabel, loginButton));
        passwordField.setOnAction(e -> handleLogin(usernameField, passwordField, rememberMeCheckBox, errorLabel, loginButton));
        registerLink.setOnAction(e -> showRegisterView());

        loginButton.setOnMouseEntered(e -> loginButton.setStyle("-fx-font-size: 15px; -fx-cursor: hand;"));
        loginButton.setOnMouseExited(e -> loginButton.setStyle("-fx-font-size: 15px;"));

        formBox.getChildren().addAll(
            loginLabel,
            descLabel,
            usernameBox,
            passwordBox,
            rememberMeCheckBox,
            errorLabel,
            loginButton,
            registerBox
        );

        view.getChildren().addAll(titleLabel, subtitleLabel, formBox);
    }

    private void handleLogin(TextField usernameField, PasswordField passwordField, CheckBox rememberMeCheckBox, Label errorLabel, Button loginButton) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError(errorLabel, "Wypełnij wszystkie pola");
            return;
        }

        loginButton.setDisable(true);
        loginButton.setText("Logowanie...");

        new Thread(() -> {
            try {
                String encryptedPassword = PasswordUtils.encryptPassword(password);
                AuthResponse response = apiService.login(username, encryptedPassword);
                apiService.setAuthToken(response.getToken());
                
                com.storyverse.client.model.User user = apiService.getUserProfile(response.getUsername());
                apiService.setCurrentUser(user);
                
                Platform.runLater(() -> {
                    if (rememberMeCheckBox.isSelected()) {
                        CredentialsManager.saveCredentials(username, password);
                    } else {
                        CredentialsManager.clearCredentials();
                    }
                    StoryVerseClientApp.showMainView();
                });
            } catch (Exception ex) {
                Platform.runLater(() -> {
                    String errorMessage = ex.getMessage();
                    if (errorMessage != null && errorMessage.contains("Connect to")) {
                        showError(errorLabel, "Nie można połączyć się z serwerem.");
                    } else if (errorMessage != null && !errorMessage.isEmpty()) {
                        showError(errorLabel, errorMessage);
                    } else {
                        showError(errorLabel, "Błąd logowania");
                    }
                    loginButton.setDisable(false);
                    loginButton.setText("Zaloguj się");
                });
            }
        }).start();
    }

    private void showError(Label errorLabel, String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }

    private void showRegisterView() {
        RegisterView registerView = new RegisterView();
        StoryVerseClientApp.getPrimaryStage().getScene().setRoot(registerView.getView());
        ThemeManager.getInstance().setScene(StoryVerseClientApp.getPrimaryStage().getScene());
    }

    public VBox getView() {
        return view;
    }
}
