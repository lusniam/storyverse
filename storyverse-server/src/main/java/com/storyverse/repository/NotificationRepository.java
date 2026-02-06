package com.storyverse.repository;

import com.storyverse.model.Notification;
import com.storyverse.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {
    
    Page<Notification> findByUserOrderByCreatedAtDesc(User user, Pageable pageable);
    
    List<Notification> findByUserAndIsReadOrderByCreatedAtDesc(User user, boolean isRead);
    
    long countByUserAndIsRead(User user, boolean isRead);
    
    List<Notification> findByMessage(String message);
    
    void deleteByUser(User user);
}
