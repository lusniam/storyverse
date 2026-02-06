package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.Story;
import com.storyverse.client.model.User;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.IconHelper;
import com.storyverse.client.utils.ThemeManager;
import com.storyverse.client.utils.ImageUtil;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.chart.*;
import javafx.scene.paint.Color;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.stage.Modality;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class AdminPanelView extends VBox {
    private ApiService apiService;
    private TabPane tabPane;
    
    private VBox dashboardContent;
    
    private ListView<User> usersListView;
    private TextField userSearchField;
    private ComboBox<String> userFilterCombo;
    private List<User> allUsers = new ArrayList<>();
    private List<User> filteredUsers = new ArrayList<>();
    
    private Label displayedCountLabel;
    private Label activeCountLabel;
    private Label bannedCountLabel;
    private Label adminCountLabel;
    
    private Button allFilterBtn;
    private Button activeFilterBtn;
    private Button bannedFilterBtn;
    private Button adminFilterBtn;
    
    private ListView<Story> storiesListView;
    private TextField storySearchField;
    
    private ListView<JsonObject> announcementsListView;
    private TextField announcementTitleField;
    private TextArea announcementContentArea;

    public AdminPanelView() {
        this.apiService = StoryVerseClientApp.getApiService();
        
        setPadding(new Insets(30));
        setSpacing(20);
        getStyleClass().add("background");
        
        createHeader();
        createTabs();
        
        loadDashboard();
    }

    private void createHeader() {
        HBox header = new HBox(15);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 10, 0));
        
        Button backButton = new Button("Powrót");
        backButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT));
        backButton.getStyleClass().add("btn-secondary");
        backButton.setOnAction(e -> StoryVerseClientApp.showMainView());
        
        Label titleLabel = IconHelper.createLabel(FontAwesomeIcon.COG, "Panel Administratora", "24");
        titleLabel.getStyleClass().add("heading-1");
        
        header.getChildren().addAll(backButton, titleLabel);
        getChildren().add(header);
    }

    private void createTabs() {
        tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-font-size: 14px;");
        
        Tab dashboardTab = new Tab("Dashboard");
        dashboardTab.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BAR_CHART));
        dashboardContent = new VBox(20);
        ScrollPane dashboardScroll = new ScrollPane(dashboardContent);
        dashboardScroll.setFitToWidth(true);
        dashboardScroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        dashboardTab.setContent(dashboardScroll);
        
        Tab usersTab = new Tab("Użytkownicy");
        usersTab.setGraphic(IconHelper.createIcon(FontAwesomeIcon.USERS));
        usersTab.setContent(createUsersTab());
        
        Tab storiesTab = new Tab("Opowiadania");
        storiesTab.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BOOK));
        storiesTab.setContent(createStoriesTab());
        
        Tab announcementsTab = new Tab("Ogłoszenia");
        announcementsTab.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BULLHORN));
        announcementsTab.setContent(createAnnouncementsTab());
        
        tabPane.getTabs().addAll(dashboardTab, usersTab, storiesTab, announcementsTab);
        
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, oldTab, newTab) -> {
            if (newTab == dashboardTab) {
                loadDashboard();
            } else if (newTab == usersTab) {
                loadUsers();
            } else if (newTab == storiesTab) {
                loadStories();
            } else if (newTab == announcementsTab) {
                loadAnnouncements();
            }
        });
        
        VBox.setVgrow(tabPane, Priority.ALWAYS);
        getChildren().add(tabPane);
    }

    private VBox createUsersTab() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.getStyleClass().add("background");
        
        VBox searchBox = new VBox(10);
        searchBox.setPadding(new Insets(20));
        searchBox.getStyleClass().add("card");
        
        Label searchLabel = new Label("Wyszukiwanie użytkowników");
        searchLabel.getStyleClass().add("heading-3");
        
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        
        userSearchField = new TextField();
        userSearchField.getStyleClass().add("text-input");
        userSearchField.setPromptText("Szukaj po nazwie użytkownika lub emailu...");
        userSearchField.setPrefWidth(400);
        userSearchField.setOnAction(e -> loadUsers());
        HBox.setHgrow(userSearchField, Priority.ALWAYS);
        
        Button searchButton = new Button("Szukaj");
        searchButton.getStyleClass().add("btn-primary");
        searchButton.setOnAction(e -> loadUsers());
        
        Button refreshButton = new Button("Odśwież");
        refreshButton.getStyleClass().add("btn-outline");
        refreshButton.setOnAction(e -> {
            userSearchField.clear();
            userFilterCombo.setValue("Wszyscy");
            loadUsers();
        });
        
        searchRow.getChildren().addAll(userSearchField, searchButton, refreshButton);
        
        HBox filterRow = new HBox(10);
        filterRow.setAlignment(Pos.CENTER_LEFT);
        
        allFilterBtn = new Button("Wszyscy (0)");
        allFilterBtn.getStyleClass().addAll("button", "btn-primary");
        allFilterBtn.setStyle("-fx-background-radius: 8; -fx-font-size: 12px;");
        allFilterBtn.setOnAction(e -> {
            userFilterCombo.setValue("Wszyscy");
            filterUsers();
        });
        
        activeFilterBtn = new Button("Aktywni (0)");
        activeFilterBtn.getStyleClass().addAll("button", "btn-outline");
        activeFilterBtn.setStyle("-fx-background-radius: 8; -fx-font-size: 12px;");
        activeFilterBtn.setOnAction(e -> {
            userFilterCombo.setValue("Aktywni");
            filterUsers();
        });
        
        bannedFilterBtn = new Button("Zbanowani (0)");
        bannedFilterBtn.getStyleClass().addAll("button", "btn-outline");
        bannedFilterBtn.setStyle("-fx-background-radius: 8; -fx-font-size: 12px;");
        bannedFilterBtn.setOnAction(e -> {
            userFilterCombo.setValue("Zbanowani");
            filterUsers();
        });
        
        adminFilterBtn = new Button("Administratorzy (0)");
        adminFilterBtn.getStyleClass().addAll("button", "btn-outline");
        adminFilterBtn.setStyle("-fx-background-radius: 8; -fx-font-size: 12px;");
        adminFilterBtn.setOnAction(e -> {
            userFilterCombo.setValue("Administratorzy");
            filterUsers();
        });
        
        filterRow.getChildren().addAll(allFilterBtn, activeFilterBtn, bannedFilterBtn, adminFilterBtn);
        
        userFilterCombo = new ComboBox<>();
        userFilterCombo.getItems().addAll("Wszyscy", "Aktywni", "Zbanowani", "Administratorzy");
        userFilterCombo.setValue("Wszyscy");
        userFilterCombo.setVisible(false);
        
        searchBox.getChildren().addAll(searchLabel, searchRow, filterRow);
        
        usersListView = new ListView<>();
        usersListView.setCellFactory(param -> new UserCell());
        usersListView.setStyle("-fx-background-color: transparent; -fx-border-width: 0;");
        VBox.setVgrow(usersListView, Priority.ALWAYS);
        
        VBox placeholder = new VBox(15);
        placeholder.setAlignment(Pos.CENTER);
        placeholder.setPadding(new Insets(50));
        Label icon = IconHelper.createIconLabel(FontAwesomeIcon.USERS, "48");
        Label text = new Label("Brak użytkowników");
        text.getStyleClass().add("text-muted");
        placeholder.getChildren().addAll(icon, text);
        usersListView.setPlaceholder(placeholder);
        
        content.getChildren().addAll(searchBox, usersListView);
        return content;
    }
    
    private VBox createUserStatCard(String title, String value, String bgColor, FontAwesomeIcon icon) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.getStyleClass().add("card");
        card.setStyle("-fx-min-width: 150px;");
        
        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        
        Label iconLabel = IconHelper.createIconLabel(icon, "20");
        
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 12px;");
        titleLabel.getStyleClass().add("text-muted");
        
        headerRow.getChildren().addAll(iconLabel, titleLabel);
        
        VBox contentBox = new VBox(2);
        
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        contentBox.getChildren().add(valueLabel);
        card.getChildren().addAll(headerRow, contentBox);
        
        return card;
    }

    private VBox createStoriesTab() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.getStyleClass().add("background");
        
        VBox searchBox = new VBox(15);
        searchBox.setPadding(new Insets(20));
        searchBox.getStyleClass().add("card");
        
        Label searchLabel = new Label("Wyszukiwanie opowiadań");
        searchLabel.getStyleClass().add("heading-3");
        
        HBox searchRow = new HBox(10);
        searchRow.setAlignment(Pos.CENTER_LEFT);
        
        storySearchField = new TextField();
        storySearchField.getStyleClass().add("text-input");
        storySearchField.setPromptText("Szukaj opowiadania...");
        storySearchField.setPrefWidth(400);
        HBox.setHgrow(storySearchField, Priority.ALWAYS);
        
        Button searchButton = new Button("Szukaj");
        searchButton.getStyleClass().add("btn-primary");
        searchButton.setOnAction(e -> loadStories());
        
        searchRow.getChildren().addAll(storySearchField, searchButton);
        searchBox.getChildren().addAll(searchLabel, searchRow);
        
        storiesListView = new ListView<>();
        storiesListView.setCellFactory(param -> new StoryAdminCell());
        storiesListView.setStyle("-fx-background-color: transparent; -fx-border-width: 0;");
        VBox.setVgrow(storiesListView, Priority.ALWAYS);
        
        VBox placeholder = new VBox(15);
        placeholder.setAlignment(Pos.CENTER);
        placeholder.setPadding(new Insets(50));
        Label icon = IconHelper.createIconLabel(FontAwesomeIcon.BOOK, "48");
        Label text = new Label("Brak opowiadań");
        text.getStyleClass().add("text-muted");
        placeholder.getChildren().addAll(icon, text);
        storiesListView.setPlaceholder(placeholder);
        
        content.getChildren().addAll(searchBox, storiesListView);
        return content;
    }

    private VBox createAnnouncementsTab() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(20));
        content.getStyleClass().add("background");
        
        HBox mainLayout = new HBox(20);
        
        VBox formCard = new VBox(15);
        formCard.setPadding(new Insets(20));
        formCard.getStyleClass().add("card");
        formCard.setPrefWidth(400);
        
        Label formHeader = IconHelper.createLabel(FontAwesomeIcon.BULLHORN, "Nowe ogłoszenie", "18");
        formHeader.getStyleClass().add("heading-2");
        
        Label titleLabel = new Label("Tytuł:");
        titleLabel.getStyleClass().add("form-label");
        
        announcementTitleField = new TextField();
        announcementTitleField.getStyleClass().add("text-input");
        announcementTitleField.setPromptText("Wprowadź tytuł ogłoszenia");
        
        Label contentLabel = new Label("Treść:");
        contentLabel.getStyleClass().add("form-label");
        
        announcementContentArea = new TextArea();
        announcementContentArea.getStyleClass().add("text-input");
        announcementContentArea.setPromptText("Wprowadź treść ogłoszenia");
        announcementContentArea.setWrapText(true);
        announcementContentArea.setPrefHeight(150);
        
        Button createButton = new Button("✉ Utwórz ogłoszenie");
        createButton.getStyleClass().add("btn-primary");
        createButton.setMaxWidth(Double.MAX_VALUE);
        createButton.setOnAction(e -> createAnnouncement());
        
        formCard.getChildren().addAll(formHeader, titleLabel, announcementTitleField, 
                                      contentLabel, announcementContentArea, createButton);
        
        VBox listCard = new VBox(15);
        listCard.setPadding(new Insets(20));
        listCard.getStyleClass().add("card");
        HBox.setHgrow(listCard, Priority.ALWAYS);
        
        Label listHeader = new Label("📋 Aktywne ogłoszenia");
        listHeader.getStyleClass().add("heading-2");
        
        announcementsListView = new ListView<>();
        announcementsListView.setCellFactory(param -> new AnnouncementCell());
        announcementsListView.setStyle("-fx-background-color: transparent; -fx-border-width: 0;");
        
        VBox placeholder = new VBox(15);
        placeholder.setAlignment(Pos.CENTER);
        placeholder.setPadding(new Insets(50));
        Label icon = IconHelper.createIconLabel(FontAwesomeIcon.BULLHORN, "48");
        Label text = new Label("Brak aktywnych ogłoszeń");
        text.getStyleClass().add("text-muted");
        placeholder.getChildren().addAll(icon, text);
        announcementsListView.setPlaceholder(placeholder);
        
        VBox.setVgrow(announcementsListView, Priority.ALWAYS);
        listCard.getChildren().addAll(listHeader, announcementsListView);
        
        mainLayout.getChildren().addAll(formCard, listCard);
        content.getChildren().add(mainLayout);
        
        return content;
    }

    private void loadDashboard() {
        new Thread(() -> {
            try {
                JsonObject stats = apiService.getAdminStatistics();
                Platform.runLater(() -> displayDashboard(stats));
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd ładowania statystyk: " + e.getMessage()));
            }
        }).start();
    }

    private void displayDashboard(JsonObject stats) {
        dashboardContent.getChildren().clear();
        dashboardContent.setPadding(new Insets(20));
        
        HBox timeStats = new HBox(20);
        timeStats.setAlignment(Pos.CENTER_LEFT);
        
        VBox todayCard = createTimeStatCard("DZIŚ", FontAwesomeIcon.CLOCK_ALT, 
            stats.get("usersToday").getAsInt(), 
            stats.get("storiesToday").getAsInt(),
            "#dbeafe", "#1e40af");
        
        VBox weekCard = createTimeStatCard("TEN TYDZIEŃ", FontAwesomeIcon.CALENDAR, 
            stats.get("usersThisWeek").getAsInt(), 
            stats.get("storiesThisWeek").getAsInt(),
            "#d1fae5", "#065f46");
        
        VBox monthCard = createTimeStatCard("TEN MIESIĄC", FontAwesomeIcon.BAR_CHART, 
            stats.get("usersThisMonth").getAsInt(), 
            stats.get("storiesThisMonth").getAsInt(),
            "#ede9fe", "#5b21b6");
        
        timeStats.getChildren().addAll(todayCard, weekCard, monthCard);
        
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(20);
        
        VBox usersCard = createStatCard("Wszyscy użytkownicy", FontAwesomeIcon.USERS, 
            String.valueOf(stats.get("totalUsers").getAsInt()),
            "Aktywnych: " + stats.get("activeUsers").getAsInt(),
            "#dbeafe");
        
        VBox storiesCard = createStatCard("Wszystkie historie", FontAwesomeIcon.BOOK, 
            String.valueOf(stats.get("totalStories").getAsInt()),
            "Publicznych: " + stats.get("publicStories").getAsInt(),
            "#ede9fe");
        
        VBox bannedCard = createStatCard("Zbanowani", FontAwesomeIcon.BAN, 
            String.valueOf(stats.get("bannedUsers").getAsInt()),
            String.format("%.1f%% użytkowników", 
                (stats.get("bannedUsers").getAsDouble() / stats.get("totalUsers").getAsDouble()) * 100),
            "#fee2e2");
        
        VBox avgCard = createStatCard("Średnio historii", FontAwesomeIcon.BAR_CHART, 
            String.format("%.1f", stats.get("totalStories").getAsDouble() / stats.get("activeUsers").getAsDouble()),
            "Na użytkownika",
            "#e0f2fe");
        
        statsGrid.add(usersCard, 0, 0);
        statsGrid.add(storiesCard, 1, 0);
        statsGrid.add(bannedCard, 2, 0);
        statsGrid.add(avgCard, 3, 0);
        
        Label chartsTitle = IconHelper.createLabel(FontAwesomeIcon.BAR_CHART, "Analityka i wykresy", "18");
        chartsTitle.getStyleClass().add("heading-2");
        chartsTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-padding: 20 0 10 0;");
        
        GridPane chartsGrid = new GridPane();
        chartsGrid.setHgap(20);
        chartsGrid.setVgap(20);
        
        VBox lineChartCard = createMonthlyGrowthChart(stats);
        
        VBox pieChartCard = createVisibilityPieChart(stats);        
        VBox userStatusChartCard = createUserStatusBarChart(stats);        
        VBox activityChartCard = createMonthlyActivityChart(stats);        chartsGrid.add(lineChartCard, 0, 0);
        chartsGrid.add(pieChartCard, 1, 0);
        chartsGrid.add(userStatusChartCard, 0, 1);
        chartsGrid.add(activityChartCard, 1, 1);
        
        dashboardContent.getChildren().addAll(timeStats, new Separator(), statsGrid, chartsTitle, chartsGrid);
    }

    private VBox createTimeStatCard(String period, FontAwesomeIcon icon, int users, int stories, String bgColor, String textColor) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(15));
        card.getStyleClass().add("card");
        card.setStyle("-fx-min-width: 200px; -fx-background-radius: 12;");
        
        HBox headerBox = new HBox(8);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Label iconLabel = IconHelper.createIconLabel(icon, "16");
        Label periodLabel = new Label(period);
        periodLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: 600;");
        periodLabel.getStyleClass().add("text-muted");
        headerBox.getChildren().addAll(iconLabel, periodLabel);
        
        Label valueLabel = new Label(users + " / " + stories);
        valueLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        
        Label descLabel = new Label("Użytkownicy / Historie");
        descLabel.setStyle("-fx-font-size: 11px;");
        descLabel.getStyleClass().add("text-muted");
        
        card.getChildren().addAll(headerBox, valueLabel, descLabel);
        return card;
    }

    private VBox createStatCard(String title, FontAwesomeIcon icon, String value, String subtitle, String bgColor) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("card");
        card.setStyle("-fx-min-width: 200px; -fx-background-radius: 12;");
        
        Label iconLabel = IconHelper.createIconLabel(icon, "32");
        
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("text-muted");
        titleLabel.setStyle("-fx-font-size: 13px;");
        
        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");
        
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.getStyleClass().add("text-muted");
        subtitleLabel.setStyle("-fx-font-size: 12px;");
        
        card.getChildren().addAll(iconLabel, titleLabel, valueLabel, subtitleLabel);
        return card;
    }

    private VBox createMonthlyGrowthChart(JsonObject stats) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("card");
        card.setStyle("-fx-min-width: 500px; -fx-min-height: 350px; -fx-background-radius: 12;");
        
        Label chartTitle = IconHelper.createLabel(FontAwesomeIcon.LINE_CHART, "Wzrost miesięczny", "16");
        chartTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Miesiąc");
        
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Liczba");
        
        LineChart<String, Number> lineChart = new LineChart<>(xAxis, yAxis);
        lineChart.setTitle("Użytkownicy i opowiadania w ostatnich 6 miesiącach");
        lineChart.setLegendVisible(true);
        lineChart.setLegendSide(Side.BOTTOM);
        lineChart.setPrefHeight(280);
        lineChart.getStyleClass().add("chart");
        lineChart.setCreateSymbols(false);
        
        XYChart.Series<String, Number> usersSeries = new XYChart.Series<>();
        usersSeries.setName("Użytkownicy");
        
        XYChart.Series<String, Number> storiesSeries = new XYChart.Series<>();
        storiesSeries.setName("Opowiadania");
        
        lineChart.getData().addAll(usersSeries, storiesSeries);
        
        if (stats.has("monthlyGrowth") && stats.get("monthlyGrowth").isJsonArray()) {
            JsonArray monthlyGrowth = stats.getAsJsonArray("monthlyGrowth");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM");
            
            for (JsonElement element : monthlyGrowth) {
                JsonObject month = element.getAsJsonObject();
                String monthStr = month.get("month").getAsString();
                
                try {
                    LocalDate date;
                    try {
                        date = LocalDate.parse(monthStr + "-01");
                    } catch (Exception e) {
                        date = parseEnglishMonth(monthStr);
                    }
                    
                    String displayMonth = getPolishMonthName(date.getMonthValue());
                    
                    int users = month.get("users").getAsInt();
                    int stories = month.get("stories").getAsInt();
                    
                    usersSeries.getData().add(new XYChart.Data<>(displayMonth, users));
                    storiesSeries.getData().add(new XYChart.Data<>(displayMonth, stories));
                } catch (Exception e) {
                    usersSeries.getData().add(new XYChart.Data<>(monthStr, month.get("users").getAsInt()));
                    storiesSeries.getData().add(new XYChart.Data<>(monthStr, month.get("stories").getAsInt()));
                }
            }
        }
        
        card.getChildren().addAll(chartTitle, lineChart);
        return card;
    }

    private VBox createVisibilityPieChart(JsonObject stats) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("card");
        card.setStyle("-fx-min-width: 500px; -fx-min-height: 350px;");
        
        Label chartTitle = IconHelper.createLabel(FontAwesomeIcon.EYE, "Widoczność opowiadań", "16");
        chartTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Publiczne vs Prywatne");
        pieChart.setLegendVisible(true);
        pieChart.setLegendSide(Side.BOTTOM);
        pieChart.setPrefHeight(280);
        pieChart.getStyleClass().add("chart");
        
        int publicStories = stats.has("publicStories") ? stats.get("publicStories").getAsInt() : 0;
        int privateStories = stats.has("privateStories") ? stats.get("privateStories").getAsInt() : 0;
        
        PieChart.Data publicData = new PieChart.Data("Publiczne (" + publicStories + ")", publicStories);
        PieChart.Data privateData = new PieChart.Data("Prywatne (" + privateStories + ")", privateStories);
        
        pieChart.getData().addAll(publicData, privateData);
        
        card.getChildren().addAll(chartTitle, pieChart);
        return card;
    }

    private VBox createUserStatusBarChart(JsonObject stats) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("card");
        card.setStyle("-fx-min-width: 500px; -fx-min-height: 350px;");
        
        Label chartTitle = IconHelper.createLabel(FontAwesomeIcon.USERS, "Status użytkowników", "16");
        chartTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        int activeUsers = stats.has("activeUsers") ? stats.get("activeUsers").getAsInt() : 0;
        int bannedUsers = stats.has("bannedUsers") ? stats.get("bannedUsers").getAsInt() : 0;
        int adminUsers = stats.has("adminCount") ? stats.get("adminCount").getAsInt() : 0;
        
        VBox barsContainer = new VBox(15);
        barsContainer.setPadding(new Insets(20, 0, 0, 0));
        
        barsContainer.getChildren().addAll(
            createCustomBar("Aktywni", activeUsers, "#10b981"),
            createCustomBar("Zbanowani", bannedUsers, "#ef4444"),
            createCustomBar("Administratorzy", adminUsers, "#8b5cf6")
        );
        
        card.getChildren().addAll(chartTitle, barsContainer);
        return card;
    }
    
    private VBox createCustomBar(String label, int value, String color) {
        VBox barBox = new VBox(5);
        
        HBox labelBox = new HBox(10);
        labelBox.setAlignment(Pos.CENTER_LEFT);
        
        Label nameLabel = new Label(label);
        nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 600;");
        nameLabel.getStyleClass().add("text-primary");
        
        Label valueLabel = new Label(String.valueOf(value));
        valueLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        
        labelBox.getChildren().addAll(nameLabel, valueLabel);
        
        StackPane barContainer = new StackPane();
        barContainer.setAlignment(Pos.CENTER_LEFT);
        barContainer.setStyle("-fx-background-color: rgba(0,0,0,0.05); -fx-background-radius: 4;");
        barContainer.setPrefHeight(30);
        barContainer.setMaxWidth(Double.MAX_VALUE);
        
        StackPane bar = new StackPane();
        bar.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 4;");
        bar.setPrefHeight(30);
        double barWidth = Math.max(value * 3, 2); // Scale factor for visualization
        bar.setPrefWidth(barWidth);
        bar.setMaxWidth(barWidth);
        
        barContainer.getChildren().add(bar);
        StackPane.setAlignment(bar, Pos.CENTER_LEFT);
        
        barBox.getChildren().addAll(labelBox, barContainer);
        return barBox;
    }

    private VBox createMonthlyActivityChart(JsonObject stats) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.getStyleClass().add("card");
        card.setStyle("-fx-min-width: 500px; -fx-min-height: 350px;");
        
        Label chartTitle = IconHelper.createLabel(FontAwesomeIcon.BAR_CHART, "Aktywność miesięczna", "16");
        chartTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        
        VBox barsContainer = new VBox(12);
        barsContainer.setPadding(new Insets(20, 0, 0, 0));
        
        if (stats.has("monthlyGrowth") && stats.get("monthlyGrowth").isJsonArray()) {
            JsonArray monthlyGrowth = stats.getAsJsonArray("monthlyGrowth");
            
            for (JsonElement element : monthlyGrowth) {
                JsonObject month = element.getAsJsonObject();
                String monthStr = month.get("month").getAsString();
                
                String displayMonth;
                try {
                    // Try parsing as yyyy-MM format first
                    LocalDate date;
                    try {
                        date = LocalDate.parse(monthStr + "-01");
                    } catch (Exception e) {
                        // If that fails, try parsing as English month name
                        date = parseEnglishMonth(monthStr);
                    }
                    displayMonth = getPolishMonthName(date.getMonthValue()) + " " + date.getYear();
                } catch (Exception e) {
                    System.err.println("Error parsing month: " + monthStr + " - " + e.getMessage());
                    displayMonth = monthStr;
                }
                
                int users = month.get("users").getAsInt();
                int stories = month.get("stories").getAsInt();
                
                barsContainer.getChildren().add(createMonthlyActivityBar(displayMonth, users, stories));
            }
        }
        
        card.getChildren().addAll(chartTitle, barsContainer);
        return card;
    }
    
    private VBox createMonthlyActivityBar(String month, int users, int stories) {
        VBox monthBox = new VBox(8);
        
        Label monthLabel = new Label(month);
        monthLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: 600;");
        monthLabel.getStyleClass().add("text-primary");
        
        HBox barsBox = new HBox(10);
        
        VBox usersBarBox = new VBox(3);
        Label usersLabel = new Label("Użytkownicy: " + users);
        usersLabel.setStyle("-fx-font-size: 11px;");
        usersLabel.getStyleClass().add("text-secondary");
        
        StackPane usersBar = new StackPane();
        usersBar.setStyle("-fx-background-color: #3b82f6; -fx-background-radius: 3;");
        usersBar.setPrefHeight(20);
        usersBar.setPrefWidth(Math.max(users * 2, 2));
        usersBar.setMaxWidth(Math.max(users * 2, 2));
        
        usersBarBox.getChildren().addAll(usersLabel, usersBar);
        
        VBox storiesBarBox = new VBox(3);
        Label storiesLabel = new Label("Opowiadania: " + stories);
        storiesLabel.setStyle("-fx-font-size: 11px;");
        storiesLabel.getStyleClass().add("text-secondary");
        
        StackPane storiesBar = new StackPane();
        storiesBar.setStyle("-fx-background-color: #8b5cf6; -fx-background-radius: 3;");
        storiesBar.setPrefHeight(20);
        storiesBar.setPrefWidth(Math.max(stories * 2, 2));
        storiesBar.setMaxWidth(Math.max(stories * 2, 2));
        
        storiesBarBox.getChildren().addAll(storiesLabel, storiesBar);
        
        barsBox.getChildren().addAll(usersBarBox, storiesBarBox);
        monthBox.getChildren().addAll(monthLabel, barsBox);
        
        return monthBox;
    }

    private void loadUsers() {
        new Thread(() -> {
            try {
                String search = userSearchField != null ? userSearchField.getText() : "";
                List<User> users = apiService.getAllUsers(search);
                allUsers = new ArrayList<>(users);
                Platform.runLater(() -> {
                    filterUsers();
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd ładowania użytkowników: " + e.getMessage()));
            }
        }).start();
    }

    private void filterUsers() {
        String filter = userFilterCombo.getValue();
        if (filter == null) filter = "Wszyscy";
        
        List<User> filtered = new ArrayList<>(allUsers);
        
        switch (filter) {
            case "Aktywni":
                filtered = filtered.stream()
                    .filter(u -> !u.isBanned())
                    .collect(Collectors.toList());
                break;
            case "Zbanowani":
                filtered = filtered.stream()
                    .filter(User::isBanned)
                    .collect(Collectors.toList());
                break;
            case "Administratorzy":
                filtered = filtered.stream()
                    .filter(u -> u.getRole() != null && u.getRole().equalsIgnoreCase("admin"))
                    .collect(Collectors.toList());
                break;
        }
        
        filteredUsers = filtered;
        
        final long displayedCount = filteredUsers.size();
        final long activeCount = allUsers.stream()
            .filter(u -> !u.isBanned())
            .count();
        final long bannedCount = allUsers.stream()
            .filter(User::isBanned)
            .count();
        final long adminCount = allUsers.stream()
            .filter(u -> u.getRole() != null && u.getRole().equalsIgnoreCase("admin"))
            .count();
        final int totalUsers = allUsers.size();
        final String currentFilter = filter;
        
        Platform.runLater(() -> {
            ObservableList<User> items = FXCollections.observableArrayList(filteredUsers);
            usersListView.setItems(items);
            
            if (displayedCountLabel != null) displayedCountLabel.setText(String.valueOf(displayedCount));
            if (activeCountLabel != null) activeCountLabel.setText(String.valueOf(activeCount));
            if (bannedCountLabel != null) bannedCountLabel.setText(String.valueOf(bannedCount));
            if (adminCountLabel != null) adminCountLabel.setText(String.valueOf(adminCount));
            
            if (allFilterBtn != null) {
                allFilterBtn.setText("Wszyscy (" + totalUsers + ")");
                updateFilterButtonStyle(allFilterBtn, currentFilter.equals("Wszyscy"));
            }
            if (activeFilterBtn != null) {
                activeFilterBtn.setText("Aktywni (" + activeCount + ")");
                updateFilterButtonStyle(activeFilterBtn, currentFilter.equals("Aktywni"));
            }
            if (bannedFilterBtn != null) {
                bannedFilterBtn.setText("Zbanowani (" + bannedCount + ")");
                updateFilterButtonStyle(bannedFilterBtn, currentFilter.equals("Zbanowani"));
            }
            if (adminFilterBtn != null) {
                adminFilterBtn.setText("Administratorzy (" + adminCount + ")");
                updateFilterButtonStyle(adminFilterBtn, currentFilter.equals("Administratorzy"));
            }
        });
    }
    
    private void updateFilterButtonStyle(Button button, boolean isActive) {
        button.getStyleClass().removeAll("btn-primary", "btn-outline");
        if (isActive) {
            button.getStyleClass().add("btn-primary");
        } else {
            button.getStyleClass().add("btn-outline");
        }
        button.setStyle("-fx-background-radius: 8; -fx-font-size: 12px;");
    }

    private void loadStories() {
        new Thread(() -> {
            try {
                String search = storySearchField != null ? storySearchField.getText() : "";
                List<Story> stories = apiService.getAllStoriesAdmin(search);
                Platform.runLater(() -> {
                    storiesListView.getItems().clear();
                    storiesListView.getItems().addAll(stories);
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd ładowania opowiadań: " + e.getMessage()));
            }
        }).start();
    }

    private void loadAnnouncements() {
        new Thread(() -> {
            try {
                JsonArray announcements = apiService.getAnnouncements();
                Platform.runLater(() -> {
                    announcementsListView.getItems().clear();
                    for (int i = 0; i < announcements.size(); i++) {
                        announcementsListView.getItems().add(announcements.get(i).getAsJsonObject());
                    }
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd ładowania ogłoszeń: " + e.getMessage()));
            }
        }).start();
    }

    private void createAnnouncement() {
        String title = announcementTitleField.getText();
        String content = announcementContentArea.getText();
        
        if (title.isEmpty() || content.isEmpty()) {
            showError("Wypełnij wszystkie pola");
            return;
        }
        
        new Thread(() -> {
            try {
                apiService.createAnnouncement(title, content);
                Platform.runLater(() -> {
                    showSuccess("Ogłoszenie utworzone");
                    announcementTitleField.clear();
                    announcementContentArea.clear();
                    loadAnnouncements();
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd tworzenia ogłoszenia: " + e.getMessage()));
            }
        }).start();
    }

    private class UserCell extends ListCell<User> {
        @Override
        protected void updateItem(User user, boolean empty) {
            super.updateItem(user, empty);
            setStyle("-fx-background-color: transparent;");
            
            if (empty || user == null) {
                setGraphic(null);
                return;
            }
            
            VBox card = new VBox(12);
            card.setPadding(new Insets(15));
            card.getStyleClass().add("card");
            
            HBox headerRow = new HBox(15);
            headerRow.setAlignment(Pos.CENTER_LEFT);
            
            StackPane avatarContainer = new StackPane();
            avatarContainer.setMinSize(40, 40);
            avatarContainer.setMaxSize(40, 40);
            
            if (ImageUtil.isValidImageUrl(user.getAvatar())) {
                ImageView avatarImage = new ImageView();
                avatarImage.setFitWidth(40);
                avatarImage.setFitHeight(40);
                avatarImage.setPreserveRatio(false);
                avatarImage.setStyle("-fx-background-radius: 50%; -fx-border-radius: 50%;");
                
                String avatarUrl = ImageUtil.getFullImageUrl(user.getAvatar());
                try {
                    avatarImage.setImage(ImageUtil.loadImage(avatarUrl, true));
                    javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(20, 20, 20);
                    avatarImage.setClip(clip);
                    avatarContainer.getChildren().add(avatarImage);
                } catch (Exception e) {
                    Label avatarLabel = new Label();
                    avatarLabel.getStyleClass().add("avatar-placeholder");
                    avatarLabel.setStyle("-fx-background-radius: 50%; " +
                        "-fx-min-width: 40px; -fx-min-height: 40px; -fx-max-width: 40px; -fx-max-height: 40px; " +
                        "-fx-alignment: center; -fx-font-size: 18px; -fx-font-weight: bold;");
                    if (user.getUsername() != null && !user.getUsername().isEmpty()) {
                        avatarLabel.setText(user.getUsername().substring(0, 1).toUpperCase());
                    } else {
                        avatarLabel.setText("?");
                    }
                    avatarContainer.getChildren().add(avatarLabel);
                }
            } else {
                String placeholderUrl = "https://ui-avatars.com/api/?name=" + 
                    (user.getUsername() != null ? user.getUsername() : "User") + 
                    "&background=7c3aed&color=fff&size=128";
                
                ImageView avatarImage = new ImageView();
                avatarImage.setFitWidth(40);
                avatarImage.setFitHeight(40);
                avatarImage.setPreserveRatio(false);
                
                try {
                    avatarImage.setImage(ImageUtil.loadImage(placeholderUrl, true));
                    javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(20, 20, 20);
                    avatarImage.setClip(clip);
                    avatarContainer.getChildren().add(avatarImage);
                } catch (Exception e) {
                    Label avatarLabel = new Label();
                    avatarLabel.getStyleClass().add("avatar-placeholder");
                    avatarLabel.setStyle("-fx-background-radius: 50%; " +
                        "-fx-min-width: 40px; -fx-min-height: 40px; -fx-max-width: 40px; -fx-max-height: 40px; " +
                        "-fx-alignment: center; -fx-font-size: 18px; -fx-font-weight: bold;");
                    if (user.getUsername() != null && !user.getUsername().isEmpty()) {
                        avatarLabel.setText(user.getUsername().substring(0, 1).toUpperCase());
                    } else {
                        avatarLabel.setText("?");
                    }
                    avatarContainer.getChildren().add(avatarLabel);
                }
            }
            
            VBox userInfo = new VBox(5);
            
            String displayText;
            if (user.getDisplayName() != null && !user.getDisplayName().trim().isEmpty()) {
                displayText = user.getDisplayName() + " (" + user.getUsername() + ")";
            } else {
                displayText = user.getUsername();
            }
            
            Label usernameLabel = new Label(displayText);
            usernameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
            
            Label emailLabel = new Label(user.getEmail());
            emailLabel.getStyleClass().add("text-muted");
            emailLabel.setStyle("-fx-font-size: 12px;");
            
            userInfo.getChildren().addAll(usernameLabel, emailLabel);
            
            Label roleLabel = new Label(user.getRole());
            roleLabel.getStyleClass().add("badge");
            String roleColor = user.getRole().equals("ADMIN") 
                ? "-fx-background-color: #ede9fe; -fx-text-fill: #5b21b6;" 
                : user.getRole().equals("BANNED")
                ? "-fx-background-color: #fee2e2; -fx-text-fill: #dc2626;"
                : "-fx-background-color: #d1fae5; -fx-text-fill: #065f46;";
            roleLabel.setStyle(roleColor);
            
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            
            headerRow.getChildren().addAll(avatarContainer, userInfo, spacer, roleLabel);
            
            HBox actionsRow = new HBox(10);
            actionsRow.setAlignment(Pos.CENTER_LEFT);
            
            Button viewButton = new Button("Zobacz");
            viewButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.EYE));
            viewButton.getStyleClass().add("btn-outline");
            viewButton.setOnAction(e -> StoryVerseClientApp.showProfileView(user.getUsername()));
            
            Button editButton = new Button("Edytuj");
            editButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.PENCIL));
            editButton.getStyleClass().add("btn-outline");
            editButton.setOnAction(e -> showEditUserDialog(user));
            
            Button resetPasswordButton = new Button("Resetuj");
            resetPasswordButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.KEY));
            resetPasswordButton.getStyleClass().add("btn-outline");
            resetPasswordButton.setOnAction(e -> showResetPasswordDialog(user));
            
            Button banButton = new Button(user.isBanned() ? "Odbanuj" : "Zbanuj");
            banButton.setGraphic(IconHelper.createIcon(user.isBanned() ? FontAwesomeIcon.UNLOCK : FontAwesomeIcon.LOCK));
            banButton.getStyleClass().add("btn-secondary");
            banButton.setOnAction(e -> toggleBanUser(user));
            
            actionsRow.getChildren().addAll(viewButton, editButton, resetPasswordButton, banButton);
            
            if (!user.getRole().equals("ADMIN")) {
                Button deleteButton = new Button("Usuń");
                deleteButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.TRASH));
                deleteButton.getStyleClass().addAll("btn-ghost", "btn-danger");
                deleteButton.setOnAction(e -> deleteUser(user));
                actionsRow.getChildren().add(deleteButton);
            }
            
            card.getChildren().addAll(headerRow, actionsRow);
            setGraphic(card);
        }
    }

    private class StoryAdminCell extends ListCell<Story> {
        @Override
        protected void updateItem(Story story, boolean empty) {
            super.updateItem(story, empty);
            setStyle("-fx-background-color: transparent;");
            
            if (empty || story == null) {
                setGraphic(null);
                return;
            }
            
            VBox card = new VBox(12);
            card.setPadding(new Insets(15));
            card.getStyleClass().add("card");
            
            Label titleLabel = new Label(story.getTitle());
            titleLabel.setGraphic(IconHelper.createIcon(FontAwesomeIcon.BOOK));
            titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
            
            String authorName = "Nieznany";
            if (story.getAuthorDisplayName() != null && !story.getAuthorDisplayName().trim().isEmpty()) {
                authorName = story.getAuthorDisplayName();
            } else if (story.getAuthorName() != null && !story.getAuthorName().trim().isEmpty()) {
                authorName = story.getAuthorName();
            }
            
            Label authorLabel = new Label("Autor: " + authorName);
            authorLabel.getStyleClass().add("text-muted");
            
            HBox actionsRow = new HBox(10);
            actionsRow.setAlignment(Pos.CENTER_LEFT);
            
            Button viewButton = new Button("👁 Zobacz");
            viewButton.getStyleClass().add("btn-outline");
            viewButton.setOnAction(e -> StoryVerseClientApp.showStoryDetailView(story));
            
            Button visibilityButton = new Button(story.getVisibility().equals("public_") 
                ? "🔒 Ustaw prywatne" : "🔓 Ustaw publiczne");
            visibilityButton.getStyleClass().add("btn-secondary");
            visibilityButton.setOnAction(e -> toggleStoryVisibility(story));
            
            Button deleteButton = new Button("🗑 Usuń");
            deleteButton.getStyleClass().addAll("btn-ghost", "btn-danger");
            deleteButton.setOnAction(e -> deleteStory(story));
            
            actionsRow.getChildren().addAll(viewButton, visibilityButton, deleteButton);
            
            card.getChildren().addAll(titleLabel, authorLabel, actionsRow);
            setGraphic(card);
        }
    }

    private class AnnouncementCell extends ListCell<JsonObject> {
        @Override
        protected void updateItem(JsonObject announcement, boolean empty) {
            super.updateItem(announcement, empty);
            setStyle("-fx-background-color: transparent;");
            
            if (empty || announcement == null) {
                setGraphic(null);
                return;
            }
            
            VBox card = new VBox(10);
            card.setPadding(new Insets(15));
            card.getStyleClass().add("card");
            card.setStyle("-fx-border-color: #e2e8f0;");
            
            HBox headerRow = new HBox(15);
            headerRow.setAlignment(Pos.CENTER_LEFT);
            
            Label titleLabel = new Label(announcement.get("title").getAsString());
            titleLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");
            
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            
            Button deleteButton = new Button();
            deleteButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.TRASH));
            deleteButton.getStyleClass().addAll("btn-ghost", "btn-danger");
            deleteButton.setOnAction(e -> deleteAnnouncement(announcement.get("id").getAsString()));
            
            headerRow.getChildren().addAll(titleLabel, spacer, deleteButton);
            
            Label contentLabel = new Label(announcement.get("content").getAsString());
            contentLabel.getStyleClass().add("text-muted");
            contentLabel.setWrapText(true);
            
            String dateStr = announcement.get("createdAt").getAsString();
            String formattedDate = dateStr;
            try {
                LocalDateTime dateTime = LocalDateTime.parse(dateStr);
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
                formattedDate = dateTime.format(formatter);
            } catch (Exception e) {
                formattedDate = dateStr.replace("T", " ").substring(0, Math.min(16, dateStr.length()));
            }
            
            Label dateLabel = new Label("📅 " + formattedDate);
            dateLabel.getStyleClass().add("text-muted");
            dateLabel.setStyle("-fx-font-size: 11px;");
            
            card.getChildren().addAll(headerRow, contentLabel, dateLabel);
            setGraphic(card);
        }
    }

    private void showEditUserDialog(User user) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Edytuj użytkownika");
        
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.getStyleClass().add("background");
        
        Label title = new Label("Edytuj użytkownika");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        VBox infoBox = new VBox(5);
        infoBox.getStyleClass().add("card");
        infoBox.setStyle("-fx-padding: 15; -fx-background-radius: 8;");
        
        Label idLabel = new Label("ID: " + user.getId());
        idLabel.getStyleClass().add("text-muted");
        idLabel.setStyle("-fx-font-size: 12px;");
        
        Label registeredLabel = new Label("Data rejestracji: " + (user.getCreatedAt() != null ? user.getCreatedAt().toString() : "N/A"));
        registeredLabel.getStyleClass().add("text-muted");
        registeredLabel.setStyle("-fx-font-size: 12px;");
        
        Label statusLabel = new Label("Status: " + (user.isBanned() ? "Zbanowany" : "Aktywny"));
        statusLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (user.isBanned() ? "#dc2626" : "#10b981") + ";");
        
        infoBox.getChildren().addAll(idLabel, registeredLabel, statusLabel);
        
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(15);
        
        Label usernameLabel = new Label("Nazwa użytkownika *");
        usernameLabel.getStyleClass().add("form-label");
        usernameLabel.setStyle("-fx-font-size: 14px;");
        TextField usernameField = new TextField(user.getUsername());
        usernameField.getStyleClass().add("text-field");
        usernameField.setStyle("-fx-padding: 10;");
        usernameField.setPromptText("Nazwa użytkownika");
        
        Label emailLabel = new Label("Email *");
        emailLabel.getStyleClass().add("form-label");
        emailLabel.setStyle("-fx-font-size: 14px;");
        TextField emailField = new TextField(user.getEmail());
        emailField.getStyleClass().add("text-field");
        emailField.setStyle("-fx-padding: 10;");
        emailField.setPromptText("Email");
        
        Label displayNameLabel = new Label("Wyświetlana nazwa");
        displayNameLabel.getStyleClass().add("form-label");
        displayNameLabel.setStyle("-fx-font-size: 14px;");
        TextField displayNameField = new TextField(user.getDisplayName() != null ? user.getDisplayName() : "");
        displayNameField.getStyleClass().add("text-field");
        displayNameField.setStyle("-fx-padding: 10;");
        displayNameField.setPromptText("Wyświetlana nazwa");
        
        Label bioLabel = new Label("Bio");
        bioLabel.getStyleClass().add("form-label");
        bioLabel.setStyle("-fx-font-size: 14px;");
        TextArea bioArea = new TextArea(user.getBio() != null ? user.getBio() : "");
        bioArea.getStyleClass().add("text-area");
        bioArea.setStyle("-fx-padding: 10;");
        bioArea.setPromptText("Bio");
        bioArea.setPrefRowCount(3);
        bioArea.setWrapText(true);
        
        Label roleLabel = new Label("Rola");
        roleLabel.getStyleClass().add("form-label");
        roleLabel.setStyle("-fx-font-size: 14px;");
        ComboBox<String> roleCombo = new ComboBox<>();
        roleCombo.getItems().addAll("USER", "ADMIN", "BANNED");
        roleCombo.setValue(user.getRole() != null ? user.getRole() : "USER");
        roleCombo.getStyleClass().add("combo-box");
        roleCombo.setStyle("-fx-padding: 10;");
        
        form.add(usernameLabel, 0, 0);
        form.add(usernameField, 0, 1);
        form.add(emailLabel, 0, 2);
        form.add(emailField, 0, 3);
        form.add(displayNameLabel, 0, 4);
        form.add(displayNameField, 0, 5);
        form.add(bioLabel, 0, 6);
        form.add(bioArea, 0, 7);
        form.add(roleLabel, 0, 8);
        form.add(roleCombo, 0, 9);
        
        GridPane.setHgrow(usernameField, Priority.ALWAYS);
        GridPane.setHgrow(emailField, Priority.ALWAYS);
        GridPane.setHgrow(displayNameField, Priority.ALWAYS);
        GridPane.setHgrow(bioArea, Priority.ALWAYS);
        GridPane.setHgrow(roleCombo, Priority.ALWAYS);
        
        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        Button cancelBtn = new Button("Anuluj");
        cancelBtn.getStyleClass().add("btn-outline");
        cancelBtn.setStyle("-fx-padding: 10 20; -fx-font-size: 14px;");
        cancelBtn.setOnAction(e -> dialog.close());
        
        Button saveBtn = new Button("Zapisz zmiany");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setStyle("-fx-padding: 10 20; -fx-font-size: 14px;");
        saveBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            
            if (username.isEmpty() || email.isEmpty()) {
                showError("Nazwa użytkownika i email są wymagane");
                return;
            }
            
            new Thread(() -> {
                try {
                    Map<String, Object> userData = new HashMap<>();
                    userData.put("username", username);
                    userData.put("email", email);
                    userData.put("displayName", displayNameField.getText().trim());
                    userData.put("bio", bioArea.getText().trim());
                    userData.put("role", roleCombo.getValue());
                    
                    apiService.updateUser(user.getId(), userData);
                    
                    Platform.runLater(() -> {
                        showSuccess("Użytkownik zaktualizowany pomyślnie");
                        dialog.close();
                        loadUsers();
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> showError("Błąd aktualizacji użytkownika: " + ex.getMessage()));
                }
            }).start();
        });
        
        buttons.getChildren().addAll(cancelBtn, saveBtn);
        
        content.getChildren().addAll(title, infoBox, form, buttons);
        
        Scene scene = new Scene(content, 500, 750);
        scene.getStylesheets().add(getClass().getResource("/styles/app-styles.css").toExternalForm());
        if (ThemeManager.getInstance().isDarkMode()) {
            scene.getRoot().getStyleClass().add("dark-theme");
        }
        dialog.setScene(scene);
        dialog.show();
    }
    
    private void showResetPasswordDialog(User user) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle("Resetuj hasło");
        
        VBox content = new VBox(20);
        content.setPadding(new Insets(30));
        content.getStyleClass().add("background");
        
        Label title = new Label("Resetuj hasło dla: " + user.getUsername());
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        VBox formBox = new VBox(15);
        
        Label newPasswordLabel = new Label("Nowe hasło");
        newPasswordLabel.getStyleClass().add("form-label");
        newPasswordLabel.setStyle("-fx-font-size: 14px;");
        
        HBox newPasswordBox = new HBox(5);
        PasswordField newPasswordField = new PasswordField();
        newPasswordField.getStyleClass().add("text-field");
        newPasswordField.setStyle("-fx-padding: 10;");
        newPasswordField.setPromptText("Wprowadź nowe hasło");
        HBox.setHgrow(newPasswordField, Priority.ALWAYS);
        
        TextField newPasswordVisible = new TextField();
        newPasswordVisible.getStyleClass().add("text-field");
        newPasswordVisible.setStyle("-fx-padding: 10;");
        newPasswordVisible.setPromptText("Wprowadź nowe hasło");
        newPasswordVisible.setVisible(false);
        newPasswordVisible.setManaged(false);
        HBox.setHgrow(newPasswordVisible, Priority.ALWAYS);
        
        newPasswordField.textProperty().bindBidirectional(newPasswordVisible.textProperty());
        
        Button toggleNewBtn = new Button();
        toggleNewBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.EYE));
        toggleNewBtn.getStyleClass().add("btn-outline");
        toggleNewBtn.setStyle("-fx-padding: 10;");
        toggleNewBtn.setOnAction(e -> {
            boolean showing = newPasswordVisible.isVisible();
            newPasswordVisible.setVisible(!showing);
            newPasswordVisible.setManaged(!showing);
            newPasswordField.setVisible(showing);
            newPasswordField.setManaged(showing);
        });
        
        newPasswordBox.getChildren().addAll(newPasswordField, newPasswordVisible, toggleNewBtn);
        
        Label confirmPasswordLabel = new Label("Potwierdź hasło");
        confirmPasswordLabel.getStyleClass().add("form-label");
        confirmPasswordLabel.setStyle("-fx-font-size: 14px;");
        
        HBox confirmPasswordBox = new HBox(5);
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.getStyleClass().add("text-field");
        confirmPasswordField.setStyle("-fx-padding: 10;");
        confirmPasswordField.setPromptText("Potwierdź nowe hasło");
        HBox.setHgrow(confirmPasswordField, Priority.ALWAYS);
        
        TextField confirmPasswordVisible = new TextField();
        confirmPasswordVisible.getStyleClass().add("text-field");
        confirmPasswordVisible.setStyle("-fx-padding: 10;");
        confirmPasswordVisible.setPromptText("Potwierdź nowe hasło");
        confirmPasswordVisible.setVisible(false);
        confirmPasswordVisible.setManaged(false);
        HBox.setHgrow(confirmPasswordVisible, Priority.ALWAYS);
        
        confirmPasswordField.textProperty().bindBidirectional(confirmPasswordVisible.textProperty());
        
        Button toggleConfirmBtn = new Button();
        toggleConfirmBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.EYE));
        toggleConfirmBtn.getStyleClass().add("btn-outline");
        toggleConfirmBtn.setStyle("-fx-padding: 10;");
        toggleConfirmBtn.setOnAction(e -> {
            boolean showing = confirmPasswordVisible.isVisible();
            confirmPasswordVisible.setVisible(!showing);
            confirmPasswordVisible.setManaged(!showing);
            confirmPasswordField.setVisible(showing);
            confirmPasswordField.setManaged(showing);
        });
        
        confirmPasswordBox.getChildren().addAll(confirmPasswordField, confirmPasswordVisible, toggleConfirmBtn);
        
        VBox strengthBox = new VBox(5);
        Label strengthLabel = new Label("Siła hasła: 0%");
        strengthLabel.getStyleClass().add("text-muted");
        strengthLabel.setStyle("-fx-font-size: 12px;");
        
        ProgressBar strengthBar = new ProgressBar(0);
        strengthBar.setPrefWidth(Double.MAX_VALUE);
        strengthBar.setStyle("-fx-accent: #dc2626;");
        
        strengthBox.getChildren().addAll(strengthLabel, strengthBar);
        
        VBox requirementsBox = new VBox(5);
        requirementsBox.getStyleClass().add("card");
        requirementsBox.setStyle("-fx-padding: 15; -fx-background-radius: 8;");
        
        Label requirementsTitle = new Label("Wymagania hasła:");
        requirementsTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
        
        Label req1 = new Label("Minimum 12 znaków");
        req1.setStyle("-fx-font-size: 12px; -fx-text-fill: #dc2626;");
        
        Label req2 = new Label("Jedna wielka litera");
        req2.setStyle("-fx-font-size: 12px; -fx-text-fill: #dc2626;");
        
        Label req3 = new Label("Jedna mała litera");
        req3.setStyle("-fx-font-size: 12px; -fx-text-fill: #dc2626;");
        
        Label req4 = new Label("Jedna cyfra");
        req4.setStyle("-fx-font-size: 12px; -fx-text-fill: #dc2626;");
        
        Label req5 = new Label("Jeden znak specjalny");
        req5.setStyle("-fx-font-size: 12px; -fx-text-fill: #dc2626;");
        
        requirementsBox.getChildren().addAll(requirementsTitle, req1, req2, req3, req4, req5);
        
        newPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
            int strength = calculatePasswordStrength(newVal);
            double progress = strength / 100.0;
            strengthBar.setProgress(progress);
            strengthLabel.setText("Siła hasła: " + strength + "%");
            
            if (strength < 40) {
                strengthBar.setStyle("-fx-accent: #dc2626;");
            } else if (strength < 70) {
                strengthBar.setStyle("-fx-accent: #f59e0b;");
            } else {
                strengthBar.setStyle("-fx-accent: #10b981;");
            }
            
            req1.setText("Minimum 12 znaków");
            req1.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (newVal.length() >= 12 ? "#10b981" : "#dc2626") + ";");
            
            req2.setText("Jedna wielka litera");
            req2.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (newVal.matches(".*[A-Z].*") ? "#10b981" : "#dc2626") + ";");
            
            req3.setText("Jedna mała litera");
            req3.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (newVal.matches(".*[a-z].*") ? "#10b981" : "#dc2626") + ";");
            
            req4.setText("Jedna cyfra");
            req4.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (newVal.matches(".*[0-9].*") ? "#10b981" : "#dc2626") + ";");
            
            req5.setText("Jeden znak specjalny");
            req5.setStyle("-fx-font-size: 12px; -fx-text-fill: " + (newVal.matches(".*[!@#$%^&*(),.?\":{}|<>].*") ? "#10b981" : "#dc2626") + ";");
        });
        
        formBox.getChildren().addAll(
            newPasswordLabel, newPasswordBox,
            confirmPasswordLabel, confirmPasswordBox,
            strengthBox, requirementsBox
        );
        
        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        
        Button cancelBtn = new Button("Anuluj");
        cancelBtn.getStyleClass().add("btn-outline");
        cancelBtn.setStyle("-fx-padding: 10 20; -fx-font-size: 14px;");
        cancelBtn.setOnAction(e -> dialog.close());
        
        Button saveBtn = new Button("Resetuj hasło");
        saveBtn.getStyleClass().add("btn-primary");
        saveBtn.setStyle("-fx-padding: 10 20; -fx-font-size: 14px;");
        saveBtn.setOnAction(e -> {
            String newPassword = newPasswordField.getText();
            String confirmPassword = confirmPasswordField.getText();
            
            if (newPassword.isEmpty()) {
                showError("Hasło nie może być puste");
                return;
            }
            
            if (calculatePasswordStrength(newPassword) < 80) {
                showError("Hasło jest zbyt słabe. Upewnij się, że spełnia wszystkie wymagania.");
                return;
            }
            
            if (!newPassword.equals(confirmPassword)) {
                showError("Hasła nie są identyczne");
                return;
            }
            
            new Thread(() -> {
                try {
                    String encryptedPassword = com.storyverse.client.utils.PasswordUtils.encryptPassword(newPassword);
                    apiService.resetUserPassword(user.getId(), encryptedPassword);
                    
                    Platform.runLater(() -> {
                        showSuccess("Hasło zostało zresetowane pomyślnie");
                        dialog.close();
                    });
                } catch (Exception ex) {
                    Platform.runLater(() -> showError("Błąd resetowania hasła: " + ex.getMessage()));
                }
            }).start();
        });
        
        buttons.getChildren().addAll(cancelBtn, saveBtn);
        
        content.getChildren().addAll(title, formBox, buttons);
        
        Scene scene = new Scene(content, 500, 650);
        scene.getStylesheets().add(getClass().getResource("/styles/app-styles.css").toExternalForm());
        if (ThemeManager.getInstance().isDarkMode()) {
            scene.getRoot().getStyleClass().add("dark-theme");
        }
        dialog.setScene(scene);
        dialog.show();
    }
    
    private int calculatePasswordStrength(String password) {
        int strength = 0;
        
        if (password.length() >= 12) strength += 20;
        if (password.length() >= 16) strength += 10;
        if (password.matches(".*[A-Z].*")) strength += 20;
        if (password.matches(".*[a-z].*")) strength += 20;
        if (password.matches(".*[0-9].*")) strength += 15;
        if (password.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) strength += 15;
        
        return Math.min(strength, 100);
    }
    
    private void toggleBanUser(User user) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Potwierdzenie");
        confirmation.setHeaderText(user.isBanned() ? "Odbanować użytkownika?" : "Zbanować użytkownika?");
        confirmation.setContentText("Czy na pewno chcesz " + (user.isBanned() ? "odbanować" : "zbanować") + " użytkownika " + user.getUsername() + "?");
        ThemeManager.getInstance().applyThemeToDialog(confirmation);
        
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                new Thread(() -> {
                    try {
                        if (user.isBanned()) {
                            apiService.unbanUser(user.getId());
                            Platform.runLater(() -> showSuccess("Użytkownik odbanowany"));
                        } else {
                            apiService.banUser(user.getId());
                            Platform.runLater(() -> showSuccess("Użytkownik zbanowany"));
                        }
                        Platform.runLater(this::loadUsers);
                    } catch (Exception e) {
                        Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
                    }
                }).start();
            }
        });
    }

    private void deleteUser(User user) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Potwierdzenie");
        confirmation.setHeaderText("Usunąć użytkownika?");
        confirmation.setContentText("Czy na pewno chcesz usunąć użytkownika " + user.getUsername() + "? Ta operacja jest nieodwracalna!");
        ThemeManager.getInstance().applyThemeToDialog(confirmation);
        
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                new Thread(() -> {
                    try {
                        apiService.deleteUser(user.getId());
                        Platform.runLater(() -> {
                            showSuccess("Użytkownik usunięty");
                            loadUsers();
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
                    }
                }).start();
            }
        });
    }

    private void toggleStoryVisibility(Story story) {
        String newVisibility = story.getVisibility().equals("public_") ? "private_" : "public_";
        
        new Thread(() -> {
            try {
                apiService.updateStoryVisibility(story.getId(), newVisibility);
                Platform.runLater(() -> {
                    showSuccess("Widoczność zmieniona");
                    loadStories();
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
            }
        }).start();
    }

    private void deleteStory(Story story) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Potwierdzenie");
        confirmation.setHeaderText("Usunąć opowiadanie?");
        confirmation.setContentText("Czy na pewno chcesz usunąć opowiadanie \"" + story.getTitle() + "\"? Ta operacja jest nieodwracalna!");
        ThemeManager.getInstance().applyThemeToDialog(confirmation);
        
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                new Thread(() -> {
                    try {
                        apiService.deleteStoryAdmin(story.getId());
                        Platform.runLater(() -> {
                            showSuccess("Opowiadanie usunięte");
                            loadStories();
                        });
                    } catch (Exception e) {
                        Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
                    }
                }).start();
            }
        });
    }

    private void deleteAnnouncement(String id) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Potwierdzenie");
        confirmation.setHeaderText("Usunąć ogłoszenie?");
        confirmation.setContentText("Czy na pewno chcesz usunąć to ogłoszenie?");
        ThemeManager.getInstance().applyThemeToDialog(confirmation);
        
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                new Thread(() -> {
                    try {
                        apiService.deleteAnnouncement(id);
                        Platform.runLater(() -> {
                            showSuccess("Ogłoszenie usunięte");
                            loadAnnouncements();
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

    private String getPolishMonthName(int month) {
        switch (month) {
            case 1: return "Styczeń";
            case 2: return "Luty";
            case 3: return "Marzec";
            case 4: return "Kwiecień";
            case 5: return "Maj";
            case 6: return "Czerwiec";
            case 7: return "Lipiec";
            case 8: return "Sierpień";
            case 9: return "Wrzesień";
            case 10: return "Październik";
            case 11: return "Listopad";
            case 12: return "Grudzień";
            default: return "";
        }
    }

    private LocalDate parseEnglishMonth(String monthStr) {
        // Extract year if present (e.g., "JUNE 2025" or just "JUNE")
        String[] parts = monthStr.trim().split("\\s+");
        String monthName = parts[0].toUpperCase();
        int year = parts.length > 1 ? Integer.parseInt(parts[1]) : LocalDate.now().getYear();
        
        int monthNumber;
        switch (monthName) {
            case "JANUARY": monthNumber = 1; break;
            case "FEBRUARY": monthNumber = 2; break;
            case "MARCH": monthNumber = 3; break;
            case "APRIL": monthNumber = 4; break;
            case "MAY": monthNumber = 5; break;
            case "JUNE": monthNumber = 6; break;
            case "JULY": monthNumber = 7; break;
            case "AUGUST": monthNumber = 8; break;
            case "SEPTEMBER": monthNumber = 9; break;
            case "OCTOBER": monthNumber = 10; break;
            case "NOVEMBER": monthNumber = 11; break;
            case "DECEMBER": monthNumber = 12; break;
            default: throw new IllegalArgumentException("Unknown month: " + monthName);
        }
        
        return LocalDate.of(year, monthNumber, 1);
    }

    public VBox getView() {
        return this;
    }
}
