package com.storyverse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentResponse {
    private Integer id;
    private Integer userId;
    private String username;
    private String displayName;
    private Integer chapterId;
    private Integer parentCommentId;
    private String content;
    private LocalDateTime createdAt;
}
