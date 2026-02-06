package com.storyverse.client.model;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
public class User {
    private String id;
    private String username;
    private String email;
    private String displayName;
    private String bio;
    private String avatar;
    private String role;
    private PrivacySettings privacySettings;
    private UserPreferences preferences;
    private int followingCount;
    private int followersCount;
    private int totalStories;
    private int totalReads;
    private int totalLikes;
    @SerializedName("isBanned")
    private boolean banned;
    private LocalDateTime createdAt;
    private boolean following;
    private boolean me;

    @Data
    public static class PrivacySettings {
        private boolean profilePublic = true;
        private String commentsPermission = "EVERYONE";
        private boolean showEmail = false;
        private boolean showStats = true;
    }
    
    @Data
    public static class UserPreferences {
        private String theme = "light";
        private String fontSize = "medium";
        private NotificationPreferences notifications = new NotificationPreferences();
        private ReadingPreferences reading = new ReadingPreferences();
    }
    
    @Data
    public static class NotificationPreferences {
        private boolean newFollower = true;
        private boolean newComment = true;
        private boolean newChapter = true;
        private boolean newRating = true;
        private boolean announcements = true;
    }
    
    @Data
    public static class ReadingPreferences {
        private boolean autoSaveProgress = true;
    }
}
