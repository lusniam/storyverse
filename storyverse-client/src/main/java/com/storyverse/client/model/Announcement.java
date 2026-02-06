package com.storyverse.client.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Announcement {
    private String id;
    private String type; // AnnouncementType enum as string
    private String title;
    private String content;
    private String authorId;
    private String authorName;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
}
