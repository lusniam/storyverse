package com.storyverse.client.model;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    private String id;
    private String userId;
    private String type; // NotificationType enum as string
    private String message;
    
    @SerializedName("targetUserId")
    private String relatedUserId;
    
    @SerializedName("targetUsername")
    private String relatedUsername;
    
    private String storyId;
    private String relatedStoryId;  // Keep for backward compatibility
    
    private String chapterId;
    private String relatedChapterId;  // Keep for backward compatibility
    
    private String commentId;
    private String relatedCommentId;  // Keep for backward compatibility
    
    private String relatedAnnouncementId;
    
    @SerializedName("isRead")
    private boolean read;
    
    private LocalDateTime createdAt;
    private LocalDateTime readAt;
    
    // Getters that check both old and new field names
    public String getRelatedStoryId() {
        return storyId != null ? storyId : relatedStoryId;
    }
    
    public String getRelatedChapterId() {
        return chapterId != null ? chapterId : relatedChapterId;
    }
    
    public String getRelatedCommentId() {
        return commentId != null ? commentId : relatedCommentId;
    }
}
