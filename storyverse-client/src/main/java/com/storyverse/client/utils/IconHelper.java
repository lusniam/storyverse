package com.storyverse.client.utils;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIconView;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/**
 * Helper class for creating FontAwesome icons with dark mode support
 */
public class IconHelper {
    
    public static FontAwesomeIconView createIcon(FontAwesomeIcon icon, String size) {
        FontAwesomeIconView iconView = new FontAwesomeIconView(icon);
        iconView.setSize(size);
        iconView.getStyleClass().add("app-icon");
        return iconView;
    }
    
    public static FontAwesomeIconView createIcon(FontAwesomeIcon icon) {
        return createIcon(icon, "16");
    }
    
    public static Label createLabel(FontAwesomeIcon icon, String text, String iconSize) {
        Label label = new Label(text);
        label.setGraphic(createIcon(icon, iconSize));
        label.setContentDisplay(ContentDisplay.LEFT);
        label.setGraphicTextGap(8);
        return label;
    }
    
    public static Label createLabel(FontAwesomeIcon icon, String text) {
        return createLabel(icon, text, "16");
    }
    
    public static Label createIconLabel(FontAwesomeIcon icon, String size) {
        Label label = new Label();
        label.setGraphic(createIcon(icon, size));
        return label;
    }
    
    public static Label createIconLabel(FontAwesomeIcon icon) {
        return createIconLabel(icon, "16");
    }
}
