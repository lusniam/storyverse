package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.Story;
import com.storyverse.client.model.User;
import com.storyverse.client.utils.ImageUtil;
import com.storyverse.client.utils.CredentialsManager;
import com.storyverse.client.utils.IconHelper;
import com.storyverse.client.utils.ThemeManager;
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

import java.util.List;

public class MainView {

    private static final String[][] SORT_OPTIONS = {
        {"newest", "Najnowsze"},
        {"popular", "Najpopularniejsze"},
        {"best_rated", "Najwyżej oceniane"}
    };

    private BorderPane view;
    private ApiService apiService;
    private VBox contentArea;
    private String activeView = "home";
    private Button activeButton;
    private String currentSortBy = "newest";

    public MainView() {
        this.apiService = StoryVerseClientApp.getApiService();
        createView();
        loadPublicStories();
    }

    private void createView() {
        view = new BorderPane();

        HBox navbar = createNavbar();
        view.setTop(navbar);

        VBox sidebar = createSidebar();
        view.setLeft(sidebar);

        contentArea = new VBox(24);
        contentArea.setPadding(new Insets(32));
        
        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        view.setCenter(scrollPane);
    }

    private HBox createNavbar() {
        HBox navbar = new HBox(20);
        navbar.setPadding(new Insets(16, 28, 16, 28));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.getStyleClass().add("navbar");
        navbar.setMinHeight(70);

        Label titleLabel = new Label("StoryVerse");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 26));
        titleLabel.setStyle("-fx-text-fill: #7c3aed;");
        titleLabel.setCursor(javafx.scene.Cursor.HAND);
        titleLabel.setOnMouseClicked(e -> loadPublicStories());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button notificationBtn = new Button();
        notificationBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BELL_ALT));
        notificationBtn.getStyleClass().add("btn-ghost");
        notificationBtn.setStyle("-fx-font-size: 18px; -fx-padding: 8 12 8 12;");
        notificationBtn.setTooltip(new Tooltip("Powiadomienia"));
        notificationBtn.setOnAction(e -> StoryVerseClientApp.showNotificationsView());

        new Thread(() -> {
            try {
                long unreadCount = apiService.getUnreadNotificationsCount();
                if (unreadCount > 0) {
                    Platform.runLater(() -> {
                        notificationBtn.setText(String.valueOf(unreadCount));
                        notificationBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BELL_ALT));
                    });
                }
            } catch (Exception ignored) {}
        }).start();

        User currentUser = apiService.getCurrentUser();
        MenuButton userMenu = new MenuButton(currentUser.getDisplayName());
        userMenu.setStyle("-fx-font-size: 14px; -fx-font-weight: 600;");
        userMenu.getStyleClass().add("btn-ghost");
        
        MenuItem profileItem = new MenuItem("Mój profil");
        profileItem.setGraphic(IconHelper.createIcon(FontAwesomeIcon.USER));
        profileItem.setOnAction(e -> StoryVerseClientApp.showProfileView());
        
        MenuItem settingsItem = new MenuItem("Ustawienia");
        settingsItem.setGraphic(IconHelper.createIcon(FontAwesomeIcon.COG));
        settingsItem.setOnAction(e -> StoryVerseClientApp.showSettingsView());
        
        MenuItem logoutItem = new MenuItem("Wyloguj");
        logoutItem.setGraphic(IconHelper.createIcon(FontAwesomeIcon.SIGN_OUT));
        logoutItem.setOnAction(e -> {
            CredentialsManager.clearCredentials();
            apiService.setAuthToken(null);
            apiService.setCurrentUser(null);
            StoryVerseClientApp.showLoginView();
        });
        
        userMenu.getItems().addAll(profileItem, settingsItem, new SeparatorMenuItem(), logoutItem);

        navbar.getChildren().addAll(titleLabel, spacer, notificationBtn, userMenu);
        return navbar;
    }

    private VBox createSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.setPadding(new Insets(24, 16, 24, 16));
        sidebar.setPrefWidth(240);
        sidebar.getStyleClass().add("sidebar");

        Button homeButton = createSidebarButton(FontAwesomeIcon.HOME, "Strona główna", "home");
        Button browseButton = createSidebarButton(FontAwesomeIcon.SEARCH, "Przeglądaj", "browse");
        Button myStoriesButton = createSidebarButton(FontAwesomeIcon.BOOK, "Moje opowiadania", "myStories");
        Button libraryButton = createSidebarButton(FontAwesomeIcon.BOOK, "Biblioteka", "library");
        Button notificationsButton = createSidebarButton(FontAwesomeIcon.BELL_ALT, "Powiadomienia", "notifications");
        Button profileButton = createSidebarButton(FontAwesomeIcon.USER, "Profil", "profile");
        Button settingsButton = createSidebarButton(FontAwesomeIcon.COG, "Ustawienia", "settings");
        
        activeButton = homeButton;
        homeButton.getStyleClass().add("sidebar-button-active");

        homeButton.setOnAction(e -> {
            setActiveButton(homeButton);
            loadPublicStories();
        });
        
        browseButton.setOnAction(e -> {
            setActiveButton(browseButton);
            StoryVerseClientApp.showBrowseView();
        });
        
        myStoriesButton.setOnAction(e -> {
            setActiveButton(myStoriesButton);
            loadMyStories();
        });
        
        libraryButton.setOnAction(e -> {
            setActiveButton(libraryButton);
            StoryVerseClientApp.showLibraryView();
        });
        
        notificationsButton.setOnAction(e -> {
            setActiveButton(notificationsButton);
            StoryVerseClientApp.showNotificationsView();
        });
        
        profileButton.setOnAction(e -> {
            setActiveButton(profileButton);
            StoryVerseClientApp.showProfileView();
        });
        
        settingsButton.setOnAction(e -> {
            setActiveButton(settingsButton);
            StoryVerseClientApp.showSettingsView();
        });

        Separator separator = new Separator();
        separator.setPadding(new Insets(16, 0, 16, 0));
        
        Button newStoryButton = new Button("+ Nowe opowiadanie");
        newStoryButton.setPrefWidth(208);
        newStoryButton.setPrefHeight(44);
        newStoryButton.getStyleClass().add("btn-primary");
        newStoryButton.setOnAction(e -> StoryVerseClientApp.showStoryFormView());

        sidebar.getChildren().addAll(
            homeButton,
            browseButton,
            myStoriesButton,
            libraryButton,
            notificationsButton,
            profileButton,
            settingsButton
        );
        
        if (apiService.getCurrentUser() != null && apiService.getCurrentUser().getRole().equals("admin")) {
            Button adminButton = createSidebarButton(FontAwesomeIcon.COG, "Panel Administratora", "admin");
            adminButton.setStyle("-fx-background-color: #ede9fe; -fx-text-fill: #5b21b6;");
            adminButton.setOnAction(e -> {
                setActiveButton(adminButton);
                StoryVerseClientApp.showAdminPanelView();
            });
            sidebar.getChildren().add(adminButton);
        }
        
        sidebar.getChildren().addAll(
            separator,
            newStoryButton
        );

        return sidebar;
    }

    private Button createSidebarButton(FontAwesomeIcon icon, String text, String viewName) {
        Button button = new Button(text);
        button.setGraphic(IconHelper.createIcon(icon, "18"));
        button.setPrefWidth(208);
        button.setPrefHeight(40);
        button.setAlignment(Pos.CENTER_LEFT);
        button.getStyleClass().add("sidebar-button");
        return button;
    }

    private void setActiveButton(Button button) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("sidebar-button-active");
        }
        button.getStyleClass().add("sidebar-button-active");
        activeButton = button;
    }

    private void loadPublicStories() {
        contentArea.getChildren().clear();
        activeView = "home";

        Label headerLabel = new Label("Odkryj opowiadania");
        headerLabel.getStyleClass().add("heading-1");

        Label subheader = new Label("Popularne i najnowsze historie od społeczności");
        subheader.getStyleClass().add("text-muted");
        subheader.setStyle("-fx-font-size: 16px;");

        HBox filterBox = new HBox(16);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        filterBox.setPadding(new Insets(8, 0, 8, 0));

        Label sortLabel = new Label("Sortuj:");
        sortLabel.getStyleClass().add("text-secondary");
        sortLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));

        ComboBox<String> sortCombo = new ComboBox<>();
        for (String[] option : SORT_OPTIONS) {
            sortCombo.getItems().add(option[1]);
        }
        sortCombo.setValue("Najnowsze");
        sortCombo.setPrefHeight(38);
        sortCombo.setOnAction(e -> {
            int selectedIndex = sortCombo.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < SORT_OPTIONS.length) {
                currentSortBy = SORT_OPTIONS[selectedIndex][0];
                loadPublicStories();
            }
        });

        filterBox.getChildren().addAll(sortLabel, sortCombo);

        ProgressIndicator loadingIndicator = new ProgressIndicator();
        loadingIndicator.setMaxSize(40, 40);

        VBox loadingBox = new VBox(loadingIndicator);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(60));

        contentArea.getChildren().addAll(headerLabel, subheader, filterBox, loadingBox);

        new Thread(() -> {
            try {
                List<Story> stories = apiService.getPublicStories(0, 20, currentSortBy);
                
                Platform.runLater(() -> {
                    contentArea.getChildren().remove(loadingBox);
                    
                    if (stories == null || stories.isEmpty()) {
                        VBox emptyBox = new VBox(20);
                        emptyBox.setAlignment(Pos.CENTER);
                        emptyBox.setPadding(new Insets(60));
                        emptyBox.getStyleClass().add("card");
                        
                        Label emptyIcon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "48");
                        
                        Label emptyLabel = new Label("Brak dostępnych opowiadań");
                        emptyLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
                        emptyLabel.getStyleClass().add("text-primary");
                        
                        Label emptyDesc = new Label("Bądź pierwszą osobą, która utworzy opowiadanie!");
                        emptyDesc.getStyleClass().add("text-muted");
                        
                        emptyBox.getChildren().addAll(emptyIcon, emptyLabel, emptyDesc);
                        contentArea.getChildren().add(emptyBox);
                    } else {
                        GridPane storiesGrid = new GridPane();
                        storiesGrid.setHgap(16);
                        storiesGrid.setVgap(16);
                        
                        int col = 0;
                        int row = 0;
                        
                        for (Story story : stories) {
                            VBox storyCard = createModernStoryCard(story);
                            storiesGrid.add(storyCard, col, row);
                            
                            col++;
                            if (col >= 3) { // 3 cards per row, 4 on fullscreen
                                col = 0;
                                row++;
                            }
                        }
                        
                        contentArea.getChildren().add(storiesGrid);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    contentArea.getChildren().remove(loadingBox);
                    
                    VBox errorBox = new VBox(16);
                    errorBox.setAlignment(Pos.CENTER);
                    errorBox.setPadding(new Insets(40));
                    errorBox.getStyleClass().add("error-card");
                    
                    Label errorLabel = new Label("Błąd ładowania opowiadań");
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

    private void loadMyStories() {
        contentArea.getChildren().clear();
        activeView = "myStories";
        
        Label headerLabel = new Label("Moje opowiadania");
        headerLabel.getStyleClass().add("heading-1");
        
        Label subheader = new Label("Zarządzaj swoimi utworami");
        subheader.getStyleClass().add("text-muted");
        subheader.setStyle("-fx-font-size: 16px;");

        ProgressIndicator loadingIndicator = new ProgressIndicator();
        loadingIndicator.setMaxSize(40, 40);

        VBox loadingBox = new VBox(loadingIndicator);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(60));

        contentArea.getChildren().addAll(headerLabel, subheader, loadingBox);
        
        new Thread(() -> {
            try {
                User currentUser = apiService.getCurrentUser();
                if (currentUser == null) {
                    Platform.runLater(() -> {
                        contentArea.getChildren().remove(loadingBox);
                        Label errorLabel = new Label("Musisz być zalogowany.");
                        errorLabel.setStyle("-fx-text-fill: #ef4444;");
                        contentArea.getChildren().add(errorLabel);
                    });
                    return;
                }
                
                List<Story> myStories = apiService.getStoriesByAuthor(currentUser.getId(), 0, 50);
                
                Platform.runLater(() -> {
                    contentArea.getChildren().remove(loadingBox);
                    
                    if (myStories == null || myStories.isEmpty()) {
                        VBox emptyBox = new VBox(20);
                        emptyBox.setAlignment(Pos.CENTER);
                        emptyBox.setPadding(new Insets(60));
                        emptyBox.getStyleClass().add("card");
                        
                        Label emptyIcon = IconHelper.createIconLabel(FontAwesomeIcon.PENCIL, "48");
                        
                        Label emptyLabel = new Label("Nie masz jeszcze żadnych opowiadań");
                        emptyLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
                        emptyLabel.getStyleClass().add("text-primary");
                        
                        Label emptyDesc = new Label("Utwórz swoje pierwsze opowiadanie i zacznij pisać!");
                        emptyDesc.getStyleClass().add("text-muted");
                        
                        Button createBtn = new Button("+ Utwórz opowiadanie");
                        createBtn.getStyleClass().add("btn-primary");
                        createBtn.setOnAction(e -> StoryVerseClientApp.showStoryFormView());
                        
                        emptyBox.getChildren().addAll(emptyIcon, emptyLabel, emptyDesc, createBtn);
                        contentArea.getChildren().add(emptyBox);
                    } else {
                        GridPane storiesGrid = new GridPane();
                        storiesGrid.setHgap(20);
                        storiesGrid.setVgap(20);
                        
                        int col = 0;
                        int row = 0;
                        
                        for (Story story : myStories) {
                            VBox storyCard = createModernStoryCard(story);
                            storiesGrid.add(storyCard, col, row);
                            
                            col++;
                            if (col >= 2) {
                                col = 0;
                                row++;
                            }
                        }
                        
                        contentArea.getChildren().add(storiesGrid);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    contentArea.getChildren().remove(loadingBox);
                    Label errorLabel = new Label("Błąd: " + e.getMessage());
                    errorLabel.setStyle("-fx-text-fill: #ef4444;");
                    contentArea.getChildren().add(errorLabel);
                });
            }
        }).start();
    }

    private VBox createModernStoryCard(Story story) {
        VBox card = new VBox(0); // No spacing, cover will be at top
        card.getStyleClass().add("card");
        card.setPrefWidth(220);
        card.setMaxWidth(220);
        card.setCursor(javafx.scene.Cursor.HAND);

        StackPane coverSection = new StackPane();
        coverSection.setPrefHeight(293); // 220 * 16/9 for 9:16 aspect ratio
        coverSection.setMaxHeight(293);
        coverSection.setMinHeight(293);
        coverSection.setPrefWidth(220);
        coverSection.setMaxWidth(220);
        coverSection.setStyle("-fx-background-color: linear-gradient(to bottom right, #7c3aed, #5b21b6); -fx-background-radius: 8 8 0 0;");
        
        if (ImageUtil.isValidImageUrl(story.getCoverImage())) {
            try {
                String fullUrl = ImageUtil.getFullImageUrl(story.getCoverImage());
                Image coverImg = ImageUtil.loadImage(fullUrl, 220, 293, false, true);
                ImageView coverView = new ImageView(coverImg);
                coverView.setFitWidth(220);
                coverView.setFitHeight(293);
                coverView.setPreserveRatio(false);
                coverView.setSmooth(true);
                StackPane.setAlignment(coverView, Pos.CENTER);
                coverSection.getChildren().add(coverView);
            } catch (Exception e) {
                Label coverIcon = new Label("");
                coverIcon.setStyle("-fx-font-size: 48px; -fx-text-fill: white;");
                coverSection.getChildren().add(coverIcon);
            }
        } else {
            Label coverIcon = new Label();
            coverIcon.setStyle("-fx-font-size: 48px; -fx-text-fill: white;");
            coverSection.getChildren().add(coverIcon);
        }

        VBox content = new VBox(8);
        content.setPadding(new Insets(16));

        Label titleLabel = new Label(story.getTitle() != null ? story.getTitle() : "Bez tytułu");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleLabel.getStyleClass().add("text-primary");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(188);
        titleLabel.setMaxHeight(40);

        String authorDisplay = story.getAuthorDisplayName();
        if (authorDisplay == null || authorDisplay.isEmpty()) {
            authorDisplay = story.getAuthorUsername() != null ? story.getAuthorUsername() : 
                           (story.getAuthorName() != null ? story.getAuthorName() : "Nieznany");
        }
        Label authorLabel = new Label("by " + authorDisplay);
        authorLabel.getStyleClass().add("text-muted");
        authorLabel.setStyle("-fx-font-size: 12px;");

        if (story.getCategory() != null && !story.getCategory().isEmpty()) {
            Label categoryLabel = new Label(story.getCategory());
            categoryLabel.getStyleClass().add("badge");
            categoryLabel.setStyle("-fx-font-size: 10px; -fx-padding: 4 8;");
            content.getChildren().add(categoryLabel);
        }

        HBox statsBox = new HBox(12);
        statsBox.setAlignment(Pos.CENTER_LEFT);
        
        int chapterCount = (story.getChapterIds() != null) ? story.getChapterIds().size() : 0;
        Label chaptersLabel = IconHelper.createLabel(FontAwesomeIcon.FILE_TEXT_ALT, String.valueOf(chapterCount));
        chaptersLabel.getStyleClass().add("text-muted");
        chaptersLabel.setStyle("-fx-font-size: 11px;");
        
        Label ratingLabel = IconHelper.createLabel(FontAwesomeIcon.STAR, String.format("%.1f", story.getAverageRating()));
        ratingLabel.getStyleClass().add("text-muted");
        ratingLabel.setStyle("-fx-font-size: 11px;");
        
        statsBox.getChildren().addAll(chaptersLabel, ratingLabel);
        
        if (story.getViews() != null && story.getViews() > 0) {
            Label viewsLabel = IconHelper.createLabel(FontAwesomeIcon.EYE, String.valueOf(story.getViews()));
            viewsLabel.getStyleClass().add("text-muted");
            viewsLabel.setStyle("-fx-font-size: 11px;");
            statsBox.getChildren().add(viewsLabel);
        }

        content.getChildren().addAll(titleLabel, authorLabel, statsBox);
        card.getChildren().addAll(coverSection, content);
        
        card.setOnMouseClicked(e -> StoryVerseClientApp.showStoryDetailView(story));
        
        return card;
    }

    private void performSearch(String query) {
        new Thread(() -> {
            try {
                List<Story> searchResults = apiService.searchStories(query, 0, 20);
                Platform.runLater(() -> {
                    contentArea.getChildren().clear();
                    activeView = "search";
                    
                    Label headerLabel = new Label("Wyniki wyszukiwania: \"" + query + "\"");
                    headerLabel.getStyleClass().add("heading-1");
                    
                    Label subheader = new Label("Znaleziono " + searchResults.size() + " opowiadań");
                    subheader.getStyleClass().add("text-muted");
                    subheader.setStyle("-fx-font-size: 16px;");
                    
                    Button clearButton = new Button("✕ Wyczyść wyszukiwanie");
                    clearButton.getStyleClass().add("btn-outline");
                    clearButton.setOnAction(e -> loadPublicStories());
                    clearButton.setStyle("-fx-margin: 10 0 0 0;");
                    
                    contentArea.getChildren().addAll(headerLabel, subheader, clearButton);
                    
                    if (searchResults.isEmpty()) {
                        VBox emptyState = new VBox(20);
                        emptyState.setAlignment(Pos.CENTER);
                        emptyState.setPadding(new Insets(80));
                        emptyState.getStyleClass().add("card");
                        
                        Label icon = IconHelper.createIconLabel(FontAwesomeIcon.SEARCH, "24");
                        
                        Label message = new Label("Nie znaleziono opowiadań");
                        message.getStyleClass().add("heading-2");
                        
                        Label hint = new Label("Spróbuj innych słów kluczowych");
                        hint.getStyleClass().add("text-muted");
                        
                        emptyState.getChildren().addAll(icon, message, hint);
                        contentArea.getChildren().add(emptyState);
                    } else {
                        GridPane storiesGrid = new GridPane();
                        storiesGrid.setHgap(20);
                        storiesGrid.setVgap(20);
                        
                        int col = 0;
                        int row = 0;
                        
                        for (Story story : searchResults) {
                            VBox storyCard = createModernStoryCard(story);
                            storiesGrid.add(storyCard, col, row);
                            
                            col++;
                            if (col >= 2) {
                                col = 0;
                                row++;
                            }
                        }
                        
                        contentArea.getChildren().add(storiesGrid);
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Błąd");
                    alert.setHeaderText(null);
                    alert.setContentText("Błąd wyszukiwania: " + e.getMessage());
                    ThemeManager.getInstance().applyThemeToDialog(alert);
                    alert.showAndWait();
                });
            }
        }).start();
    }

    public BorderPane getView() {
        return view;
    }
}
