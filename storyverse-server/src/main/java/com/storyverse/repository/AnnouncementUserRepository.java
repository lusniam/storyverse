package com.storyverse.repository;

import com.storyverse.model.AnnouncementUser;
import com.storyverse.model.Announcement;
import com.storyverse.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnouncementUserRepository extends JpaRepository<AnnouncementUser, AnnouncementUser.AnnouncementUserId> {
    
    List<AnnouncementUser> findByAnnouncement(Announcement announcement);
    
    List<AnnouncementUser> findByUser(User user);
}
