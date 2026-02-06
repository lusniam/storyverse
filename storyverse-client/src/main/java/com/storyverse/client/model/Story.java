package com.storyverse.client.model;

import com.google.gson.annotations.SerializedName;
import com.google.gson.annotations.JsonAdapter;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
public class Story {
    private String id;
    private String title;
    private String description;
    private String coverImage;
    private String authorId;
    private String authorName;
    private String authorUsername;
    private String authorDisplayName;
    private String status;
    private String visibility;
    
    @SerializedName("categories")
    private Set<String> categories = new HashSet<>();
    
    private Set<String> tags = new HashSet<>();
    private List<String> chapterIds;
    
    private transient String categoryForRequest;
    
    public String getCategory() {
        if (categoryForRequest != null && !categoryForRequest.isEmpty()) {
            return categoryForRequest;
        }
        return categories != null && !categories.isEmpty() 
            ? categories.iterator().next() 
            : "";
    }
    
    public void setCategory(String category) {
        this.categoryForRequest = category;
        if (categories == null) {
            categories = new HashSet<>();
        }
        categories.clear();
        if (category != null && !category.isEmpty()) {
            categories.add(category);
        }
    }
    private int viewsCount;
    private int likesCount;
    private int commentsCount;
    private int chapterCount;
    private Integer views;
    private double averageRating;
    private int ratingCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;
    private LocalDateTime lastChapterAddedAt;
    private boolean liked;
    private Integer userRating;
    
    public int getViewCount() { return viewsCount; }
    public void setViewCount(int count) { this.viewsCount = count; }
    public int getLikeCount() { return likesCount; }
    public void setLikeCount(int count) { this.likesCount = count; }
    public int getCommentCount() { return commentsCount; }
    public void setCommentCount(int count) { this.commentsCount = count; }
}
