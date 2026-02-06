package com.storyverse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StoryResponse {
    private Integer id;
    private String title;
    private String description;
    private String coverImage;
    private Integer authorId;
    private String authorName;
    private String authorDisplayName;
    private String visibility;
    private Set<String> categories;
    private Set<String> tags;
    private List<Integer> chapterIds;
    private Integer chapterCount;
    private Integer views;
    private Double averageRating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private boolean liked; // czy zalogowany użytkownik polubił
    private Integer userRating; // ocena zalogowanego użytkownika
}
