package com.storyverse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LibraryResponse {
    private Integer userId;
    private String username;
    private StoryResponse story;
    private String status;
    private LocalDateTime createdAt;
}
