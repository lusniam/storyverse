package com.storyverse.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
    private Integer userId;
    private String username;
    private String displayName;
    private String email;
    private String role;
    private String avatarUrl;
}
