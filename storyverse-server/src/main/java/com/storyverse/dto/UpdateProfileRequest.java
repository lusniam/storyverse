package com.storyverse.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateProfileRequest {
    
    @Size(min = 2, max = 50, message = "Display name must be between 2 and 50 characters")
    private String displayName;
    
    @Size(max = 500, message = "Bio must be maximum 500 characters")
    private String bio;
    
    private String avatarUrl;
}
