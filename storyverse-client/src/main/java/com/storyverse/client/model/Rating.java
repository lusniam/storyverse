package com.storyverse.client.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rating {
    private String id;
    private String storyId;
    private String chapterId;
    private String userId;
    private String username;
    private String displayName;
    private String userAvatar;
    private int rating; // 1-5
    private LocalDateTime createdAt;
}
