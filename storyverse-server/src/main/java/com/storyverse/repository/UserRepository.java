package com.storyverse.repository;

import com.storyverse.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByUsernameOrEmail(String username, String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    List<User> findByUsernameContainingIgnoreCase(String username);
    
    List<User> findByUsernameContainingOrEmailContaining(String username, String email);
    
    List<User> findByUsernameContainingIgnoreCaseOrDisplayNameContainingIgnoreCase(String username, String displayName);
    
    List<User> findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrDisplayNameContainingIgnoreCase(String username, String email, String displayName);
    
    Optional<User> findByUsernameOrDisplayName(String username, String displayName);
    
    Optional<User> findByUsernameIgnoreCaseOrDisplayNameIgnoreCase(String username, String displayName);
    
    List<User> findByIsBanned(Boolean isBanned);
}
