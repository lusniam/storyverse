package com.storyverse.repository;

import com.storyverse.model.Library;
import com.storyverse.model.User;
import com.storyverse.model.Story;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LibraryRepository extends JpaRepository<Library, Library.LibraryId> {
    
    List<Library> findByUser(User user);
    
    Optional<Library> findByUserAndStory(User user, Story story);
    
    List<Library> findByUserAndStatus(User user, Library.Status status);
}
