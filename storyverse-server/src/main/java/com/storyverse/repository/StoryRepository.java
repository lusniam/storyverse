package com.storyverse.repository;

import com.storyverse.model.Story;
import com.storyverse.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StoryRepository extends JpaRepository<Story, Integer> {
    
    Page<Story> findByVisibility(Story.Visibility visibility, Pageable pageable);
    
    Page<Story> findByUser(User user, Pageable pageable);
    
    Page<Story> findByUserAndVisibility(User user, Story.Visibility visibility, Pageable pageable);
    
    Page<Story> findByTitleContainingIgnoreCase(String title, Pageable pageable);
    
    List<Story> findByTitleContainingIgnoreCase(String title);
    
    @Query("SELECT s FROM Story s WHERE s.visibility = 'public_' AND " +
           "(LOWER(s.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Story> searchPublicStories(@Param("keyword") String keyword, Pageable pageable);
    
    List<Story> findByUserOrderByCreatedAtDesc(User user);
    
    long countByUser(User user);
}
