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
@Table(name = "StoryTag")
@IdClass(StoryTag.StoryTagId.class)
public class StoryTag {
    
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id", nullable = false)
    private Story story;
    
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tag_id", nullable = false)
    private Tag tag;
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        StoryTag that = (StoryTag) o;
        return Objects.equals(story != null ? story.getId() : null, that.story != null ? that.story.getId() : null) &&
               Objects.equals(tag != null ? tag.getId() : null, that.tag != null ? that.tag.getId() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(story != null ? story.getId() : null, tag != null ? tag.getId() : null);
    }
    
    // Composite key class
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StoryTagId implements Serializable {
        private Integer story;
        private Integer tag;
        
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            StoryTagId that = (StoryTagId) o;
            return Objects.equals(story, that.story) && Objects.equals(tag, that.tag);
        }

        @Override
        public int hashCode() {
            return Objects.hash(story, tag);
        }
    }
}
