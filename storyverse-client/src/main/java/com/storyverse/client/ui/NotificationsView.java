package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.Announcement;
import com.storyverse.client.model.Notification;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.IconHelper;
import com.storyverse.client.utils.ThemeManager;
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
import java.time.temporal.ChronoUnit;
import java.util.List;

public class NotificationsView extends BorderPane {
    private ApiService apiService;
    private VBox contentArea;
    private VBox announcementsSection;
    private VBox notificationsSection;
    private int currentPage = 0;
    private int totalPages = 0;
    private int pageSize = 20;
    private Label pageInfoLabel;

    public NotificationsView() {
        this.apiService = StoryVerseClientApp.getApiService();
        
        setPadding(new Insets(20));
        
        createView();
        loadData();
    }

    private void createView() {
        contentArea = new VBox(24);
        contentArea.setPadding(new Insets(20));
        
        ScrollPane scrollPane = new ScrollPane(contentArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        setCenter(scrollPane);
        
        HBox headerBox = new HBox(15);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Button backButton = new Button("Powrót");
        backButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT));
        backButton.getStyleClass().add("btn-secondary");
        backButton.setOnAction(e -> StoryVerseClientApp.showMainView());
        
        Label titleLabel = IconHelper.createLabel(FontAwesomeIcon.BELL_ALT, "Powiadomienia", "24");
        titleLabel.getStyleClass().add("heading-1");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button markAllReadButton = new Button("Oznacz wszystkie");
        markAllReadButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.CHECK));
        markAllReadButton.getStyleClass().add("btn-secondary");
        markAllReadButton.setOnAction(e -> markAllAsRead());
        
        headerBox.getChildren().addAll(backButton, titleLabel, spacer, markAllReadButton);
        
        announcementsSection = new VBox(15);
        
        notificationsSection = new VBox(15);
        
        contentArea.getChildren().addAll(headerBox, announcementsSection, notificationsSection);
    }

    private void loadData() {
        ProgressIndicator loadingIndicator = new ProgressIndicator();
        loadingIndicator.setMaxSize(40, 40);
        VBox loadingBox = new VBox(loadingIndicator);
        loadingBox.setAlignment(Pos.CENTER);
        loadingBox.setPadding(new Insets(60));
        
        announcementsSection.getChildren().clear();
        notificationsSection.getChildren().clear();
        notificationsSection.getChildren().add(loadingBox);
        
        new Thread(() -> {
            try {
                List<Announcement> announcements = apiService.getActiveAnnouncements();
                
                List<Notification> notifications = apiService.getMyNotifications(currentPage, pageSize);
                
                Platform.runLater(() -> {
                    displayAnnouncements(announcements);
                    displayNotifications(notifications);
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd ładowania danych: " + e.getMessage()));
            }
        }).start();
    }
    
    private void displayAnnouncements(List<Announcement> announcements) {
        announcementsSection.getChildren().clear();
        
        if (announcements == null || announcements.isEmpty()) {
            return;
        }
        
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Label headerIcon = IconHelper.createIconLabel(FontAwesomeIcon.BULLHORN, "18");
        
        Label headerLabel = new Label("Ogłoszenia");
        headerLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        headerLabel.getStyleClass().add("text-primary");
        
        headerBox.getChildren().addAll(headerIcon, headerLabel);
        announcementsSection.getChildren().add(headerBox);
        
        VBox cardsBox = new VBox(12);
        for (Announcement announcement : announcements) {
            cardsBox.getChildren().add(createAnnouncementCard(announcement));
        }
        announcementsSection.getChildren().add(cardsBox);
    }
    
    private VBox createAnnouncementCard(Announcement announcement) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(16));
        card.getStyleClass().addAll("card", "announcement-card");
        
        HBox contentBox = new HBox(15);
        contentBox.setAlignment(Pos.TOP_LEFT);
        
        Label iconLabel = IconHelper.createIconLabel(FontAwesomeIcon.BULLHORN, "24");
        
        VBox textBox = new VBox(8);
        HBox.setHgrow(textBox, Priority.ALWAYS);
        
        Label titleLabel = new Label(announcement.getTitle());
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        titleLabel.getStyleClass().add("text-primary");
        titleLabel.setWrapText(true);
        
        Label contentLabel = new Label(announcement.getContent());
        contentLabel.setWrapText(true);
        contentLabel.getStyleClass().add("text-secondary");
        contentLabel.setStyle("-fx-font-size: 14px;");
        
        Label dateLabel = new Label(formatAnnouncementDate(announcement.getCreatedAt()));
        dateLabel.getStyleClass().add("text-muted");
        dateLabel.setStyle("-fx-font-size: 12px;");
        
        textBox.getChildren().addAll(titleLabel, contentLabel, dateLabel);
        contentBox.getChildren().addAll(iconLabel, textBox);
        card.getChildren().add(contentBox);
        
        return card;
    }
    
    private void displayNotifications(List<Notification> notifications) {
        notificationsSection.getChildren().clear();
        
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Label headerIcon = IconHelper.createIconLabel(FontAwesomeIcon.BELL_ALT, "18");
        Label headerLabel = new Label("Twoje powiadomienia");
        headerLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        headerLabel.getStyleClass().add("text-primary");
        
        headerBox.getChildren().addAll(headerIcon, headerLabel);
        notificationsSection.getChildren().add(headerBox);
        
        if (notifications == null || notifications.isEmpty()) {
            VBox emptyBox = new VBox(15);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPadding(new Insets(40));
            emptyBox.getStyleClass().add("card");
            
            Label emptyIcon = IconHelper.createIconLabel(FontAwesomeIcon.BELL_ALT, "48");
            
            Label emptyTitle = new Label("Brak powiadomień");
            emptyTitle.setFont(Font.font("System", FontWeight.BOLD, 18));
            emptyTitle.getStyleClass().add("text-primary");
            
            Label emptyText = new Label("Tutaj zobaczysz powiadomienia o komentarzach, ocenach i nowych obserwujących");
            emptyText.getStyleClass().add("text-muted");
            emptyText.setWrapText(true);
            emptyText.setMaxWidth(400);
            emptyText.setStyle("-fx-text-alignment: center;");
            
            emptyBox.getChildren().addAll(emptyIcon, emptyTitle, emptyText);
            notificationsSection.getChildren().add(emptyBox);
        } else {
            VBox cardsBox = new VBox(12);
            for (Notification notification : notifications) {
                cardsBox.getChildren().add(createNotificationCard(notification));
            }
            notificationsSection.getChildren().add(cardsBox);
            
            if (notifications.size() >= pageSize) {
                notificationsSection.getChildren().add(createPaginationControls());
            }
        }
    }

    private void markAsRead(Notification notification) {
        if (notification.isRead()) {
            return;
        }
        
        new Thread(() -> {
            try {
                apiService.markNotificationAsRead(notification.getId());
                Platform.runLater(() -> {
                    notification.setRead(true);
                    loadData(); // Refresh to update display
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
            }
        }).start();
    }
    
    private void deleteNotification(Notification notification) {
        new Thread(() -> {
            try {
                apiService.deleteNotification(notification.getId());
                Platform.runLater(() -> {
                    showSuccess("Powiadomienie usunięte");
                    loadData(); // Refresh to update display
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
            }
        }).start();
    }

    private void markAllAsRead() {
        new Thread(() -> {
            try {
                apiService.markAllNotificationsAsRead();
                Platform.runLater(() -> {
                    showSuccess("Wszystkie powiadomienia oznaczone jako przeczytane");
                    loadData();
                });
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
            }
        }).start();
    }

    private VBox createNotificationCard(Notification notification) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(16));
        card.getStyleClass().add("card");
        
        if (!notification.isRead()) {
            card.getStyleClass().add("notification-unread");
        }
        
        HBox contentBox = new HBox(15);
        contentBox.setAlignment(Pos.TOP_LEFT);
        
        FontAwesomeIcon icon = getNotificationFAIcon(notification.getType());
        Label iconLabel = IconHelper.createIconLabel(icon, "20");
        iconLabel.getStyleClass().add("notification-icon");
        
        VBox textBox = new VBox(6);
        HBox.setHgrow(textBox, Priority.ALWAYS);
        
        Label messageLabel = new Label(notification.getMessage());
        messageLabel.setWrapText(true);
        messageLabel.getStyleClass().add("text-primary");
        String baseMsgStyle = "-fx-font-size: 14px; " + 
                            (!notification.isRead() ? "-fx-font-weight: 600;" : "");
        messageLabel.setStyle(baseMsgStyle);
        
        textBox.getChildren().add(messageLabel);
        
        Label timeLabel = new Label(formatDate(notification.getCreatedAt()));
        timeLabel.getStyleClass().add("text-muted");
        timeLabel.setStyle("-fx-font-size: 12px;");
        
        textBox.getChildren().add(timeLabel);
        
        HBox actionsBox = new HBox(8);
        actionsBox.setAlignment(Pos.CENTER_RIGHT);
        
        if (hasNotificationLink(notification)) {
            Button goButton = new Button();
            goButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_RIGHT));
            goButton.setTooltip(new Tooltip("Przejdź"));
            goButton.getStyleClass().add("btn-ghost");
            goButton.setStyle("-fx-min-width: 36px; -fx-min-height: 36px; -fx-font-size: 16px; -fx-text-fill: #7c3aed;");
            goButton.setOnAction(e -> {
                e.consume();
                handleNotificationClick(notification);
            });
            actionsBox.getChildren().add(goButton);
        }
        
        if (!notification.isRead()) {
            Button markReadButton = new Button();
            markReadButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.CHECK));
            markReadButton.setTooltip(new Tooltip("Oznacz jako przeczytane"));
            markReadButton.getStyleClass().add("btn-ghost");
            markReadButton.setStyle("-fx-min-width: 36px; -fx-min-height: 36px; -fx-font-size: 16px;");
            markReadButton.setOnAction(e -> {
                e.consume();
                markAsRead(notification);
            });
            actionsBox.getChildren().add(markReadButton);
        }
        
        Button deleteButton = new Button();
        deleteButton.setGraphic(IconHelper.createIcon(FontAwesomeIcon.TRASH));
        deleteButton.setTooltip(new Tooltip("Usuń"));
        deleteButton.getStyleClass().add("btn-ghost");
        deleteButton.setStyle("-fx-min-width: 36px; -fx-min-height: 36px; -fx-font-size: 16px; -fx-text-fill: #dc2626;");
        deleteButton.setOnAction(e -> {
            e.consume();
            deleteNotification(notification);
        });
        actionsBox.getChildren().add(deleteButton);
        
        contentBox.getChildren().addAll(iconLabel, textBox, actionsBox);
        card.getChildren().add(contentBox);
        
        return card;
    }
    
    private boolean hasNotificationLink(Notification notification) {
        String type = notification.getType();
        
        switch (type) {
            case "story_update":
                return (notification.getRelatedChapterId() != null && notification.getRelatedStoryId() != null) ||
                       notification.getRelatedStoryId() != null;
            
            case "comment":
                return notification.getRelatedChapterId() != null && notification.getRelatedStoryId() != null;
            
            case "rating":
                return (notification.getRelatedChapterId() != null && notification.getRelatedStoryId() != null) ||
                       notification.getRelatedStoryId() != null;
            
            case "follow":
                return notification.getRelatedUsername() != null || 
                       extractUsernameFromMessage(notification.getMessage()) != null;
            
            default:
                return false;
        }
    }
    
    private String extractUsernameFromMessage(String message) {
        if (message == null) return null;
        
        java.util.regex.Pattern patternWithParens = java.util.regex.Pattern.compile("\\(([^)]+)\\)\\s+zaczął");
        java.util.regex.Matcher matcherWithParens = patternWithParens.matcher(message);
        if (matcherWithParens.find()) {
            return matcherWithParens.group(1);
        }
        
        java.util.regex.Pattern patternSimple = java.util.regex.Pattern.compile("^(\\S+)\\s+zaczął");
        java.util.regex.Matcher matcherSimple = patternSimple.matcher(message);
        if (matcherSimple.find()) {
            return matcherSimple.group(1);
        }
        
        return null;
    }
    
    private FontAwesomeIcon getNotificationFAIcon(String type) {
        return switch (type) {
            case "rating" -> FontAwesomeIcon.STAR;
            case "comment" -> FontAwesomeIcon.COMMENT;
            case "follow" -> FontAwesomeIcon.USER;
            case "story_update" -> FontAwesomeIcon.BOOK;
            default -> FontAwesomeIcon.BELL_ALT;
        };
    }
    
    private String formatDate(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        
        LocalDateTime now = LocalDateTime.now();
        long minutes = ChronoUnit.MINUTES.between(dateTime, now);
        long hours = ChronoUnit.HOURS.between(dateTime, now);
        long days = ChronoUnit.DAYS.between(dateTime, now);
        
        if (minutes < 1) return "Teraz";
        if (minutes < 60) return minutes + " min temu";
        if (hours < 24) return hours + " godz. temu";
        if (days < 7) return days + " dni temu";
        
        return dateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
    }
    
    private String formatAnnouncementDate(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        
        return dateTime.format(DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", 
            new java.util.Locale("pl", "PL")));
    }
    
    private VBox createPaginationControls() {
        VBox paginationBox = new VBox(10);
        paginationBox.setAlignment(Pos.CENTER);
        paginationBox.setPadding(new Insets(20, 0, 0, 0));
        
        HBox controlsBox = new HBox(10);
        controlsBox.setAlignment(Pos.CENTER);
        
        Button prevBtn = new Button("Poprzednia");
        prevBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_LEFT));
        prevBtn.getStyleClass().add("btn-secondary");
        prevBtn.setDisable(currentPage == 0);
        prevBtn.setOnAction(e -> {
            currentPage--;
            loadData();
        });
        
        Label pageLabel = new Label("Strona " + (currentPage + 1));
        pageLabel.getStyleClass().add("text-secondary");
        pageLabel.setStyle("-fx-font-size: 14px; -fx-padding: 10 20;");
        
        Button nextBtn = new Button("Następna");
        nextBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.ARROW_RIGHT));
        nextBtn.getStyleClass().add("btn-secondary");
        nextBtn.setOnAction(e -> {
            currentPage++;
            loadData();
        });
        
        controlsBox.getChildren().addAll(prevBtn, pageLabel, nextBtn);
        paginationBox.getChildren().add(controlsBox);
        
        return paginationBox;
    }

    private void handleNotificationClick(Notification notification) {
        if (!notification.isRead()) {
            new Thread(() -> {
                try {
                    apiService.markNotificationAsRead(notification.getId());
                    Platform.runLater(() -> {
                        notification.setRead(true);
                    });
                } catch (Exception e) {
                }
            }).start();
        }
        
        String type = notification.getType();
        
        switch (type) {
            case "story_update":
                if (notification.getRelatedChapterId() != null && notification.getRelatedStoryId() != null) {
                    navigateToChapter(notification.getRelatedStoryId(), notification.getRelatedChapterId());
                } else if (notification.getRelatedStoryId() != null) {
                    navigateToStory(notification.getRelatedStoryId());
                }
                break;
            
            case "comment":
                if (notification.getRelatedChapterId() != null && notification.getRelatedStoryId() != null) {
                    navigateToChapter(notification.getRelatedStoryId(), notification.getRelatedChapterId());
                }
                break;
            
            case "rating":
                if (notification.getRelatedChapterId() != null && notification.getRelatedStoryId() != null) {
                    navigateToChapter(notification.getRelatedStoryId(), notification.getRelatedChapterId());
                } else if (notification.getRelatedStoryId() != null) {
                    navigateToStory(notification.getRelatedStoryId());
                }
                break;
            
            case "follow":
                String username = notification.getRelatedUsername();
                if (username == null) {
                    username = extractUsernameFromMessage(notification.getMessage());
                }
                if (username != null) {
                    navigateToProfile(username);
                }
                break;
        }
    }
    
    private void navigateToStory(String storyId) {
        new Thread(() -> {
            try {
                var story = apiService.getStory(storyId);
                Platform.runLater(() -> StoryVerseClientApp.showStoryDetailView(story));
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
            }
        }).start();
    }
    
    private void navigateToChapter(String storyId, String chapterId) {
        new Thread(() -> {
            try {
                var chapter = apiService.getChapter(chapterId);
                Platform.runLater(() -> StoryVerseClientApp.showChapterReadView(chapter, storyId));
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
            }
        }).start();
    }
    
    private void navigateToProfile(String username) {
        new Thread(() -> {
            try {
                var user = apiService.getUserProfile(username);
                Platform.runLater(() -> StoryVerseClientApp.showProfileView(user.getUsername()));
            } catch (Exception e) {
                Platform.runLater(() -> showError("Błąd: " + e.getMessage()));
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

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informacja");
        alert.setHeaderText(null);
        alert.setContentText(message);
        ThemeManager.getInstance().applyThemeToDialog(alert);
        alert.showAndWait();
    }
}
