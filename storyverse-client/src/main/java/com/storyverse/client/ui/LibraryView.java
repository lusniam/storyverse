package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.LibraryItem;
import com.storyverse.client.model.Story;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.ThemeManager;
import com.storyverse.client.utils.IconHelper;
import com.storyverse.client.utils.ImageUtil;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.List;

public class LibraryView extends VBox {
    private ApiService apiService;
    private List<LibraryItem> libraryItems;
    
    private TabPane tabPane;
    private ListView<LibraryItem> toReadListView;
    private ListView<LibraryItem> readingListView;
    private ListView<LibraryItem> completedListView;

    public LibraryView() {
        this.apiService = StoryVerseClientApp.getApiService();
        
        setPadding(new Insets(30));
        setSpacing(20);
        getStyleClass().add("background");
        
        createHeader();
        createTabs();
        
        loadLibrary();
    }

    private void createHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 10, 0));
        
        Button backButton = new Button("Powrót");
        backButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT, "14"));
        backButton.getStyleClass().add("btn-secondary");
        backButton.setOnAction(e -> StoryVerseClientApp.showMainView());
        
        Label titleLabel = IconHelper.createLabel(FontAwesomeIcon.BOOK, " Moja Biblioteka", "24");
        titleLabel.getStyleClass().add("heading-1");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button refreshButton = new Button("Odśwież");
        refreshButton.getStyleClass().add("btn-outline");
        refreshButton.setOnAction(e -> loadLibrary());
        
        header.getChildren().addAll(backButton, titleLabel, spacer, refreshButton);
        getChildren().add(header);
    }

    private void createTabs() {
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-font-size: 14px;");
        
        Tab readingTab = new Tab("Czytam");
        readingTab.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BOOK, "14"));
        FlowPane readingGrid = new FlowPane();
        readingGrid.setHgap(16);
        readingGrid.setVgap(16);
        readingGrid.setPadding(new Insets(20));
        readingGrid.setPrefWrapLength(1000);
        readingGrid.setId("readingGrid");
        
        VBox readingPlaceholder = new VBox(15);
        readingPlaceholder.setAlignment(Pos.CENTER);
        readingPlaceholder.setPadding(new Insets(50));
        Label readingIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "48");
        readingIcon.setStyle("-fx-font-size: 48px;");
        Label readingText = new Label("Nie czytasz żadnych opowiadań");
        readingText.getStyleClass().add("text-muted");
        readingText.setStyle("-fx-font-size: 16px;");
        readingPlaceholder.getChildren().addAll(readingIcon, readingText);
        readingPlaceholder.setId("readingPlaceholder");
        
        ScrollPane readingScroll = new ScrollPane(readingGrid);
        readingScroll.setFitToWidth(true);
        readingScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        readingTab.setContent(readingScroll);

        Tab toReadTab = new Tab("Do przeczytania");
        toReadTab.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BOOKMARK, "14"));
        FlowPane toReadGrid = new FlowPane();
        toReadGrid.setHgap(16);
        toReadGrid.setVgap(16);
        toReadGrid.setPadding(new Insets(20));
        toReadGrid.setPrefWrapLength(1000);
        toReadGrid.setId("toReadGrid");
        
        VBox toReadPlaceholder = new VBox(15);
        toReadPlaceholder.setAlignment(Pos.CENTER);
        toReadPlaceholder.setPadding(new Insets(50));
        Label toReadIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOKMARK, "48");
        toReadIcon.setStyle("-fx-font-size: 48px;");
        Label toReadText = new Label("Brak opowiadań do przeczytania");
        toReadText.getStyleClass().add("text-muted");
        toReadText.setStyle("-fx-font-size: 16px;");
        toReadPlaceholder.getChildren().addAll(toReadIcon, toReadText);
        toReadPlaceholder.setId("toReadPlaceholder");
        
        ScrollPane toReadScroll = new ScrollPane(toReadGrid);
        toReadScroll.setFitToWidth(true);
        toReadScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        toReadTab.setContent(toReadScroll);
        
        Tab completedTab = new Tab("Przeczytane");
        FlowPane completedGrid = new FlowPane();
        completedGrid.setHgap(16);
        completedGrid.setVgap(16);
        completedGrid.setPadding(new Insets(20));
        completedGrid.setPrefWrapLength(1000);
        completedGrid.setId("completedGrid");
        
        VBox completedPlaceholder = new VBox(15);
        completedPlaceholder.setAlignment(Pos.CENTER);
        completedPlaceholder.setPadding(new Insets(50));
        Label completedIcon = new Label("");
        completedIcon.setStyle("-fx-font-size: 48px;");
        Label completedText = new Label("Nie ukończyłeś jeszcze żadnych opowiadań");
        completedText.getStyleClass().add("text-muted");
        completedText.setStyle("-fx-font-size: 16px;");
        completedPlaceholder.getChildren().addAll(completedIcon, completedText);
        completedPlaceholder.setId("completedPlaceholder");
        
        ScrollPane completedScroll = new ScrollPane(completedGrid);
        completedScroll.setFitToWidth(true);
        completedScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        completedTab.setContent(completedScroll);
        
        tabPane.getTabs().addAll(toReadTab, readingTab, completedTab);
        VBox.setVgrow(tabPane, Priority.ALWAYS);
        
        getChildren().add(tabPane);
    }

    private void loadLibrary() {
        new Thread(() -> {
            try {
                libraryItems = apiService.getMyLibrary();
                
                if (libraryItems == null) {
                    libraryItems = new ArrayList<>();
                }
                
                Platform.runLater(() -> {
                    FlowPane toReadGrid = (FlowPane) tabPane.lookup("#toReadGrid");
                    FlowPane readingGrid = (FlowPane) tabPane.lookup("#readingGrid");
                    FlowPane completedGrid = (FlowPane) tabPane.lookup("#completedGrid");
                    
                    toReadGrid.getChildren().clear();
                    readingGrid.getChildren().clear();
                    completedGrid.getChildren().clear();
                    
                    for (LibraryItem item : libraryItems) {
                        String status = item.getStatus() != null ? item.getStatus().toUpperCase() : "";
                        VBox card = createLibraryCard(item);
                        
                        switch (status) {
                            case "TO_READ":
                                toReadGrid.getChildren().add(card);
                                break;
                            case "READING":
                                readingGrid.getChildren().add(card);
                                break;
                            case "COMPLETED":
                                completedGrid.getChildren().add(card);
                                break;
                        }
                    }
                    
                    if (toReadGrid.getChildren().isEmpty()) {
                        Node placeholder = tabPane.lookup("#toReadPlaceholder");
                        if (placeholder != null) {
                            toReadGrid.getChildren().add(placeholder);
                        }
                    }
                    if (readingGrid.getChildren().isEmpty()) {
                        Node placeholder = tabPane.lookup("#readingPlaceholder");
                        if (placeholder != null) {
                            readingGrid.getChildren().add(placeholder);
                        }
                    }
                    if (completedGrid.getChildren().isEmpty()) {
                        Node placeholder = tabPane.lookup("#completedPlaceholder");
                        if (placeholder != null) {
                            completedGrid.getChildren().add(placeholder);
                        }
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd ładowania biblioteki: " + e.getMessage()));
            }
        }).start();
    }

    private void moveToCategory(LibraryItem item, String newCategory) {
        new Thread(() -> {
            try {
                String storyId = item.getStory() != null ? item.getStory().getId() : null;
                if (storyId != null) {
                    apiService.updateLibraryItem(storyId, newCategory);
                    Platform.runLater(() -> {
                        showSuccess("Przeniesiono do kategorii: " + getCategoryDisplayName(newCategory));
                        loadLibrary();
                    });
                }
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
            }
        }).start();
    }

    private void removeFromLibrary(LibraryItem item) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Potwierdzenie");
        confirmation.setHeaderText("Usunąć z biblioteki?");
        confirmation.setContentText("Czy na pewno chcesz usunąć to opowiadanie z biblioteki?");
        ThemeManager.getInstance().applyThemeToDialog(confirmation);
        
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                new Thread(() -> {
                    try {
                        String storyId = item.getStory() != null ? item.getStory().getId() : null;
                        if (storyId != null) {
                            apiService.removeFromLibrary(storyId);
                            Platform.runLater(() -> {
                                showSuccess("Usunięto z biblioteki");
                                loadLibrary();
                            });
                        }
                    } catch (Exception e) {
                        Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
                    }
                }).start();
            }
        });
    }

    private String getCategoryDisplayName(String category) {
        return switch (category) {
            case "TO_READ" -> "Do przeczytania";
            case "READING" -> "Czytam";
            case "COMPLETED" -> "Przeczytane";
            default -> category;
        };
    }

    private VBox createLibraryCard(LibraryItem item) {
        Story story = item.getStory();
        if (story == null) return new VBox();
        
        VBox card = new VBox(0);
        card.getStyleClass().add("card");
        card.setPrefWidth(190);
        card.setMaxWidth(190);
        card.setCursor(javafx.scene.Cursor.HAND);

        StackPane coverSection = new StackPane();
        coverSection.setPrefHeight(253);
        coverSection.setMaxHeight(253);
        coverSection.setMinHeight(253);
        coverSection.setPrefWidth(190);
        coverSection.setMaxWidth(190);
        coverSection.setStyle("-fx-background-color: linear-gradient(to bottom right, #7c3aed, #5b21b6); -fx-background-radius: 8 8 0 0;");
        
        if (ImageUtil.isValidImageUrl(story.getCoverImage())) {
            try {
                String fullUrl = ImageUtil.getFullImageUrl(story.getCoverImage());
                Image coverImg = ImageUtil.loadImage(fullUrl, 190, 253, false, true);
                ImageView coverView = new ImageView(coverImg);
                coverView.setFitWidth(190);
                coverView.setFitHeight(253);
                coverView.setPreserveRatio(false);
                coverView.setSmooth(true);
                StackPane.setAlignment(coverView, Pos.CENTER);
                coverSection.getChildren().add(coverView);
            } catch (Exception e) {
                Label coverIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "36");
                coverIcon.setStyle("-fx-font-size: 36px; -fx-text-fill: white;");
                coverSection.getChildren().add(coverIcon);
            }
        } else {
            Label coverIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "36");
            coverIcon.setStyle("-fx-font-size: 36px; -fx-text-fill: white;");
            coverSection.getChildren().add(coverIcon);
        }

        VBox content = new VBox(8);
        content.setPadding(new Insets(12));

        Label titleLabel = new Label(story.getTitle() != null ? story.getTitle() : "Bez tytułu");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        titleLabel.getStyleClass().add("text-primary");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(166);
        titleLabel.setMaxHeight(40);

        String authorDisplay = story.getAuthorDisplayName();
        if (authorDisplay == null || authorDisplay.isEmpty()) {
            authorDisplay = story.getAuthorUsername() != null ? story.getAuthorUsername() : 
                           (story.getAuthorName() != null ? story.getAuthorName() : "Nieznany");
        }
        Label authorLabel = new Label("by " + authorDisplay);
        authorLabel.getStyleClass().add("text-muted");
        authorLabel.setStyle("-fx-font-size: 11px;");

        HBox buttonsBox = new HBox(6);
        buttonsBox.setAlignment(Pos.CENTER_LEFT);
        
        Button openButton = new Button();
        openButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BOOK, "14"));
        openButton.getStyleClass().add("btn-primary");
        openButton.setStyle("-fx-font-size: 11px; -fx-padding: 4 8;");
        openButton.setOnAction(e -> StoryVerseClientApp.showStoryDetailView(story));
        
        MenuButton moveButton = new MenuButton("Przenieś");
        moveButton.getStyleClass().add("btn-secondary");
        moveButton.setStyle("-fx-font-size: 11px; -fx-padding: 4 8;");
        
        MenuItem toReadItem = new MenuItem("Do przeczytania");
        toReadItem.setOnAction(e -> moveToCategory(item, "TO_READ"));
        
        MenuItem readingItem = new MenuItem("Czytam");
        readingItem.setOnAction(e -> moveToCategory(item, "READING"));
        
        MenuItem completedItem = new MenuItem("Przeczytane");
        completedItem.setOnAction(e -> moveToCategory(item, "COMPLETED"));
        
        moveButton.getItems().addAll(toReadItem, readingItem, completedItem);
        
        Button removeButton = new Button();
        removeButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.TRASH, "14"));
        removeButton.getStyleClass().add("btn-danger");
        removeButton.setStyle("-fx-font-size: 11px; -fx-padding: 4 8;");
        removeButton.setOnAction(e -> removeFromLibrary(item));
        
        buttonsBox.getChildren().addAll(openButton, moveButton, removeButton);

        content.getChildren().addAll(titleLabel, authorLabel, buttonsBox);
        card.getChildren().addAll(coverSection, content);
        
        return card;
    }

    private class LibraryItemCell extends ListCell<LibraryItem> {
        @Override
        protected void updateItem(LibraryItem item, boolean empty) {
            super.updateItem(item, empty);
            setStyle("-fx-background-color: transparent;");
            
            if (empty || item == null || item.getStory() == null) {
                setText(null);
                setGraphic(null);
            } else {
                Story story = item.getStory();
                
                HBox card = new HBox(16);
                card.setPadding(new Insets(16));
                card.getStyleClass().add("card");
                card.setStyle("-fx-cursor: hand; -fx-border-color: #e2e8f0;");
                
                card.setOnMouseEntered(e -> card.setStyle("-fx-cursor: hand; -fx-border-color: #7c3aed;"));
                card.setOnMouseExited(e -> card.setStyle("-fx-cursor: hand; -fx-border-color: #e2e8f0;"));
                
                StackPane coverSection = new StackPane();
                coverSection.setPrefWidth(140);
                coverSection.setPrefHeight(186); // 140 * 16/9 for 9:16 aspect ratio
                coverSection.setMinWidth(140);
                coverSection.setMinHeight(186);
                coverSection.setMaxWidth(140);
                coverSection.setMaxHeight(186);
                coverSection.setStyle("-fx-background-color: linear-gradient(to bottom right, #7c3aed, #5b21b6); -fx-background-radius: 8;");
                
                if (ImageUtil.isValidImageUrl(story.getCoverImage())) {
                    try {
                        String fullUrl = ImageUtil.getFullImageUrl(story.getCoverImage());
                        Image coverImg = ImageUtil.loadImage(fullUrl, 140, 186, false, true);
                        ImageView coverView = new ImageView(coverImg);
                        coverView.setFitWidth(140);
                        coverView.setFitHeight(186);
                        coverView.setPreserveRatio(false);
                        coverView.setSmooth(true);
                        StackPane.setAlignment(coverView, Pos.CENTER);
                        coverSection.getChildren().add(coverView);
                    } catch (Exception e) {
                        Label coverIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "32");
                        coverIcon.setStyle("-fx-font-size: 32px; -fx-text-fill: white;");
                        coverSection.getChildren().add(coverIcon);
                    }
                } else {
                    Label coverIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "32");
                    coverIcon.setStyle("-fx-font-size: 32px; -fx-text-fill: white;");
                    coverSection.getChildren().add(coverIcon);
                }
                
                VBox content = new VBox(10);
                HBox.setHgrow(content, Priority.ALWAYS);
                
                Label titleLabel = new Label(story.getTitle());
                titleLabel.getStyleClass().add("heading-2");
                titleLabel.setWrapText(true);
                
                String authorDisplay = story.getAuthorDisplayName();
                if (authorDisplay == null || authorDisplay.isEmpty()) {
                    authorDisplay = story.getAuthorUsername();
                }
                if (authorDisplay != null && !authorDisplay.isEmpty()) {
                    Label authorLabel = IconHelper.createLabel(FontAwesomeIcon.PENCIL, " " + authorDisplay, "12");
                    authorLabel.getStyleClass().add("text-muted");
                    authorLabel.setStyle("-fx-font-size: 14px;");
                    content.getChildren().add(authorLabel);
                }
                
                if (item.getCreatedAt() != null) {
                    HBox dateBox = new HBox(10);
                    dateBox.setAlignment(Pos.CENTER_LEFT);
                    
                    Label dateLabel = new Label("📅 Dodano: " + item.getCreatedAt().toLocalDate().toString());
                    dateLabel.getStyleClass().add("badge");
                    dateLabel.setStyle("-fx-background-color: #dbeafe; -fx-text-fill: #1e40af; -fx-font-size: 12px;");
                    dateBox.getChildren().add(dateLabel);
                    content.getChildren().add(dateBox);
                }
                
                HBox buttonsBox = new HBox(10);
                buttonsBox.setAlignment(Pos.CENTER_LEFT);
                
                Button openButton = new Button("Otwórz");
                openButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BOOK, "14"));
                openButton.getStyleClass().add("btn-primary");
                openButton.setOnAction(e -> {
                    StoryVerseClientApp.showStoryDetailView(story);
                });
                
                MenuButton moveButton = new MenuButton("Przenieś do...");
                moveButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.FOLDER, "14"));
                moveButton.getStyleClass().add("btn-secondary");
                
                MenuItem toReadItem = new MenuItem("Do przeczytania");
                toReadItem.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BOOKMARK, "12"));
                toReadItem.setOnAction(e -> moveToCategory(item, "TO_READ"));
                
                MenuItem readingItem = new MenuItem("Czytam");
                readingItem.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BOOK, "12"));
                readingItem.setOnAction(e -> moveToCategory(item, "READING"));
                
                MenuItem completedItem = new MenuItem("Przeczytane");
                completedItem.setGraphic(IconHelper.createIcon(FontAwesomeIcon.CHECK, "12"));
                completedItem.setOnAction(e -> moveToCategory(item, "COMPLETED"));
                
                moveButton.getItems().addAll(toReadItem, readingItem, completedItem);
                
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                
                Button removeButton = new Button("Usuń");
                removeButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.TRASH, "14"));
                removeButton.getStyleClass().add("btn-ghost");
                removeButton.setStyle("-fx-text-fill: #dc3545;");
                removeButton.setOnAction(e -> removeFromLibrary(item));
                
                buttonsBox.getChildren().addAll(openButton, moveButton, spacer, removeButton);
                
                content.getChildren().addAll(titleLabel, buttonsBox);
                card.getChildren().addAll(coverSection, content);
                setGraphic(card);
            }
        }
    }

    private void loadAndShowStory(String storyId) {
        new Thread(() -> {
            try {
                Story story = apiService.getStory(storyId);
                Platform.runLater(() -> StoryVerseClientApp.showStoryDetailView(story));
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd ładowania opowiadania: " + e.getMessage()));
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
