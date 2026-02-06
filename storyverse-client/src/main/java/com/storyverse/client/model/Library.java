package com.storyverse.client.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Library {
    private String id;
    private String userId;
    private Set<LibraryItem> toRead = new HashSet<>();
    private Set<LibraryItem> reading = new HashSet<>();
    private Set<LibraryItem> completed = new HashSet<>();

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LibraryItem {
        private String storyId;
        private String currentChapterId;
        private Integer currentChapterNumber;
        private LocalDateTime addedAt;
        private LocalDateTime lastReadAt;
    }
}
