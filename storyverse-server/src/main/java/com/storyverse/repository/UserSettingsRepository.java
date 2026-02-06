package com.storyverse.repository;

import com.storyverse.model.UserSettings;
import com.storyverse.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserSettingsRepository extends JpaRepository<UserSettings, Integer> {
    
    Optional<UserSettings> findByUser(User user);
}
