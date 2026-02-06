package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.Chapter;
import com.storyverse.client.model.Comment;
import com.storyverse.client.model.User;
import com.storyverse.client.utils.ThemeManager;
import com.storyverse.client.utils.IconHelper;
import com.storyverse.client.service.ApiService;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.web.WebView;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class ChapterReadView extends ScrollPane {
    private ApiService apiService;
    private Chapter chapter;
    private String storyId;
    private List<Chapter> allChapters;
    private WebView contentWebView;
    private ListView<Comment> commentsListView;
    private TextArea commentInput;
    private VBox contentBox;
    private int userRating = 0;
    private int pendingRating = 0;
    private double averageRating = 0.0;
    private int totalRatings = 0;
    private HBox ratingStarsBox;
    private Label avgRatingLabel;
    private Label ratingCountLabel;
    private Label commentCountLabel;
    private boolean allowComments = true;
    private boolean allowRatings = true;
    private boolean isAdmin = false;

    public ChapterReadView(Chapter chapter, String storyId) {
        this.apiService = StoryVerseClientApp.getApiService();
        this.chapter = chapter;
        this.storyId = storyId;
        
        User currentUser = apiService.getCurrentUser();
        if (currentUser != null && currentUser.getRole() != null) {
            isAdmin = currentUser.getRole().equalsIgnoreCase("admin");
        }
        
        contentBox = new VBox(20);
        contentBox.setPadding(new Insets(32));
        contentBox.getStyleClass().add("background");
        contentBox.setMaxWidth(900);
        contentBox.setAlignment(Pos.TOP_CENTER);
        
        setFitToWidth(true);
        setContent(contentBox);
        getStyleClass().add("background");
        
        loadAllChapters();
        loadAuthorSettings();
        createHeader();
        createChapterContent();
        createNavigationButtons();
        createRatingSection();
        createCommentsSection();
        createBottomNavigationButtons();
        
        loadComments();
        loadUserRating();
        loadAverageRating();
    }
    
    private void loadAllChapters() {
        new Thread(() -> {
            try {
                allChapters = apiService.getChaptersByStory(storyId);
                Platform.runLater(() -> {
                    updateNavigationButtons();
                });
            } catch (Exception e) {
            }
        }).start();
    }
    
    private void loadAuthorSettings() {
        new Thread(() -> {
            try {
                com.storyverse.client.model.Story story = apiService.getStory(storyId);
                if (story != null && story.getAuthorId() != null) {
                    Map<String, Object> settings = apiService.getUserSettings(story.getAuthorId());
                    Platform.runLater(() -> {
                        if (settings != null) {
                            allowComments = settings.getOrDefault("allowComments", true).toString().equals("true");
                            allowRatings = settings.getOrDefault("allowRatings", true).toString().equals("true");
                            updateRatingUI();
                            updateCommentsUI();
                        }
                    });
                }
            } catch (Exception e) {
            }
        }).start();
    }
    
    private void updateRatingUI() {
    }
    
    private void updateCommentsUI() {
    }


    private void createHeader() {
        VBox headerBox = new VBox(12);
        headerBox.setPadding(new Insets(0, 0, 20, 0));
        
        Button backButton = new Button("Powrót do historii");
        backButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT));
        backButton.getStyleClass().addAll("btn-link", "text-primary");
        backButton.setStyle("-fx-font-size: 14px;");
        backButton.setOnAction(e -> {
            new Thread(() -> {
                try {
                    com.storyverse.client.model.Story story = apiService.getStory(storyId);
                    Platform.runLater(() -> StoryVerseClientApp.showStoryDetailView(story));
                } catch (Exception ex) {
                    Platform.runLater(() -> StoryVerseClientApp.showMainView());
                }
            }).start();
        });
        
        Label chapterTitle = new Label(chapter.getTitle());
        chapterTitle.getStyleClass().add("heading-1");
        chapterTitle.setWrapText(true);
        chapterTitle.setMaxWidth(Double.MAX_VALUE);
        chapterTitle.setAlignment(Pos.CENTER);
        chapterTitle.setStyle("-fx-font-size: 32px;");
        
        int currentIndex = 0;
        int totalChapters = allChapters != null ? allChapters.size() : 1;
        if (allChapters != null) {
            for (int i = 0; i < allChapters.size(); i++) {
                if (allChapters.get(i).getId().equals(chapter.getId())) {
                    currentIndex = i;
                    break;
                }
            }
        }
        
        Label chapterInfo = new Label("Rozdział " + (currentIndex + 1) + " z " + totalChapters);
        chapterInfo.getStyleClass().add("text-muted");
        chapterInfo.setMaxWidth(Double.MAX_VALUE);
        chapterInfo.setAlignment(Pos.CENTER);
        chapterInfo.setStyle("-fx-font-size: 14px;");
        
        headerBox.getChildren().addAll(backButton, chapterTitle, chapterInfo);
        
        User currentUser = apiService.getCurrentUser();
        if (currentUser != null) {
            new Thread(() -> {
                try {
                    com.storyverse.client.model.Story story = apiService.getStory(storyId);
                    String storyAuthorId = cleanId(story.getAuthorId());
                    String cleanUserId = cleanId(currentUser.getId());
                    boolean isOwner = storyAuthorId != null && storyAuthorId.equals(cleanUserId);
                    boolean isAdminUser = "ADMIN".equalsIgnoreCase(currentUser.getRole());
                    
                    if (isOwner || isAdminUser) {
                        Platform.runLater(() -> {
                            Button editButton = new Button("Edytuj rozdział");
                            editButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.PENCIL));
                            editButton.getStyleClass().add("btn-secondary");
                            editButton.setMaxWidth(Double.MAX_VALUE);
                            editButton.setStyle("-fx-font-size: 14px;");
                            editButton.setOnAction(ev -> {
                                StoryVerseClientApp.showChapterFormView(storyId, chapter);
                            });
                            headerBox.getChildren().add(editButton);
                        });
                    }
                } catch (Exception e) {
                }
            }).start();
        }
        
        contentBox.getChildren().add(headerBox);
    }
    
    private String cleanId(String id) {
        if (id == null) return null;
        if (id.endsWith(".0")) {
            return id.substring(0, id.length() - 2);
        }
        return id;
    }


    private void createChapterContent() {
        VBox contentCard = new VBox();
        contentCard.getStyleClass().add("card");
        contentCard.setPadding(new Insets(40));
        
        contentWebView = new WebView();
        contentWebView.setMinHeight(400);
        
        contentWebView.getEngine().getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == javafx.concurrent.Worker.State.SUCCEEDED) {
                contentWebView.getEngine().executeScript("document.body.style.overflow = 'hidden'");
                
                Platform.runLater(() -> {
                    try {
                        Object result = contentWebView.getEngine().executeScript("document.body.scrollHeight");
                        if (result instanceof Integer) {
                            int height = (Integer) result;
                            contentWebView.setPrefHeight(height + 40);
                            contentWebView.setMaxHeight(height + 40);
                        }
                    } catch (Exception e) {
                        contentWebView.setPrefHeight(600);
                    }
                });
            }
        });
        
        loadWebViewContent();
        
        VBox.setVgrow(contentWebView, Priority.ALWAYS);
        contentCard.getChildren().add(contentWebView);
        contentBox.getChildren().add(contentCard);
    }
    
    private void loadWebViewContent() {
        boolean isDarkMode = ThemeManager.getInstance().isDarkMode();
        
        String bgColor = isDarkMode ? "#1f2937" : "#ffffff";
        String textColor = isDarkMode ? "#e5e7eb" : "#1f2937";
        String mutedColor = isDarkMode ? "#9ca3af" : "#6b7280";
        String borderColor = "#7c3aed";
        
        String html = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body {
                        font-family: 'Georgia', 'Times New Roman', serif;
                        font-size: 18px;
                        line-height: 1.8;
                        color: %s;
                        background: %s;
                        margin: 0;
                        padding: 20px;
                        overflow: hidden;
                    }
                    h1 { font-size: 2em; margin: 0.67em 0; color: %s; }
                    h2 { font-size: 1.5em; margin: 0.83em 0; color: %s; }
                    p { margin: 1em 0; text-align: justify; }
                    blockquote {
                        border-left: 4px solid %s;
                        padding-left: 1em;
                        margin: 1em 0;
                        font-style: italic;
                        color: %s;
                    }
                    ul, ol { margin: 1em 0; padding-left: 2em; }
                    li { margin: 0.5em 0; }
                    b, strong { font-weight: bold; }
                    i, em { font-style: italic; }
                </style>
            </head>
            <body>
            %s
            </body>
            </html>
            """.formatted(textColor, bgColor, textColor, textColor, borderColor, mutedColor, 
                         chapter.getContent() != null ? chapter.getContent() : "<p>Brak treści rozdziału</p>");
        
        contentWebView.getEngine().loadContent(html);
    }
    
    private HBox navButtonsBox;
    private HBox bottomNavButtonsBox;
    
    private void createNavigationButtons() {
        navButtonsBox = new HBox(12);
        navButtonsBox.setAlignment(Pos.CENTER);
        navButtonsBox.setPadding(new Insets(20, 0, 20, 0));
        navButtonsBox.setVisible(false);
        
        contentBox.getChildren().add(navButtonsBox);
    }
    
    private void createBottomNavigationButtons() {
        bottomNavButtonsBox = new HBox(12);
        bottomNavButtonsBox.setAlignment(Pos.CENTER);
        bottomNavButtonsBox.setPadding(new Insets(20, 0, 20, 0));
        bottomNavButtonsBox.setVisible(false);
        
        contentBox.getChildren().add(bottomNavButtonsBox);
    }
    
    private void updateNavigationButtons() {
        if (allChapters == null || allChapters.size() <= 1) {
            return;
        }
        
        updateNavBox(navButtonsBox);
        updateNavBox(bottomNavButtonsBox);
    }
    
    private void updateNavBox(HBox navBox) {
        if (navBox == null) {
            return;
        }
        
        navBox.getChildren().clear();
        
        int currentIndex = -1;
        for (int i = 0; i < allChapters.size(); i++) {
            if (allChapters.get(i).getId().equals(chapter.getId())) {
                currentIndex = i;
                break;
            }
        }
        
        if (currentIndex == -1) {
            return;
        }
        
        if (currentIndex > 0) {
            Chapter prevChapter = allChapters.get(currentIndex - 1);
            Button prevButton = new Button("← Poprzedni rozdział");
            prevButton.getStyleClass().add("btn-secondary");
            prevButton.setPrefHeight(45);
            prevButton.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(prevButton, Priority.ALWAYS);
            prevButton.setOnAction(e -> {
                StoryVerseClientApp.showChapterReadView(prevChapter, storyId);
            });
            navBox.getChildren().add(prevButton);
        }
        
        if (currentIndex < allChapters.size() - 1) {
            Chapter nextChapter = allChapters.get(currentIndex + 1);
            Button nextButton = new Button("Następny rozdział →");
            nextButton.getStyleClass().add("btn-primary");
            nextButton.setPrefHeight(45);
            nextButton.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(nextButton, Priority.ALWAYS);
            nextButton.setOnAction(e -> {
                StoryVerseClientApp.showChapterReadView(nextChapter, storyId);
            });
            navBox.getChildren().add(nextButton);
        }
        
        navBox.setVisible(true);
    }
    
    private void createRatingSection() {
        VBox ratingCard = new VBox(15);
        ratingCard.getStyleClass().add("card");
        ratingCard.setPadding(new Insets(25));
        
        Label ratingTitle = IconHelper.createLabel(FontAwesomeIcon.STAR, "Oceń ten rozdział", "18");
        ratingTitle.getStyleClass().add("heading-3");
        
        User currentUser = apiService.getCurrentUser();
        
        if (currentUser != null && (allowRatings || isAdmin)) {
            ratingStarsBox = new HBox(10);
            ratingStarsBox.setAlignment(Pos.CENTER_LEFT);
            
            for (int i = 1; i <= 5; i++) {
                final int rating = i;
                Button starButton = new Button("☆");
                starButton.getStyleClass().add("star-button");
                starButton.setStyle("-fx-font-size: 32px; -fx-background-color: transparent; -fx-cursor: hand; " +
                        "-fx-text-fill: #cbd5e1; -fx-border-width: 0; -fx-padding: 5;");
                
                starButton.setOnMouseEntered(e -> {
                    for (int j = 0; j < ratingStarsBox.getChildren().size(); j++) {
                        Button btn = (Button) ratingStarsBox.getChildren().get(j);
                        if (j < rating) {
                            btn.setText("★");
                            btn.setStyle("-fx-font-size: 32px; -fx-background-color: transparent; " +
                                    "-fx-cursor: hand; -fx-text-fill: #fbbf24; -fx-border-width: 0; -fx-padding: 5;");
                        } else {
                            btn.setText("☆");
                            btn.setStyle("-fx-font-size: 32px; -fx-background-color: transparent; " +
                                    "-fx-cursor: hand; -fx-text-fill: #cbd5e1; -fx-border-width: 0; -fx-padding: 5;");
                        }
                    }
                });
                
                starButton.setOnMouseExited(e -> {
                    updateRatingStarsDisplay(pendingRating);
                });
                
                starButton.setOnAction(e -> {
                    pendingRating = rating;
                    updateRatingStarsDisplay(rating);
                });
                ratingStarsBox.getChildren().add(starButton);
            }
            
            avgRatingLabel = new Label("");
            avgRatingLabel.getStyleClass().add("text-muted");
            avgRatingLabel.setStyle("-fx-font-size: 14px;");
            
            Button submitRatingButton = new Button("Zatwierdź ocenę");
            submitRatingButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.CHECK));
            submitRatingButton.getStyleClass().add("btn-primary");
            submitRatingButton.setPrefHeight(40);
            submitRatingButton.setOnAction(e -> submitRating());
            
            ratingCard.getChildren().addAll(ratingTitle, ratingStarsBox, avgRatingLabel, submitRatingButton);
        } else if (!allowRatings) {
            Label disabledLabel = new Label("🚫 Autor wyłączył możliwość oceniania");
            disabledLabel.getStyleClass().add("text-muted");
            disabledLabel.setStyle("-fx-font-size: 14px; -fx-padding: 10;");
            ratingCard.getChildren().addAll(ratingTitle, disabledLabel);
        }
        
        contentBox.getChildren().add(ratingCard);
    }
    
    private void loadUserRating() {
        User currentUser = apiService.getCurrentUser();
        if (currentUser == null) return;
        
        new Thread(() -> {
            try {
                var rating = apiService.getMyRating(chapter.getId());
                if (rating != null && rating.getRating() > 0) {
                    userRating = rating.getRating();
                    pendingRating = rating.getRating();
                    Platform.runLater(() -> {
                        updateRatingStarsDisplay(userRating);
                        updateRatingLabel();
                    });
                }
            } catch (Exception e) {
            }
        }).start();
    }
    
    private void loadAverageRating() {
        new Thread(() -> {
            try {
                Map<String, Object> avgRating = apiService.getChapterAverageRating(chapter.getId());
                List<com.storyverse.client.model.Rating> allRatings = apiService.getChapterRatings(chapter.getId());
                
                Platform.runLater(() -> {
                    if (avgRating != null && avgRating.containsKey("averageRating")) {
                        Object ratingValue = avgRating.get("averageRating");
                        if (ratingValue instanceof Number) {
                            averageRating = ((Number) ratingValue).doubleValue();
                        }
                    }
                    totalRatings = allRatings != null ? allRatings.size() : 0;
                });
            } catch (Exception e) {
            }
        }).start();
    }
    
    private void updateRatingStarsDisplay(int rating) {
        for (int i = 0; i < ratingStarsBox.getChildren().size(); i++) {
            Button star = (Button) ratingStarsBox.getChildren().get(i);
            if (i < rating) {
                star.setText("★");
                star.setStyle("-fx-font-size: 32px; -fx-background-color: transparent; -fx-text-fill: #fbbf24; " +
                        "-fx-cursor: hand; -fx-border-width: 0; -fx-padding: 5;");
            } else {
                star.setText("☆");
                star.setStyle("-fx-font-size: 32px; -fx-background-color: transparent; -fx-text-fill: #cbd5e1; " +
                        "-fx-cursor: hand; -fx-border-width: 0; -fx-padding: 5;");
            }
        }
    }
    
    private void updateRatingLabel() {
        if (userRating > 0) {
            avgRatingLabel.setText("Twoja ocena: " + userRating + "/5");
            avgRatingLabel.setGraphic(IconHelper.createIcon(FontAwesomeIcon.STAR));
        } else {
            avgRatingLabel.setText("");
        }
    }
    
    private void submitRating() {
        if (pendingRating == 0) {
            showError("Proszę wybrać ocenę przed zatwierdzeniem");
            return;
        }
        
        if (!allowRatings && !isAdmin) {
            showError("Autor wyłączył możliwość oceniania");
            return;
        }
        
        User currentUser = apiService.getCurrentUser();
        if (currentUser == null) {
            showError("Musisz być zalogowany");
            return;
        }
        
        new Thread(() -> {
            try {
                apiService.rateChapter(chapter.getId(), pendingRating);
                Platform.runLater(() -> {
                    userRating = pendingRating;
                    updateRatingLabel();
                    showSuccess("Ocena została dodana!");
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Nie udało się zapisać oceny: " + e.getMessage()));
            }
        }).start();
    }

    private void createCommentsSection() {
        VBox commentsCard = new VBox(20);
        commentsCard.getStyleClass().add("card");
        commentsCard.setPadding(new Insets(24));
        
        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        
        Label commentsTitle = IconHelper.createLabel(FontAwesomeIcon.COMMENT, "Komentarze", "18");
        commentsTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
        
        commentCountLabel = new Label("(0)");
        commentCountLabel.getStyleClass().add("text-muted");
        
        headerRow.getChildren().addAll(commentsTitle, commentCountLabel);
        
        VBox addCommentBox = new VBox(12);
        
        User currentUser = apiService.getCurrentUser();
        
        if (currentUser != null && (allowComments || isAdmin)) {
            commentInput = new TextArea();
            commentInput.setPromptText("Dodaj komentarz...");
            commentInput.setPrefHeight(80);
            commentInput.setWrapText(true);
            commentInput.getStyleClass().add("text-area");
            
            Button submitButton = new Button("Dodaj komentarz");
            submitButton.getStyleClass().add("btn-primary");
            submitButton.setPrefHeight(40);
            submitButton.setOnAction(e -> addComment());
            
            addCommentBox.getChildren().addAll(commentInput, submitButton);
        } else if (currentUser == null) {
            Label loginHint = new Label("Zaloguj się, aby komentować");
            loginHint.getStyleClass().add("text-muted");
            addCommentBox.getChildren().add(loginHint);
        } else if (!allowComments) {
            Label disabledHint = new Label("🚫 Autor wyłączył możliwość komentowania");
            disabledHint.getStyleClass().add("text-muted");
            disabledHint.setStyle("-fx-font-size: 14px; -fx-padding: 10;");
            addCommentBox.getChildren().add(disabledHint);
        }
        
        commentsListView = new ListView<>();
        commentsListView.setPrefHeight(400);
        commentsListView.getStyleClass().add("list-view-transparent");
        commentsListView.setCellFactory(param -> new ListCell<Comment>() {
            @Override
            protected void updateItem(Comment comment, boolean empty) {
                super.updateItem(comment, empty);
                getStyleClass().add("list-cell-transparent");
                if (empty || comment == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    VBox commentCard = createCommentCard(comment);
                    setGraphic(commentCard);
                }
            }
        });
        
        commentsCard.getChildren().addAll(headerRow, addCommentBox, new Separator(), commentsListView);
        contentBox.getChildren().add(commentsCard);
    }


    private VBox createCommentCard(Comment comment) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(16));
        card.getStyleClass().add("comment-card");
        
        HBox headerBox = new HBox(12);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        String authorName = comment.getAuthorDisplayName();
        if (authorName == null || authorName.isEmpty()) {
            authorName = comment.getAuthorUsername();
        }
        if (authorName == null || authorName.isEmpty()) {
            authorName = "Anonim";
        }
        Button authorButton = new Button(authorName);
        authorButton.getStyleClass().addAll("btn-link", "text-primary");
        authorButton.setFont(Font.font("System", FontWeight.BOLD, 14));
        authorButton.setStyle("-fx-cursor: hand; -fx-padding: 0;");
        authorButton.setOnAction(e -> {
            if (comment.getAuthorUsername() != null) {
                StoryVerseClientApp.showProfileView(comment.getAuthorUsername());
            }
        });
        
        Label timeLabel = new Label();
        if (comment.getCreatedAt() != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy, HH:mm");
            timeLabel.setText(comment.getCreatedAt().format(formatter));
        }
        timeLabel.getStyleClass().add("text-muted");
        
        headerBox.getChildren().addAll(authorButton, timeLabel);
        
        Label contentLabel = new Label(comment.getContent());
        contentLabel.setWrapText(true);
        
        HBox actionsBox = new HBox(12);
        actionsBox.setAlignment(Pos.CENTER_LEFT);
        
        User currentUser = apiService.getCurrentUser();
        if (currentUser != null && comment.getAuthorId() != null) {
            String cleanCommentAuthorId = cleanId(comment.getAuthorId());
            String cleanCurrentUserId = cleanId(currentUser.getId());
            boolean isAdminUser = currentUser.getRole() != null && currentUser.getRole().equalsIgnoreCase("admin");
            
            if (cleanCommentAuthorId != null && (cleanCommentAuthorId.equals(cleanCurrentUserId) || isAdminUser)) {
                Button editButton = new Button("Edytuj");
                editButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.PENCIL));
                editButton.getStyleClass().addAll("btn-link", "text-primary");
                editButton.setOnAction(e -> editComment(comment));
                
                Button deleteButton = new Button("Usuń");
                deleteButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.TRASH));
                deleteButton.getStyleClass().addAll("btn-link", "text-danger");
                deleteButton.setOnAction(e -> deleteComment(comment));
                
                actionsBox.getChildren().addAll(editButton, deleteButton);
            }
        }
        
        card.getChildren().addAll(headerBox, contentLabel, actionsBox);
        return card;
    }

    private void loadComments() {
        new Thread(() -> {
            try {
                List<Comment> comments = apiService.getCommentsByChapter(chapter.getId(), 0, 50);
                Platform.runLater(() -> {
                    commentsListView.getItems().clear();
                    if (comments != null && !comments.isEmpty()) {
                        commentsListView.getItems().addAll(comments);
                    }
                    int count = comments != null ? comments.size() : 0;
                    commentCountLabel.setText("(" + count + ")");
                });
            } catch (Exception e) {
            }
        }).start();
    }

    private void addComment() {
        if (commentInput == null) return;
        
        String content = commentInput.getText().trim();
        if (content.isEmpty()) {
            showError("Komentarz nie może być pusty");
            return;
        }
        
        User currentUser = apiService.getCurrentUser();
        boolean isAdmin = currentUser != null && currentUser.getRole() != null && currentUser.getRole().equalsIgnoreCase("admin");
        
        if (!allowComments && !isAdmin) {
            showError("Autor wyłączył możliwość komentowania");
            return;
        }
        
        new Thread(() -> {
            try {
                apiService.createComment(chapter.getId(), content, null);
                Platform.runLater(() -> {
                    commentInput.clear();
                    loadComments();
                    showSuccess("Komentarz został dodany");
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Nie udało się dodać komentarza: " + e.getMessage()));
            }
        }).start();
    }
    
    private void editComment(Comment comment) {
        TextInputDialog dialog = new TextInputDialog(comment.getContent());
        dialog.setTitle("Edytuj komentarz");
        dialog.setHeaderText("Edycja komentarza");
        dialog.setContentText("Nowa treść:");
        ThemeManager.getInstance().applyThemeToDialog(dialog);
        
        dialog.showAndWait().ifPresent(newContent -> {
            if (!newContent.trim().isEmpty()) {
                new Thread(() -> {
                    try {
                        apiService.updateComment(comment.getId(), newContent);
                        Platform.runLater(() -> {
                            loadComments();
                            showSuccess("Komentarz zaktualizowany");
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
                    }
                }).start();
            }
        });
    }
    
    private void deleteComment(Comment comment) {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Usuń komentarz");
        confirmDialog.setHeaderText("Czy na pewno chcesz usunąć ten komentarz?");
        confirmDialog.setContentText("Tej operacji nie można cofnąć.");
        ThemeManager.getInstance().applyThemeToDialog(confirmDialog);
        
        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                new Thread(() -> {
                    try {
                        apiService.deleteComment(comment.getId());
                        Platform.runLater(() -> {
                            loadComments();
                            showSuccess("Komentarz usunięty");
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
