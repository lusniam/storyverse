package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.Chapter;
import com.storyverse.client.model.Story;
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

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class StoryFormView extends VBox {
    private ApiService apiService;
    private Story existingStory;
    private boolean isEditMode;
    
    private TextField titleField;
    private TextArea descriptionArea;
    private ComboBox<String> categoryComboBox;
    private ComboBox<String> visibilityComboBox;
    private TextField tagsField;
    private ImageUploadView coverImageUpload;
    private Label charCountLabel;
    
    private VBox chaptersContainer;
    private List<Chapter> chapters;

    public StoryFormView() {
        this(null);
    }

    public StoryFormView(Story story) {
        this.apiService = StoryVerseClientApp.getApiService();
        this.existingStory = story;
        this.isEditMode = story != null;
        
        setPadding(new Insets(30));
        setSpacing(20);
        getStyleClass().add("background");
        
        createHeader();
        
        if (isEditMode) {
            createEditLayout();
            populateForm();
            loadChapters();
        } else {
            createForm();
        }
    }

    private void createHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 10, 0));
        
        Button backButton = new Button("Powrót");
        backButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT, "14"));
        backButton.getStyleClass().add("btn-secondary");
        backButton.setOnAction(e -> {
            if (isEditMode && existingStory != null) {
                StoryVerseClientApp.showStoryDetailView(existingStory);
            } else {
                StoryVerseClientApp.showMainView();
            }
        });
        
        Label titleLabel = new Label(isEditMode ? "Edytuj historię" : "Utwórz nową historię");
        titleLabel.getStyleClass().add("heading-1");
        
        header.getChildren().addAll(backButton, titleLabel);
        getChildren().add(header);
    }
    
    private void createEditLayout() {
        GridPane gridPane = new GridPane();
        gridPane.setHgap(24);
        gridPane.setVgap(24);
        
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(65);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(35);
        gridPane.getColumnConstraints().addAll(col1, col2);
        
        VBox formColumn = createFormContent(true);
        ScrollPane formScroll = new ScrollPane(formColumn);
        formScroll.setFitToWidth(true);
        formScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        gridPane.add(formScroll, 0, 0);
        
        VBox chaptersColumn = createChaptersManagementPanel();
        gridPane.add(chaptersColumn, 1, 0);
        
        VBox.setVgrow(gridPane, Priority.ALWAYS);
        getChildren().add(gridPane);
    }
    
    private void createForm() {
        VBox formColumn = createFormContent(false);
        
        ScrollPane scrollPane = new ScrollPane(formColumn);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        getChildren().add(scrollPane);
    }
    
    private VBox createFormContent(boolean isInEditLayout) {
        VBox formBox = new VBox(24);
        formBox.setPadding(new Insets(24));
        formBox.getStyleClass().add("card");
        
        VBox titleBox = new VBox(8);
        HBox titleLabelBox = new HBox(5);
        titleLabelBox.setAlignment(Pos.CENTER_LEFT);
        Label titleLbl = new Label("Tytuł");
        titleLbl.getStyleClass().add("form-label");
        Label titleRequired = new Label("*");
        titleRequired.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
        titleLabelBox.getChildren().addAll(titleLbl, titleRequired);
        
        titleField = new TextField();
        titleField.setPromptText("Wprowadź tytuł historii");
        titleField.setPrefHeight(40);
        titleBox.getChildren().addAll(titleLabelBox, titleField);
        
        VBox descBox = new VBox(8);
        HBox descLabelBox = new HBox(5);
        descLabelBox.setAlignment(Pos.CENTER_LEFT);
        Label descLbl = new Label("Opis");
        descLbl.getStyleClass().add("form-label");
        Label descRequired = new Label("*");
        descRequired.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
        descLabelBox.getChildren().addAll(descLbl, descRequired);
        
        descriptionArea = new TextArea();
        descriptionArea.setPromptText("Opisz swoją historię... (min. 10 znaków)");
        descriptionArea.setWrapText(true);
        descriptionArea.setPrefRowCount(6);
        descriptionArea.setPrefHeight(150);
        
        charCountLabel = new Label("0 / 2000 znaków");
        charCountLabel.getStyleClass().add("text-muted");
        charCountLabel.setStyle("-fx-font-size: 12px;");
        
        descriptionArea.textProperty().addListener((obs, old, newVal) -> {
            int length = newVal.length();
            charCountLabel.setText(length + " / 2000 znaków");
        });
        
        descBox.getChildren().addAll(descLabelBox, descriptionArea, charCountLabel);
        
        VBox categoryBox = new VBox(8);
        HBox categoryLabelBox = new HBox(5);
        categoryLabelBox.setAlignment(Pos.CENTER_LEFT);
        Label categoryLbl = new Label("Kategoria");
        categoryLbl.getStyleClass().add("form-label");
        Label categoryRequired = new Label("*");
        categoryRequired.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold;");
        categoryLabelBox.getChildren().addAll(categoryLbl, categoryRequired);
        
        categoryComboBox = new ComboBox<>();
        categoryComboBox.getItems().addAll(
            "Fantasy", "Science Fiction", "Romans", "Thriller", "Horror",
            "Przygodowa", "Historyczna", "Młodzieżowa", "Kryminał", "Dramat",
            "Komedia", "Paranormal", "Dystopia", "Fanfiction", "Poezja", "Inne"
        );
        categoryComboBox.setPromptText("Wybierz kategorię...");
        categoryComboBox.setPrefHeight(40);
        categoryComboBox.setMaxWidth(Double.MAX_VALUE);
        categoryBox.getChildren().addAll(categoryLabelBox, categoryComboBox);
        
        VBox visibilityBox = new VBox(8);
        Label visibilityLbl = new Label("Widoczność historii");
        visibilityLbl.getStyleClass().add("form-label");
        
        visibilityComboBox = new ComboBox<>();
        visibilityComboBox.getItems().addAll("Publiczna", "Prywatna");
        visibilityComboBox.setValue("Publiczna");
        visibilityComboBox.setPrefHeight(40);
        visibilityComboBox.setMaxWidth(Double.MAX_VALUE);
        
        Label visibilityHint = new Label();
        visibilityHint.getStyleClass().add("text-muted");
        visibilityHint.setStyle("-fx-font-size: 12px;");
        visibilityHint.setWrapText(true);
        
        visibilityComboBox.valueProperty().addListener((obs, old, newVal) -> {
            if ("Prywatna".equals(newVal)) {
                visibilityHint.setText("Historia jest ukryta przed innymi użytkownikami - tylko Ty możesz ją zobaczyć");
            } else {
                visibilityHint.setText("Historia jest widoczna dla wszystkich użytkowników");
            }
        });
        visibilityHint.setText("Historia jest widoczna dla wszystkich użytkowników");
        
        visibilityBox.getChildren().addAll(visibilityLbl, visibilityComboBox, visibilityHint);
        
        VBox tagsBox = new VBox(8);
        Label tagsLbl = new Label("Tagi");
        tagsLbl.getStyleClass().add("form-label");
        tagsField = new TextField();
        tagsField.setPromptText("Dodaj tag (np. fantasy, magia, przygoda)");
        tagsField.setPrefHeight(40);
        Label tagsHint = new Label("Dodaj tagi aby ułatwić czytelnikom znalezienie Twojej historii");
        tagsHint.getStyleClass().add("text-muted");
        tagsHint.setStyle("-fx-font-size: 12px;");
        tagsBox.getChildren().addAll(tagsLbl, tagsField, tagsHint);
        
        coverImageUpload = new ImageUploadView(apiService, "covers", "Okładka historii", 10.0, 9.0, 16.0);
        
        HBox buttonsBox = new HBox(12);
        buttonsBox.setPadding(new Insets(16, 0, 0, 0));
        buttonsBox.setAlignment(Pos.CENTER_LEFT);
        
        Button saveButton = new Button(isEditMode ? "Zapisz zmiany" : "Utwórz historię");
        saveButton.setPrefHeight(40);
        saveButton.setPrefWidth(180);
        saveButton.getStyleClass().add("btn-primary");
        saveButton.setOnAction(e -> saveStory());
        
        Button cancelButton = new Button("Anuluj");
        cancelButton.setPrefHeight(40);
        cancelButton.setPrefWidth(120);
        cancelButton.getStyleClass().add("btn-secondary");
        cancelButton.setOnAction(e -> {
            if (isEditMode && existingStory != null) {
                StoryVerseClientApp.showStoryDetailView(existingStory);
            } else {
                StoryVerseClientApp.showMainView();
            }
        });
        
        buttonsBox.getChildren().addAll(saveButton, cancelButton);
        
        if (isEditMode) {
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            
            Button deleteButton = new Button("Usuń historię");
            deleteButton.setPrefHeight(40);
            deleteButton.setPrefWidth(150);
            deleteButton.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-weight: bold;");
            deleteButton.setOnAction(e -> confirmDeleteStory());
            
            buttonsBox.getChildren().addAll(spacer, deleteButton);
        }
        
        formBox.getChildren().addAll(
            titleBox,
            descBox,
            categoryBox,
            visibilityBox,
            tagsBox,
            coverImageUpload,
            buttonsBox
        );
        
        return formBox;
    }
    
    private VBox createChaptersManagementPanel() {
        VBox panel = new VBox(16);
        panel.setPadding(new Insets(24));
        panel.getStyleClass().add("card");
        panel.setMaxHeight(600); // Fixed max height instead of calc() which JavaFX doesn't support
        
        VBox headerBox = new VBox(16);
        Label chaptersTitle = new Label("Rozdziały");
        chaptersTitle.setFont(Font.font("System", FontWeight.BOLD, 20));
        chaptersTitle.getStyleClass().add("heading-2");
        
        Button addChapterBtn = new Button("+ Dodaj rozdział");
        addChapterBtn.setPrefHeight(40);
        addChapterBtn.setMaxWidth(Double.MAX_VALUE);
        addChapterBtn.getStyleClass().add("btn-primary");
        addChapterBtn.setOnAction(e -> {
            if (existingStory != null) {
                StoryVerseClientApp.showChapterFormView(existingStory.getId());
            }
        });
        
        headerBox.getChildren().addAll(chaptersTitle, addChapterBtn);
        
        chaptersContainer = new VBox(12);
        
        ScrollPane scrollPane = new ScrollPane(chaptersContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scrollPane.setPrefHeight(400);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        panel.getChildren().addAll(headerBox, scrollPane);
        return panel;
    }
    
    private void loadChapters() {
        if (!isEditMode || existingStory == null) return;
        
        new Thread(() -> {
            try {
                chapters = apiService.getChaptersByStory(existingStory.getId());
                Platform.runLater(() -> displayChapters());
            } catch (Exception e) {
                Platform.runLater(() -> {
                    Label errorLabel = new Label("Nie udało się załadować rozdziałów");
                    errorLabel.getStyleClass().add("text-muted");
                    chaptersContainer.getChildren().add(errorLabel);
                });
            }
        }).start();
    }
    
    private void displayChapters() {
        chaptersContainer.getChildren().clear();
        
        if (chapters == null || chapters.isEmpty()) {
            VBox emptyState = new VBox(12);
            emptyState.setAlignment(Pos.CENTER);
            emptyState.setPadding(new Insets(32, 16, 32, 16));
            
            Label icon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "48");
            icon.setFont(Font.font(36));
            
            Label emptyText = new Label("Brak rozdziałów. Dodaj pierwszy rozdział aby rozpocząć pisanie.");
            emptyText.getStyleClass().add("text-muted");
            emptyText.setWrapText(true);
            emptyText.setStyle("-fx-font-size: 12px; -fx-text-alignment: center;");
            
            emptyState.getChildren().addAll(icon, emptyText);
            chaptersContainer.getChildren().add(emptyState);
            return;
        }
        
        for (int i = 0; i < chapters.size(); i++) {
            Chapter chapter = chapters.get(i);
            VBox chapterCard = createChapterCard(chapter, i + 1);
            chaptersContainer.getChildren().add(chapterCard);
        }
    }
    
    private VBox createChapterCard(Chapter chapter, int index) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.getStyleClass().add("card");
        
        HBox titleRow = new HBox(8);
        titleRow.setAlignment(Pos.CENTER_LEFT);
        
        Label chapterTitle = new Label(index + ". " + chapter.getTitle());
        chapterTitle.setFont(Font.font("System", FontWeight.BOLD, 13));
        chapterTitle.setWrapText(true);
        chapterTitle.setMaxWidth(220);
        HBox.setHgrow(chapterTitle, Priority.ALWAYS);
        
        titleRow.getChildren().add(chapterTitle);
        
        Label dateLabel = new Label();
        if (chapter.getCreatedAt() != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
            dateLabel.setText(chapter.getCreatedAt().format(formatter));
        }
        dateLabel.getStyleClass().add("text-muted");
        dateLabel.setStyle("-fx-font-size: 11px;");
        
        HBox buttonsRow = new HBox(8);
        
        Button editBtn = new Button("Edytuj");
        editBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.PENCIL, "14"));
        editBtn.getStyleClass().add("btn-secondary");
        editBtn.setStyle("-fx-font-size: 11px; -fx-padding: 4 12;");
        editBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(editBtn, Priority.ALWAYS);
        editBtn.setOnAction(e -> {
            if (existingStory != null) {
                StoryVerseClientApp.showChapterFormView(existingStory.getId(), chapter);
            }
        });
        
        Button deleteBtn = new Button();
        deleteBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.TRASH, "14"));
        deleteBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-size: 11px; -fx-padding: 4 12;");
        deleteBtn.setOnAction(e -> confirmDeleteChapter(chapter));
        
        buttonsRow.getChildren().addAll(editBtn, deleteBtn);
        
        card.getChildren().addAll(titleRow, dateLabel, buttonsRow);
        return card;
    }
    
    private void confirmDeleteChapter(Chapter chapter) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Usuń rozdział");
        alert.setHeaderText("Czy na pewno chcesz usunąć ten rozdział?");
        alert.setContentText("Tej operacji nie można cofnąć.");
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
                    loadChapters(); // Reload chapters
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Nie udało się usunąć rozdziału: " + e.getMessage()));
            }
        }).start();
    }
    
    private void confirmDeleteStory() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Usuń historię");
        alert.setHeaderText("Czy na pewno chcesz usunąć tę historię?");
        alert.setContentText("Ta operacja jest nieodwracalna.");
        ThemeManager.getInstance().applyThemeToDialog(alert);
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                deleteStory();
            }
        });
    }
    
    private void deleteStory() {
        if (existingStory == null) return;
        
        new Thread(() -> {
            try {
                apiService.deleteStory(existingStory.getId());
                Platform.runLater(() -> {
                    showSuccess("Historia została usunięta");
                    StoryVerseClientApp.showMainView();
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Nie udało się usunąć historii: " + e.getMessage()));
            }
        }).start();
    }

    private void populateForm() {
        if (existingStory != null) {
            titleField.setText(existingStory.getTitle());
            descriptionArea.setText(existingStory.getDescription());
            
            String categoryName = existingStory.getCategory();
            if (categoryName != null) {
                categoryComboBox.setValue(categoryName);
            }
            
            String visibility = existingStory.getVisibility();
            if ("private_".equals(visibility) || "PRIVATE".equalsIgnoreCase(visibility)) {
                visibilityComboBox.setValue("Prywatna");
            } else {
                visibilityComboBox.setValue("Publiczna");
            }
            
            if (existingStory.getTags() != null && !existingStory.getTags().isEmpty()) {
                tagsField.setText(String.join(", ", existingStory.getTags()));
            }
            
            if (existingStory.getCoverImage() != null) {
                coverImageUpload.setImageUrl(existingStory.getCoverImage());
            }
        }
    }

    private void saveStory() {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String category = categoryComboBox.getValue();
        String visibility = visibilityComboBox.getValue();
        
        if (title.isEmpty() || description.isEmpty() || category == null) {
            showError("Wypełnij wszystkie wymagane pola");
            return;
        }
        
        if (description.length() < 10) {
            showError("Opis musi mieć co najmniej 10 znaków");
            return;
        }
        
        Set<String> tags = new HashSet<>();
        String tagsText = tagsField.getText().trim();
        if (!tagsText.isEmpty()) {
            String[] tagArray = tagsText.split(",");
            for (String tag : tagArray) {
                String cleanTag = tag.trim();
                if (!cleanTag.isEmpty()) {
                    tags.add(cleanTag);
                }
            }
        }
        
        String visibilityValue = "Prywatna".equals(visibility) ? "private_" : "public_";
        
        Story story = new Story();
        if (isEditMode && existingStory != null) {
            story.setId(existingStory.getId());
        }
        story.setTitle(title);
        story.setDescription(description);
        story.setCategory(category);
        story.setVisibility(visibilityValue);
        story.setTags(tags);
        
        String coverImageUrl = coverImageUpload.getImageUrl();
        if (coverImageUrl != null && !coverImageUrl.isEmpty()) {
            story.setCoverImage(coverImageUrl);
        }
        
        new Thread(() -> {
            try {
                Story savedStory;
                if (isEditMode && existingStory != null) {
                    savedStory = apiService.updateStory(existingStory.getId(), story);
                    Platform.runLater(() -> {
                        showSuccess("Historia została zaktualizowana");
                        StoryVerseClientApp.showStoryDetailView(savedStory);
                    });
                } else {
                    savedStory = apiService.createStory(story);
                    Platform.runLater(() -> {
                        showSuccess("Historia została utworzona");
                        StoryVerseClientApp.showStoryDetailView(savedStory);
                    });
                }
            } catch (Exception e) {
                Platform.runLater(() -> {
                    String message = e.getMessage();
                    if (message != null && message.contains("message")) {
                        showError("Nie udało się zapisać historii: " + message);
                    } else {
                        showError("Nie udało się zapisać historii");
                    }
                });
            }
        }).start();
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
