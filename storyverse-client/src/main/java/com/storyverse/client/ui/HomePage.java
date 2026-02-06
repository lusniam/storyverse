package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.Story;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.ImageUtil;
import com.storyverse.client.utils.IconHelper;
import com.storyverse.client.utils.ThemeManager;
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
import javafx.scene.paint.Color;

import java.util.List;

/**
 * HomePage - Unsigned User Experience
 * Mirrors React's HomePage.jsx for unsigned users
 * 
 * Features:
 * - Hero section with welcome message
 * - Features section (3 columns)
 * - Featured stories section (6 stories)
 * - CTA section for registration
 * - Access control - stories require login
 */
public class HomePage {

    private BorderPane view;
    private ApiService apiService;
    private VBox contentArea;

    public HomePage() {
        this.apiService = StoryVerseClientApp.getApiService();
        createView();
        loadFeaturedStories();
    }

    private void createView() {
        view = new BorderPane();

        HBox navbar = createUnsignedNavbar();
        view.setTop(navbar);

        contentArea = new VBox(0); // No spacing, sections have their own padding
        contentArea.setAlignment(Pos.TOP_CENTER);
        contentArea.setMaxWidth(1200);
        
        HBox contentWrapper = new HBox(contentArea);
        contentWrapper.setAlignment(Pos.TOP_CENTER);
        contentWrapper.setStyle("-fx-alignment: center;");
        HBox.setHgrow(contentArea, Priority.NEVER);
        
        ScrollPane scrollPane = new ScrollPane(contentWrapper);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER); // Disable horizontal scroll
        
        view.setCenter(scrollPane);

        contentArea.getChildren().addAll(
            createHeroSection(),
            createFeaturesSection(),
            createFeaturedStoriesSection()
        );
    }

    private HBox createUnsignedNavbar() {
        HBox navbar = new HBox(20);
        navbar.setPadding(new Insets(16, 28, 16, 28));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.getStyleClass().add("navbar");
        navbar.setMinHeight(70);

        Label titleLabel = IconHelper.createLabel(FontAwesomeIcon.BOOK, "StoryVerse", "28");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 26));
        titleLabel.getStyleClass().add("text-primary-accent");
        titleLabel.setCursor(javafx.scene.Cursor.HAND);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button loginBtn = new Button("Zaloguj się");
        loginBtn.getStyleClass().addAll("button", "btn-outline");
        loginBtn.setPrefHeight(40);
        loginBtn.setPrefWidth(120);
        loginBtn.setOnAction(e -> StoryVerseClientApp.showLoginView());

        Button registerBtn = new Button("Zarejestruj się");
        registerBtn.getStyleClass().addAll("button", "btn-primary");
        registerBtn.setPrefHeight(40);
        registerBtn.setPrefWidth(140);
        registerBtn.setOnAction(e -> showRegisterView());

        navbar.getChildren().addAll(titleLabel, spacer, loginBtn, registerBtn);
        return navbar;
    }

    /**
     * Hero Section
     * Large banner with welcome message and CTAs
     */
    private VBox createHeroSection() {
        VBox heroSection = new VBox(24);
        heroSection.setPadding(new Insets(60, 40, 60, 40));
        heroSection.setAlignment(Pos.CENTER);
        heroSection.setMaxWidth(1200);
        heroSection.getStyleClass().add("hero-section");
        
        heroSection.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #7c3aed 0%, #6d28d9 100%);"
        );

        Label title = new Label("Witaj w StoryVerse");
        title.setFont(Font.font("System", FontWeight.BOLD, 48));
        title.setStyle("-fx-text-fill: white;");

        Label subtitle = new Label(
            "Odkryj niesamowite historie napisane przez utalentowanych autorów z całego świata.\n" +
            "Dołącz do naszej społeczności i zacznij tworzyć własne opowieści."
        );
        subtitle.setFont(Font.font("System", FontWeight.NORMAL, 16));
        subtitle.setStyle("-fx-text-fill: white; -fx-opacity: 0.95;");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(700);
        subtitle.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        HBox ctaBox = new HBox(16);
        ctaBox.setAlignment(Pos.CENTER);

        Button browseBtn = new Button("Przeglądaj historie");
        browseBtn.setPrefHeight(48);
        browseBtn.setPrefWidth(200);
        browseBtn.getStyleClass().addAll("button", "btn-outline-light");
        browseBtn.setStyle("-fx-font-size: 15px; -fx-font-weight: 700; " +
                "-fx-background-color: white; -fx-text-fill: #7c3aed; " +
                "-fx-background-radius: 8; -fx-border-radius: 8;");
        browseBtn.setOnMouseEntered(e -> browseBtn.setStyle("-fx-font-size: 15px; -fx-font-weight: 700; " +
                "-fx-background-color: #f3f4f6; -fx-text-fill: #7c3aed; " +
                "-fx-background-radius: 8; -fx-border-radius: 8;"));
        browseBtn.setOnMouseExited(e -> browseBtn.setStyle("-fx-font-size: 15px; -fx-font-weight: 700; " +
                "-fx-background-color: white; -fx-text-fill: #7c3aed; " +
                "-fx-background-radius: 8; -fx-border-radius: 8;"));
        browseBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Wymagane logowanie");
            alert.setHeaderText(null);
            alert.setContentText("Musisz być zalogowany, aby przeglądać pełną listę historii.");
            ThemeManager.getInstance().applyThemeToDialog(alert);
            alert.showAndWait();
            StoryVerseClientApp.showLoginView();
        });

        Button startWritingBtn = new Button("Zacznij pisać");
        startWritingBtn.setPrefHeight(48);
        startWritingBtn.setPrefWidth(200);
        startWritingBtn.getStyleClass().addAll("button");
        startWritingBtn.setStyle("-fx-font-size: 15px; -fx-font-weight: 700; " +
                "-fx-background-color: #7c3aed; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-border-radius: 8;");
        startWritingBtn.setOnMouseEntered(e -> startWritingBtn.setStyle("-fx-font-size: 15px; -fx-font-weight: 700; " +
                "-fx-background-color: #6d28d9; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-border-radius: 8;"));
        startWritingBtn.setOnMouseExited(e -> startWritingBtn.setStyle("-fx-font-size: 15px; -fx-font-weight: 700; " +
                "-fx-background-color: #7c3aed; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-border-radius: 8;"));
        startWritingBtn.setOnAction(e -> showRegisterView());

        ctaBox.getChildren().addAll(browseBtn, startWritingBtn);

        heroSection.getChildren().addAll(title, subtitle, ctaBox);
        return heroSection;
    }

    /**
     * Features Section
     * 3-column grid showing platform benefits
     */
    private VBox createFeaturesSection() {
        VBox featuresSection = new VBox(32);
        featuresSection.setPadding(new Insets(60, 40, 60, 40));
        featuresSection.setAlignment(Pos.CENTER);
        featuresSection.setMaxWidth(1200);
        featuresSection.getStyleClass().add("features-section");

        Label sectionTitle = new Label("Dlaczego StoryVerse?");
        sectionTitle.setFont(Font.font("System", FontWeight.BOLD, 32));
        sectionTitle.getStyleClass().add("text-primary");

        GridPane featuresGrid = new GridPane();
        featuresGrid.setHgap(20);
        featuresGrid.setVgap(20);
        featuresGrid.setAlignment(Pos.CENTER);
        featuresGrid.setMaxWidth(1100);

        VBox feature1 = createFeatureCard(
            IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "32"),
            "Czytaj za darmo",
            "Dostęp do tysięcy historii bez żadnych opłat. Czytaj kiedy chcesz i gdzie chcesz."
        );

        VBox feature2 = createFeatureCard(
            IconHelper.createIconLabel(FontAwesomeIcon.PENCIL, "32"),
            "Twórz i publikuj",
            "Podziel się swoją kreatywnością. Publikuj rozdziały i buduj swoją społeczność czytelników."
        );

        VBox feature3 = createFeatureCard(
            IconHelper.createIconLabel(FontAwesomeIcon.STAR, "32"),
            "Społeczność",
            "Komentuj, oceniaj i dyskutuj z innymi czytelnikami i autorami."
        );

        featuresGrid.add(feature1, 0, 0);
        featuresGrid.add(feature2, 1, 0);
        featuresGrid.add(feature3, 2, 0);

        featuresSection.getChildren().addAll(sectionTitle, featuresGrid);
        return featuresSection;
    }

    private VBox createFeatureCard(Label iconLabel, String title, String description) {
        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(32));
        card.setPrefWidth(340);
        card.setMaxWidth(340);
        card.setMinHeight(280);
        card.getStyleClass().add("card");

        StackPane iconContainer = new StackPane();
        iconContainer.setPrefSize(80, 80);
        iconContainer.setMaxSize(80, 80);
        iconContainer.setMinSize(80, 80);
        iconContainer.setStyle("-fx-background-color: #ede9fe; -fx-background-radius: 40;");
        
        iconLabel.setStyle("-fx-text-fill: #7c3aed;"); // Purple color for visibility in all modes
        iconContainer.getChildren().add(iconLabel);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        titleLabel.getStyleClass().add("text-primary");

        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));
        descLabel.getStyleClass().add("text-muted");
        descLabel.setWrapText(true);
        descLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        descLabel.setMaxWidth(320);
        descLabel.setPrefHeight(Region.USE_COMPUTED_SIZE);

        card.getChildren().addAll(iconContainer, titleLabel, descLabel);
        return card;
    }

    /**
     * Featured Stories Section
     * Shows 6 popular stories with login requirement
     */
    private VBox createFeaturedStoriesSection() {
        VBox featuredSection = new VBox(32);
        featuredSection.setPadding(new Insets(60, 40, 60, 40));
        featuredSection.setMaxWidth(1200);
        featuredSection.setAlignment(Pos.CENTER);
        featuredSection.getStyleClass().add("featured-section");

        HBox headerBox = new HBox();
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setMaxWidth(1100);
        
        Label sectionTitle = new Label("Popularne historie");
        sectionTitle.setFont(Font.font("System", FontWeight.BOLD, 32));
        sectionTitle.getStyleClass().add("text-primary");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Hyperlink viewAllLink = new Hyperlink("Zobacz wszystkie");
        viewAllLink.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_RIGHT));
        viewAllLink.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));
        viewAllLink.getStyleClass().add("hyperlink");
        viewAllLink.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Wymagane logowanie");
            alert.setHeaderText(null);
            alert.setContentText("Musisz być zalogowany, aby zobaczyć wszystkie historie.");
            ThemeManager.getInstance().applyThemeToDialog(alert);
            alert.showAndWait();
            StoryVerseClientApp.showLoginView();
        });

        headerBox.getChildren().addAll(sectionTitle, spacer, viewAllLink);

        GridPane storiesGrid = new GridPane();
        storiesGrid.setHgap(20);
        storiesGrid.setVgap(20);
        storiesGrid.setAlignment(Pos.CENTER);
        storiesGrid.setMaxWidth(1100);
        storiesGrid.setId("featured-stories-grid");

        ProgressIndicator loadingIndicator = new ProgressIndicator();
        loadingIndicator.setMaxSize(50, 50);
        VBox loadingBox = new VBox(loadingIndicator);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(60));

        VBox ctaSection = createCTASection();

        featuredSection.getChildren().addAll(headerBox, storiesGrid, loadingBox, ctaSection);
        return featuredSection;
    }

    /**
     * CTA Section
     * Bottom banner encouraging registration
     */
    private VBox createCTASection() {
        VBox ctaSection = new VBox(24);
        ctaSection.setPadding(new Insets(60, 40, 60, 40));
        ctaSection.setAlignment(Pos.CENTER);
        ctaSection.setMaxWidth(1200);
        ctaSection.getStyleClass().add("cta-section");
        
        ctaSection.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #7c3aed 0%, #6d28d9 100%);"
        );

        Label ctaTitle = new Label("Gotowy, aby zacząć swoją przygodę?");
        ctaTitle.setFont(Font.font("System", FontWeight.BOLD, 32));
        ctaTitle.setStyle("-fx-text-fill: white;");

        Label ctaSubtitle = new Label("Dołącz do tysięcy autorów i czytelników już dziś");
        ctaSubtitle.setFont(Font.font("System", FontWeight.NORMAL, 18));
        ctaSubtitle.setStyle("-fx-text-fill: white; -fx-opacity: 0.95;");

        Button ctaButton = new Button("Zarejestruj się za darmo");
        ctaButton.setPrefHeight(54);
        ctaButton.setPrefWidth(260);
        ctaButton.getStyleClass().addAll("button");
        ctaButton.setStyle("-fx-font-size: 16px; -fx-font-weight: 700; " +
                "-fx-background-color: white; -fx-text-fill: #7c3aed; " +
                "-fx-background-radius: 10; -fx-border-radius: 10;");
        ctaButton.setOnMouseEntered(e -> ctaButton.setStyle("-fx-font-size: 16px; -fx-font-weight: 700; " +
                "-fx-background-color: #f3f4f6; -fx-text-fill: #7c3aed; " +
                "-fx-background-radius: 10; -fx-border-radius: 10;"));
        ctaButton.setOnMouseExited(e -> ctaButton.setStyle("-fx-font-size: 16px; -fx-font-weight: 700; " +
                "-fx-background-color: white; -fx-text-fill: #7c3aed; " +
                "-fx-background-radius: 10; -fx-border-radius: 10;"));
        ctaButton.setOnAction(e -> showRegisterView());

        ctaSection.getChildren().addAll(ctaTitle, ctaSubtitle, ctaButton);
        return ctaSection;
    }

    /**
     * Load featured stories from API
     */
    private void loadFeaturedStories() {
        new Thread(() -> {
            try {
                List<Story> stories = apiService.getPublicStories(0, 6, "newest");
                
                Platform.runLater(() -> {
                    VBox featuredSection = (VBox) contentArea.getChildren().get(2);
                    GridPane storiesGrid = (GridPane) featuredSection.lookup("#featured-stories-grid");
                    VBox loadingBox = (VBox) featuredSection.getChildren().get(2);
                    
                    featuredSection.getChildren().remove(loadingBox);
                    
                    if (stories == null || stories.isEmpty()) {
                        Label emptyLabel = new Label("Brak dostępnych historii");
                        emptyLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 16));
                        emptyLabel.getStyleClass().add("text-muted");
                        storiesGrid.add(emptyLabel, 0, 0);
                    } else {
                        int col = 0;
                        int row = 0;
                        
                        for (Story story : stories) {
                            VBox storyCard = createStoryCard(story);
                            storiesGrid.add(storyCard, col, row);
                            
                            col++;
                            if (col >= 3) {
                                col = 0;
                                row++;
                            }
                        }
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    VBox featuredSection = (VBox) contentArea.getChildren().get(2);
                    GridPane storiesGrid = (GridPane) featuredSection.lookup("#featured-stories-grid");
                    VBox loadingBox = (VBox) featuredSection.getChildren().get(2);
                    
                    featuredSection.getChildren().remove(loadingBox);
                    
                    Label errorLabel = new Label("Błąd ładowania historii: " + e.getMessage());
                    errorLabel.setStyle("-fx-text-fill: #ef4444;");
                    storiesGrid.add(errorLabel, 0, 0);
                });
            }
        }).start();
    }

    /**
     * Create story card with login requirement on click
     */
    private VBox createStoryCard(Story story) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(14));
        card.getStyleClass().add("card");
        card.setPrefWidth(340);
        card.setMaxWidth(340);
        card.setMinHeight(640); // Increased from 560 to match browse page height
        card.setCursor(javafx.scene.Cursor.HAND);

        StackPane coverPlaceholder = new StackPane();
        coverPlaceholder.setPrefWidth(312); // 340 - 28 (padding)
        coverPlaceholder.setPrefHeight(416); // 312 * 16/9 = 416 for 9:16 aspect ratio
        coverPlaceholder.setMaxWidth(312);
        coverPlaceholder.setMaxHeight(416);
        coverPlaceholder.setStyle(
            "-fx-background-color: #7c3aed; " +
            "-fx-background-radius: 8;"
        );
        
        if (ImageUtil.isValidImageUrl(story.getCoverImage())) {
            try {
                String fullUrl = ImageUtil.getFullImageUrl(story.getCoverImage());
                Image coverImg = ImageUtil.loadImage(fullUrl, 312, 416, false, true);
                ImageView coverView = new ImageView(coverImg);
                coverView.setFitWidth(312);
                coverView.setFitHeight(416);
                coverView.setPreserveRatio(false);
                coverView.setSmooth(true);
                StackPane.setAlignment(coverView, Pos.CENTER);
                coverPlaceholder.getChildren().add(coverView);
            } catch (Exception e) {
                Label coverIcon = new Label("");
                coverIcon.setFont(Font.font("System", FontWeight.NORMAL, 48));
                coverIcon.setTextFill(Color.WHITE);
                coverIcon.setStyle("-fx-opacity: 0.7;");
                coverPlaceholder.getChildren().add(coverIcon);
            }
        } else {
            Label coverIcon = new Label();
            coverIcon.setFont(Font.font("System", FontWeight.NORMAL, 48));
            coverIcon.setTextFill(Color.WHITE);
            coverIcon.setStyle("-fx-opacity: 0.7;");
            coverPlaceholder.getChildren().add(coverIcon);
        }

        Label titleLabel = new Label(story.getTitle() != null ? story.getTitle() : "Bez tytułu");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 15));
        titleLabel.getStyleClass().add("text-primary");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(312);
        titleLabel.setMaxHeight(45);

        Label authorLabel = new Label("by " + (story.getAuthorName() != null ? story.getAuthorName() : "Nieznany"));
        authorLabel.getStyleClass().add("text-muted");
        authorLabel.setFont(Font.font("System", FontWeight.NORMAL, 11));

        FlowPane tagsBox = new FlowPane();
        tagsBox.setHgap(5);
        tagsBox.setVgap(5);
        tagsBox.setMaxWidth(312);
        if (story.getTags() != null && !story.getTags().isEmpty()) {
            List<String> tags = story.getTags().stream().limit(3).toList();
            for (String tag : tags) {
                Label tagLabel = new Label("#" + tag);
                tagLabel.setStyle(
                    "-fx-background-color: #ede9fe; " +
                    "-fx-text-fill: #7c3aed; " +
                    "-fx-font-size: 10px; " +
                    "-fx-padding: 2 6 2 6; " +
                    "-fx-background-radius: 3;"
                );
                tagLabel.setMaxWidth(100); // Prevent single tag from being too wide
                tagsBox.getChildren().add(tagLabel);
            }
        }

        Label descLabel = new Label(story.getDescription() != null ? 
            (story.getDescription().length() > 80 ? 
                story.getDescription().substring(0, 80) + "..." : 
                story.getDescription()) : 
            "Brak opisu");
        descLabel.setWrapText(true);
        descLabel.setMaxWidth(312);
        descLabel.setMaxHeight(42);
        descLabel.getStyleClass().add("text-secondary");
        descLabel.setStyle("-fx-font-size: 11px;");

        HBox statsBox = new HBox(16);
        statsBox.setAlignment(Pos.CENTER_LEFT);
        statsBox.setMaxWidth(312);
        
        int chapterCount = (story.getChapterIds() != null) ? story.getChapterIds().size() : 0;
        Label chaptersLabel = new Label(chapterCount + " rozdziałów");
        chaptersLabel.getStyleClass().add("text-muted");
        chaptersLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        
        Label ratingLabel = IconHelper.createLabel(FontAwesomeIcon.STAR, String.format("%.1f", story.getAverageRating()));
        ratingLabel.getStyleClass().add("text-muted");
        ratingLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
        
        statsBox.getChildren().addAll(chaptersLabel, ratingLabel);
        
        if (story.getViews() != null && story.getViews() > 0) {
            Label viewsLabel = IconHelper.createLabel(FontAwesomeIcon.EYE, String.valueOf(story.getViews()));
            viewsLabel.getStyleClass().add("text-muted");
            viewsLabel.setFont(Font.font("System", FontWeight.NORMAL, 12));
            statsBox.getChildren().add(viewsLabel);
        }

        card.setOnMouseClicked(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Wymagane logowanie");
            alert.setHeaderText(null);
            alert.setContentText("Musisz być zalogowany, aby zobaczyć tę historię.");
            ButtonType loginBtn = new ButtonType("Zaloguj się", ButtonBar.ButtonData.OK_DONE);
            ButtonType cancelBtn = new ButtonType("Anuluj", ButtonBar.ButtonData.CANCEL_CLOSE);
            alert.getButtonTypes().setAll(loginBtn, cancelBtn);
            ThemeManager.getInstance().applyThemeToDialog(alert);
            
            alert.showAndWait().ifPresent(response -> {
                if (response == loginBtn) {
                    StoryVerseClientApp.showLoginView();
                }
            });
        });


        card.getChildren().addAll(coverPlaceholder, titleLabel, authorLabel, tagsBox, descLabel, statsBox);
        return card;
    }

    private void showRegisterView() {
        RegisterView registerView = new RegisterView();
        StoryVerseClientApp.getPrimaryStage().getScene().setRoot(registerView.getView());
        ThemeManager.getInstance().setScene(StoryVerseClientApp.getPrimaryStage().getScene());
    }

    public BorderPane getView() {
        return view;
    }
}
