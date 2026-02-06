package com.storyverse.client.model;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {
    private String id;
    private String chapterId;
    private String storyId;
    
    @SerializedName("userId")
    private String authorId;
    
    @SerializedName("username")
    private String authorUsername;
    
    @SerializedName("displayName")
    private String authorDisplayName;
    
    private String content;
    private String parentCommentId;
    private List<Comment> replies;
    private int likesCount;
    private boolean edited;
    private LocalDateTime createdAt;
    private LocalDateTime editedAt;
}
