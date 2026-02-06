package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.Story;
import com.storyverse.client.model.User;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.ThemeManager;
import com.storyverse.client.utils.IconHelper;
import com.storyverse.client.utils.ImageUtil;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * ProfileView - Redesigned to match React frontend ProfilePage.jsx
 * 
 * Features:
 * - Circular avatar display
 * - User info card with stats (stories, followers, following)
 * - Admin badge support
 * - Follow/Unfollow functionality
 * - Clickable followers/following counts (opens modal)
 * - User stories grid
 * - Email visibility based on user settings
 */
public class ProfileView extends VBox {
    private ApiService apiService;
    private User profile;
    private boolean isOwnProfile;
    private boolean isFollowing = false;
    private boolean allowFollowers = true;
    private boolean showEmail = true;
    private List<Story> userStories = new ArrayList<>();
    private Button followButton;
    private VBox storiesContainer;
    private VBox contentBox;

    public ProfileView(String username) {
        this.apiService = StoryVerseClientApp.getApiService();
        User currentUser = apiService.getCurrentUser();
        this.isOwnProfile = username == null || 
            (currentUser != null && currentUser.getUsername().equals(username));
        
        getStyleClass().add("root");
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        
        this.contentBox = new VBox(32);
        contentBox.setPadding(new Insets(32));
        
        Button backButton = new Button("Powrót");
        backButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT, "14"));
        backButton.getStyleClass().add("btn-secondary");
        backButton.setOnAction(e -> StoryVerseClientApp.showMainView());
        contentBox.getChildren().add(backButton);
        
        scrollPane.setContent(contentBox);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        getChildren().add(scrollPane);
        
        if (isOwnProfile && currentUser != null) {
            fetchProfile(currentUser.getUsername());
        } else if (username != null) {
            fetchProfile(username);
        }
    }

    private void fetchProfile(String username) {
        showLoading();
        
        new Thread(() -> {
            try {
                User fetchedProfile = apiService.getUserProfile(username);
                this.profile = fetchedProfile;
                this.isFollowing = fetchedProfile.isFollowing();
                
                if (fetchedProfile.getId() != null) {
                    fetchUserSettings(fetchedProfile.getId());
                    fetchUserStories(fetchedProfile.getId());
                }
                
                Platform.runLater(this::createProfileView);
            } catch (Exception e) {
                String errorMessage = e.getMessage();
                if (errorMessage != null && (errorMessage.contains("prywatny") || errorMessage.contains("private"))) {
                    Platform.runLater(this::showPrivateProfileMessage);
                } else {
                    Platform.runLater(() -> showError("Nie udało się załadować profilu: " + errorMessage));
                }
            }
        }).start();
    }

    private void fetchUserSettings(String userId) {
        try {
            Map<String, Object> settings = apiService.getUserSettings(userId);
            this.allowFollowers = (Boolean) settings.getOrDefault("allowFollowers", true);
            this.showEmail = (Boolean) settings.getOrDefault("showEmail", true);
        } catch (Exception e) {
            this.allowFollowers = true;
            this.showEmail = true;
        }
    }

    private void fetchUserStories(String authorId) {
        try {
            List<Story> stories = apiService.getStoriesByAuthor(authorId, 0, 20);
            this.userStories = stories != null ? stories : new ArrayList<>();
        } catch (Exception e) {
            this.userStories = new ArrayList<>();
        }
    }

    private void showLoading() {
        if (contentBox.getChildren().size() > 1) {
            contentBox.getChildren().remove(1, contentBox.getChildren().size());
        }
        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(50, 50);
        VBox loadingBox = new VBox(loading);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(100));
        contentBox.getChildren().add(loadingBox);
    }
    
    private void showPrivateProfileMessage() {
        if (contentBox.getChildren().size() > 1) {
            contentBox.getChildren().remove(1, contentBox.getChildren().size());
        }
        
        VBox messageBox = new VBox(20);
        messageBox.setAlignment(Pos.CENTER);
        messageBox.setPadding(new Insets(100));
        
        Label lockIcon = IconHelper.createIconLabel(FontAwesomeIcon.LOCK, "64");
        lockIcon.setStyle("-fx-font-size: 64px;");
        lockIcon.getStyleClass().add("text-muted");
        
        Label messageLabel = new Label("Ten profil jest prywatny");
        messageLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label descLabel = new Label("Właściciel tego profilu ograniczył dostęp do swoich informacji");
        descLabel.getStyleClass().add("text-muted");
        descLabel.setStyle("-fx-font-size: 14px;");
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(400);
        descLabel.setAlignment(Pos.CENTER);
        
        Button returnButton = new Button("Powrót do strony głównej");
        returnButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT, "14"));
        returnButton.getStyleClass().add("btn-primary");
        returnButton.setStyle("-fx-padding: 12 24; -fx-font-size: 14px;");
        returnButton.setOnAction(e -> StoryVerseClientApp.showMainView());
        
        messageBox.getChildren().addAll(lockIcon, messageLabel, descLabel, returnButton);
        contentBox.getChildren().add(messageBox);
    }

    private void createProfileView() {
        if (contentBox.getChildren().size() > 1) {
            contentBox.getChildren().remove(1, contentBox.getChildren().size());
        }
        
        VBox profileCard = createProfileCard();
        
        Label storiesHeader = new Label("Historie użytkownika");
        storiesHeader.getStyleClass().add("heading-2");
        storiesHeader.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        storiesContainer = new VBox(24);
        createStoriesGrid();
        
        contentBox.getChildren().addAll(profileCard, storiesHeader, storiesContainer);
    }

    private VBox createProfileCard() {
        VBox card = new VBox();
        card.getStyleClass().add("card");
        card.setPadding(new Insets(24));
        
        HBox content = new HBox(24);
        content.setAlignment(Pos.TOP_LEFT);
        
        StackPane avatarContainer = createAvatar();
        
        VBox infoSection = new VBox(12);
        infoSection.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(infoSection, Priority.ALWAYS);
        
        HBox nameRow = new HBox(12);
        nameRow.setAlignment(Pos.CENTER_LEFT);
        
        Label displayName = new Label(profile.getDisplayName() != null ? 
            profile.getDisplayName() : profile.getUsername());
        displayName.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;");
        nameRow.getChildren().add(displayName);
        
        if ("admin".equalsIgnoreCase(profile.getRole())) {
            Label adminBadge = new Label("ADMIN");
            adminBadge.setStyle(
                "-fx-background-color: #7c3aed; " +
                "-fx-text-fill: white; " +
                "-fx-padding: 4 12 4 12; " +
                "-fx-background-radius: 12; " +
                "-fx-font-size: 11px; " +
                "-fx-font-weight: bold;"
            );
            nameRow.getChildren().add(adminBadge);
        }
        
        infoSection.getChildren().add(nameRow);
        
        if (profile.getUsername() != null) {
            Label username = new Label("@" + profile.getUsername());
            username.getStyleClass().add("text-muted");
            username.setStyle("-fx-font-size: 13px;");
            infoSection.getChildren().add(username);
        }
        
        if (profile.getEmail() != null && showEmail) {
            HBox emailBox = new HBox(5);
            emailBox.setAlignment(Pos.CENTER_LEFT);
            Label emailIcon = new Label("📧");
            emailIcon.setStyle("-fx-font-size: 12px;");
            Label email = new Label(profile.getEmail());
            email.getStyleClass().add("text-muted");
            email.setStyle("-fx-font-size: 13px;");
            emailBox.getChildren().addAll(emailIcon, email);
            infoSection.getChildren().add(emailBox);
        }
        
        if (profile.getBio() != null && !profile.getBio().trim().isEmpty()) {
            Label bio = new Label(profile.getBio());
            bio.setWrapText(true);
            bio.setStyle("-fx-font-size: 14px;");
            bio.setMaxWidth(600);
            infoSection.getChildren().add(bio);
        }
        
        if (profile.getCreatedAt() != null) {
            Label joinDate = new Label("Dołączył " + 
                profile.getCreatedAt().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
            joinDate.getStyleClass().add("text-muted");
            joinDate.setStyle("-fx-font-size: 13px;");
            infoSection.getChildren().add(joinDate);
        }
        
        HBox statsRow = createStatsRow();
        infoSection.getChildren().add(statsRow);
        
        HBox actionBox = new HBox(12);
        actionBox.setAlignment(Pos.CENTER_LEFT);
        
        if (isOwnProfile) {
            Button editButton = new Button("Edytuj profil");
            editButton.getStyleClass().add("btn-primary");
            editButton.setOnAction(e -> StoryVerseClientApp.showSettingsView());
            actionBox.getChildren().add(editButton);
        } else {
            if (allowFollowers) {
                followButton = new Button(isFollowing ? "Przestań obserwować" : "Obserwuj");
                followButton.getStyleClass().add(isFollowing ? "btn-secondary" : "btn-primary");
                followButton.setOnAction(e -> handleFollow());
                actionBox.getChildren().add(followButton);
            } else {
                HBox disabledBox = new HBox(8);
                disabledBox.setAlignment(Pos.CENTER_LEFT);
                disabledBox.setStyle(
                    "-fx-padding: 8 16 8 16; " +
                    "-fx-background-color: #f3f4f6; " +
                    "-fx-background-radius: 8; " +
                    "-fx-border-color: #e5e7eb; " +
                    "-fx-border-width: 1; " +
                    "-fx-border-radius: 8;"
                );
                Label icon = IconHelper.createIconLabel(FontAwesomeIcon.BAN, "16");
                Label text = new Label("Ten użytkownik wyłączył możliwość obserwowania");
                text.getStyleClass().add("text-muted");
                text.setStyle("-fx-font-size: 13px;");
                disabledBox.getChildren().addAll(icon, text);
                actionBox.getChildren().add(disabledBox);
            }
        }
        
        infoSection.getChildren().add(actionBox);
        
        content.getChildren().addAll(avatarContainer, infoSection);
        card.getChildren().add(content);
        
        return card;
    }

    private StackPane createAvatar() {
        StackPane container = new StackPane();
        container.setPrefSize(96, 96);
        container.setMaxSize(96, 96);
        container.setMinSize(96, 96);
        
        Circle clip = new Circle(48);
        clip.setCenterX(48);
        clip.setCenterY(48);
        
        if (ImageUtil.isValidImageUrl(profile.getAvatar())) {
            try {
                String fullUrl = ImageUtil.getFullImageUrl(profile.getAvatar());
                Image avatarImage = ImageUtil.loadImage(fullUrl, true);
                
                if (avatarImage.isError()) {
                    throw new RuntimeException("Failed to load image", avatarImage.getException());
                }
                
                avatarImage.errorProperty().addListener((obs, oldError, newError) -> {
                    if (newError) {
                        Platform.runLater(() -> {
                            container.getChildren().clear();
                            addDefaultAvatar(container);
                        });
                    }
                });
                
                ImageView imageView = new ImageView(avatarImage);
                imageView.setFitWidth(96);
                imageView.setFitHeight(96);
                imageView.setPreserveRatio(false);
                imageView.setClip(clip);
                container.getChildren().add(imageView);
            } catch (Exception e) {
                addDefaultAvatar(container);
            }
        } else {
            addDefaultAvatar(container);
        }
        
        return container;
    }

    private void addDefaultAvatar(StackPane container) {
        Circle background = new Circle(48);
        background.setFill(Color.web("#ede9fe"));
        
        Label icon = IconHelper.createIconLabel(FontAwesomeIcon.USER, "48");
        icon.setStyle("-fx-font-size: 40px;");
        
        container.getChildren().addAll(background, icon);
    }

    private HBox createStatsRow() {
        HBox statsRow = new HBox(24);
        statsRow.setAlignment(Pos.CENTER_LEFT);
        
        VBox storiesBox = new VBox(2);
        storiesBox.setAlignment(Pos.CENTER_LEFT);
        Label storiesCount = new Label(String.valueOf(profile.getTotalStories()));
        storiesCount.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Label storiesLabel = new Label("Historii");
        storiesLabel.getStyleClass().add("text-muted");
        storiesLabel.setStyle("-fx-font-size: 13px;");
        storiesBox.getChildren().addAll(storiesCount, storiesLabel);
        
        Button followersBtn = new Button();
        followersBtn.getStyleClass().add("btn-ghost");
        followersBtn.setStyle("-fx-cursor: hand; -fx-padding: 0;");
        VBox followersBox = new VBox(2);
        followersBox.setAlignment(Pos.CENTER_LEFT);
        Label followersCount = new Label(String.valueOf(profile.getFollowersCount()));
        followersCount.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Label followersLabel = new Label("Obserwujących");
        followersLabel.getStyleClass().add("text-muted");
        followersLabel.setStyle("-fx-font-size: 13px;");
        followersBox.getChildren().addAll(followersCount, followersLabel);
        followersBtn.setGraphic(followersBox);
        followersBtn.setOnAction(e -> showFollowersModal());
        
        Button followingBtn = new Button();
        followingBtn.getStyleClass().add("btn-ghost");
        followingBtn.setStyle("-fx-cursor: hand; -fx-padding: 0;");
        VBox followingBox = new VBox(2);
        followingBox.setAlignment(Pos.CENTER_LEFT);
        Label followingCount = new Label(String.valueOf(profile.getFollowingCount()));
        followingCount.setStyle("-fx-font-weight: bold; -fx-font-size: 16px;");
        Label followingLabel = new Label("Obserwowanych");
        followingLabel.getStyleClass().add("text-muted");
        followingLabel.setStyle("-fx-font-size: 13px;");
        followingBox.getChildren().addAll(followingCount, followingLabel);
        followingBtn.setGraphic(followingBox);
        followingBtn.setOnAction(e -> showFollowingModal());
        
        statsRow.getChildren().addAll(storiesBox, followersBtn, followingBtn);
        return statsRow;
    }

    private void createStoriesGrid() {
        storiesContainer.getChildren().clear();
        
        if (userStories.isEmpty()) {
            Label emptyLabel = new Label("Brak opublikowanych historii");
            emptyLabel.getStyleClass().add("text-muted");
            emptyLabel.setStyle("-fx-font-size: 16px; -fx-padding: 48 0 48 0;");
            VBox emptyBox = new VBox(emptyLabel);
            emptyBox.setAlignment(Pos.CENTER);
            storiesContainer.getChildren().add(emptyBox);
            return;
        }
        
        FlowPane grid = new FlowPane();
        grid.setHgap(16);
        grid.setVgap(16);
        grid.setPrefWrapLength(1000);
        
        for (Story story : userStories) {
            VBox storyCard = createStoryCard(story);
            grid.getChildren().add(storyCard);
        }
        
        storiesContainer.getChildren().add(grid);
    }

    private VBox createStoryCard(Story story) {
        VBox card = new VBox();
        card.getStyleClass().add("card");
        card.setPrefWidth(190);
        card.setMaxWidth(190);
        card.setStyle("-fx-cursor: hand;");
        card.setOnMouseClicked(e -> StoryVerseClientApp.showStoryDetailView(story));
        
        StackPane coverPlaceholder = new StackPane();
        coverPlaceholder.setPrefHeight(253); // 9:16 portrait aspect ratio for 190px width (190 * 16/9 = 253)
        coverPlaceholder.setMaxHeight(253);
        coverPlaceholder.setStyle(
            "-fx-background-color: #7c3aed; " +
            "-fx-background-radius: 8 8 0 0;"
        );
        
        if (ImageUtil.isValidImageUrl(story.getCoverImage())) {
            try {
                String fullUrl = ImageUtil.getFullImageUrl(story.getCoverImage());
                Image coverImg = ImageUtil.loadImage(fullUrl, false);;
                
                if (coverImg.isError()) {
                    throw new RuntimeException("Failed to load cover image", coverImg.getException());
                }
                
                coverImg.errorProperty().addListener((obs, oldError, newError) -> {
                    if (newError) {
                        Platform.runLater(() -> {
                            coverPlaceholder.getChildren().clear();
                            Label coverIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "48");
                            coverIcon.setStyle("-fx-font-size: 48px; -fx-text-fill: white; -fx-opacity: 0.7;");
                            coverPlaceholder.getChildren().add(coverIcon);
                        });
                    }
                });
                
                ImageView coverImage = new ImageView(coverImg);
                coverImage.setFitWidth(190);
                coverImage.setFitHeight(253); // 190 * 16/9 = 253 for 9:16 portrait ratio
                coverImage.setPreserveRatio(true); // Preserve aspect ratio to prevent distortion
                coverImage.setStyle("-fx-background-radius: 8 8 0 0;");
                coverPlaceholder.getChildren().add(coverImage);
            } catch (Exception e) {
                Label coverIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "48");
                coverIcon.setStyle("-fx-font-size: 48px; -fx-text-fill: white; -fx-opacity: 0.7;");
                coverPlaceholder.getChildren().add(coverIcon);
            }
        } else {
            Label coverIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "48");
            coverIcon.setStyle("-fx-font-size: 48px; -fx-text-fill: white; -fx-opacity: 0.7;");
            coverPlaceholder.getChildren().add(coverIcon);
        }
        
        VBox content = new VBox(8);
        content.setPadding(new Insets(24));
        
        HBox titleRow = new HBox(8);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        
        Label title = new Label(story.getTitle());
        title.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
        title.setMaxWidth(140);
        HBox.setHgrow(title, Priority.ALWAYS);
        titleRow.getChildren().add(title);
        
        if ("private_".equalsIgnoreCase(story.getVisibility())) {
            Label privateBadge = new Label("Prywatna");
            privateBadge.setStyle(
                "-fx-background-color: #fef3c7; " +
                "-fx-text-fill: #92400e; " +
                "-fx-padding: 2 8 2 8; " +
                "-fx-background-radius: 4; " +
                "-fx-font-size: 11px; " +
                "-fx-font-weight: bold;"
            );
            titleRow.getChildren().add(privateBadge);
        }
        
        Label description = new Label(story.getDescription());
        description.setWrapText(true);
        description.getStyleClass().add("text-muted");
        description.setStyle("-fx-font-size: 13px;");
        description.setMaxHeight(60);
        
        content.getChildren().addAll(titleRow, description);
        
        card.getChildren().addAll(coverPlaceholder, content);
        return card;
    }

    private void handleFollow() {
        new Thread(() -> {
            try {
                if (isFollowing) {
                    apiService.unfollowUser(profile.getId());
                    isFollowing = false;
                    Platform.runLater(() -> {
                        followButton.setText("Obserwuj");
                        followButton.getStyleClass().clear();
                        followButton.getStyleClass().addAll("button", "btn-primary");
                        showSuccess("Przestałeś obserwować");
                        fetchProfile(profile.getUsername());
                    });
                } else {
                    apiService.followUser(profile.getId());
                    isFollowing = true;
                    Platform.runLater(() -> {
                        followButton.setText("Przestań obserwować");
                        followButton.getStyleClass().clear();
                        followButton.getStyleClass().addAll("button", "btn-secondary");
                        showSuccess("Obserwujesz użytkownika");
                        fetchProfile(profile.getUsername());
                    });
                }
            } catch (Exception e) {
                Platform.runLater(() -> showError("Wystąpił błąd: " + e.getMessage()));
            }
        }).start();
    }

    private void showFollowersModal() {
        if (profile == null || profile.getId() == null) return;
        
        FollowListModal modal = new FollowListModal(
            profile.getId(), 
            "followers",
            () -> fetchProfile(profile.getUsername()),
            apiService
        );
        modal.show();
    }

    private void showFollowingModal() {
        if (profile == null || profile.getId() == null) return;
        
        FollowListModal modal = new FollowListModal(
            profile.getId(), 
            "following",
            () -> fetchProfile(profile.getUsername()),
            apiService
        );
        modal.show();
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
