package com.storyverse.repository;

import com.storyverse.model.Chapter;
import com.storyverse.model.Story;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Integer> {
    
    List<Chapter> findByStoryOrderByCreatedAtAsc(Story story);
    
    long countByStory(Story story);
    
    void deleteByStory(Story story);
}
