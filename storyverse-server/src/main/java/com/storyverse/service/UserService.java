package com.storyverse.service;

import com.storyverse.dto.UpdateProfileRequest;
import com.storyverse.dto.UpdateSettingsRequest;
import com.storyverse.dto.UserProfileResponse;
import com.storyverse.model.*;
import com.storyverse.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private StoryRepository storyRepository;

    @Autowired
    private UserSettingsRepository userSettingsRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private com.storyverse.util.PasswordUtil passwordUtil;

    public UserProfileResponse getProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User currentUser = null;
        try {
            currentUser = authService.getCurrentUser();
        } catch (Exception e) {
        }
        
        boolean isOwner = currentUser != null && currentUser.getId().equals(user.getId());
        boolean isAdmin = currentUser != null && currentUser.getRole() == User.Role.admin;
        
        if (!isOwner && !isAdmin) {
            UserSettings settings = userSettingsRepository.findByUser(user).orElse(null);
            boolean isPrivate = settings != null && settings.getPrivacy() == UserSettings.Privacy.private_;
            
            if (isPrivate) {
                throw new RuntimeException("This profile is private");
            }
        }
        
        UserSettings settings = userSettingsRepository.findByUser(user).orElse(null);

        UserProfileResponse response = new UserProfileResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setDisplayName(user.getDisplayName());
        response.setBio(user.getBio());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole().name());
        response.setFollowingCount((int) followRepository.countByFollower(user));
        response.setFollowersCount((int) followRepository.countByFollowing(user));
        response.setTotalStories((int) storyRepository.countByUser(user));
        response.setCreatedAt(user.getCreatedAt());

        if (currentUser != null) {
            response.setMe(currentUser.getId().equals(user.getId()));
            response.setFollowing(followRepository.existsByFollowerAndFollowing(currentUser, user));
            
            if (response.isMe()) {
                response.setEmail(user.getEmail());
            }
        }
        
        if (settings != null && settings.getShowEmail() != null && settings.getShowEmail()) {
            response.setEmail(user.getEmail());
        }

        return response;
    }

    public UserProfileResponse updateProfile(UpdateProfileRequest request) {
        User user = authService.getCurrentUser();

        if (request.getDisplayName() != null) {
            user.setDisplayName(request.getDisplayName());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatar(request.getAvatarUrl());
        }

        user = userRepository.save(user);
        return getProfile(user.getUsername());
    }

    public void updateSettings(UserSettings.Theme theme, UserSettings.Privacy privacy) {
        User user = authService.getCurrentUser();
        UserSettings settings = userSettingsRepository.findByUser(user)
                .orElseGet(() -> {
                    UserSettings newSettings = new UserSettings();
                    newSettings.setUser(user);
                    return newSettings;
                });
        
        if (theme != null) {
            settings.setTheme(theme);
        }
        if (privacy != null) {
            settings.setPrivacy(privacy);
        }
        
        userSettingsRepository.save(settings);
    }

    public UserSettings updateAllSettings(UpdateSettingsRequest request) {
        User user = authService.getCurrentUser();
        UserSettings settings = userSettingsRepository.findByUser(user)
                .orElseGet(() -> {
                    UserSettings newSettings = new UserSettings();
                    newSettings.setUser(user);
                    return newSettings;
                });
        
        if (request.getTheme() != null) {
            settings.setTheme(request.getTheme());
        }
        if (request.getPrivacy() != null) {
            settings.setPrivacy(request.getPrivacy());
        }
        
        if (request.getShowEmail() != null) {
            settings.setShowEmail(request.getShowEmail());
        }
        if (request.getAllowComments() != null) {
            settings.setAllowComments(request.getAllowComments());
        }
        if (request.getAllowRatings() != null) {
            settings.setAllowRatings(request.getAllowRatings());
        }
        if (request.getShowReadingList() != null) {
            settings.setShowReadingList(request.getShowReadingList());
        }
        if (request.getAllowFollowers() != null) {
            settings.setAllowFollowers(request.getAllowFollowers());
        }
        
        if (request.getNotifyComments() != null) {
            settings.setNotifyComments(request.getNotifyComments());
        }
        if (request.getNotifyRatings() != null) {
            settings.setNotifyRatings(request.getNotifyRatings());
        }
        if (request.getNotifyFollowers() != null) {
            settings.setNotifyFollowers(request.getNotifyFollowers());
        }
        if (request.getNotifyChapterUpdates() != null) {
            settings.setNotifyChapterUpdates(request.getNotifyChapterUpdates());
        }
        
        return userSettingsRepository.save(settings);
    }

    public void followUser(Integer targetUserId) {
        User currentUser = authService.getCurrentUser();
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (currentUser.getId().equals(targetUserId)) {
            throw new RuntimeException("Cannot follow yourself");
        }

        UserSettings targetSettings = userSettingsRepository.findByUser(targetUser).orElse(null);
        if (targetSettings != null && !targetSettings.getAllowFollowers()) {
            throw new RuntimeException("This user has disabled followers");
        }

        if (followRepository.existsByFollowerAndFollowing(currentUser, targetUser)) {
            throw new RuntimeException("Already following this user");
        }

        Follow follow = new Follow();
        follow.setFollower(currentUser);
        follow.setFollowing(targetUser);
        followRepository.save(follow);

        if (targetSettings == null || targetSettings.getNotifyFollowers()) {
            String followerName = (currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) 
                ? currentUser.getDisplayName() + " (" + currentUser.getUsername() + ")" 
                : currentUser.getUsername();
            Notification notification = new Notification();
            notification.setUser(targetUser);
            notification.setType(Notification.NotificationType.follow);
            notification.setMessage(followerName + " zaczął(a) Cię obserwować");
            notification.setTargetUserId(currentUser.getId());
            notification.setTargetUsername(currentUser.getUsername());
            notificationRepository.save(notification);
        }
    }

    public void unfollowUser(Integer targetUserId) {
        User currentUser = authService.getCurrentUser();
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Follow follow = followRepository.findByFollowerAndFollowing(currentUser, targetUser)
                .orElseThrow(() -> new RuntimeException("Not following this user"));

        followRepository.delete(follow);
    }

    public List<UserProfileResponse> searchUsers(String query) {
        List<User> users = userRepository.findByUsernameContainingIgnoreCaseOrDisplayNameContainingIgnoreCase(query, query);
        User currentUser = null;
        try {
            currentUser = authService.getCurrentUser();
        } catch (Exception e) {
        }

        final User finalCurrentUser = currentUser;
        return users.stream()
                .map(u -> {
                    UserProfileResponse response = new UserProfileResponse();
                    response.setId(u.getId());
                    response.setUsername(u.getUsername());
                    response.setDisplayName(u.getDisplayName());
                    response.setAvatar(u.getAvatar());
                    response.setFollowersCount((int) followRepository.countByFollowing(u));
                    response.setTotalStories((int) storyRepository.countByUser(u));
                    
                    if (finalCurrentUser != null) {
                        response.setFollowing(followRepository.existsByFollowerAndFollowing(finalCurrentUser, u));
                        response.setMe(finalCurrentUser.getId().equals(u.getId()));
                    }
                    
                    return response;
                })
                .toList();
    }

    public void changePassword(String encryptedCurrentPassword, String encryptedNewPassword) {
        User currentUser = authService.getCurrentUser();
        
        try {
            String currentPassword = passwordUtil.decryptPassword(encryptedCurrentPassword);
            String newPassword = passwordUtil.decryptAndValidatePassword(encryptedNewPassword);
            
            if (!passwordEncoder.matches(currentPassword, currentUser.getPassword())) {
                throw new RuntimeException("Obecne hasło jest nieprawidłowe");
            }
            
            currentUser.setPassword(passwordEncoder.encode(newPassword));
            userRepository.save(currentUser);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Błąd podczas zmiany hasła: " + e.getMessage());
        }
    }

    public UserSettings getSettings() {
        User currentUser = authService.getCurrentUser();
        return userSettingsRepository.findByUser(currentUser)
                .orElseGet(() -> {
                    UserSettings settings = new UserSettings();
                    settings.setUser(currentUser);
                    settings.setTheme(UserSettings.Theme.light);
                    settings.setPrivacy(UserSettings.Privacy.public_);
                    return userSettingsRepository.save(settings);
                });
    }

    public UserSettings getUserSettings(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return userSettingsRepository.findByUser(user)
                .orElseGet(() -> {
                    UserSettings settings = new UserSettings();
                    settings.setTheme(UserSettings.Theme.light);
                    settings.setPrivacy(UserSettings.Privacy.public_);
                    settings.setShowEmail(false);
                    settings.setAllowComments(true);
                    settings.setAllowRatings(true);
                    settings.setShowReadingList(true);
                    settings.setAllowFollowers(true);
                    settings.setNotifyComments(true);
                    settings.setNotifyRatings(true);
                    settings.setNotifyFollowers(true);
                    settings.setNotifyChapterUpdates(true);
                    return settings;
                });
    }

    public List<UserProfileResponse> getFollowers(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        User currentUser = null;
        try {
            currentUser = authService.getCurrentUser();
        } catch (Exception e) {
        }

        List<Follow> followers = followRepository.findByFollowing(user);
        final User finalCurrentUser = currentUser;
        
        return followers.stream()
                .map(follow -> {
                    User follower = follow.getFollower();
                    UserProfileResponse response = new UserProfileResponse();
                    response.setId(follower.getId());
                    response.setUsername(follower.getUsername());
                    response.setDisplayName(follower.getDisplayName());
                    response.setAvatar(follower.getAvatar());
                    response.setBio(follower.getBio());
                    response.setFollowersCount((int) followRepository.countByFollowing(follower));
                    response.setFollowingCount((int) followRepository.countByFollower(follower));
                    
                    if (finalCurrentUser != null) {
                        response.setFollowing(followRepository.existsByFollowerAndFollowing(finalCurrentUser, follower));
                        response.setMe(finalCurrentUser.getId().equals(follower.getId()));
                    }
                    
                    return response;
                })
                .toList();
    }

    public List<UserProfileResponse> getFollowing(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        User currentUser = null;
        try {
            currentUser = authService.getCurrentUser();
        } catch (Exception e) {
        }

        List<Follow> following = followRepository.findByFollower(user);
        final User finalCurrentUser = currentUser;
        
        return following.stream()
                .map(follow -> {
                    User followedUser = follow.getFollowing();
                    UserProfileResponse response = new UserProfileResponse();
                    response.setId(followedUser.getId());
                    response.setUsername(followedUser.getUsername());
                    response.setDisplayName(followedUser.getDisplayName());
                    response.setAvatar(followedUser.getAvatar());
                    response.setBio(followedUser.getBio());
                    response.setFollowersCount((int) followRepository.countByFollowing(followedUser));
                    response.setFollowingCount((int) followRepository.countByFollower(followedUser));
                    
                    if (finalCurrentUser != null) {
                        response.setFollowing(followRepository.existsByFollowerAndFollowing(finalCurrentUser, followedUser));
                        response.setMe(finalCurrentUser.getId().equals(followedUser.getId()));
                    }
                    
                    return response;
                })
                .toList();
    }
}
