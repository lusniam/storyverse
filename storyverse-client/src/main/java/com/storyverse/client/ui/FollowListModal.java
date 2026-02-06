package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.User;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.ImageUtil;
import com.storyverse.client.utils.ThemeManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FollowListModal {
    
    private final Stage dialog;
    private final VBox contentArea;
    private final String userId;
    private final String type; // "followers" or "following"
    private final Runnable onFollowChange;
    private final ApiService apiService;
    
    private Set<String> followingUsers = new HashSet<>();
    
    public FollowListModal(String userId, String type, Runnable onFollowChange, ApiService apiService) {
        this.userId = userId;
        this.type = type;
        this.onFollowChange = onFollowChange;
        this.apiService = apiService;
        
        dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.DECORATED);
        dialog.setTitle(type.equals("followers") ? "Obserwujący" : "Obserwowani");
        dialog.setWidth(600);
        dialog.setHeight(500);
        
        VBox mainBox = new VBox(0);
        mainBox.getStyleClass().add("card");
        
        HBox header = createHeader();
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        contentArea = new VBox(10);
        contentArea.setPadding(new Insets(15));
        scrollPane.setContent(contentArea);
        
        mainBox.getChildren().addAll(header, new Separator(), scrollPane);
        
        Scene scene = new Scene(mainBox);
        scene.getStylesheets().add(getClass().getResource("/styles/app-styles.css").toExternalForm());
        
        if (com.storyverse.client.utils.ThemeManager.getInstance().isDarkMode()) {
            scene.getRoot().getStyleClass().add("dark-theme");
        }
        
        dialog.setScene(scene);
    }
    
    private HBox createHeader() {
        HBox header = new HBox(15);
        header.setPadding(new Insets(15));
        header.setAlignment(Pos.CENTER_LEFT);
        
        Label titleLabel = new Label(type.equals("followers") ? "Obserwujący" : "Obserwowani");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleLabel.getStyleClass().add("heading-2");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button closeButton = new Button("✕");
        closeButton.getStyleClass().add("btn-secondary");
        closeButton.setOnAction(e -> dialog.close());
        
        header.getChildren().addAll(titleLabel, spacer, closeButton);
        return header;
    }
    
    private HBox createUserCard(User user) {
        HBox card = new HBox(12);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(12));
        card.setAlignment(Pos.CENTER_LEFT);
        
        ImageView avatar = new ImageView();
        avatar.setFitWidth(48);
        avatar.setFitHeight(48);
        avatar.setPreserveRatio(true);
        
        if (ImageUtil.isValidImageUrl(user.getAvatar())) {
            String avatarUrl = ImageUtil.getFullImageUrl(user.getAvatar());
            try {
                avatar.setImage(ImageUtil.loadImage(avatarUrl, true));
            } catch (Exception e) {
                avatar.setImage(createPlaceholderAvatar(user.getUsername()));
            }
        } else {
            avatar.setImage(createPlaceholderAvatar(user.getUsername()));
        }
        
        avatar.setStyle("-fx-background-radius: 50%; -fx-border-radius: 50%;");
        
        VBox userInfo = new VBox(5);
        VBox.setVgrow(userInfo, Priority.ALWAYS);
        
        Label nameLabel = new Label(user.getDisplayName() != null && !user.getDisplayName().isEmpty() 
            ? user.getDisplayName() 
            : user.getUsername());
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        nameLabel.getStyleClass().add("heading-3");
        
        nameLabel.setOnMouseClicked(e -> {
            dialog.close();
            StoryVerseClientApp.showProfileView(user.getUsername());
        });
        nameLabel.setStyle("-fx-cursor: hand; -fx-underline: true;");
        
        userInfo.getChildren().add(nameLabel);
        
        if (user.getDisplayName() != null && !user.getDisplayName().isEmpty()) {
            Label usernameLabel = new Label("@" + user.getUsername());
            usernameLabel.getStyleClass().add("text-muted");
            usernameLabel.setFont(Font.font(11));
            userInfo.getChildren().add(usernameLabel);
        }
        
        Label followersLabel = new Label(user.getFollowersCount() + " obserwujących");
        followersLabel.getStyleClass().add("text-muted");
        followersLabel.setFont(Font.font(11));
        userInfo.getChildren().add(followersLabel);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        User currentUser = apiService.getCurrentUser();
        if (currentUser != null && !user.getId().equals(currentUser.getId())) {
            Button followButton = new Button();
            boolean isFollowing = followingUsers.contains(user.getId());
            
            followButton.setText(isFollowing ? "Obserwujesz" : "Obserwuj");
            followButton.getStyleClass().addAll("btn", isFollowing ? "btn-secondary" : "btn-primary");
            
            followButton.setOnAction(e -> {
                handleFollow(user.getId(), followButton);
            });
            
            card.getChildren().addAll(avatar, userInfo, spacer, followButton);
        } else {
            card.getChildren().addAll(avatar, userInfo, spacer);
        }
        
        return card;
    }
    
    private Image createPlaceholderAvatar(String username) {
        String url = "https://ui-avatars.com/api/?name=" + username + "&background=6366f1&color=fff&size=128";
        try {
            return ImageUtil.loadImage(url, true);
        } catch (Exception e) {
            return null;
        }
    }
    
    private void handleFollow(String targetUserId, Button followButton) {
        new Thread(() -> {
            try {
                boolean wasFollowing = followingUsers.contains(targetUserId);
                
                if (wasFollowing) {
                    apiService.unfollowUser(targetUserId);
                    followingUsers.remove(targetUserId);
                } else {
                    apiService.followUser(targetUserId);
                    followingUsers.add(targetUserId);
                }
                
                Platform.runLater(() -> {
                    boolean isNowFollowing = followingUsers.contains(targetUserId);
                    followButton.setText(isNowFollowing ? "Obserwujesz" : "Obserwuj");
                    
                    followButton.getStyleClass().clear();
                    followButton.getStyleClass().addAll("btn", isNowFollowing ? "btn-secondary" : "btn-primary");
                    
                    if (onFollowChange != null) {
                        onFollowChange.run();
                    }
                });
                
            } catch (Exception e) {
                Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Błąd");
                    alert.setHeaderText("Nie udało się zmienić obserwacji");
                    alert.setContentText(e.getMessage());
                    ThemeManager.getInstance().applyThemeToDialog(alert);
                    alert.showAndWait();
                });
            }
        }).start();
    }
    
    private void loadUsers() {
        contentArea.getChildren().clear();
        
        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(50, 50);
        VBox loadingBox = new VBox(loading);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(40));
        contentArea.getChildren().add(loadingBox);
        
        new Thread(() -> {
            try {
                List<User> users;
                if (type.equals("followers")) {
                    users = apiService.getFollowers(userId);
                } else {
                    users = apiService.getFollowing(userId);
                }
                
                followingUsers.clear();
                for (User u : users) {
                    if (u.isFollowing()) {
                        followingUsers.add(u.getId());
                    }
                }
                
                Platform.runLater(() -> {
                    contentArea.getChildren().clear();
                    
                    if (users.isEmpty()) {
                        Label emptyLabel = new Label(type.equals("followers") 
                            ? "Brak obserwujących" 
                            : "Nie obserwuje nikogo");
                        emptyLabel.getStyleClass().add("text-muted");
                        VBox emptyBox = new VBox(emptyLabel);
                        emptyBox.setAlignment(Pos.CENTER);
                        emptyBox.setPadding(new Insets(40));
                        contentArea.getChildren().add(emptyBox);
                    } else {
                        for (User user : users) {
                            contentArea.getChildren().add(createUserCard(user));
                        }
                    }
                });
                
            } catch (Exception e) {
                Platform.runLater(() -> {
                    contentArea.getChildren().clear();
                    Label errorLabel = new Label("Błąd ładowania użytkowników: " + e.getMessage());
                    errorLabel.getStyleClass().add("text-error");
                    VBox errorBox = new VBox(errorLabel);
                    errorBox.setAlignment(Pos.CENTER);
                    errorBox.setPadding(new Insets(40));
                    contentArea.getChildren().add(errorBox);
                });
            }
        }).start();
    }
    
    public void show() {
        loadUsers();
        dialog.showAndWait();
    }
}
