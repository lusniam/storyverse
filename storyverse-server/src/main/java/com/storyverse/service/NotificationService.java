package com.storyverse.service;

import com.storyverse.model.*;
import com.storyverse.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AuthService authService;

    public Page<Notification> getMyNotifications(int page, int size) {
        User currentUser = authService.getCurrentUser();
        Pageable pageable = PageRequest.of(page, size);
        return notificationRepository.findByUserOrderByCreatedAtDesc(currentUser, pageable);
    }

    public List<Notification> getUnreadNotifications() {
        User currentUser = authService.getCurrentUser();
        return notificationRepository.findByUserAndIsReadOrderByCreatedAtDesc(currentUser, false);
    }

    public long getUnreadCount() {
        User currentUser = authService.getCurrentUser();
        return notificationRepository.countByUserAndIsRead(currentUser, false);
    }

    public void markAsRead(Integer notificationId) {
        User currentUser = authService.getCurrentUser();
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Not authorized");
        }

        notification.setIsRead(true);
        notificationRepository.save(notification);
    }

    public void markAllAsRead() {
        User currentUser = authService.getCurrentUser();
        List<Notification> unreadNotifications = notificationRepository
                .findByUserAndIsReadOrderByCreatedAtDesc(currentUser, false);

        for (Notification notification : unreadNotifications) {
            notification.setIsRead(true);
        }

        notificationRepository.saveAll(unreadNotifications);
    }

    public void deleteNotification(Integer notificationId) {
        User currentUser = authService.getCurrentUser();
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Not authorized");
        }

        notificationRepository.delete(notification);
    }
}

