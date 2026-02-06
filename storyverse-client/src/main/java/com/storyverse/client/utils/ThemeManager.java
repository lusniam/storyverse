package com.storyverse.client.utils;

import javafx.scene.Scene;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import java.util.HashMap;
import java.util.Map;
import java.util.prefs.Preferences;

/**
 * Manages application theme (light/dark mode) and syncs with backend
 */
public class ThemeManager {
    
    private static ThemeManager instance;
    private static final Preferences prefs = Preferences.userNodeForPackage(ThemeManager.class);
    private static final String THEME_KEY = "app_theme";
    private static final String DARK_THEME_CLASS = "dark-theme";
    
    private boolean isDarkMode;
    private Scene currentScene;
    
    private ThemeManager() {
        this.isDarkMode = prefs.getBoolean(THEME_KEY, false);
    }
    
    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }
    
    /**
     * Set the current scene to apply theme changes
     */
    public void setScene(Scene scene) {
        this.currentScene = scene;
        applyTheme();
    }
    
    /**
     * Check if dark mode is enabled
     */
    public boolean isDarkMode() {
        return isDarkMode;
    }
    
    /**
     * Get theme as string for backend
     */
    public String getTheme() {
        return isDarkMode ? "dark" : "light";
    }
    
    /**
     * Toggle between light and dark theme
     */
    public void toggleTheme() {
        setDarkMode(!isDarkMode);
    }
    
    /**
     * Set dark mode on/off
     */
    public void setDarkMode(boolean darkMode) {
        this.isDarkMode = darkMode;
        saveThemePreference();
        applyTheme();
    }
    
    /**
     * Set theme from string (from backend)
     */
    public void setTheme(String theme) {
        boolean dark = "dark".equalsIgnoreCase(theme);
        setDarkMode(dark);
    }
    
    /**
     * Apply the current theme to the scene
     */
    private void applyTheme() {
        if (currentScene == null) return;
        
        if (isDarkMode) {
            if (!currentScene.getRoot().getStyleClass().contains(DARK_THEME_CLASS)) {
                currentScene.getRoot().getStyleClass().add(DARK_THEME_CLASS);
            }
        } else {
            currentScene.getRoot().getStyleClass().remove(DARK_THEME_CLASS);
        }
    }
    
    /**
     * Save theme preference locally
     */
    private void saveThemePreference() {
        prefs.putBoolean(THEME_KEY, isDarkMode);
    }
    
    /**
     * Get settings map for backend sync
     */
    public Map<String, Object> getThemeSettings() {
        Map<String, Object> settings = new HashMap<>();
        settings.put("theme", getTheme());
        return settings;
    }
    
    /**
     * Load theme from backend settings
     */
    public void loadFromBackendSettings(Map<String, Object> settings) {
        if (settings != null && settings.containsKey("theme")) {
            String theme = (String) settings.get("theme");
            setTheme(theme);
        }
    }
    
    /**
     * Apply theme to a dialog
     */
    public void applyThemeToDialog(Dialog<?> dialog) {
        if (dialog == null) return;
        
        DialogPane dialogPane = dialog.getDialogPane();
        if (dialogPane == null) return;
        
        String stylesheet = getClass().getResource("/styles/app-styles.css").toExternalForm();
        if (!dialogPane.getStylesheets().contains(stylesheet)) {
            dialogPane.getStylesheets().add(stylesheet);
        }
        
        if (isDarkMode) {
            if (!dialogPane.getStyleClass().contains(DARK_THEME_CLASS)) {
                dialogPane.getStyleClass().add(DARK_THEME_CLASS);
            }
        } else {
            dialogPane.getStyleClass().remove(DARK_THEME_CLASS);
        }
    }
}
