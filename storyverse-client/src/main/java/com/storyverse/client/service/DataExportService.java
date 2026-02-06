package com.storyverse.client.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.storyverse.client.model.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for exporting and importing user data as JSON
 */
public class DataExportService {
    private final ApiService apiService;
    private final Gson gson;
    
    public DataExportService(ApiService apiService) {
        this.apiService = apiService;
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .create();
    }
    
    /**
     * Export all user data to JSON file
     */
    public void exportUserData(Stage stage) throws IOException {
        UserDataExport exportData = new UserDataExport();
        exportData.setExportDate(LocalDateTime.now().toString());
        
        User currentUser = apiService.getCurrentUser();
        if (currentUser != null) {
            UserDataExport.UserProfile profile = new UserDataExport.UserProfile();
            profile.setUsername(currentUser.getUsername());
            profile.setDisplayName(currentUser.getDisplayName());
            profile.setEmail(currentUser.getEmail());
            profile.setBio(currentUser.getBio());
            profile.setAvatar(currentUser.getAvatar());
            exportData.setProfile(profile);
            
            try {
                List<Story> stories = apiService.getStoriesByAuthor(currentUser.getId(), 0, 1000);
                exportData.setStories(stories);
            } catch (Exception e) {
                exportData.setStories(new ArrayList<>());
            }
            
            try {
                List<LibraryItem> library = apiService.getMyLibrary();
                exportData.setLibrary(library);
            } catch (Exception e) {
                exportData.setLibrary(new ArrayList<>());
            }
            
            try {
                Map<String, Object> settings = apiService.getSettings();
                exportData.setSettings(settings);
            } catch (Exception e) {
            }
            
            try {
                List<User> following = apiService.getFollowing(currentUser.getId());
                exportData.setFollowing(following.stream()
                        .map(User::getUsername)
                        .collect(Collectors.toList()));
                
                List<User> followers = apiService.getFollowers(currentUser.getId());
                exportData.setFollowers(followers.stream()
                        .map(User::getUsername)
                        .collect(Collectors.toList()));
            } catch (Exception e) {
                exportData.setFollowing(new ArrayList<>());
                exportData.setFollowers(new ArrayList<>());
            }
        }
        
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Eksportuj dane użytkownika");
        fileChooser.setInitialFileName("storyverse_export_" + 
                LocalDateTime.now().toString().replace(":", "-") + ".json");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        
        File file = fileChooser.showSaveDialog(stage);
        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                gson.toJson(exportData, writer);
            }
        }
    }
    
    /**
     * Import user data from JSON file
     */
    public UserDataExport importUserData(Stage stage) throws IOException {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Importuj dane użytkownika");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            String json = new String(Files.readAllBytes(file.toPath()));
            return gson.fromJson(json, UserDataExport.class);
        }
        return null;
    }
    
    /**
     * Apply imported data to user account
     */
    public void applyImportedData(UserDataExport importData) throws IOException {
        if (importData == null) {
            throw new IllegalArgumentException("Import data cannot be null");
        }
        
        if (importData.getProfile() != null) {
            User currentUser = apiService.getCurrentUser();
            if (currentUser != null) {
                currentUser.setDisplayName(importData.getProfile().getDisplayName());
                currentUser.setBio(importData.getProfile().getBio());
                apiService.updateUserProfile(currentUser);
            }
        }
        
        if (importData.getSettings() != null) {
            apiService.updateSettings(importData.getSettings());
        }
    }
    
    private static class LocalDateTimeAdapter extends com.google.gson.TypeAdapter<LocalDateTime> {
        @Override
        public void write(com.google.gson.stream.JsonWriter out, LocalDateTime value) throws IOException {
            if (value == null) {
                out.nullValue();
            } else {
                out.value(value.toString());
            }
        }

        @Override
        public LocalDateTime read(com.google.gson.stream.JsonReader in) throws IOException {
            if (in.peek() == com.google.gson.stream.JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            return LocalDateTime.parse(in.nextString());
        }
    }
}
