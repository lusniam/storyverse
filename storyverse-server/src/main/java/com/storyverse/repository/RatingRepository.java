package com.storyverse.repository;

import com.storyverse.model.Rating;
import com.storyverse.model.Chapter;
import com.storyverse.model.Story;
import com.storyverse.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RatingRepository extends JpaRepository<Rating, Integer> {
    
    Optional<Rating> findByChapterAndUser(Chapter chapter, User user);
    
    List<Rating> findByChapter(Chapter chapter);
    
    long countByChapter(Chapter chapter);
    
    void deleteByChapter(Chapter chapter);
    
    Optional<Rating> findByStoryAndUser(Story story, User user);
    
    List<Rating> findByStory(Story story);
    
    long countByStory(Story story);
    
    void deleteByStory(Story story);
}
