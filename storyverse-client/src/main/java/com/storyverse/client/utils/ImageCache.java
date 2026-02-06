package com.storyverse.client.utils;

import javafx.scene.image.Image;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Image cache utility that stores downloaded images locally
 * to avoid repeated downloads.
 */
public class ImageCache {
    
    private static final String CACHE_DIR = System.getProperty("user.home") + "/.storyverse/cache/images";
    private static final long MAX_CACHE_SIZE_MB = 500;
    private static final long MAX_AGE_DAYS = 30;
    
    private static final ConcurrentHashMap<String, Image> memoryCache = new ConcurrentHashMap<>();
    private static final int MAX_MEMORY_CACHE_SIZE = 100;
    
    static {
        try {
            Path cachePath = Paths.get(CACHE_DIR);
            if (!Files.exists(cachePath)) {
                Files.createDirectories(cachePath);
            }
            cleanOldCache();
        } catch (IOException e) {
        }
    }
    
    /**
     * Get an image from cache or download it if not cached.
     * 
     * @param imageUrl The URL of the image
     * @param width The desired width (0 for original)
     * @param height The desired height (0 for original)
     * @param preserveRatio Whether to preserve aspect ratio
     * @param smooth Whether to use smooth scaling
     * @return The cached or downloaded image
     */
    public static Image getCachedImage(String imageUrl, double width, double height, 
                                       boolean preserveRatio, boolean smooth) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return null;
        }
        
        String memoryCacheKey = getCacheKey(imageUrl, width, height);
        Image cachedImage = memoryCache.get(memoryCacheKey);
        if (cachedImage != null && !cachedImage.isError()) {
            return cachedImage;
        }
        
        try {
            String fullUrl = ImageUtil.getFullImageUrl(imageUrl);
            if (fullUrl == null) {
                return null;
            }
            
            File cachedFile = getCachedFile(fullUrl);
            
            if (cachedFile != null && cachedFile.exists()) {
                Image image = new Image(cachedFile.toURI().toString(), width, height, preserveRatio, smooth);
                
                addToMemoryCache(memoryCacheKey, image);
                
                return image;
            } else {
                return downloadAndCache(fullUrl, width, height, preserveRatio, smooth);
            }
            
        } catch (Exception e) {
            try {
                String fullUrl = ImageUtil.getFullImageUrl(imageUrl);
                return new Image(fullUrl, width, height, preserveRatio, smooth);
            } catch (Exception ex) {
                return null;
            }
        }
    }
    
    /**
     * Get an image from cache or download it with default settings.
     * 
     * @param imageUrl The URL of the image
     * @return The cached or downloaded image
     */
    public static Image getCachedImage(String imageUrl) {
        return getCachedImage(imageUrl, 0, 0, true, true);
    }
    
    /**
     * Download an image and cache it locally.
     */
    private static Image downloadAndCache(String imageUrl, double width, double height, 
                                         boolean preserveRatio, boolean smooth) {
        try {
            byte[] imageData = downloadImage(imageUrl);
            if (imageData == null) {
                return null;
            }
            
            File cacheFile = getCachedFile(imageUrl);
            if (cacheFile != null) {
                try (FileOutputStream fos = new FileOutputStream(cacheFile)) {
                    fos.write(imageData);
                }
            }
            
            ByteArrayInputStream bis = new ByteArrayInputStream(imageData);
            Image image = new Image(bis, width, height, preserveRatio, smooth);
            
            String memoryCacheKey = getCacheKey(imageUrl, width, height);
            addToMemoryCache(memoryCacheKey, image);
            
            return image;
            
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Download image data from URL.
     */
    private static byte[] downloadImage(String imageUrl) {
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);
            
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                try (InputStream is = connection.getInputStream();
                     ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                    
                    byte[] buffer = new byte[8192];
                    int bytesRead;
                    while ((bytesRead = is.read(buffer)) != -1) {
                        baos.write(buffer, 0, bytesRead);
                    }
                    
                    return baos.toByteArray();
                }
            } else {
                            }
        } catch (Exception e) {
        }
        return null;
    }
    
    /**
     * Get the cached file for a given URL.
     */
    private static File getCachedFile(String imageUrl) {
        try {
            String hash = hashUrl(imageUrl);
            String extension = getFileExtension(imageUrl);
            String filename = hash + extension;
            return new File(CACHE_DIR, filename);
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Generate a hash for the URL to use as filename.
     */
    private static String hashUrl(String url) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(url.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return String.valueOf(url.hashCode());
        }
    }
    
    /**
     * Get file extension from URL.
     */
    private static String getFileExtension(String url) {
        int lastDot = url.lastIndexOf('.');
        int lastSlash = url.lastIndexOf('/');
        int questionMark = url.indexOf('?', lastSlash);
        
        if (lastDot > lastSlash && (questionMark == -1 || lastDot < questionMark)) {
            String ext = url.substring(lastDot, questionMark == -1 ? url.length() : questionMark);
            if (ext.length() <= 5) {
                return ext;
            }
        }
        
        return ".jpg";
    }
    
    /**
     * Generate cache key for memory cache.
     */
    private static String getCacheKey(String url, double width, double height) {
        return url + "_" + (int)width + "x" + (int)height;
    }
    
    /**
     * Add image to memory cache with size limit.
     */
    private static void addToMemoryCache(String key, Image image) {
        if (memoryCache.size() >= MAX_MEMORY_CACHE_SIZE) {
            String firstKey = memoryCache.keys().nextElement();
            memoryCache.remove(firstKey);
        }
        memoryCache.put(key, image);
    }
    
    /**
     * Clear all caches.
     */
    public static void clearCache() {
        memoryCache.clear();
        
        try {
            Path cachePath = Paths.get(CACHE_DIR);
            if (Files.exists(cachePath)) {
                Files.walk(cachePath)
                    .filter(Files::isRegularFile)
                    .forEach(path -> {
                        try {
                            Files.delete(path);
                        } catch (IOException e) {
                        }
                    });
            }
        } catch (IOException e) {
        }
    }
    
    /**
     * Clean old cache files.
     */
    private static void cleanOldCache() {
        try {
            Path cachePath = Paths.get(CACHE_DIR);
            if (!Files.exists(cachePath)) {
                return;
            }
            
            long now = System.currentTimeMillis();
            long maxAge = MAX_AGE_DAYS * 24 * 60 * 60 * 1000L;
            
            Files.walk(cachePath)
                .filter(Files::isRegularFile)
                .forEach(path -> {
                    try {
                        long fileAge = now - Files.getLastModifiedTime(path).toMillis();
                        if (fileAge > maxAge) {
                            Files.delete(path);
                        }
                    } catch (IOException e) {
                    }
                });
            
            limitCacheSize();
            
        } catch (IOException e) {
        }
    }
    
    /**
     * Limit total cache size by deleting oldest files.
     */
    private static void limitCacheSize() {
        try {
            Path cachePath = Paths.get(CACHE_DIR);
            if (!Files.exists(cachePath)) {
                return;
            }
            
            long maxSize = MAX_CACHE_SIZE_MB * 1024 * 1024;
            long currentSize = Files.walk(cachePath)
                .filter(Files::isRegularFile)
                .mapToLong(path -> {
                    try {
                        return Files.size(path);
                    } catch (IOException e) {
                        return 0;
                    }
                })
                .sum();
            
            if (currentSize > maxSize) {
                Files.walk(cachePath)
                    .filter(Files::isRegularFile)
                    .sorted((p1, p2) -> {
                        try {
                            return Files.getLastModifiedTime(p1).compareTo(Files.getLastModifiedTime(p2));
                        } catch (IOException e) {
                            return 0;
                        }
                    })
                    .forEach(path -> {
                        try {
                            long size = Files.size(path);
                            Files.delete(path);
                            long newSize = Files.walk(cachePath)
                                .filter(Files::isRegularFile)
                                .mapToLong(p -> {
                                    try {
                                        return Files.size(p);
                                    } catch (IOException e) {
                                        return 0;
                                    }
                                })
                                .sum();
                            
                            if (newSize <= maxSize) {
                                return; // Stop deleting
                            }
                        } catch (IOException e) {
                        }
                    });
            }
            
        } catch (IOException e) {
        }
    }
    
    /**
     * Get cache statistics.
     */
    public static String getCacheStats() {
        try {
            Path cachePath = Paths.get(CACHE_DIR);
            if (!Files.exists(cachePath)) {
                return "Cache empty";
            }
            
            long fileCount = Files.walk(cachePath)
                .filter(Files::isRegularFile)
                .count();
            
            long totalSize = Files.walk(cachePath)
                .filter(Files::isRegularFile)
                .mapToLong(path -> {
                    try {
                        return Files.size(path);
                    } catch (IOException e) {
                        return 0;
                    }
                })
                .sum();
            
            double sizeMB = totalSize / (1024.0 * 1024.0);
            int memoryCacheSize = memoryCache.size();
            
            return String.format("Cache: %d files, %.2f MB on disk, %d in memory", 
                                 fileCount, sizeMB, memoryCacheSize);
            
        } catch (IOException e) {
            return "Error reading cache stats: " + e.getMessage();
        }
    }
}
