package com.storyverse.client.utils;

import java.io.*;
import java.nio.file.*;
import java.util.Base64;
import java.util.Properties;

/**
 * Manages storing and retrieving user credentials locally for "Remember Me" functionality.
 * Credentials are stored in the user's home directory in an application-specific folder.
 */
public class CredentialsManager {
    
    private static final String APP_DIR_NAME = ".storyverse";
    private static final String CREDENTIALS_FILE = "credentials.properties";
    private static final String USERNAME_KEY = "username";
    private static final String PASSWORD_KEY = "password";
    private static final String REMEMBER_KEY = "remember";
    
    private static Path getCredentialsPath() {
        String userHome = System.getProperty("user.home");
        Path appDir = Paths.get(userHome, APP_DIR_NAME);
        
        try {
            if (!Files.exists(appDir)) {
                Files.createDirectories(appDir);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return appDir.resolve(CREDENTIALS_FILE);
    }
    
    /**
     * Saves user credentials to local storage.
     * Password is Base64 encoded for basic obfuscation (not secure encryption).
     */
    public static void saveCredentials(String username, String password) {
        Properties props = new Properties();
        
        String encodedPassword = Base64.getEncoder().encodeToString(password.getBytes());
        
        props.setProperty(USERNAME_KEY, username);
        props.setProperty(PASSWORD_KEY, encodedPassword);
        props.setProperty(REMEMBER_KEY, "true");
        
        try (FileOutputStream out = new FileOutputStream(getCredentialsPath().toFile())) {
            props.store(out, "StoryVerse Saved Credentials");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Retrieves saved username or null if not saved.
     */
    public static String getSavedUsername() {
        if (!hasRememberedCredentials()) {
            return null;
        }
        
        Properties props = loadProperties();
        return props.getProperty(USERNAME_KEY);
    }
    
    /**
     * Retrieves saved password (decoded) or null if not saved.
     */
    public static String getSavedPassword() {
        if (!hasRememberedCredentials()) {
            return null;
        }
        
        Properties props = loadProperties();
        String encodedPassword = props.getProperty(PASSWORD_KEY);
        
        if (encodedPassword != null) {
            try {
                byte[] decodedBytes = Base64.getDecoder().decode(encodedPassword);
                return new String(decodedBytes);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        return null;
    }
    
    /**
     * Checks if credentials are saved and remember me is enabled.
     */
    public static boolean hasRememberedCredentials() {
        Path credentialsPath = getCredentialsPath();
        if (!Files.exists(credentialsPath)) {
            return false;
        }
        
        Properties props = loadProperties();
        String remember = props.getProperty(REMEMBER_KEY, "false");
        return "true".equals(remember) && props.getProperty(USERNAME_KEY) != null;
    }
    
    /**
     * Clears all saved credentials.
     */
    public static void clearCredentials() {
        try {
            Path credentialsPath = getCredentialsPath();
            if (Files.exists(credentialsPath)) {
                Files.delete(credentialsPath);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private static Properties loadProperties() {
        Properties props = new Properties();
        Path credentialsPath = getCredentialsPath();
        
        if (Files.exists(credentialsPath)) {
            try (FileInputStream in = new FileInputStream(credentialsPath.toFile())) {
                props.load(in);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        return props;
    }
}
