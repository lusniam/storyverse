package com.storyverse.repository;

import com.storyverse.model.StoryTag;
import com.storyverse.model.Story;
import com.storyverse.model.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoryTagRepository extends JpaRepository<StoryTag, StoryTag.StoryTagId> {
    
    List<StoryTag> findByStory(Story story);
    
    List<StoryTag> findByTag(Tag tag);
}
