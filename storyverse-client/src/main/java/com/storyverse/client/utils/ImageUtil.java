package com.storyverse.client.utils;

import com.storyverse.client.config.AppConfig;
import javafx.scene.image.Image;

/**
 * Utility class for handling image URLs and loading throughout the application.
 * Converts relative URLs from the backend to absolute URLs and provides caching.
 */
public class ImageUtil {
    private static final String BASE_URL = AppConfig.BASE_URL;
    
    /**
     * Converts a relative image URL to an absolute URL.
     * If the URL is already absolute, returns it unchanged.
     * 
     * @param imageUrl The image URL (relative or absolute)
     * @return The absolute URL, or null if input is null/empty
     */
    public static String getFullImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return null;
        }
        
        if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
            return imageUrl;
        }
        
        if (!imageUrl.startsWith("/")) {
            imageUrl = "/" + imageUrl;
        }
        
        return BASE_URL + imageUrl;
    }
    
    /**
     * Checks if an image URL is valid (not null and not empty).
     * 
     * @param imageUrl The image URL to check
     * @return true if valid, false otherwise
     */
    public static boolean isValidImageUrl(String imageUrl) {
        return imageUrl != null && !imageUrl.trim().isEmpty();
    }
    
    /**
     * Load an image with caching support.
     * 
     * @param imageUrl The image URL (relative or absolute)
     * @param width The desired width (0 for original)
     * @param height The desired height (0 for original)
     * @param preserveRatio Whether to preserve aspect ratio
     * @param smooth Whether to use smooth scaling
     * @return The cached or downloaded image
     */
    public static Image loadImage(String imageUrl, double width, double height, 
                                  boolean preserveRatio, boolean smooth) {
        return ImageCache.getCachedImage(imageUrl, width, height, preserveRatio, smooth);
    }
    
    /**
     * Load an image with caching support and default settings.
     * 
     * @param imageUrl The image URL (relative or absolute)
     * @param backgroundLoading Whether to load in background
     * @return The cached or downloaded image
     */
    public static Image loadImage(String imageUrl, boolean backgroundLoading) {
        if (backgroundLoading) {
            return ImageCache.getCachedImage(imageUrl, 0, 0, true, true);
        }
        return ImageCache.getCachedImage(imageUrl);
    }
    
    /**
     * Load an image with caching support.
     * 
     * @param imageUrl The image URL (relative or absolute)
     * @return The cached or downloaded image
     */
    public static Image loadImage(String imageUrl) {
        return ImageCache.getCachedImage(imageUrl);
    }
}
