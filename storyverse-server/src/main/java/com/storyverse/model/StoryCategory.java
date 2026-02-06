package com.storyverse.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "StoryCategory")
@IdClass(StoryCategory.StoryCategoryId.class)
public class StoryCategory {
    
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;
    
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StoryCategory that = (StoryCategory) o;
        return Objects.equals(story != null ? story.getId() : null, that.story != null ? that.story.getId() : null) &&
               Objects.equals(category != null ? category.getId() : null, that.category != null ? that.category.getId() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(story != null ? story.getId() : null, category != null ? category.getId() : null);
    }
    
    // Composite key class
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StoryCategoryId implements Serializable {
        private Integer story;
        private Integer category;
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            StoryCategoryId that = (StoryCategoryId) o;
            return Objects.equals(story, that.story) && Objects.equals(category, that.category);
        }

        @Override
        public int hashCode() {
            return Objects.hash(story, category);
        }
    }
}
