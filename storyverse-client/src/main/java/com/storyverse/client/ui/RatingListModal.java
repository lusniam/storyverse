package com.storyverse.client.ui;

import com.storyverse.client.model.Rating;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.ImageUtil;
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

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RatingListModal {
    
    private final Stage dialog;
    private final VBox contentArea;
    private Label avgRatingLabel;
    private Label totalCountLabel;
    private Label pageLabel;
    private Button prevButton;
    private Button nextButton;
    
    private int currentPage = 0;
    private int totalPages = 0;
    private final int pageSize = 10;
    private final Integer storyId;
    private final Integer chapterId;
    private final String type; // "story" or "chapter"
    private final ApiService apiService;
    
    private static final DateTimeFormatter DATE_FORMATTER = 
        DateTimeFormatter.ofPattern("d MMM yyyy", new Locale("pl", "PL"));
    
    public RatingListModal(Integer storyId, Integer chapterId, String type, ApiService apiService) {
        this.storyId = storyId;
        this.chapterId = chapterId;
        this.type = type;
        this.apiService = apiService;
        
        dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initStyle(StageStyle.DECORATED);
        dialog.setTitle("Oceny " + (type.equals("story") ? "historii" : "rozdziału"));
        dialog.setWidth(700);
        dialog.setHeight(600);
        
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
        
        HBox footer = createFooter();
        
        avgRatingLabel = new Label("0.0");
        totalCountLabel = new Label("(0 ocen)");
        pageLabel = new Label("Strona 1 z 1");
        
        prevButton = new Button("◀ Poprzednia");
        nextButton = new Button("Następna ▶");
        
        mainBox.getChildren().addAll(header, new Separator(), scrollPane, new Separator(), footer);
        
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
        
        VBox titleBox = new VBox(5);
        
        Label titleLabel = new Label("Oceny " + (type.equals("story") ? "historii" : "rozdziału"));
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleLabel.getStyleClass().add("heading-2");
        
        HBox statsBox = new HBox(10);
        statsBox.setAlignment(Pos.CENTER_LEFT);
        
        Label starLabel = new Label("");
        starLabel.setFont(Font.font(20));
        
        avgRatingLabel = new Label("0.0");
        avgRatingLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        
        totalCountLabel = new Label("(0 ocen)");
        totalCountLabel.getStyleClass().add("text-muted");
        
        statsBox.getChildren().addAll(starLabel, avgRatingLabel, totalCountLabel);
        titleBox.getChildren().addAll(titleLabel, statsBox);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button closeButton = new Button("✕");
        closeButton.getStyleClass().add("btn-secondary");
        closeButton.setOnAction(e -> dialog.close());
        
        header.getChildren().addAll(titleBox, spacer, closeButton);
        return header;
    }
    
    private HBox createFooter() {
        HBox footer = new HBox(15);
        footer.setPadding(new Insets(15));
        footer.setAlignment(Pos.CENTER);
        
        prevButton = new Button("◀ Poprzednia");
        prevButton.getStyleClass().add("btn-secondary");
        prevButton.setOnAction(e -> {
            if (currentPage > 0) {
                currentPage--;
                loadRatings();
            }
        });
        
        pageLabel = new Label("Strona 1 z 1");
        pageLabel.getStyleClass().add("text-muted");
        
        nextButton = new Button("Następna ▶");
        nextButton.getStyleClass().add("btn-secondary");
        nextButton.setOnAction(e -> {
            if (currentPage < totalPages - 1) {
                currentPage++;
                loadRatings();
            }
        });
        
        footer.getChildren().addAll(prevButton, pageLabel, nextButton);
        return footer;
    }
    
    private VBox createRatingCard(Rating rating) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        card.setPadding(new Insets(12));
        
        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        
        ImageView avatar = new ImageView();
        avatar.setFitWidth(40);
        avatar.setFitHeight(40);
        avatar.setPreserveRatio(true);
        
        if (ImageUtil.isValidImageUrl(rating.getUserAvatar())) {
            String avatarUrl = ImageUtil.getFullImageUrl(rating.getUserAvatar());
            try {
                avatar.setImage(ImageUtil.loadImage(avatarUrl, true));
            } catch (Exception e) {
                avatar.setImage(createPlaceholderAvatar(rating.getUsername()));
            }
        } else {
            avatar.setImage(createPlaceholderAvatar(rating.getUsername()));
        }
        
        avatar.setStyle("-fx-background-radius: 50%; -fx-border-radius: 50%;");
        
        VBox userInfo = new VBox(5);
        
        HBox nameRow = new HBox(10);
        nameRow.setAlignment(Pos.CENTER_LEFT);
        
        Label nameLabel = new Label(rating.getDisplayName() != null && !rating.getDisplayName().isEmpty() 
            ? rating.getDisplayName() 
            : rating.getUsername());
        nameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        
        Label dateLabel = new Label(rating.getCreatedAt().format(DATE_FORMATTER));
        dateLabel.getStyleClass().add("text-muted");
        dateLabel.setFont(Font.font(11));
        
        nameRow.getChildren().addAll(nameLabel, dateLabel);
        
        if (rating.getDisplayName() != null && !rating.getDisplayName().isEmpty()) {
            Label usernameLabel = new Label("@" + rating.getUsername());
            usernameLabel.getStyleClass().add("text-muted");
            usernameLabel.setFont(Font.font(11));
            userInfo.getChildren().add(usernameLabel);
        }
        
        userInfo.getChildren().add(nameRow);
        
        HBox starsBox = new HBox(3);
        starsBox.setAlignment(Pos.CENTER_LEFT);
        
        for (int i = 1; i <= 5; i++) {
            Label star = new Label(i <= rating.getRating() ? "★" : "☆");
            star.setFont(Font.font(14));
            starsBox.getChildren().add(star);
        }
        
        Label ratingText = new Label(rating.getRating() + "/5");
        ratingText.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        ratingText.setPadding(new Insets(0, 0, 0, 5));
        
        starsBox.getChildren().add(ratingText);
        userInfo.getChildren().add(starsBox);
        
        topRow.getChildren().addAll(avatar, userInfo);
        card.getChildren().add(topRow);
        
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
    
    private void loadRatings() {
        contentArea.getChildren().clear();
        
        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(50, 50);
        VBox loadingBox = new VBox(loading);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(40));
        contentArea.getChildren().add(loadingBox);
        
        new Thread(() -> {
            try {
                Map<String, Object> response;
                if (type.equals("story")) {
                    response = apiService.getStoryRatings(storyId, currentPage, pageSize);
                } else {
                    response = apiService.getChapterRatings(chapterId, currentPage, pageSize);
                }
                
                @SuppressWarnings("unchecked")
                List<Rating> ratings = (List<Rating>) response.get("content");
                int totalElements = (int) response.get("totalElements");
                totalPages = (int) response.get("totalPages");
                double averageRating = (double) response.get("averageRating");
                
                Platform.runLater(() -> {
                    contentArea.getChildren().clear();
                    
                    if (ratings.isEmpty()) {
                        Label emptyLabel = new Label("Brak ocen");
                        emptyLabel.getStyleClass().add("text-muted");
                        VBox emptyBox = new VBox(emptyLabel);
                        emptyBox.setAlignment(Pos.CENTER);
                        emptyBox.setPadding(new Insets(40));
                        contentArea.getChildren().add(emptyBox);
                    } else {
                        for (Rating rating : ratings) {
                            contentArea.getChildren().add(createRatingCard(rating));
                        }
                    }
                    
                    avgRatingLabel.setText(String.format("%.1f", averageRating));
                    
                    String countText;
                    if (totalElements == 1) {
                        countText = "(1 ocena)";
                    } else if (totalElements < 5) {
                        countText = "(" + totalElements + " oceny)";
                    } else {
                        countText = "(" + totalElements + " ocen)";
                    }
                    totalCountLabel.setText(countText);
                    
                    pageLabel.setText("Strona " + (currentPage + 1) + " z " + totalPages);
                    prevButton.setDisable(currentPage == 0);
                    nextButton.setDisable(currentPage >= totalPages - 1);
                });
                
            } catch (Exception e) {
                Platform.runLater(() -> {
                    contentArea.getChildren().clear();
                    Label errorLabel = new Label("Błąd ładowania ocen: " + e.getMessage());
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
        loadRatings();
        dialog.showAndWait();
    }
}
