package com.storyverse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {
    private Integer id;
    private String username;
    private String displayName;
    private String email;
    private String bio;
    private String avatar;
    private String role;
    private int followingCount;
    private int followersCount;
    private int totalStories;
    private LocalDateTime createdAt;
    private boolean isFollowing; // czy zalogowany użytkownik obserwuje tego użytkownika
    private boolean isMe; // czy to profil zalogowanego użytkownika
}
