package com.storyverse.client.ui;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for the actual LoginView UI component.
 * Tests real user interactions with the login form.
 */
@ExtendWith(ApplicationExtension.class)
class LoginViewTest {

    private LoginView loginView;

    @Start
    private void start(Stage stage) {
        loginView = new LoginView();
        
        Scene scene = new Scene(loginView.getView(), 600, 700);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    void loginView_ShouldHaveAllComponents(FxRobot robot) {
        assertThat(loginView.getView()).isNotNull();
        assertThat(loginView.getView()).isInstanceOf(VBox.class);
        
        VBox view = loginView.getView();
        assertThat(view.getChildren()).isNotEmpty();
        
        assertThat(view.getChildren().size()).isGreaterThan(0);
    }

    @Test
    void loginView_ShouldHaveUsernameField(FxRobot robot) {
        TextField usernameField = robot.lookup(".text-field").nth(0).query();
        assertThat(usernameField).isNotNull();
        assertThat(usernameField.getPromptText()).containsIgnoringCase("Wprowadź");
    }

    @Test
    void loginView_ShouldHavePasswordField(FxRobot robot) {
        PasswordField passwordField = robot.lookup(".password-field").query();
        assertThat(passwordField).isNotNull();
        assertThat(passwordField.getPromptText()).containsIgnoringCase("hasło");
    }

    @Test
    void loginView_ShouldHaveLoginButton(FxRobot robot) {
        Button loginButton = robot.lookup(".button").match(b -> 
            b instanceof Button && ((Button)b).getText().contains("Zaloguj")
        ).query();
        
        assertThat(loginButton).isNotNull();
        assertThat(loginButton.getText()).containsIgnoringCase("Zaloguj");
    }

    @Test
    void usernameField_ShouldAcceptInput(FxRobot robot) {
        TextField usernameField = robot.lookup(".text-field").nth(0).query();
        
        robot.clickOn(usernameField);
        robot.write("testuser");
        
        assertThat(usernameField.getText()).isEqualTo("testuser");
    }

    @Test
    void passwordField_ShouldAcceptInput(FxRobot robot) {
        PasswordField passwordField = robot.lookup(".password-field").query();
        
        robot.clickOn(passwordField);
        robot.write("password123");
        
        assertThat(passwordField.getText()).isEqualTo("password123");
    }
}
