package com.storyverse.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.HashSet;
import java.util.Set;

@Data
public class StoryRequest {
    
    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 200, message = "Title must be between 3 and 200 characters")
    private String title;
    
    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters")
    private String description;
    
    private String coverImageUrl;
    
    @NotBlank(message = "Category is required")
    private String category;
    
    private Set<String> tags = new HashSet<>();
    
    private String status; // DRAFT, ONGOING, COMPLETED, ON_HOLD
    
    private String visibility; // PUBLIC, PRIVATE, UNLISTED
    
    private boolean mature = false;
}
