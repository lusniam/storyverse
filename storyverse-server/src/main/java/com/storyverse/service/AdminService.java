package com.storyverse.service;

import com.storyverse.model.*;
import com.storyverse.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StoryRepository storyRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AnnouncementUserRepository announcementUserRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Autowired
    private com.storyverse.util.PasswordUtil passwordUtil;

    public void banUser(Integer userId) {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setIsBanned(true);
        userRepository.save(user);
    }

    public void unbanUser(Integer userId) {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setIsBanned(false);
        userRepository.save(user);
    }

    public Announcement createAnnouncement(String title, String content) {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setContent(content);
        announcement.setUser(admin);

        announcement = announcementRepository.save(announcement);

        List<User> users = userRepository.findAll();
        for (User user : users) {
            if (!user.getIsBanned()) {
                AnnouncementUser announcementUser = new AnnouncementUser();
                announcementUser.setAnnouncement(announcement);
                announcementUser.setUser(user);
                announcementUser.setIsRead(false);
                announcementUserRepository.save(announcementUser);

                Notification notification = new Notification();
                notification.setUser(user);
                notification.setType(Notification.NotificationType.announcement);
                notification.setMessage("Nowe ogłoszenie: " + title);
                notificationRepository.save(notification);
            }
        }

        return announcement;
    }

    public List<Announcement> getActiveAnnouncements() {
        return announcementRepository.findAllByOrderByCreatedAtDesc();
    }

    public void deleteAnnouncement(Integer announcementId) {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        Announcement announcement = announcementRepository.findById(announcementId)
                .orElseThrow(() -> new RuntimeException("Announcement not found"));

        List<AnnouncementUser> announcementUsers = announcementUserRepository.findByAnnouncement(announcement);
        announcementUserRepository.deleteAll(announcementUsers);

        String notificationMessage = "Nowe ogłoszenie: " + announcement.getTitle();
        List<Notification> relatedNotifications = notificationRepository.findByMessage(notificationMessage);
        notificationRepository.deleteAll(relatedNotifications);

        announcementRepository.deleteById(announcementId);
    }

    public Map<String, Object> getStatistics() {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        Map<String, Object> stats = new HashMap<>();
        
        long totalUsers = userRepository.count();
        long bannedUsers = userRepository.findByIsBanned(true).size();
        long totalStories = storyRepository.count();
        long publicStories = storyRepository.findByVisibility(Story.Visibility.public_, PageRequest.of(0, 1))
                .getTotalElements();

        stats.put("totalUsers", totalUsers);
        stats.put("activeUsers", totalUsers - bannedUsers);
        stats.put("bannedUsers", bannedUsers);
        stats.put("totalStories", totalStories);
        stats.put("publicStories", publicStories);
        stats.put("privateStories", totalStories - publicStories);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime startOfWeek = now.minusWeeks(1);
        LocalDateTime startOfDay = now.withHour(0).withMinute(0).withSecond(0);
        
        List<User> allUsers = userRepository.findAll();
        long usersThisMonth = allUsers.stream()
                .filter(u -> u.getCreatedAt().isAfter(startOfMonth))
                .count();
        long usersThisWeek = allUsers.stream()
                .filter(u -> u.getCreatedAt().isAfter(startOfWeek))
                .count();
        long usersToday = allUsers.stream()
                .filter(u -> u.getCreatedAt().isAfter(startOfDay))
                .count();
        
        stats.put("usersThisMonth", usersThisMonth);
        stats.put("usersThisWeek", usersThisWeek);
        stats.put("usersToday", usersToday);
        
        List<Story> allStories = storyRepository.findAll();
        long storiesThisMonth = allStories.stream()
                .filter(s -> s.getCreatedAt().isAfter(startOfMonth))
                .count();
        long storiesThisWeek = allStories.stream()
                .filter(s -> s.getCreatedAt().isAfter(startOfWeek))
                .count();
        long storiesToday = allStories.stream()
                .filter(s -> s.getCreatedAt().isAfter(startOfDay))
                .count();
        
        stats.put("storiesThisMonth", storiesThisMonth);
        stats.put("storiesThisWeek", storiesThisWeek);
        stats.put("storiesToday", storiesToday);
        
        List<Map<String, Object>> monthlyData = new java.util.ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDateTime monthStart = now.minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime monthEnd = monthStart.plusMonths(1);
            
            long usersInMonth = allUsers.stream()
                    .filter(u -> u.getCreatedAt().isAfter(monthStart) && u.getCreatedAt().isBefore(monthEnd))
                    .count();
            
            long storiesInMonth = allStories.stream()
                    .filter(s -> s.getCreatedAt().isAfter(monthStart) && s.getCreatedAt().isBefore(monthEnd))
                    .count();
            
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", monthStart.getMonth().toString());
            monthData.put("monthNumber", monthStart.getMonthValue());
            monthData.put("year", monthStart.getYear());
            monthData.put("users", usersInMonth);
            monthData.put("stories", storiesInMonth);
            
            monthlyData.add(monthData);
        }
        
        stats.put("monthlyGrowth", monthlyData);
        
        long adminCount = allUsers.stream()
                .filter(u -> u.getRole() == User.Role.admin)
                .count();
        stats.put("adminCount", adminCount);

        return stats;
    }

    public List<Map<String, Object>> getAllUsers(String search) {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        List<User> users;
        if (search != null && !search.isEmpty()) {
            users = userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrDisplayNameContainingIgnoreCase(search, search, search);
        } else {
            users = userRepository.findAll();
        }

        return users.stream().map(user -> {
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("email", user.getEmail());
            userInfo.put("displayName", user.getDisplayName());
            userInfo.put("bio", user.getBio());
            userInfo.put("role", user.getRole());
            userInfo.put("isBanned", user.getIsBanned());
            userInfo.put("createdAt", user.getCreatedAt());
            userInfo.put("avatar", user.getAvatar());
            
            long storyCount = storyRepository.findByUser(user, PageRequest.of(0, 1)).getTotalElements();
            userInfo.put("storyCount", storyCount);
            
            return userInfo;
        }).toList();
    }

    public void deleteUser(Integer userId) {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        if (admin.getId().equals(userId)) {
            throw new RuntimeException("Cannot delete your own account");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        userRepository.delete(user);
    }

    public List<Map<String, Object>> getAllStories(String search) {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        List<Story> stories;
        if (search != null && !search.isEmpty()) {
            stories = storyRepository.findByTitleContainingIgnoreCase(search);
        } else {
            stories = storyRepository.findAll();
        }

        return stories.stream().map(story -> {
            Map<String, Object> storyInfo = new HashMap<>();
            storyInfo.put("id", story.getId());
            storyInfo.put("title", story.getTitle());
            storyInfo.put("description", story.getDescription());
            storyInfo.put("visibility", story.getVisibility());
            storyInfo.put("createdAt", story.getCreatedAt());
            storyInfo.put("authorName", story.getUser().getUsername());
            storyInfo.put("authorDisplayName", story.getUser().getDisplayName());
            storyInfo.put("authorId", story.getUser().getId());
            storyInfo.put("coverImage", story.getCoverImage());
            storyInfo.put("viewCount", 0);
            
            return storyInfo;
        }).toList();
    }

    public void deleteStory(Integer storyId) {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));

        storyRepository.delete(story);
    }

    public void updateStoryVisibility(Integer storyId, String visibility) {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));

        try {
            Story.Visibility newVisibility = Story.Visibility.valueOf(visibility);
            story.setVisibility(newVisibility);
            storyRepository.save(story);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid visibility value");
        }
    }

    public void updateUser(Integer userId, Map<String, String> updates) {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (updates.containsKey("username") && updates.get("username") != null && !updates.get("username").isEmpty()) {
            String newUsername = updates.get("username");
            if (userRepository.findByUsername(newUsername).isPresent() && !user.getUsername().equals(newUsername)) {
                throw new RuntimeException("Username already taken");
            }
            user.setUsername(newUsername);
        }

        if (updates.containsKey("email") && updates.get("email") != null && !updates.get("email").isEmpty()) {
            String newEmail = updates.get("email");
            if (userRepository.findByEmail(newEmail).isPresent() && !user.getEmail().equals(newEmail)) {
                throw new RuntimeException("Email already taken");
            }
            user.setEmail(newEmail);
        }

        if (updates.containsKey("displayName")) {
            user.setDisplayName(updates.get("displayName"));
        }

        if (updates.containsKey("bio")) {
            user.setBio(updates.get("bio"));
        }

        if (updates.containsKey("role") && updates.get("role") != null && !updates.get("role").isEmpty()) {
            try {
                User.Role newRole = User.Role.valueOf(updates.get("role"));
                user.setRole(newRole);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid role value");
            }
        }

        userRepository.save(user);
    }

    public void resetUserPassword(Integer userId, String encryptedNewPassword) {
        User admin = authService.getCurrentUser();
        if (admin.getRole() != User.Role.admin) {
            throw new RuntimeException("Not authorized");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        try {
            String newPassword = passwordUtil.decryptAndValidatePassword(encryptedNewPassword);
            
            user.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(user);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Błąd podczas resetowania hasła: " + e.getMessage());
        }
    }
}

