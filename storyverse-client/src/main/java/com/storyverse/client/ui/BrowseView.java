package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.Story;
import com.storyverse.client.utils.ImageUtil;
import com.storyverse.client.utils.IconHelper;
import com.storyverse.client.service.ApiService;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BrowseView extends BorderPane {
    
    private static final String[] CATEGORIES = {
        "Fantasy", "Science Fiction", "Romans", "Thriller", "Horror",
        "Przygodowa", "Historyczna", "Młodzieżowa", "Kryminał", "Dramat",
        "Komedia", "Paranormal", "Dystopia", "Fanfiction", "Poezja", "Inne"
    };
    
    private static final String[][] SORT_OPTIONS = {
        {"newest", "Najnowsze"},
        {"updated", "Ostatnio zaktualizowane"},
        {"best_rated", "Najlepiej ocenione"},
        {"popular", "Najpopularniejsze"},
        {"oldest", "Najstarsze"},
        {"title_asc", "Tytuł (A-Z)"},
        {"title_desc", "Tytuł (Z-A)"}
    };
    
    private static final int[] PAGE_SIZE_OPTIONS = {12, 24, 36, 48};
    private static final int DEBOUNCE_DELAY_MS = 500; // 500ms debounce delay
    
    private ApiService apiService;
    private VBox contentArea;
    private TextField searchField;
    private TextField authorFilter;
    private TextField tagFilter;
    private ComboBox<String> categoryCombo;
    private ComboBox<String> sortCombo;
    private ComboBox<Integer> pageSizeCombo;
    private VBox filtersPanel;
    private boolean showFilters = false;
    private int currentPage = 0;
    private int totalPages = 0;
    private int pageSize = 12;
    private String sortBy = "newest";
    private HBox activeFiltersBox;
    private Label pageInfoLabel;
    
    private javafx.animation.Timeline authorFilterDebounce;
    private javafx.animation.Timeline tagFilterDebounce;

    public BrowseView() {
        this.apiService = StoryVerseClientApp.getApiService();
        createView();
        fetchStories();
    }

    private void createView() {
        setPadding(new Insets(20));

        contentArea = new VBox(24);
        contentArea.setPadding(new Insets(20));
        
        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        setCenter(scrollPane);

        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Button backButton = new Button("Powrót");
        backButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT, "14"));
        backButton.getStyleClass().add("btn-secondary");
        backButton.setOnAction(e -> StoryVerseClientApp.showMainView());
        
        Label headerLabel = new Label("Przeglądaj historie");
        headerLabel.getStyleClass().add("heading-1");
        
        headerBox.getChildren().addAll(backButton, headerLabel);
        
        Label subheader = new Label("Odkryj niesamowite opowieści napisane przez naszą społeczność");
        subheader.getStyleClass().add("text-muted");
        subheader.setStyle("-fx-font-size: 16px;");

        HBox searchBox = createSearchBar();

        HBox filtersBar = createFiltersBar();

        filtersPanel = createFiltersPanel();
        filtersPanel.setVisible(false);
        filtersPanel.setManaged(false);

        activeFiltersBox = new HBox(10);
        activeFiltersBox.setVisible(false);
        activeFiltersBox.setManaged(false);

        contentArea.getChildren().addAll(
            headerBox,
            subheader, 
            searchBox, 
            filtersBar, 
            filtersPanel,
            activeFiltersBox
        );
    }

    private HBox createSearchBar() {
        HBox searchBox = new HBox(10);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPrefHeight(50);

        searchField = new TextField();
        searchField.setPromptText("Szukaj po tytule, opisie...");
        searchField.setPrefWidth(600);
        searchField.setPrefHeight(42);
        searchField.getStyleClass().add("input-field");

        Button searchBtn = new Button("Szukaj");
        searchBtn.getStyleClass().add("btn-primary");
        searchBtn.setOnAction(e -> {
            currentPage = 0;
            fetchStories();
        });
        
        searchField.setOnAction(e -> searchBtn.fire());

        searchBox.getChildren().addAll(searchField, searchBtn);
        return searchBox;
    }

    private HBox createFiltersBar() {
        HBox filtersBar = new HBox(15);
        filtersBar.setAlignment(Pos.CENTER_LEFT);
        filtersBar.setPadding(new Insets(10, 0, 10, 0));

        Button filtersBtn = new Button("🎛 Filtry");
        filtersBtn.getStyleClass().add("btn-secondary");
        filtersBtn.setOnAction(e -> toggleFilters());

        Button clearBtn = new Button("✕ Wyczyść filtry");
        clearBtn.getStyleClass().add("btn-outline");
        clearBtn.setOnAction(e -> clearFilters());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label sortLabel = new Label("Sortuj:");
        sortLabel.getStyleClass().add("text-secondary");

        sortCombo = new ComboBox<>();
        for (String[] option : SORT_OPTIONS) {
            sortCombo.getItems().add(option[1]);
        }
        sortCombo.setValue("Najnowsze");
        sortCombo.setPrefHeight(35);
        sortCombo.setOnAction(e -> {
            int selectedIndex = sortCombo.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < SORT_OPTIONS.length) {
                sortBy = SORT_OPTIONS[selectedIndex][0];
                currentPage = 0;
                fetchStories();
            }
        });

        Label pageSizeLabel = new Label("Na stronie:");
        pageSizeLabel.getStyleClass().add("text-secondary");

        pageSizeCombo = new ComboBox<>();
        for (int size : PAGE_SIZE_OPTIONS) {
            pageSizeCombo.getItems().add(size);
        }
        pageSizeCombo.setValue(12);
        pageSizeCombo.setPrefHeight(35);
        pageSizeCombo.setOnAction(e -> {
            pageSize = pageSizeCombo.getValue();
            currentPage = 0;
            fetchStories();
        });

        filtersBar.getChildren().addAll(
            filtersBtn, clearBtn, spacer,
            sortLabel, sortCombo, pageSizeLabel, pageSizeCombo
        );
        return filtersBar;
    }

    private VBox createFiltersPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.getStyleClass().add("card");

        Label title = new Label("Zaawansowane filtry");
        title.setFont(Font.font("System", FontWeight.BOLD, 16));
        title.getStyleClass().add("text-primary");

        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(15);

        Label categoryLabel = new Label("Kategoria:");
        categoryLabel.getStyleClass().add("text-secondary");
        
        categoryCombo = new ComboBox<>();
        categoryCombo.getItems().add("Wszystkie kategorie");
        categoryCombo.getItems().addAll(CATEGORIES);
        categoryCombo.setValue("Wszystkie kategorie");
        categoryCombo.setPrefWidth(250);
        categoryCombo.setOnAction(e -> {
            currentPage = 0;
            updateActiveFilters();
            fetchStories();
        });

        Label authorLabel = new Label("Autor:");
        authorLabel.getStyleClass().add("text-secondary");
        
        authorFilter = new TextField();
        authorFilter.setPromptText("Nazwa użytkownika autora");
        authorFilter.setPrefWidth(250);
        authorFilter.textProperty().addListener((obs, old, newVal) -> {
            currentPage = 0;
            if (authorFilterDebounce != null) {
                authorFilterDebounce.stop();
            }
            authorFilterDebounce = new javafx.animation.Timeline(new javafx.animation.KeyFrame(
                javafx.util.Duration.millis(DEBOUNCE_DELAY_MS),
                event -> {
                    updateActiveFilters();
                    fetchStories();
                }
            ));
            authorFilterDebounce.play();
        });

        Label tagLabel = new Label("Tag:");
        tagLabel.getStyleClass().add("text-secondary");
        
        tagFilter = new TextField();
        tagFilter.setPromptText("Nazwa tagu");
        tagFilter.setPrefWidth(250);
        tagFilter.textProperty().addListener((obs, old, newVal) -> {
            currentPage = 0;
            if (tagFilterDebounce != null) {
                tagFilterDebounce.stop();
            }
            tagFilterDebounce = new javafx.animation.Timeline(new javafx.animation.KeyFrame(
                javafx.util.Duration.millis(DEBOUNCE_DELAY_MS),
                event -> {
                    updateActiveFilters();
                    fetchStories();
                }
            ));
            tagFilterDebounce.play();
        });

        grid.add(categoryLabel, 0, 0);
        grid.add(categoryCombo, 0, 1);
        grid.add(authorLabel, 1, 0);
        grid.add(authorFilter, 1, 1);
        grid.add(tagLabel, 2, 0);
        grid.add(tagFilter, 2, 1);

        Button applyBtn = new Button("Zastosuj filtry");
        applyBtn.getStyleClass().add("btn-primary");
        applyBtn.setOnAction(e -> {
            currentPage = 0;
            fetchStories();
        });

        panel.getChildren().addAll(title, grid, applyBtn);
        return panel;
    }

    private void toggleFilters() {
        showFilters = !showFilters;
        filtersPanel.setVisible(showFilters);
        filtersPanel.setManaged(showFilters);
    }

    private void clearFilters() {
        searchField.clear();
        categoryCombo.setValue("Wszystkie kategorie");
        authorFilter.clear();
        tagFilter.clear();
        sortBy = "newest";
        sortCombo.setValue("Najnowsze");
        currentPage = 0;
        updateActiveFilters();
        fetchStories();
    }

    private void updateActiveFilters() {
        activeFiltersBox.getChildren().clear();
        
        boolean hasFilters = false;
        
        if (!searchField.getText().trim().isEmpty()) {
            hasFilters = true;
            activeFiltersBox.getChildren().add(createFilterBadge("Szukaj: \"" + searchField.getText() + "\"", () -> {
                searchField.clear();
                fetchStories();
            }));
        }
        
        if (!categoryCombo.getValue().equals("Wszystkie kategorie")) {
            hasFilters = true;
            activeFiltersBox.getChildren().add(createFilterBadge("Kategoria: " + categoryCombo.getValue(), () -> {
                categoryCombo.setValue("Wszystkie kategorie");
                fetchStories();
            }));
        }
        
        if (!authorFilter.getText().trim().isEmpty()) {
            hasFilters = true;
            activeFiltersBox.getChildren().add(createFilterBadge("Autor: " + authorFilter.getText(), () -> {
                authorFilter.clear();
                fetchStories();
            }));
        }
        
        if (!tagFilter.getText().trim().isEmpty()) {
            hasFilters = true;
            activeFiltersBox.getChildren().add(createFilterBadge("Tag: " + tagFilter.getText(), () -> {
                tagFilter.clear();
                fetchStories();
            }));
        }
        
        activeFiltersBox.setVisible(hasFilters);
        activeFiltersBox.setManaged(hasFilters);
    }

    private HBox createFilterBadge(String text, Runnable onRemove) {
        HBox badge = new HBox(5);
        badge.setAlignment(Pos.CENTER);
        badge.setPadding(new Insets(5, 10, 5, 10));
        badge.getStyleClass().add("badge");
        
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 12px;");
        
        Button removeBtn = new Button("✕");
        removeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #4338ca; -fx-cursor: hand; -fx-font-size: 10px;");
        removeBtn.setOnAction(e -> onRemove.run());
        
        badge.getChildren().addAll(label, removeBtn);
        return badge;
    }

    private void fetchStories() {
        contentArea.getChildren().removeIf(node -> 
            node instanceof GridPane || node instanceof VBox && ((VBox)node).getChildren().stream().anyMatch(child -> child instanceof Label && ((Label)child).getText().contains("Strona"))
        );

        ProgressIndicator loadingIndicator = new ProgressIndicator();
        loadingIndicator.setMaxSize(40, 40);
        VBox loadingBox = new VBox(loadingIndicator);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(60));
        contentArea.getChildren().add(loadingBox);

        new Thread(() -> {
            try {
                List<Story> stories;
                
                boolean isAdmin = apiService.getCurrentUser() != null && 
                                  apiService.getCurrentUser().getRole() != null &&
                                  apiService.getCurrentUser().getRole().equalsIgnoreCase("admin");
                
                if (isAdmin) {
                    String keyword = searchField.getText().trim();
                    stories = apiService.getAllStoriesAdmin(keyword.isEmpty() ? null : keyword);
                    stories = filterStoriesForAdmin(stories);
                } else {
                    String keyword = searchField.getText().trim();
                    if (keyword.isEmpty()) keyword = null;
                    
                    String category = categoryCombo.getValue();
                    if (category != null && category.equals("Wszystkie kategorie")) {
                        category = null;
                    }
                    
                    String tag = tagFilter.getText().trim();
                    if (tag.isEmpty()) tag = null;
                    
                    String author = authorFilter.getText().trim();
                    if (author.isEmpty()) author = null;
                    
                    stories = apiService.searchStoriesWithFilters(
                        keyword, category, tag, author, currentPage, pageSize, sortBy
                    );
                }
                
                final List<Story> finalStories = stories;
                
                totalPages = finalStories.size() == pageSize ? currentPage + 2 : currentPage + 1;

                Platform.runLater(() -> {
                    contentArea.getChildren().remove(loadingBox);
                    updateActiveFilters();
                    
                    if (finalStories.isEmpty()) {
                        VBox emptyBox = new VBox(20);
                        emptyBox.setAlignment(Pos.CENTER);
                        emptyBox.setPadding(new Insets(60));
                        emptyBox.getStyleClass().add("card");
                        
                        Label emptyIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "48");
                        emptyIcon.setStyle("-fx-font-size: 48px;");
                        
                        Label emptyLabel = new Label("Nie znaleziono historii");
                        emptyLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
                        
                        emptyBox.getChildren().addAll(emptyIcon, emptyLabel);
                        contentArea.getChildren().add(emptyBox);
                    } else {
                        GridPane storiesGrid = new GridPane();
                        storiesGrid.setHgap(16);
                        storiesGrid.setVgap(16);
                        
                        int col = 0;
                        int row = 0;
                        int columns = 4; // 4 columns for browse view, 5 on fullscreen
                        
                        for (Story story : finalStories) {
                            VBox storyCard = createStoryCard(story);
                            storiesGrid.add(storyCard, col, row);
                            
                            col++;
                            if (col >= columns) {
                                col = 0;
                                row++;
                            }
                        }
                        
                        contentArea.getChildren().add(storiesGrid);
                        
                        if (totalPages > 1) {
                            contentArea.getChildren().add(createPaginationControls());
                        }
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    contentArea.getChildren().remove(loadingBox);
                    
                    VBox errorBox = new VBox(16);
                    errorBox.setAlignment(Pos.CENTER);
                    errorBox.setPadding(new Insets(40));
                    errorBox.getStyleClass().add("error-card");
                    
                    Label errorLabel = new Label("Błąd ładowania historii");
                    errorLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
                    errorLabel.setStyle("-fx-text-fill: #991b1b;");
                    
                    Label errorDetail = new Label(e.getMessage());
                    errorDetail.getStyleClass().add("text-muted");
                    errorDetail.setWrapText(true);
                    
                    errorBox.getChildren().addAll(errorLabel, errorDetail);
                    contentArea.getChildren().add(errorBox);
                });
            }
        }).start();
    }

    private VBox createStoryCard(Story story) {
        VBox card = new VBox(0); // No spacing between cover and content
        card.getStyleClass().add("card");
        card.setPrefWidth(190);
        card.setMaxWidth(190);
        card.setCursor(javafx.scene.Cursor.HAND);
        card.setOnMouseClicked(e -> StoryVerseClientApp.showStoryDetailView(story));

        StackPane coverSection = new StackPane();
        coverSection.setPrefHeight(253); // 190 * 16/9 for 9:16 aspect ratio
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
                Label coverIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "48");
                coverIcon.setStyle("-fx-font-size: 48px; -fx-text-fill: white;");
                coverSection.getChildren().add(coverIcon);
            }
        } else {
            Label coverIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "48");
            coverIcon.setStyle("-fx-font-size: 48px; -fx-text-fill: white;");
            coverSection.getChildren().add(coverIcon);
        }

        VBox content = new VBox(8);
        content.setPadding(new Insets(16));

        Label titleLabel = new Label(story.getTitle() != null ? story.getTitle() : "Bez tytułu");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        titleLabel.getStyleClass().add("text-primary");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(158);
        titleLabel.setMaxHeight(40);

        String authorDisplay = story.getAuthorDisplayName();
        if (authorDisplay == null || authorDisplay.isEmpty()) {
            authorDisplay = story.getAuthorUsername() != null ? story.getAuthorUsername() : 
                           (story.getAuthorName() != null ? story.getAuthorName() : "Nieznany");
        }
        Label authorLabel = new Label("by " + authorDisplay);
        authorLabel.getStyleClass().add("text-muted");
        authorLabel.setStyle("-fx-font-size: 12px;");
        
        Label privateLabel = null;
        if ("private_".equalsIgnoreCase(story.getVisibility())) {
            privateLabel = new Label("Prywatna");
            privateLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: #ef4444; -fx-font-weight: bold; -fx-padding: 2 6; -fx-background-color: #fee2e2; -fx-background-radius: 4;");
        }


        HBox statsBox = new HBox(12);
        statsBox.setAlignment(Pos.CENTER_LEFT);
        
        int chapterCount = (story.getChapterIds() != null) ? story.getChapterIds().size() : 0;
        Label chaptersLabel = IconHelper.createLabel(FontAwesomeIcon.FILE_TEXT_ALT, " " + chapterCount, "12");
        chaptersLabel.getStyleClass().add("text-muted");
        chaptersLabel.setStyle("-fx-font-size: 11px;");
        
        Label ratingLabel = IconHelper.createLabel(FontAwesomeIcon.STAR, " " + String.format("%.1f", story.getAverageRating()), "12");
        ratingLabel.getStyleClass().add("text-muted");
        ratingLabel.setStyle("-fx-font-size: 11px;");
        
        statsBox.getChildren().addAll(chaptersLabel, ratingLabel);
        
        if (story.getViews() != null && story.getViews() > 0) {
            Label viewsLabel = IconHelper.createLabel(FontAwesomeIcon.EYE, " " + story.getViews(), "12");
            viewsLabel.getStyleClass().add("text-muted");
            viewsLabel.setStyle("-fx-font-size: 11px;");
            statsBox.getChildren().add(viewsLabel);
        }

        content.getChildren().addAll(titleLabel, authorLabel);
        if (privateLabel != null) {
            content.getChildren().add(privateLabel);
        }
        content.getChildren().add(statsBox);
        card.getChildren().addAll(coverSection, content);
        
        return card;
    }
    
    private List<Story> filterStoriesForAdmin(List<Story> stories) {
        String category = categoryCombo.getValue();
        if (category != null && !category.equals("Wszystkie kategorie")) {
            final String filterCategory = category;
            stories = stories.stream()
                .filter(s -> filterCategory.equals(s.getCategory()))
                .collect(java.util.stream.Collectors.toList());
        }
        
        String tag = tagFilter.getText().trim();
        if (!tag.isEmpty()) {
            final String filterTag = tag.toLowerCase();
            stories = stories.stream()
                .filter(s -> s.getTags() != null && s.getTags().stream()
                    .anyMatch(t -> t.toLowerCase().contains(filterTag)))
                .collect(java.util.stream.Collectors.toList());
        }
        
        String author = authorFilter.getText().trim();
        if (!author.isEmpty()) {
            final String filterAuthor = author.toLowerCase();
            stories = stories.stream()
                .filter(s -> (s.getAuthorName() != null && s.getAuthorName().toLowerCase().contains(filterAuthor)) ||
                            (s.getAuthorUsername() != null && s.getAuthorUsername().toLowerCase().contains(filterAuthor)) ||
                            (s.getAuthorDisplayName() != null && s.getAuthorDisplayName().toLowerCase().contains(filterAuthor)))
                .collect(java.util.stream.Collectors.toList());
        }
        
        return stories;
    }

    private VBox createPaginationControls() {
        VBox paginationBox = new VBox(10);
        paginationBox.setAlignment(Pos.CENTER);
        paginationBox.setPadding(new Insets(20, 0, 0, 0));

        HBox controlsBox = new HBox(10);
        controlsBox.setAlignment(Pos.CENTER);

        Button prevBtn = new Button("Poprzednia");
        prevBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT, "14"));
        prevBtn.getStyleClass().add("btn-secondary");
        prevBtn.setDisable(currentPage == 0);
        prevBtn.setOnAction(e -> {
            if (currentPage > 0) {
                currentPage--;
                fetchStories();
            }
        });

        pageInfoLabel = new Label("Strona " + (currentPage + 1) + " z " + totalPages);
        pageInfoLabel.getStyleClass().add("text-secondary");
        pageInfoLabel.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");

        Button nextBtn = new Button("Następna");
        nextBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_RIGHT, "14"));
        nextBtn.getStyleClass().add("btn-secondary");
        nextBtn.setDisable(currentPage >= totalPages - 1);
        nextBtn.setOnAction(e -> {
            if (currentPage < totalPages - 1) {
                currentPage++;
                fetchStories();
            }
        });

        controlsBox.getChildren().addAll(prevBtn, pageInfoLabel, nextBtn);
        paginationBox.getChildren().add(controlsBox);

        return paginationBox;
    }
}
