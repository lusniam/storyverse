package com.storyverse.client.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Chapter {
    private String id;
    private String storyId;
    private String title;
    private String content;
    private String visibility; // "published" or "draft"
    private int chapterNumber;
    private int wordCount;
    private int viewsCount;
    private int likesCount;
    private int commentsCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;
    private boolean liked;
    
    public int getViewCount() { return viewsCount; }
    public void setViewCount(int count) { this.viewsCount = count; }
    public int getLikeCount() { return likesCount; }
    public void setLikeCount(int count) { this.likesCount = count; }
    public int getCommentCount() { return commentsCount; }
    public void setCommentCount(int count) { this.commentsCount = count; }
}
