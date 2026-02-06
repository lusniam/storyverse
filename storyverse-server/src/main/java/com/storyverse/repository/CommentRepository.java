package com.storyverse.repository;

import com.storyverse.model.Comment;
import com.storyverse.model.Chapter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Integer> {
    
    Page<Comment> findByChapter(Chapter chapter, Pageable pageable);
    
    long countByChapter(Chapter chapter);
    
    void deleteByChapter(Chapter chapter);
}
