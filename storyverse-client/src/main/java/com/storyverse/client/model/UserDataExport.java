package com.storyverse.client.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Model for exporting/importing user data as JSON
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDataExport {
    private String exportDate;
    private String exportVersion = "1.0";
    
    private UserProfile profile;
    
    private List<Story> stories;
    
    private List<LibraryItem> library;
    
    private Map<String, Object> settings;
    
    private List<String> following;
    private List<String> followers;
    
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserProfile {
        private String username;
        private String displayName;
        private String email;
        private String bio;
        private String avatar;
    }
}
