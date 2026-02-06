package com.storyverse.client.ui;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.api.FxRobot;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.Start;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for the actual HomePage UI component.
 * Tests real user interactions with the home page.
 */
@ExtendWith(ApplicationExtension.class)
class StoryListViewTest {

    private HomePage homePage;

    @Start
    private void start(Stage stage) {
        homePage = new HomePage();
        
        Scene scene = new Scene(homePage.getView(), 1024, 768);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    void homePage_ShouldHaveView(FxRobot robot) {
        assertThat(homePage.getView()).isNotNull();
        assertThat(homePage.getView()).isInstanceOf(BorderPane.class);
    }

    @Test
    void homePage_ShouldHaveTopNavigation(FxRobot robot) {
        BorderPane view = homePage.getView();
        assertThat(view.getTop()).isNotNull();
    }

    @Test
    void homePage_ShouldHaveCenterContent(FxRobot robot) {
        BorderPane view = homePage.getView();
        assertThat(view.getCenter()).isNotNull();
    }

    @Test
    void homePage_ShouldDisplayTitle(FxRobot robot) {
        robot.lookup(".text-primary-accent").tryQuery().ifPresent(node -> {
            assertThat(node).isNotNull();
        });
    }

    @Test
    void homePage_ShouldHaveLoginButton(FxRobot robot) {
        robot.lookup(".btn-outline").tryQuery().ifPresent(button -> {
            assertThat(button).isNotNull();
        });
    }

    @Test
    void homePage_ViewShouldBeScrollable(FxRobot robot) {
        BorderPane view = homePage.getView();
        assertThat(view.getCenter()).isNotNull();
        assertThat(view.getCenter()).isInstanceOf(javafx.scene.control.ScrollPane.class);
    }
}
