package com.storyverse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChapterResponse {
    private Integer id;
    private Integer storyId;
    private Integer authorId;
    private String title;
    private String content;
    private String visibility; // "draft" or "published"
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean liked; // czy zalogowany użytkownik polubił
}
