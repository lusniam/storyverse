package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.AuthResponse;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.PasswordUtils;
import com.storyverse.client.utils.IconHelper;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class RegisterView {

    private VBox view;
    private ApiService apiService;

    public RegisterView() {
        this.apiService = StoryVerseClientApp.getApiService();
        createView();
    }

    private void createView() {
        VBox contentBox = new VBox(20);
        contentBox.setAlignment(Pos.CENTER);
        contentBox.setPadding(new Insets(50));

        Label titleLabel = new Label("StoryVerse");
        titleLabel.getStyleClass().add("heading-1");
        titleLabel.setStyle("-fx-text-fill: #7c3aed;");

        VBox formBox = new VBox(20);
        formBox.setMaxWidth(450);
        formBox.setAlignment(Pos.CENTER_LEFT);
        formBox.getStyleClass().add("card");
        formBox.setStyle("-fx-padding: 40;");

        Label registerLabel = new Label("Zarejestruj się");
        registerLabel.getStyleClass().add("heading-2");

        VBox usernameBox = new VBox(8);
        Label usernameLabel = new Label("Nazwa użytkownika");
        usernameLabel.getStyleClass().add("form-label");
        TextField usernameField = new TextField();
        usernameField.setPromptText("tylko małe litery, cyfry, !, @, #");
        usernameField.setPrefHeight(45);
        usernameField.getStyleClass().add("text-input");
        usernameBox.getChildren().addAll(usernameLabel, usernameField);

        VBox emailBox = new VBox(8);
        Label emailLabel = new Label("Email");
        emailLabel.getStyleClass().add("form-label");
        TextField emailField = new TextField();
        emailField.setPromptText("twoj@email.com");
        emailField.setPrefHeight(45);
        emailField.getStyleClass().add("text-input");
        emailBox.getChildren().addAll(emailLabel, emailField);

        VBox displayNameBox = new VBox(8);
        Label displayNameLabel = new Label("Nazwa wyświetlana");
        displayNameLabel.getStyleClass().add("form-label");
        TextField displayNameField = new TextField();
        displayNameField.setPromptText("Jak chcesz być wyświetlany");
        displayNameField.setPrefHeight(45);
        displayNameField.getStyleClass().add("text-input");
        displayNameBox.getChildren().addAll(displayNameLabel, displayNameField);

        VBox passwordBox = new VBox(8);
        Label passwordLabel = new Label("Hasło");
        passwordLabel.getStyleClass().add("form-label");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Minimum 12 znaków");
        passwordField.setPrefHeight(45);
        passwordField.getStyleClass().add("text-input");
        
        HBox strengthIndicatorBox = new HBox(10);
        strengthIndicatorBox.setAlignment(Pos.CENTER_LEFT);
        
        Label strengthLabel = new Label("Siła hasła:");
        strengthLabel.getStyleClass().add("text-muted");
        strengthLabel.setStyle("-fx-font-size: 12px;");
        
        Label strengthValueLabel = new Label("Brak");
        strengthValueLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        strengthValueLabel.getStyleClass().add("text-muted");
        
        ProgressBar strengthBar = new ProgressBar(0);
        strengthBar.setPrefWidth(150);
        strengthBar.setPrefHeight(8);
        strengthBar.getStyleClass().add("progress-bar");
        
        strengthIndicatorBox.getChildren().addAll(strengthLabel, strengthValueLabel, strengthBar);
        
        VBox requirementsBox = new VBox(4);
        requirementsBox.setStyle("-fx-padding: 8 0 0 0;");
        
        Label requirementsTitle = new Label("Wymagania hasła:");
        requirementsTitle.getStyleClass().add("text-muted");
        requirementsTitle.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        
        Label req1 = createRequirementLabel("✗ Co najmniej 12 znaków", false);
        Label req2 = createRequirementLabel("✗ Co najmniej jedna wielka litera", false);
        Label req3 = createRequirementLabel("✗ Co najmniej jedna mała litera", false);
        Label req4 = createRequirementLabel("✗ Co najmniej jedna cyfra", false);
        Label req5 = createRequirementLabel("✗ Co najmniej jeden znak specjalny", false);
        
        requirementsBox.getChildren().addAll(requirementsTitle, req1, req2, req3, req4, req5);
        
        passwordField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                strengthValueLabel.setText("Brak");
                strengthValueLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
                strengthValueLabel.getStyleClass().clear();
                strengthValueLabel.getStyleClass().add("text-muted");
                strengthBar.setProgress(0);
                strengthBar.setStyle("");
                
                updateRequirement(req1, false, "Co najmniej 12 znaków");
                updateRequirement(req2, false, "Co najmniej jedna wielka litera");
                updateRequirement(req3, false, "Co najmniej jedna mała litera");
                updateRequirement(req4, false, "Co najmniej jedna cyfra");
                updateRequirement(req5, false, "Co najmniej jeden znak specjalny");
                return;
            }
            
            PasswordUtils.PasswordStrength strength = PasswordUtils.calculateStrength(newValue);
            strengthValueLabel.setText(strength.getStrength());
            strengthValueLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + strength.getColor() + ";");
            strengthBar.setProgress(strength.getPercentage() / 100.0);
            strengthBar.setStyle("-fx-accent: " + strength.getColor() + ";");
            
            updateRequirement(req1, newValue.length() >= 12, "Co najmniej 12 znaków");
            updateRequirement(req2, newValue.matches(".*[A-Z].*"), "Co najmniej jedna wielka litera");
            updateRequirement(req3, newValue.matches(".*[a-z].*"), "Co najmniej jedna mała litera");
            updateRequirement(req4, newValue.matches(".*[0-9].*"), "Co najmniej jedna cyfra");
            updateRequirement(req5, newValue.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*"), "Co najmniej jeden znak specjalny");
        });
        
        passwordBox.getChildren().addAll(passwordLabel, passwordField, strengthIndicatorBox, requirementsBox);

        VBox confirmPasswordBox = new VBox(8);
        Label confirmPasswordLabel = new Label("Potwierdź hasło");
        confirmPasswordLabel.getStyleClass().add("form-label");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Wpisz hasło ponownie");
        confirmPasswordField.setPrefHeight(45);
        confirmPasswordField.getStyleClass().add("text-input");
        confirmPasswordBox.getChildren().addAll(confirmPasswordLabel, confirmPasswordField);

        Label errorLabel = new Label();
        errorLabel.getStyleClass().add("error-label");
        errorLabel.setStyle("-fx-font-size: 14px; -fx-padding: 8 0 0 0;");
        errorLabel.setVisible(false);
        errorLabel.setWrapText(true);

        Button registerButton = new Button("Zarejestruj");
        registerButton.setPrefWidth(Double.MAX_VALUE);
        registerButton.setPrefHeight(45);
        registerButton.getStyleClass().add("btn-primary");

        HBox loginLinkBox = new HBox(5);
        loginLinkBox.setAlignment(Pos.CENTER);
        Label loginText = new Label("Masz już konto?");
        loginText.getStyleClass().add("text-muted");
        Hyperlink loginLink = new Hyperlink("Zaloguj się");
        loginLink.getStyleClass().add("link-primary");
        loginLinkBox.getChildren().addAll(loginText, loginLink);

        registerButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String displayName = displayNameField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            if (username.isEmpty() || email.isEmpty() || displayName.isEmpty() || 
                password.isEmpty() || confirmPassword.isEmpty()) {
                errorLabel.setText("Wypełnij wszystkie pola");
                errorLabel.setVisible(true);
                return;
            }
            
            if (!username.matches("^[a-z0-9!@#]+$")) {
                errorLabel.setText("Nazwa użytkownika może zawierać tylko małe litery, cyfry i znaki specjalne (!, @, #)");
                errorLabel.setVisible(true);
                return;
            }

            if (!password.equals(confirmPassword)) {
                errorLabel.setText("Hasła nie są identyczne");
                errorLabel.setVisible(true);
                return;
            }

            PasswordUtils.PasswordValidation passwordValidation = PasswordUtils.validatePassword(password);
            if (!passwordValidation.isValid()) {
                errorLabel.setText(passwordValidation.getErrorMessage());
                errorLabel.setVisible(true);
                return;
            }

            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                errorLabel.setText("Nieprawidłowy format email");
                errorLabel.setVisible(true);
                return;
            }

            errorLabel.setVisible(false);
            registerButton.setDisable(true);
            registerButton.setText("Rejestrowanie...");

            new Thread(() -> {
                try {
                    String encryptedPassword = PasswordUtils.encryptPassword(password);
                    AuthResponse response = apiService.register(username, email, encryptedPassword, displayName);
                    apiService.setAuthToken(response.getToken());
                    
                    com.storyverse.client.model.User user = apiService.getUserProfile(response.getUsername());
                    apiService.setCurrentUser(user);
                    
                    javafx.application.Platform.runLater(() -> {
                        StoryVerseClientApp.showMainView();
                    });
                } catch (Exception ex) {
                    javafx.application.Platform.runLater(() -> {
                        String errorMessage = ex.getMessage();
                        if (errorMessage != null && errorMessage.contains("409")) {
                            errorLabel.setText("Użytkownik o tej nazwie lub email już istnieje");
                        } else if (errorMessage != null && errorMessage.contains("400")) {
                            errorLabel.setText("Nieprawidłowe dane. Sprawdź wszystkie pola");
                        } else {
                            errorLabel.setText("Błąd rejestracji: " + (errorMessage != null ? errorMessage : "Nieznany błąd"));
                        }
                        errorLabel.setVisible(true);
                        registerButton.setDisable(false);
                        registerButton.setText("Zarejestruj");
                    });
                }
            }).start();
        });

        loginLink.setOnAction(e -> StoryVerseClientApp.showLoginView());

        confirmPasswordField.setOnAction(e -> registerButton.fire());

        formBox.getChildren().addAll(
            registerLabel,
            usernameBox,
            emailBox,
            displayNameBox,
            passwordBox,
            confirmPasswordBox,
            errorLabel,
            registerButton,
            loginLinkBox
        );

        contentBox.getChildren().addAll(titleLabel, formBox);
        
        ScrollPane scrollPane = new ScrollPane(contentBox);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        
        view = new VBox(scrollPane);
        view.getStyleClass().add("background");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
    }

    private Label createRequirementLabel(String text, boolean valid) {
        Label label = new Label(text);
        label.getStyleClass().add("text-muted");
        label.setStyle("-fx-font-size: 12px;");
        return label;
    }
    
    private void updateRequirement(Label label, boolean valid, String requirementText) {
        label.setGraphic(valid ? IconHelper.createIcon(FontAwesomeIcon.CHECK, "12") : IconHelper.createIcon(FontAwesomeIcon.TIMES, "12"));
        label.setText(" " + requirementText);
        if (valid) {
            label.getStyleClass().clear();
            label.setStyle("-fx-font-size: 12px; -fx-text-fill: #10b981;");
        } else {
            label.getStyleClass().clear();
            label.getStyleClass().add("text-muted");
            label.setStyle("-fx-font-size: 12px;");
        }
    }

    public VBox getView() {
        return view;
    }
}
