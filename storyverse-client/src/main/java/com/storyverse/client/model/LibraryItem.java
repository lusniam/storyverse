package com.storyverse.client.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LibraryItem {
    private String userId;
    private String username;
    private Story story;
    private String status;
    private LocalDateTime createdAt;
}
