package com.storyverse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RatingResponse {
    private Integer id;
    private Integer userId;
    private String username;
    private String displayName;
    private String userAvatar;
    private Integer chapterId;
    private Integer storyId;
    private Integer rating;
    private LocalDateTime createdAt;
}
