package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.*;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.ThemeManager;
import com.storyverse.client.utils.IconHelper;
import com.storyverse.client.utils.ImageUtil;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class StoryDetailView extends ScrollPane {
    private ApiService apiService;
    private Story story;
    private ListView<Chapter> chaptersListView;
    private ComboBox<String> libraryComboBox;
    private Label ratingLabel;
    private HBox ratingStarsBox;
    private int userRating = 0;
    private int pendingRating = 0;
    private VBox contentBox;
    private boolean allowRatings = true;
    private boolean isAdmin = false;

    public StoryDetailView(Story story) {
        this.apiService = StoryVerseClientApp.getApiService();
        this.story = story;
        
        User currentUser = apiService.getCurrentUser();
        if (currentUser != null && currentUser.getRole() != null) {
            isAdmin = currentUser.getRole().equalsIgnoreCase("admin");
        }
        
        if (story.getAuthorId() != null) {
            new Thread(() -> {
                try {
                    Map<String, Object> settings = apiService.getUserSettings(story.getAuthorId());
                    if (settings != null && settings.containsKey("allowRatings")) {
                        allowRatings = settings.getOrDefault("allowRatings", true).toString().equals("true");
                    }
                } catch (Exception e) {
                    allowRatings = true;
                }
            }).start();
        }
        
        contentBox = new VBox(20);
        contentBox.setPadding(new Insets(30));
        contentBox.getStyleClass().add("background");
        
        setFitToWidth(true);
        setContent(contentBox);
        
        createHeader();
        createStoryInfo();
        createChaptersList();
        createRatingSection();
        createLibrarySection();
        
        loadChapters();
        loadUserRating();
    }
    
    private String cleanId(String id) {
        if (id == null) return null;
        if (id.endsWith(".0")) {
            return id.substring(0, id.length() - 2);
        }
        return id;
    }

    private void createHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 10, 0));
        
        Button backButton = new Button("Powrót");
        backButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT, "14"));
        backButton.getStyleClass().add("btn-secondary");
        backButton.setOnAction(e -> StoryVerseClientApp.showMainView());
        
        Label titleLabel = new Label(story.getTitle());
        titleLabel.getStyleClass().add("heading-1");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(500);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        header.getChildren().addAll(backButton, titleLabel, spacer);
        
        User currentUser = apiService.getCurrentUser();
        if (currentUser != null && story.getAuthorId() != null) {
            String cleanAuthorId = cleanId(story.getAuthorId());
            String cleanUserId = cleanId(currentUser.getId());
            boolean isAdmin = currentUser.getRole() != null && currentUser.getRole().equalsIgnoreCase("admin");
            if (cleanAuthorId != null && (cleanAuthorId.equals(cleanUserId) || isAdmin)) {
                HBox authorControls = createAuthorControls();
                header.getChildren().add(authorControls);
            }
        }
        
        contentBox.getChildren().add(header);
    }
    
    private HBox createAuthorControls() {
        HBox controlsBox = new HBox(10);
        controlsBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button addChapterButton = new Button("+ Rozdział");
        addChapterButton.getStyleClass().add("btn-primary");
        addChapterButton.setOnAction(e -> StoryVerseClientApp.showChapterFormView(story.getId()));
        
        Button editStoryButton = new Button("Edytuj");
        editStoryButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.PENCIL, "14"));
        editStoryButton.getStyleClass().add("btn-outline");
        editStoryButton.setOnAction(e -> StoryVerseClientApp.showStoryFormView(story));
        
        Button deleteStoryButton = new Button("Usuń");
        deleteStoryButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.TRASH, "14"));
        deleteStoryButton.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-padding: 8 16; -fx-background-radius: 6; -fx-cursor: hand;");
        deleteStoryButton.setOnAction(e -> confirmDeleteStory());
        
        controlsBox.getChildren().addAll(addChapterButton, editStoryButton, deleteStoryButton);
        return controlsBox;
    }
    
    private void confirmDeleteStory() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Usuń opowiadanie");
        alert.setHeaderText("Czy na pewno chcesz usunąć to opowiadanie?");
        alert.setContentText("Tej operacji nie można cofnąć. Wszystkie rozdziały również zostaną usunięte.");
        ThemeManager.getInstance().applyThemeToDialog(alert);
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                deleteStory();
            }
        });
    }
    
    private void deleteStory() {
        new Thread(() -> {
            try {
                apiService.deleteStory(story.getId());
                Platform.runLater(() -> {
                    showSuccess("Opowiadanie zostało usunięte");
                    StoryVerseClientApp.showMainView();
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd podczas usuwania opowiadania: " + e.getMessage()));
            }
        }).start();
    }

    private void createStoryInfo() {
        VBox infoBox = new VBox(15);
        infoBox.setPadding(new Insets(25));
        infoBox.getStyleClass().add("card");
        
        HBox metaRow = new HBox(20);
        metaRow.setAlignment(Pos.CENTER_LEFT);
        
        String displayName = story.getAuthorDisplayName();
        if (displayName == null || displayName.isEmpty()) {
            displayName = story.getAuthorUsername() != null ? story.getAuthorUsername() : story.getAuthorName();
        }
        Button authorButton = new Button("✍ " + displayName);
        authorButton.getStyleClass().addAll("btn-link", "text-primary");
        authorButton.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-cursor: hand; -fx-padding: 0; -fx-background-color: transparent; -fx-border-width: 0;");
        authorButton.setOnAction(e -> {
            if (story.getAuthorUsername() != null && !story.getAuthorUsername().isEmpty()) {
                StoryVerseClientApp.showProfileView(story.getAuthorUsername());
            } else if (story.getAuthorName() != null && !story.getAuthorName().isEmpty()) {
                StoryVerseClientApp.showProfileView(story.getAuthorName());
            }
        });
        
        Label categoryBadge = new Label(story.getCategory());
        categoryBadge.getStyleClass().add("badge");
        
        metaRow.getChildren().addAll(authorButton, categoryBadge);
        
        HBox chaptersRow = new HBox(10);
        chaptersRow.setAlignment(Pos.CENTER_LEFT);
        chaptersRow.setPadding(new Insets(5, 0, 0, 0));
        
        Label chaptersIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "14");
        chaptersIcon.setStyle("-fx-font-size: 16px;");
        Label chaptersLabel = new Label(story.getChapterCount() + " rozdziałów");
        chaptersLabel.getStyleClass().add("text-muted");
        chaptersLabel.setStyle("-fx-font-size: 14px;");
        
        chaptersRow.getChildren().addAll(chaptersIcon, chaptersLabel);
        
        if (story.getViews() != null && story.getViews() > 0) {
            Label viewsIcon = IconHelper.createIconLabel(FontAwesomeIcon.EYE, "14");
            viewsIcon.setStyle("-fx-font-size: 16px;");
            Label viewsLabel = new Label(story.getViews() + " wyświetleń");
            viewsLabel.getStyleClass().add("text-muted");
            viewsLabel.setStyle("-fx-font-size: 14px;");
            chaptersRow.getChildren().addAll(viewsIcon, viewsLabel);
        }
        
        Label descLabel = new Label("Opis");
        descLabel.getStyleClass().add("heading-3");
        
        TextArea descArea = new TextArea(story.getDescription() != null ? story.getDescription() : "Brak opisu");
        descArea.setEditable(false);
        descArea.setWrapText(true);
        descArea.setPrefHeight(150);
        descArea.getStyleClass().add("text-area");
        
        if (story.getTags() != null && !story.getTags().isEmpty()) {
            Label tagsLabel = new Label("Tagi");
            tagsLabel.getStyleClass().add("heading-3");
            
            FlowPane tagsFlow = new FlowPane(8, 8);
            for (String tag : story.getTags()) {
                Label tagLabel = new Label(tag);
                tagLabel.getStyleClass().add("badge");
                tagsFlow.getChildren().add(tagLabel);
            }
            infoBox.getChildren().addAll(metaRow, chaptersRow, new Separator(), descLabel, descArea, tagsLabel, tagsFlow);
        } else {
            infoBox.getChildren().addAll(metaRow, chaptersRow, new Separator(), descLabel, descArea);
        }
        
        contentBox.getChildren().add(infoBox);
    }

    private void createRatingSection() {
        VBox ratingBox = new VBox(15);
        ratingBox.setPadding(new Insets(25));
        ratingBox.getStyleClass().add("card");
        
        Label ratingTitle = IconHelper.createLabel(FontAwesomeIcon.STAR, " Oceń opowiadanie", "16");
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
                
                starButton.setOnAction(e -> rateStory(rating));
                ratingStarsBox.getChildren().add(starButton);
            }
            
            ratingLabel = new Label("");
            ratingLabel.getStyleClass().add("text-muted");
            ratingLabel.setStyle("-fx-font-size: 14px;");
            
            Button submitRatingButton = new Button("Zatwierdź ocenę");
            submitRatingButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.CHECK, "14"));
            submitRatingButton.getStyleClass().add("btn-primary");
            submitRatingButton.setPrefHeight(40);
            submitRatingButton.setOnAction(e -> submitRating());
            
            ratingBox.getChildren().addAll(ratingTitle, ratingStarsBox, ratingLabel, submitRatingButton);
        } else if (!allowRatings) {
            Label disabledLabel = new Label("🚫 Autor wyłączył możliwość oceniania");
            disabledLabel.getStyleClass().add("text-muted");
            disabledLabel.setStyle("-fx-font-size: 14px; -fx-padding: 10;");
            ratingBox.getChildren().addAll(ratingTitle, disabledLabel);
        }
        
        contentBox.getChildren().add(ratingBox);
    }

    private void createLibrarySection() {
        VBox libraryBox = new VBox(15);
        libraryBox.setPadding(new Insets(25));
        libraryBox.getStyleClass().add("card");
        
        Label libraryTitle = IconHelper.createLabel(FontAwesomeIcon.BOOK, " Dodaj do biblioteki", "16");
        libraryTitle.getStyleClass().add("heading-3");
        
        libraryComboBox = new ComboBox<>();
        libraryComboBox.getItems().addAll("Do przeczytania", "Czytam", "Przeczytane");
        libraryComboBox.setPromptText("Wybierz kategorię");
        libraryComboBox.setPrefHeight(45);
        libraryComboBox.setPrefWidth(250);
        libraryComboBox.getStyleClass().add("combo-box");
        
        Button addToLibraryButton = new Button("+ Dodaj do biblioteki");
        addToLibraryButton.getStyleClass().add("btn-primary");
        addToLibraryButton.setPrefHeight(45);
        addToLibraryButton.setOnAction(e -> addToLibrary());
        
        HBox libraryControls = new HBox(12, libraryComboBox, addToLibraryButton);
        libraryControls.setAlignment(Pos.CENTER_LEFT);
        
        libraryBox.getChildren().addAll(libraryTitle, libraryControls);
        contentBox.getChildren().add(libraryBox);
    }

    private void createChaptersList() {
        VBox chaptersBox = new VBox(15);
        chaptersBox.setPadding(new Insets(25));
        chaptersBox.getStyleClass().add("card");
        
        Label chaptersTitle = IconHelper.createLabel(FontAwesomeIcon.BOOK, " Rozdziały", "16");
        chaptersTitle.getStyleClass().add("heading-2");
        
        chaptersListView = new ListView<>();
        chaptersListView.setPrefHeight(400);
        chaptersListView.setStyle("-fx-background-color: transparent; -fx-border-width: 0; -fx-padding: 0;");
        chaptersListView.setCellFactory(param -> new ListCell<Chapter>() {
            @Override
            protected void updateItem(Chapter chapter, boolean empty) {
                super.updateItem(chapter, empty);
                setStyle("-fx-background-color: transparent; -fx-padding: 8 0;");
                if (empty || chapter == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    int chapterIndex = getIndex();
                    HBox chapterCard = createChapterCard(chapter, chapterIndex + 1);
                    setGraphic(chapterCard);
                }
            }
        });
        
        chaptersBox.getChildren().addAll(chaptersTitle, chaptersListView);
        VBox.setVgrow(chaptersListView, Priority.ALWAYS);
        contentBox.getChildren().add(chaptersBox);
    }

    private HBox createChapterCard(Chapter chapter, int chapterNumber) {
        HBox card = new HBox(15);
        card.setPadding(new Insets(15));
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("card");
        
        card.setOnMouseEntered(e -> {
            card.setStyle("-fx-border-color: #7c3aed; -fx-border-width: 2; -fx-cursor: hand;");
        });
        card.setOnMouseExited(e -> {
            card.setStyle("");
        });
        
        VBox contentBox = new VBox(8);
        
        Label titleLabel = new Label("Rozdział " + chapterNumber + ": " + (chapter.getTitle() != null ? chapter.getTitle() : "Bez tytułu"));
        titleLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
        
        String dateText = chapter.getCreatedAt() != null ? formatDate(chapter.getCreatedAt()) : "";
        Label dateLabel = new Label("📅 " + dateText);
        dateLabel.getStyleClass().add("text-muted");
        dateLabel.setStyle("-fx-font-size: 12px;");
        
        HBox ratingsBox = new HBox(5);
        ratingsBox.setAlignment(Pos.CENTER_LEFT);
        Label ratingsLabel = new Label("");
        ratingsLabel.getStyleClass().add("text-muted");
        ratingsLabel.setStyle("-fx-font-size: 12px;");
        ratingsBox.getChildren().add(ratingsLabel);
        
        loadChapterRating(chapter.getId(), ratingsLabel);
        
        contentBox.getChildren().addAll(titleLabel, dateLabel, ratingsBox);
        
        Button readButton = new Button("Czytaj");
        readButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_RIGHT, "14"));
        readButton.getStyleClass().add("btn-primary");
        readButton.setPrefHeight(35);
        readButton.setOnAction(e -> openChapter(chapter));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        card.getChildren().addAll(contentBox, spacer, readButton);
        
        User currentUser = apiService.getCurrentUser();
        if (currentUser != null && story.getAuthorId() != null) {
            boolean isAuthor = story.getAuthorId().equals(currentUser.getId());
            boolean isAdmin = currentUser.getRole() != null && currentUser.getRole().equalsIgnoreCase("admin");
            if (isAuthor || isAdmin) {
                HBox chapterControls = createChapterControls(chapter);
                card.getChildren().add(chapterControls);
            }
        }
        
        return card;
    }
    
    private void loadChapterRating(String chapterId, Label ratingsLabel) {
        new Thread(() -> {
            try {
                Map<String, Object> ratingData = apiService.getChapterAverageRating(chapterId);
                if (ratingData != null && ratingData.containsKey("average") && ratingData.containsKey("total")) {
                    Object avgObj = ratingData.get("average");
                    Object totalObj = ratingData.get("total");
                    
                    double average = 0.0;
                    int total = 0;
                    
                    if (avgObj instanceof Number) {
                        average = ((Number) avgObj).doubleValue();
                    }
                    if (totalObj instanceof Number) {
                        total = ((Number) totalObj).intValue();
                    }
                    
                    if (total > 0) {
                        String ocenText = getPolishPluralForm(total, "ocena", "oceny", "ocen");
                        String text = String.format("%.1f (%d %s)", average, total, ocenText);
                        final String displayText = text;
                        Platform.runLater(() -> {
                            ratingsLabel.setGraphic(IconHelper.createIcon(FontAwesomeIcon.STAR, "12"));
                            ratingsLabel.setText(" " + displayText);
                        });
                    }
                }
            } catch (Exception e) {
                // ignored
            }
        }).start();
    }
    
    private String getPolishPluralForm(int count, String singular, String plural2to4, String plural5plus) {
        if (count == 1) return singular;
        if (count >= 2 && count <= 4) return plural2to4;
        return plural5plus;
    }
    
    private String formatDate(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            return dateTime.format(formatter);
        } catch (Exception e) {
            return dateTime.toString();
        }
    }
    
    private HBox createChapterControls(Chapter chapter) {
        HBox controlsBox = new HBox(8);
        controlsBox.setAlignment(Pos.CENTER_RIGHT);
        
        Button editButton = new Button();
        editButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.PENCIL, "14"));
        editButton.setStyle("-fx-background-color: #f59e0b; -fx-text-fill: white; -fx-cursor: hand; " +
                "-fx-padding: 6 12; -fx-font-size: 14px; -fx-background-radius: 6;");
        editButton.setTooltip(new Tooltip("Edytuj rozdział"));
        editButton.setOnAction(e -> StoryVerseClientApp.showChapterFormView(story.getId(), chapter));
        
        Button deleteButton = new Button();
        deleteButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.TRASH, "14"));
        deleteButton.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-cursor: hand; " +
                "-fx-padding: 6 12; -fx-font-size: 14px; -fx-background-radius: 6;");
        deleteButton.setTooltip(new Tooltip("Usuń rozdział"));
        deleteButton.setOnAction(e -> confirmDeleteChapter(chapter));
        
        controlsBox.getChildren().addAll(editButton, deleteButton);
        return controlsBox;
    }
    
    private void confirmDeleteChapter(Chapter chapter) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Usuń rozdział");
        alert.setHeaderText("Czy na pewno chcesz usunąć ten rozdział?");
        alert.setContentText("Rozdział: " + chapter.getChapterNumber() + ". " + chapter.getTitle());
        ThemeManager.getInstance().applyThemeToDialog(alert);
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                deleteChapter(chapter);
            }
        });
    }
    
    private void deleteChapter(Chapter chapter) {
        new Thread(() -> {
            try {
                apiService.deleteChapter(chapter.getId());
                Platform.runLater(() -> {
                    showSuccess("Rozdział został usunięty");
                    loadChapters(); // Reload chapters list
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd podczas usuwania rozdziału: " + e.getMessage()));
            }
        }).start();
    }

    private void loadChapters() {
        new Thread(() -> {
            try {
                List<Chapter> chapters = apiService.getChaptersByStory(story.getId());
                Platform.runLater(() -> {
                    chaptersListView.getItems().clear();
                    if (chapters != null && !chapters.isEmpty()) {
                        chaptersListView.getItems().addAll(chapters);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd ładowania rozdziałów: " + e.getMessage()));
            }
        }).start();
    }

    private void loadUserRating() {
        new Thread(() -> {
            try {
                Rating rating = apiService.getMyRating(story.getId());
                if (rating != null) {
                    Platform.runLater(() -> {
                        userRating = rating.getRating();
                        pendingRating = rating.getRating();
                        updateRatingStarsDisplay(userRating);
                        updateRatingLabel();
                    });
                }
            } catch (Exception e) {
            }
        }).start();
    }

    private void rateStory(int rating) {
        pendingRating = rating;
        updateRatingStarsDisplay(rating);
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
            ratingLabel.setGraphic(IconHelper.createIcon(FontAwesomeIcon.STAR, "12"));
            ratingLabel.setText(" Twoja ocena: " + userRating + "/5");
        } else {
            ratingLabel.setText("");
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
        
        new Thread(() -> {
            try {
                apiService.rateStory(story.getId(), pendingRating);
                Platform.runLater(() -> {
                    userRating = pendingRating;
                    updateRatingLabel();
                    showSuccess("Ocena została dodana!");
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd podczas dodawania oceny: " + e.getMessage()));
            }
        }).start();
    }

    private void addToLibrary() {
        String selectedCategory = libraryComboBox.getValue();
        if (selectedCategory == null) {
            showError("Proszę wybrać kategorię");
            return;
        }
        
        String category = switch (selectedCategory) {
            case "Do przeczytania" -> "TO_READ";
            case "Czytam" -> "READING";
            case "Przeczytane" -> "COMPLETED";
            default -> "TO_READ";
        };
        
        new Thread(() -> {
            try {
                apiService.addToLibrary(story.getId(), category);
                Platform.runLater(() -> showSuccess("Dodano do biblioteki!"));
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
            }
        }).start();
    }

    private void openChapter(Chapter chapter) {
        StoryVerseClientApp.showChapterReadView(chapter, story.getId());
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
