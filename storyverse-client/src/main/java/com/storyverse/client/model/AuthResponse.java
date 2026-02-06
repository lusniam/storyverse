package com.storyverse.client.model;

import lombok.Data;

@Data
public class AuthResponse {
    private String token;
    private Integer userId;
    private String username;
    private String displayName;
    private String role;
    private String avatarUrl;
    
    public String getUserIdAsString() {
        return userId != null ? userId.toString() : null;
    }
}
