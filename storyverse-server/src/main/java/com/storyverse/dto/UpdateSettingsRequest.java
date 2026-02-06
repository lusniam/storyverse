package com.storyverse.dto;

import com.storyverse.model.UserSettings;
import lombok.Data;

@Data
public class UpdateSettingsRequest {
    private UserSettings.Theme theme;
    private UserSettings.Privacy privacy;
    
    // Privacy Settings
    private Boolean showEmail;
    private Boolean allowComments;
    private Boolean allowRatings;
    private Boolean showReadingList;
    private Boolean allowFollowers;
    
    // Notification Settings
    private Boolean notifyComments;
    private Boolean notifyRatings;
    private Boolean notifyFollowers;
    private Boolean notifyChapterUpdates;
}
