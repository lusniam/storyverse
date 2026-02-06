package com.storyverse.client.ui;

import com.storyverse.client.service.ApiService;
import com.storyverse.client.utils.ImageUtil;
import com.storyverse.client.utils.ThemeManager;
import com.storyverse.client.utils.IconHelper;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Iterator;
import java.util.function.Consumer;

/**
 * Advanced image upload component with rotation, zoom, and compression
 * Similar to React's ImageUpload component
 */
public class ImageUploadView extends VBox {
    
    private final ApiService apiService;
    private final String uploadType; // 'avatar', 'cover', 'general'
    private final String label;
    private final double maxSizeMB;
    private final double aspectRatioWidth;
    private final double aspectRatioHeight;
    
    private String currentImageUrl;
    private Consumer<String> onImageChange;
    
    private ImageView previewImageView;
    private StackPane uploadArea;
    private ProgressIndicator uploadProgress;
    private Button removeButton;
    
    private Stage editDialog;
    private Canvas editCanvas;
    private BufferedImage originalImage;
    private int rotation = 0; // 0, 90, 180, 270
    private double zoom = 1.0; // 0.5 to 3.0
    private File selectedFile;
    private Label zoomLabelRef; // Reference to zoom label for updates
    
    // Fixed viewport and panning
    private javafx.scene.shape.Rectangle viewportRect;
    private double panX = 0, panY = 0;
    private double dragStartX, dragStartY;
    private double dragStartPanX, dragStartPanY;
    
    public ImageUploadView(ApiService apiService, String uploadType, String label, 
                          double maxSizeMB, double aspectRatioWidth, double aspectRatioHeight) {
        this.apiService = apiService;
        this.uploadType = uploadType;
        this.label = label;
        this.maxSizeMB = maxSizeMB;
        this.aspectRatioWidth = aspectRatioWidth;
        this.aspectRatioHeight = aspectRatioHeight;
        
        setupUI();
    }
    
    private void setupUI() {
        setSpacing(8);
        setPadding(new Insets(10));
        
        Label titleLabel = new Label(label);
        titleLabel.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        titleLabel.getStyleClass().add("heading-3");
        
        uploadArea = new StackPane();
        uploadArea.setPrefWidth(400);
        uploadArea.setPrefHeight(400 * (aspectRatioHeight / aspectRatioWidth));
        uploadArea.setMaxWidth(500);
        uploadArea.setStyle(
            "-fx-border-color: #9ca3af; " +
            "-fx-border-width: 2; " +
            "-fx-border-style: dashed; " +
            "-fx-border-radius: 8; " +
            "-fx-background-radius: 8; " +
            "-fx-background-color: #f3f4f6; " +
            "-fx-cursor: hand;"
        );
        
        previewImageView = new ImageView();
        previewImageView.setPreserveRatio(true);
        previewImageView.setFitWidth(400);
        previewImageView.setFitHeight(400 * (aspectRatioHeight / aspectRatioWidth));
        previewImageView.setVisible(false);
        
        VBox placeholder = new VBox(10);
        placeholder.setAlignment(Pos.CENTER);
        
        Label iconLabel = IconHelper.createIconLabel(FontAwesomeIcon.PICTURE_ALT, "48");
        iconLabel.setFont(Font.font(48));
        
        Label instructionLabel = new Label("Kliknij aby wybrać zdjęcie");
        instructionLabel.getStyleClass().add("text-muted");
        
        Label formatLabel = new Label("PNG, JPG, GIF do " + (int)maxSizeMB + "MB");
        formatLabel.setFont(Font.font(11));
        formatLabel.getStyleClass().add("text-muted");
        
        placeholder.getChildren().addAll(iconLabel, instructionLabel, formatLabel);
        
        uploadProgress = new ProgressIndicator();
        uploadProgress.setMaxSize(50, 50);
        uploadProgress.setVisible(false);
        
        removeButton = new Button("✕");
        removeButton.getStyleClass().addAll("btn", "btn-danger");
        removeButton.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-background-radius: 50%; -fx-min-width: 32; -fx-min-height: 32; -fx-max-width: 32; -fx-max-height: 32;");
        removeButton.setVisible(false);
        removeButton.setOnAction(e -> handleRemove());
        StackPane.setAlignment(removeButton, Pos.TOP_RIGHT);
        StackPane.setMargin(removeButton, new Insets(10));
        
        uploadArea.getChildren().addAll(placeholder, previewImageView, uploadProgress, removeButton);
        
        uploadArea.setOnMouseClicked(e -> {
            if (!uploadProgress.isVisible()) {
                openFileChooser();
            }
        });
        
        Label hintLabel = new Label("Zalecany rozmiar: " + getRecommendedSize());
        hintLabel.setFont(Font.font(11));
        hintLabel.getStyleClass().add("text-muted");
        
        getChildren().addAll(titleLabel, uploadArea, hintLabel);
    }
    
    private String getRecommendedSize() {
        if (aspectRatioWidth == 1 && aspectRatioHeight == 1) {
            return "400x400px";
        } else if (aspectRatioWidth == 16 && aspectRatioHeight == 9) {
            return "1200x675px";
        } else {
            return "800x600px";
        }
    }
    
    private void openFileChooser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Wybierz zdjęcie");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Obrazy", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );
        
        File file = fileChooser.showOpenDialog(getScene().getWindow());
        if (file != null) {
            handleFileSelection(file);
        }
    }
    
    private void handleFileSelection(File file) {
        double fileSizeMB = file.length() / (1024.0 * 1024.0);
        if (fileSizeMB > maxSizeMB) {
            showError("Rozmiar pliku nie może przekraczać " + (int)maxSizeMB + "MB");
            return;
        }
        
        try {
            originalImage = ImageIO.read(file);
            if (originalImage == null) {
                showError("Nie udało się wczytać obrazu");
                return;
            }
            
            selectedFile = file;
            rotation = 0;
            zoom = 1.0;
            
            openEditDialog();
            
        } catch (IOException e) {
            showError("Błąd podczas wczytywania pliku: " + e.getMessage());
        }
    }
    
    private void openEditDialog() {
        editDialog = new Stage();
        editDialog.initModality(Modality.APPLICATION_MODAL);
        editDialog.initStyle(StageStyle.DECORATED);
        editDialog.setTitle("Edytuj zdjęcie");
        editDialog.setWidth(900);
        editDialog.setHeight(700);
        
        VBox mainBox = new VBox(0);
        mainBox.getStyleClass().add("card");
        
        HBox header = new HBox(15);
        header.setPadding(new Insets(15));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-border-color: #e5e7eb; -fx-border-width: 0 0 1 0;");
        
        Label titleLabel = new Label("Edytuj zdjęcie");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Button closeBtn = new Button("✕");
        closeBtn.getStyleClass().add("btn-secondary");
        closeBtn.setOnAction(e -> cancelEdit());
        
        header.getChildren().addAll(titleLabel, spacer, closeBtn);
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle("-fx-background: #f3f4f6; -fx-background-color: #f3f4f6;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        editCanvas = new Canvas();
        
        // Fixed viewport rectangle - always centered and visible
        viewportRect = new javafx.scene.shape.Rectangle();
        viewportRect.setFill(Color.TRANSPARENT);
        viewportRect.setStroke(Color.rgb(59, 130, 246)); // Blue color
        viewportRect.setStrokeWidth(3);
        viewportRect.getStrokeDashArray().addAll(10.0, 5.0);
        
        StackPane canvasContainer = new StackPane(editCanvas, viewportRect);
        canvasContainer.setAlignment(Pos.CENTER);
        canvasContainer.setStyle("-fx-background-color: #f3f4f6;");
        
        // Add mouse handlers for panning
        canvasContainer.setOnMousePressed(e -> {
            dragStartX = e.getX();
            dragStartY = e.getY();
            dragStartPanX = panX;
            dragStartPanY = panY;
        });
        
        canvasContainer.setOnMouseDragged(e -> {
            double deltaX = e.getX() - dragStartX;
            double deltaY = e.getY() - dragStartY;
            
            panX = dragStartPanX + deltaX;
            panY = dragStartPanY + deltaY;
            
            updateCanvas();
        });
        
        scrollPane.setContent(canvasContainer);
        
        VBox controls = new VBox(15);
        controls.setPadding(new Insets(15));
        controls.setStyle("-fx-border-color: #e5e7eb; -fx-border-width: 1 0 0 0; -fx-background-color: white;");
        
        HBox toolBar = new HBox(10);
        toolBar.setAlignment(Pos.CENTER);
        
        Button rotateBtn = new Button("Obróć");
        rotateBtn.getStyleClass().addAll("btn", "btn-secondary");
        rotateBtn.setOnAction(e -> rotateImage());
        
        Button zoomOutBtn = new Button("Oddal");
        zoomOutBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.SEARCH_MINUS, "14"));
        zoomOutBtn.getStyleClass().addAll("btn", "btn-secondary");
        zoomOutBtn.setOnAction(e -> zoomOut());
        
        zoomLabelRef = new Label("100%");
        zoomLabelRef.setFont(Font.font("System", FontWeight.SEMI_BOLD, 12));
        zoomLabelRef.setMinWidth(60);
        zoomLabelRef.setAlignment(Pos.CENTER);
        
        Button zoomInBtn = new Button("Przybliż");
        zoomInBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.SEARCH_PLUS, "14"));
        zoomInBtn.getStyleClass().addAll("btn", "btn-secondary");
        zoomInBtn.setOnAction(e -> zoomIn());
        
        Button resetBtn = new Button("Resetuj");
        resetBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.REFRESH, "14"));
        resetBtn.getStyleClass().addAll("btn", "btn-secondary");
        resetBtn.setOnAction(e -> resetView());
        
        Label panHint = new Label("Przeciągnij aby przesunąć");
        panHint.setFont(Font.font("System", 11));
        panHint.getStyleClass().add("text-muted");
        
        toolBar.getChildren().addAll(rotateBtn, zoomOutBtn, zoomLabelRef, zoomInBtn, resetBtn, panHint);
        
        HBox actionButtons = new HBox(10);
        actionButtons.setAlignment(Pos.CENTER);
        
        Button cancelBtn = new Button("Anuluj");
        cancelBtn.getStyleClass().addAll("btn", "btn-secondary");
        cancelBtn.setOnAction(e -> cancelEdit());
        
        Button saveBtn = new Button("Zapisz i prześlij");
        saveBtn.setGraphic(IconHelper.createIcon(FontAwesomeIcon.CHECK, "14"));
        saveBtn.getStyleClass().addAll("btn", "btn-primary");
        saveBtn.setOnAction(e -> applyAndUpload());
        
        actionButtons.getChildren().addAll(cancelBtn, saveBtn);
        
        controls.getChildren().addAll(toolBar, actionButtons);
        
        mainBox.getChildren().addAll(header, scrollPane, controls);
        
        Scene scene = new Scene(mainBox);
        scene.getStylesheets().add(getClass().getResource("/styles/app-styles.css").toExternalForm());
        editDialog.setScene(scene);
        
        Platform.runLater(() -> {
            updateCanvas();
            updateZoomLabel();
        });
        
        editDialog.showAndWait();
    }
    
    private void rotateImage() {
        rotation = (rotation + 90) % 360;
        updateCanvas();
    }
    
    private void zoomIn() {
        zoom = Math.min(zoom + 0.1, 3.0);
        updateCanvas();
        updateZoomLabel();
    }
    
    private void zoomOut() {
        zoom = Math.max(zoom - 0.1, 0.5);
        updateCanvas();
        updateZoomLabel();
    }
    
    private void resetView() {
        panX = 0;
        panY = 0;
        rotation = 0;
        zoom = 1.0;
        updateCanvas();
        updateZoomLabel();
    }
    
    private void updateZoomLabel() {
        if (zoomLabelRef != null) {
            Platform.runLater(() -> {
                zoomLabelRef.setText(Math.round(zoom * 100) + "%");
            });
        }
    }
    
    private void updateCanvas() {
        if (originalImage == null || editCanvas == null) return;
        
        // Use fixed canvas size
        double canvasWidth = 600;
        double canvasHeight = 400;
        
        editCanvas.setWidth(canvasWidth);
        editCanvas.setHeight(canvasHeight);
        
        // Position and size the viewport rectangle (fixed size, centered)
        double viewportWidth = 240;
        double viewportHeight = 240 * (aspectRatioHeight / aspectRatioWidth);
        
        viewportRect.setWidth(viewportWidth);
        viewportRect.setHeight(viewportHeight);
        viewportRect.setX((canvasWidth - viewportWidth) / 2);
        viewportRect.setY((canvasHeight - viewportHeight) / 2);
        
        GraphicsContext gc = editCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, canvasWidth, canvasHeight);
        
        // Fill background
        gc.setFill(Color.rgb(200, 200, 200, 0.5));
        gc.fillRect(0, 0, canvasWidth, canvasHeight);
        
        gc.save();
        
        // Translate to center, apply pan, then rotation
        gc.translate(canvasWidth / 2 + panX, canvasHeight / 2 + panY);
        gc.rotate(rotation);
        
        int imgWidth = originalImage.getWidth();
        int imgHeight = originalImage.getHeight();
        
        Image fxImage = SwingFXUtils.toFXImage(originalImage, null);
        gc.drawImage(fxImage, 
            (-imgWidth / 2.0) * zoom, 
            (-imgHeight / 2.0) * zoom,
            imgWidth * zoom,
            imgHeight * zoom);
        
        gc.restore();
    }
    
    private void applyAndUpload() {
        if (originalImage == null) return;
        
        editDialog.hide();
        showUploadProgress();
        
        new Thread(() -> {
            try {
                BufferedImage transformedImage = applyTransformations();
                
                byte[] compressedData = compressImage(transformedImage);
                
                String fileUrl = uploadImage(compressedData);
                
                Platform.runLater(() -> {
                    hideUploadProgress();
                    setImageUrl(fileUrl);
                    if (onImageChange != null) {
                        onImageChange.accept(fileUrl);
                    }
                    showSuccess("Zdjęcie zostało przesłane");
                });
                
            } catch (Exception e) {
                Platform.runLater(() -> {
                    hideUploadProgress();
                    showError("Nie udało się przesłać zdjęcia: " + e.getMessage());
                });
            }
        }).start();
    }
    
    private BufferedImage applyTransformations() {
        // Create output image matching viewport dimensions
        double viewportWidth = 240;
        double viewportHeight = 240 * (aspectRatioHeight / aspectRatioWidth);
        int outputWidth = (int) viewportWidth;
        int outputHeight = (int) viewportHeight;
        
        BufferedImage result = new BufferedImage(outputWidth, outputHeight, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g2d = result.createGraphics();
        
        g2d.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, 
                            java.awt.RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2d.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, 
                            java.awt.RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, 
                            java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.setColor(java.awt.Color.WHITE);
        g2d.fillRect(0, 0, outputWidth, outputHeight);
        
        // Apply transformations to render what's in the viewport
        AffineTransform transform = new AffineTransform();
        
        // Translate to output image center
        transform.translate(outputWidth / 2.0, outputHeight / 2.0);
        
        // Apply pan (inverted because we're moving the image, not the viewport)
        transform.translate(-panX, -panY);
        
        // Apply rotation
        transform.rotate(Math.toRadians(rotation));
        
        // Apply zoom
        transform.scale(zoom, zoom);
        
        // Translate to center the original image
        int imgWidth = originalImage.getWidth();
        int imgHeight = originalImage.getHeight();
        transform.translate(-imgWidth / 2.0, -imgHeight / 2.0);
        
        g2d.setTransform(transform);
        g2d.drawImage(originalImage, 0, 0, null);
        g2d.dispose();
        
        return result;
    }
    
    private byte[] compressImage(BufferedImage image) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        
        String fileName = selectedFile.getName().toLowerCase();
        String format = "jpg";
        if (fileName.endsWith(".png")) {
            format = "png";
        } else if (fileName.endsWith(".gif")) {
            format = "gif";
        }
        
        if (format.equals("jpg")) {
            Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
            if (writers.hasNext()) {
                ImageWriter writer = writers.next();
                ImageWriteParam param = writer.getDefaultWriteParam();
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(0.85f);
                
                try (ImageOutputStream ios = ImageIO.createImageOutputStream(baos)) {
                    writer.setOutput(ios);
                    writer.write(null, new IIOImage(image, null, null), param);
                    writer.dispose();
                }
            }
        } else {
            ImageIO.write(image, format, baos);
        }
        
        return baos.toByteArray();
    }
    
    private String uploadImage(byte[] imageData) throws IOException {
        File tempFile = File.createTempFile("upload", ".jpg");
        try (java.io.FileOutputStream fos = new java.io.FileOutputStream(tempFile)) {
            fos.write(imageData);
        }
        
        String fileUrl = apiService.uploadFile(tempFile, uploadType);
        
        tempFile.delete();
        
        return fileUrl;
    }
    
    private void cancelEdit() {
        if (editDialog != null) {
            editDialog.close();
        }
        selectedFile = null;
        rotation = 0;
        zoom = 1.0;
        panX = 0;
        panY = 0;
    }
    
    private void handleRemove() {
        currentImageUrl = null;
        previewImageView.setImage(null);
        previewImageView.setVisible(false);
        removeButton.setVisible(false);
        
        uploadArea.getChildren().get(0).setVisible(true);
        
        if (onImageChange != null) {
            onImageChange.accept(null);
        }
    }
    
    private void showUploadProgress() {
        uploadProgress.setVisible(true);
        uploadArea.getChildren().get(0).setVisible(false); // Hide placeholder
        previewImageView.setVisible(false);
    }
    
    private void hideUploadProgress() {
        uploadProgress.setVisible(false);
    }
    
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Błąd");
        alert.setHeaderText("Błąd podczas przetwarzania zdjęcia");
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
        alert.show();
        
        new Thread(() -> {
            try {
                Thread.sleep(2000);
                Platform.runLater(() -> alert.close());
            } catch (InterruptedException e) {
            }
        }).start();
    }
    
    
    public void setImageUrl(String imageUrl) {
        this.currentImageUrl = imageUrl;
        
        if (ImageUtil.isValidImageUrl(imageUrl)) {
            String fullUrl = ImageUtil.getFullImageUrl(imageUrl);
            
            Image image = ImageUtil.loadImage(fullUrl, true);
            previewImageView.setImage(image);
            previewImageView.setVisible(true);
            removeButton.setVisible(true);
            
            uploadArea.getChildren().get(0).setVisible(false);
        } else {
            previewImageView.setImage(null);
            previewImageView.setVisible(false);
            removeButton.setVisible(false);
            
            uploadArea.getChildren().get(0).setVisible(true);
        }
    }
    
    public String getImageUrl() {
        return currentImageUrl;
    }
    
    public void setOnImageChange(Consumer<String> callback) {
        this.onImageChange = callback;
    }
}
