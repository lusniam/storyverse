package com.storyverse.client.ui;

import com.storyverse.client.StoryVerseClientApp;
import com.storyverse.client.model.Chapter;
import com.storyverse.client.model.Story;
import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.ThemeManager;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.web.WebView;
import javafx.concurrent.Worker;

public class ChapterFormView extends ScrollPane {
    private ApiService apiService;
    private String storyId;
    private Chapter existingChapter;
    private boolean isEditMode;
    
    private TextField titleField;
    private ComboBox<String> visibilityComboBox;
    private WebView contentEditor;
    private Label contentLengthLabel;
    private Label storyTitleLabel;
    private Button saveButton;
    private int currentContentLength = 0;

    public ChapterFormView(String storyId) {
        this(storyId, null);
    }

    public ChapterFormView(String storyId, Chapter chapter) {
        this.apiService = StoryVerseClientApp.getApiService();
        this.storyId = storyId;
        this.existingChapter = chapter;
        this.isEditMode = chapter != null;
        
        setFitToWidth(true);
        
        VBox mainContainer = new VBox();
        mainContainer.setPadding(new Insets(30));
        mainContainer.setMaxWidth(900);
        mainContainer.setAlignment(Pos.TOP_CENTER);
        
        VBox contentBox = new VBox(24);
        contentBox.setMaxWidth(900);
        
        createHeader(contentBox);
        createForm(contentBox);
        
        mainContainer.getChildren().add(contentBox);
        setContent(mainContainer);
        
        loadStoryInfo();
        if (isEditMode) {
            populateForm();
        }
    }

    private void loadStoryInfo() {
        new Thread(() -> {
            try {
                Story story = apiService.getStory(storyId);
                Platform.runLater(() -> {
                    if (story != null && storyTitleLabel != null) {
                        storyTitleLabel.setText("Historia: " + story.getTitle());
                    }
                });
            } catch (Exception e) {
            }
        }).start();
    }

    private void createHeader(VBox container) {
        VBox headerBox = new VBox(12);
        
        Label titleLabel = new Label(isEditMode ? "Edytuj rozdział" : "Nowy rozdział");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 30));
        titleLabel.getStyleClass().add("heading-1");
        
        storyTitleLabel = new Label("Ładowanie...");
        storyTitleLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #6b7280;");
        
        headerBox.getChildren().addAll(titleLabel, storyTitleLabel);
        container.getChildren().add(headerBox);
    }

    private void createForm(VBox container) {
        VBox formCard = new VBox(24);
        formCard.getStyleClass().add("card");
        formCard.setPadding(new Insets(24));
        
        VBox titleBox = new VBox(8);
        Label titleLbl = new Label("Tytuł rozdziału");
        titleLbl.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        
        Label requiredStar = new Label("*");
        requiredStar.setStyle("-fx-text-fill: #ef4444;");
        
        HBox titleLabelBox = new HBox(4);
        titleLabelBox.setAlignment(Pos.CENTER_LEFT);
        titleLabelBox.getChildren().addAll(titleLbl, requiredStar);
        
        titleField = new TextField();
        titleField.setPromptText("Wprowadź tytuł rozdziału");
        titleField.setPrefHeight(45);
        titleField.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; " +
                "-fx-border-color: #d1d5db; -fx-border-width: 1; -fx-font-size: 14px; -fx-padding: 8 12;");
        
        titleBox.getChildren().addAll(titleLabelBox, titleField);
        
        VBox visibilityBox = new VBox(8);
        Label visibilityLbl = new Label("Widoczność rozdziału");
        visibilityLbl.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        
        visibilityComboBox = new ComboBox<>();
        visibilityComboBox.getItems().addAll("Publiczny", "Prywatny");
        visibilityComboBox.setValue("Publiczny");
        visibilityComboBox.setPrefHeight(45);
        visibilityComboBox.setMaxWidth(Double.MAX_VALUE);
        visibilityComboBox.getStyleClass().add("combo-box");
        
        Label visibilityHint = new Label();
        visibilityHint.setWrapText(true);
        visibilityHint.getStyleClass().add("text-muted");
        visibilityHint.setStyle("-fx-font-size: 12px;");
        
        visibilityComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("Prywatny".equals(newVal)) {
                visibilityHint.setText("Rozdział jest ukryty przed czytelnikiami - użyj tego do rozdziałów w trakcie pisania");
            } else {
                visibilityHint.setText("Rozdział jest widoczny dla wszystkich czytelników");
            }
        });
        visibilityHint.setText("Rozdział jest widoczny dla wszystkich czytelników");
        
        visibilityBox.getChildren().addAll(visibilityLbl, visibilityComboBox, visibilityHint);
        
        VBox contentBox = new VBox(0);
        
        HBox contentLabelBox = new HBox(4);
        contentLabelBox.setAlignment(Pos.CENTER_LEFT);
        contentLabelBox.setPadding(new Insets(0, 0, 8, 0));
        
        Label contentLbl = new Label("Treść rozdziału");
        contentLbl.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        
        Label contentRequired = new Label("*");
        contentRequired.setStyle("-fx-text-fill: #ef4444;");
        
        contentLabelBox.getChildren().addAll(contentLbl, contentRequired);
        
        HBox toolbar = new HBox(4);
        toolbar.setPadding(new Insets(8));
        toolbar.getStyleClass().add("card");
        toolbar.setStyle("-fx-background-radius: 8 8 0 0; -fx-border-radius: 8 8 0 0;");
        
        Button boldBtn = createToolbarButton("B", "Pogrubienie", true);
        boldBtn.setOnAction(e -> executeCommand("bold"));
        
        Button italicBtn = createToolbarButton("I", "Kursywa", false);
        italicBtn.setOnAction(e -> executeCommand("italic"));
        
        Region separator1 = new Region();
        separator1.setPrefWidth(1);
        separator1.setPrefHeight(20);
        separator1.getStyleClass().add("text-muted");
        boolean isDarkMode = ThemeManager.getInstance().isDarkMode();
        String sepColor = isDarkMode ? "#6b7280" : "#9ca3af";
        separator1.setStyle("-fx-background-color: " + sepColor + "; -fx-opacity: 0.3;");
        
        Button h1Btn = createToolbarButton("H1", "Nagłówek 1", false);
        h1Btn.setOnAction(e -> executeCommand("formatBlock", "<h1>"));
        
        Button h2Btn = createToolbarButton("H2", "Nagłówek 2", false);
        h2Btn.setOnAction(e -> executeCommand("formatBlock", "<h2>"));
        
        Button clearBtn = createToolbarButton("¶", "Usuń formatowanie (normalny tekst)", false);
        clearBtn.setOnAction(e -> executeCommand("formatBlock", "<p>"));
        
        Region separator2 = new Region();
        separator2.setPrefWidth(1);
        separator2.setPrefHeight(20);
        separator2.getStyleClass().add("text-muted");
        separator2.setStyle("-fx-background-color: " + sepColor + "; -fx-opacity: 0.3;");
        
        Button bulletBtn = createToolbarButton("•", "Lista punktowana", false);
        bulletBtn.setOnAction(e -> executeListCommand("insertUnorderedList"));
        
        Button numberedBtn = createToolbarButton("1.", "Lista numerowana", false);
        numberedBtn.setOnAction(e -> executeListCommand("insertOrderedList"));
        
        Button quoteBtn = createToolbarButton("\"", "Cytat", false);
        quoteBtn.setOnAction(e -> executeCommand("formatBlock", "<blockquote>"));
        
        toolbar.getChildren().addAll(
            boldBtn, italicBtn, separator1,
            h1Btn, h2Btn, clearBtn, separator2,
            bulletBtn, numberedBtn, quoteBtn
        );
        
        contentEditor = new WebView();
        contentEditor.setPrefHeight(450);
        
        contentEditor.getEngine().getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                contentEditor.getEngine().executeScript(
                    "document.addEventListener('input', function() {" +
                    "    window.contentChanged = true;" +
                    "});"
                );
                
                Thread updateThread = new Thread(() -> {
                    while (true) {
                        try {
                            Thread.sleep(500);
                            Platform.runLater(() -> {
                                try {
                                    Object changed = contentEditor.getEngine().executeScript("window.contentChanged");
                                    if (Boolean.TRUE.equals(changed)) {
                                        updateContentLength();
                                        contentEditor.getEngine().executeScript("window.contentChanged = false;");
                                    }
                                } catch (Exception ignored) {}
                            });
                        } catch (InterruptedException e) {
                            break;
                        }
                    }
                });
                updateThread.setDaemon(true); // Make daemon so it doesn't prevent shutdown
                updateThread.start();
            }
        });
        
        initializeEditor();
        
        contentLengthLabel = new Label("Długość treści: 0 znaków (min. 100 wymagane)");
        contentLengthLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #ef4444;");
        contentLengthLabel.setPadding(new Insets(8, 0, 0, 0));
        
        VBox editorContainer = new VBox(0);
        editorContainer.getChildren().addAll(toolbar, contentEditor);
        editorContainer.setStyle("-fx-border-radius: 8; -fx-background-radius: 8;");
        
        contentBox.getChildren().addAll(contentLabelBox, editorContainer, contentLengthLabel);
        
        HBox buttonsBox = new HBox(12);
        buttonsBox.setAlignment(Pos.CENTER_LEFT);
        buttonsBox.setPadding(new Insets(12, 0, 0, 0));
        
        saveButton = new Button(isEditMode ? "Zapisz zmiany" : "Zapisz rozdział");
        saveButton.setPrefHeight(45);
        saveButton.setPrefWidth(150);
        saveButton.getStyleClass().add("btn-primary");
        saveButton.setStyle("-fx-background-color: #7c3aed; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;");
        saveButton.setOnMouseEntered(e -> saveButton.setStyle("-fx-background-color: #6d28d9; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;"));
        saveButton.setOnMouseExited(e -> saveButton.setStyle("-fx-background-color: #7c3aed; -fx-text-fill: white; " +
                "-fx-background-radius: 8; -fx-font-size: 14px; -fx-font-weight: bold; -fx-cursor: hand;"));
        saveButton.setOnAction(e -> saveChapter());
        
        Button cancelButton = new Button("Anuluj");
        cancelButton.setPrefHeight(45);
        cancelButton.setPrefWidth(100);
        cancelButton.getStyleClass().add("btn-secondary");
        cancelButton.setOnAction(e -> returnToStoryEdit());
        
        buttonsBox.getChildren().addAll(saveButton, cancelButton);
        
        formCard.getChildren().addAll(
            titleBox,
            visibilityBox,
            contentBox,
            buttonsBox
        );
        
        container.getChildren().add(formCard);
    }
    
    private Button createToolbarButton(String text, String tooltip, boolean bold) {
        Button btn = new Button(text);
        btn.setTooltip(new Tooltip(tooltip));
        btn.setPrefWidth(40);
        btn.setPrefHeight(32);
        btn.getStyleClass().add("btn-outline");
        btn.setStyle("-fx-background-radius: 6; -fx-font-size: 12px; -fx-padding: 4 8;" +
                (bold ? " -fx-font-weight: bold;" : ""));
        return btn;
    }
    
    private void executeCommand(String command) {
        executeCommand(command, null);
    }
    
    private void executeCommand(String command, String value) {
        try {
            if ("formatBlock".equals(command) && value != null) {
                contentEditor.getEngine().executeScript(
                    "var selection = window.getSelection();" +
                    "if (selection.rangeCount > 0) {" +
                    "    var node = selection.anchorNode;" +
                    "    while (node && node !== document.body) {" +
                    "        if (node.nodeName === 'LI' || node.nodeName === 'UL' || node.nodeName === 'OL') {" +
                    "            document.execCommand('insertUnorderedList', false, null);" +
                    "            if (node.nodeName === 'OL') document.execCommand('insertOrderedList', false, null);" +
                    "            break;" +
                    "        }" +
                    "        node = node.parentNode;" +
                    "    }" +
                    "}"
                );
                contentEditor.getEngine().executeScript(
                    "document.execCommand('" + command + "', false, '" + value + "');"
                );
                if ("<p>".equals(value)) {
                    contentEditor.getEngine().executeScript(
                        "var selection = window.getSelection();" +
                        "if (selection.rangeCount > 0) {" +
                        "    var node = selection.anchorNode;" +
                        "    while (node && node !== document.body) {" +
                        "        if (node.nodeType === 1 && node.style) {" +
                        "            node.style.marginTop = '';" +
                        "            node.style.marginBottom = '';" +
                        "        }" +
                        "        node = node.parentNode;" +
                        "    }" +
                        "}"
                    );
                }
            } else if (value != null) {
                contentEditor.getEngine().executeScript(
                    "document.execCommand('" + command + "', false, '" + value + "');"
                );
            } else {
                contentEditor.getEngine().executeScript(
                    "document.execCommand('" + command + "', false, null);"
                );
            }
            contentEditor.requestFocus();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void executeListCommand(String listCommand) {
        try {
            contentEditor.getEngine().executeScript(
                "var selection = window.getSelection();" +
                "if (selection.rangeCount > 0) {" +
                "    var node = selection.anchorNode;" +
                "    var inHeading = false;" +
                "    while (node && node !== document.body) {" +
                "        if (node.nodeName === 'H1' || node.nodeName === 'H2' || node.nodeName === 'BLOCKQUOTE') {" +
                "            inHeading = true;" +
                "            break;" +
                "        }" +
                "        node = node.parentNode;" +
                "    }" +
                "    if (inHeading) {" +
                "        document.execCommand('formatBlock', false, '<p>');" +
                "    }" +
                "}"
            );
            contentEditor.getEngine().executeScript(
                "document.execCommand('" + listCommand + "', false, null);"
            );
            contentEditor.requestFocus();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void initializeEditor() {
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
                        font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                        padding: 20px;
                        line-height: 1.6;
                        color: %s;
                        background: %s;
                        margin: 0;
                        min-height: 400px;
                    }
                    body:focus {
                        outline: none;
                    }
                    h1 { font-size: 2em; margin: 0.67em 0; color: %s; }
                    h2 { font-size: 1.5em; margin: 0.83em 0; color: %s; }
                    p { margin: 1em 0; }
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
                    [contenteditable]:empty:before {
                        content: 'Zacznij pisać...';
                        color: %s;
                        font-style: italic;
                    }
                </style>
            </head>
            <body contenteditable="true">
            </body>
            </html>
            """.formatted(textColor, bgColor, textColor, textColor, borderColor, mutedColor, mutedColor);
        
        contentEditor.getEngine().loadContent(html);
    }
    
    private String getEditorContent() {
        try {
            Object content = contentEditor.getEngine().executeScript(
                "document.body.innerHTML;"
            );
            return content != null ? content.toString() : "";
        } catch (Exception e) {
            return "";
        }
    }
    
    private void setEditorContent(String html) {
        try {
            String escapedHtml = html.replace("'", "\\'").replace("\n", "\\n").replace("\r", "");
            contentEditor.getEngine().executeScript(
                "document.body.innerHTML = '" + escapedHtml + "';"
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateContentLength() {
        try {
            Object textContent = contentEditor.getEngine().executeScript(
                "document.body.innerText || document.body.textContent || '';"
            );
            String text = textContent != null ? textContent.toString() : "";
            currentContentLength = text.length();
            
            if (currentContentLength < 100) {
                contentLengthLabel.setText("Długość treści: " + currentContentLength + " znaków (min. 100 wymagane)");
                contentLengthLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #ef4444;");
            } else {
                contentLengthLabel.setText("Długość treści: " + currentContentLength + " znaków");
                contentLengthLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #059669;");
            }
        } catch (Exception e) {
            contentLengthLabel.setText("Długość treści: 0 znaków (min. 100 wymagane)");
            contentLengthLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #ef4444;");
        }
    }

    private void populateForm() {
        if (existingChapter != null) {
            titleField.setText(existingChapter.getTitle());
            
            if (existingChapter.getVisibility() != null) {
                String visibility = existingChapter.getVisibility();
                if ("published".equals(visibility)) {
                    visibilityComboBox.setValue("Publiczny");
                } else if ("draft".equals(visibility)) {
                    visibilityComboBox.setValue("Prywatny");
                }
            }
            
            if (existingChapter.getContent() != null && !existingChapter.getContent().isEmpty()) {
                Platform.runLater(() -> {
                    setEditorContent(existingChapter.getContent());
                    updateContentLength();
                });
            }
        }
    }

    private void saveChapter() {
        String title = titleField.getText().trim();
        String visibilityLabel = visibilityComboBox.getValue();
        String content = getEditorContent();
        
        String visibility = "Publiczny".equals(visibilityLabel) ? "published" : "draft";
        
        if (title.isEmpty()) {
            showError("Tytuł rozdziału jest wymagany");
            return;
        }
        
        if (content == null || content.length() < 100) {
            showError("Treść rozdziału musi mieć co najmniej 100 znaków (obecnie: " + (content != null ? content.length() : 0) + ")");
            return;
        }
        
        Chapter chapter = new Chapter();
        if (isEditMode && existingChapter != null) {
            chapter.setId(existingChapter.getId());
        }
        chapter.setTitle(title);
        chapter.setContent(content);
        chapter.setVisibility(visibility);
        
        if (saveButton != null) {
            saveButton.setDisable(true);
            saveButton.setText(isEditMode ? "Zapisywanie..." : "Tworzenie...");
        }
        
        new Thread(() -> {
            try {
                if (isEditMode && existingChapter != null) {
                    apiService.updateChapter(existingChapter.getId(), chapter);
                    Platform.runLater(() -> {
                        showSuccess("Rozdział został zaktualizowany");
                        returnToStoryEdit();
                    });
                } else {
                    apiService.createChapter(storyId, chapter);
                    Platform.runLater(() -> {
                        showSuccess("Rozdział został utworzony");
                        returnToStoryEdit();
                    });
                }
            } catch (Exception e) {
                Platform.runLater(() -> {
                    showError("Nie udało się zapisać rozdziału: " + e.getMessage());
                    if (saveButton != null) {
                        saveButton.setDisable(false);
                        saveButton.setText(isEditMode ? "Zapisz zmiany" : "Zapisz rozdział");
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

    private void returnToStoryEdit() {
        new Thread(() -> {
            try {
                Story story = apiService.getStory(storyId);
                Platform.runLater(() -> StoryVerseClientApp.showStoryFormView(story));
            } catch (Exception e) {
                Platform.runLater(() -> StoryVerseClientApp.showMainView());
            }
        }).start();
    }
}
