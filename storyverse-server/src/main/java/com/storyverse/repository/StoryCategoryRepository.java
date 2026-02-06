package com.storyverse.repository;

import com.storyverse.model.StoryCategory;
import com.storyverse.model.Story;
import com.storyverse.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoryCategoryRepository extends JpaRepository<StoryCategory, StoryCategory.StoryCategoryId> {
    
    List<StoryCategory> findByStory(Story story);
    
    List<StoryCategory> findByCategory(Category category);
}
