package com.storyverse.service;

import com.storyverse.dto.UpdateProfileRequest;
import com.storyverse.dto.UpdateSettingsRequest;
import com.storyverse.dto.UserProfileResponse;
import com.storyverse.model.*;
import com.storyverse.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private FollowRepository followRepository;

    @Mock
    private StoryRepository storyRepository;

    @Mock
    private UserSettingsRepository userSettingsRepository;

    @Mock
    private AuthService authService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private com.storyverse.util.PasswordUtil passwordUtil;

    @InjectMocks
    private UserService userService;

    private User testUser;
    private User currentUser;
    private UserSettings testSettings;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1);
        testUser.setUsername("testuser");
        testUser.setDisplayName("Test User");
        testUser.setEmail("test@example.com");
        testUser.setBio("Test bio");
        testUser.setAvatar("avatar.jpg");
        testUser.setRole(User.Role.user);

        currentUser = new User();
        currentUser.setId(2);
        currentUser.setUsername("currentuser");
        currentUser.setEmail("current@example.com");
        currentUser.setRole(User.Role.user);

        testSettings = new UserSettings();
        testSettings.setUser(testUser);
        testSettings.setPrivacy(UserSettings.Privacy.public_);
        testSettings.setTheme(UserSettings.Theme.light);
        testSettings.setShowEmail(false);
    }

    @Test
    void getProfile_ShouldReturnPublicProfile_WhenUserExists() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(userSettingsRepository.findByUser(testUser)).thenReturn(Optional.of(testSettings));
        when(authService.getCurrentUser()).thenReturn(currentUser);
        when(followRepository.countByFollower(testUser)).thenReturn(10L);
        when(followRepository.countByFollowing(testUser)).thenReturn(20L);
        when(storyRepository.countByUser(testUser)).thenReturn(5L);
        when(followRepository.existsByFollowerAndFollowing(currentUser, testUser)).thenReturn(false);
        UserProfileResponse response = userService.getProfile("testuser");
        assertThat(response).isNotNull();
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getDisplayName()).isEqualTo("Test User");
        assertThat(response.getBio()).isEqualTo("Test bio");
        assertThat(response.getFollowingCount()).isEqualTo(10);
        assertThat(response.getFollowersCount()).isEqualTo(20);
        assertThat(response.getTotalStories()).isEqualTo(5);
        assertThat(response.isMe()).isFalse();
        assertThat(response.isFollowing()).isFalse();
        verify(userRepository).findByUsername("testuser");
    }

    @Test
    void getProfile_ShouldThrowException_WhenUserNotFound() {
        when(userRepository.findByUsername("nonexistent")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> userService.getProfile("nonexistent"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void getProfile_ShouldThrowException_WhenProfileIsPrivate() {
        testSettings.setPrivacy(UserSettings.Privacy.private_);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(userSettingsRepository.findByUser(testUser)).thenReturn(Optional.of(testSettings));
        when(authService.getCurrentUser()).thenReturn(currentUser);
        assertThatThrownBy(() -> userService.getProfile("testuser"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("This profile is private");
    }

    @Test
    void getProfile_ShouldShowPrivateProfile_WhenOwner() {
        testSettings.setPrivacy(UserSettings.Privacy.private_);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(userSettingsRepository.findByUser(testUser)).thenReturn(Optional.of(testSettings));
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(followRepository.countByFollower(testUser)).thenReturn(10L);
        when(followRepository.countByFollowing(testUser)).thenReturn(20L);
        when(storyRepository.countByUser(testUser)).thenReturn(5L);
        UserProfileResponse response = userService.getProfile("testuser");
        assertThat(response).isNotNull();
        assertThat(response.isMe()).isTrue();
        assertThat(response.getEmail()).isEqualTo("test@example.com");
    }

    @Test
    void updateProfile_ShouldUpdateUserData() {
        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setDisplayName("Updated Name");
        request.setBio("Updated bio");
        request.setAvatarUrl("new-avatar.jpg");

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(userRepository.save(any(User.class))).thenReturn(testUser);
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(testUser));
        when(userSettingsRepository.findByUser(testUser)).thenReturn(Optional.of(testSettings));
        when(followRepository.countByFollower(testUser)).thenReturn(10L);
        when(followRepository.countByFollowing(testUser)).thenReturn(20L);
        when(storyRepository.countByUser(testUser)).thenReturn(5L);
        UserProfileResponse response = userService.updateProfile(request);
        assertThat(testUser.getDisplayName()).isEqualTo("Updated Name");
        assertThat(testUser.getBio()).isEqualTo("Updated bio");
        assertThat(testUser.getAvatar()).isEqualTo("new-avatar.jpg");
        verify(userRepository).save(testUser);
    }

    @Test
    void followUser_ShouldCreateFollow() {
        when(authService.getCurrentUser()).thenReturn(currentUser);
        when(userRepository.findById(1)).thenReturn(Optional.of(testUser));
        when(userSettingsRepository.findByUser(testUser)).thenReturn(Optional.of(testSettings));
        when(followRepository.existsByFollowerAndFollowing(currentUser, testUser)).thenReturn(false);
        userService.followUser(1);
        verify(followRepository).save(any(Follow.class));
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void followUser_ShouldThrowException_WhenFollowingSelf() {
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(userRepository.findById(1)).thenReturn(Optional.of(testUser));
        assertThatThrownBy(() -> userService.followUser(1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Cannot follow yourself");
    }

    @Test
    void followUser_ShouldThrowException_WhenAlreadyFollowing() {
        when(authService.getCurrentUser()).thenReturn(currentUser);
        when(userRepository.findById(1)).thenReturn(Optional.of(testUser));
        when(userSettingsRepository.findByUser(testUser)).thenReturn(Optional.of(testSettings));
        when(followRepository.existsByFollowerAndFollowing(currentUser, testUser)).thenReturn(true);
        assertThatThrownBy(() -> userService.followUser(1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Already following this user");
    }

    @Test
    void unfollowUser_ShouldDeleteFollow() {
        Follow follow = new Follow();
        follow.setFollower(currentUser);
        follow.setFollowing(testUser);

        when(authService.getCurrentUser()).thenReturn(currentUser);
        when(userRepository.findById(1)).thenReturn(Optional.of(testUser));
        when(followRepository.findByFollowerAndFollowing(currentUser, testUser)).thenReturn(Optional.of(follow));
        userService.unfollowUser(1);
        verify(followRepository).delete(follow);
    }

    @Test
    void searchUsers_ShouldReturnMatchingUsers() {
        User user2 = new User();
        user2.setId(3);
        user2.setUsername("testuser2");
        user2.setDisplayName("Another User");

        List<User> users = Arrays.asList(testUser, user2);
        when(userRepository.findByUsernameContainingIgnoreCaseOrDisplayNameContainingIgnoreCase("test", "test"))
                .thenReturn(users);
        when(authService.getCurrentUser()).thenReturn(currentUser);
        when(followRepository.countByFollowing(any(User.class))).thenReturn(5L);
        when(storyRepository.countByUser(any(User.class))).thenReturn(3L);
        when(followRepository.existsByFollowerAndFollowing(any(User.class), any(User.class))).thenReturn(false);
        List<UserProfileResponse> results = userService.searchUsers("test");
        assertThat(results).hasSize(2);
        assertThat(results).extracting(UserProfileResponse::getUsername)
                .contains("testuser", "testuser2");
    }

    @Test
    void updateSettings_ShouldUpdateThemeAndPrivacy() {
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(userSettingsRepository.findByUser(testUser)).thenReturn(Optional.of(testSettings));
        when(userSettingsRepository.save(any(UserSettings.class))).thenReturn(testSettings);
        userService.updateSettings(UserSettings.Theme.dark, UserSettings.Privacy.private_);
        assertThat(testSettings.getTheme()).isEqualTo(UserSettings.Theme.dark);
        assertThat(testSettings.getPrivacy()).isEqualTo(UserSettings.Privacy.private_);
        verify(userSettingsRepository).save(testSettings);
    }

    @Test
    void getSettings_ShouldReturnExistingSettings() {
        when(authService.getCurrentUser()).thenReturn(testUser);
        when(userSettingsRepository.findByUser(testUser)).thenReturn(Optional.of(testSettings));
        UserSettings settings = userService.getSettings();
        assertThat(settings).isNotNull();
        assertThat(settings.getTheme()).isEqualTo(UserSettings.Theme.light);
        assertThat(settings.getPrivacy()).isEqualTo(UserSettings.Privacy.public_);
    }

    @Test
    void getSettings_ShouldCreateDefaultSettings_WhenNoneExist() {
        UserSettings newSettings = new UserSettings();
        newSettings.setUser(testUser);
        newSettings.setTheme(UserSettings.Theme.light);
        newSettings.setPrivacy(UserSettings.Privacy.public_);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(userSettingsRepository.findByUser(testUser)).thenReturn(Optional.empty());
        when(userSettingsRepository.save(any(UserSettings.class))).thenReturn(newSettings);
        UserSettings settings = userService.getSettings();
        assertThat(settings).isNotNull();
        verify(userSettingsRepository).save(any(UserSettings.class));
    }

    @Test
    void changePassword_ShouldUpdatePassword_WhenCurrentPasswordCorrect() throws Exception {
        String encryptedCurrentPassword = "encrypted_current";
        String encryptedNewPassword = "encrypted_new";
        String currentPassword = "currentPass123";
        String newPassword = "newPass456";

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(passwordUtil.decryptPassword(encryptedCurrentPassword)).thenReturn(currentPassword);
        when(passwordUtil.decryptAndValidatePassword(encryptedNewPassword)).thenReturn(newPassword);
        when(passwordEncoder.matches(currentPassword, testUser.getPassword())).thenReturn(true);
        when(passwordEncoder.encode(newPassword)).thenReturn("encoded_new_password");
        userService.changePassword(encryptedCurrentPassword, encryptedNewPassword);
        verify(passwordEncoder).encode(newPassword);
        verify(userRepository).save(testUser);
    }

    @Test
    void changePassword_ShouldThrowException_WhenCurrentPasswordIncorrect() throws Exception {
        String encryptedCurrentPassword = "encrypted_current";
        String encryptedNewPassword = "encrypted_new";
        String currentPassword = "wrongPassword";

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(passwordUtil.decryptPassword(encryptedCurrentPassword)).thenReturn(currentPassword);
        when(passwordEncoder.matches(currentPassword, testUser.getPassword())).thenReturn(false);
        assertThatThrownBy(() -> userService.changePassword(encryptedCurrentPassword, encryptedNewPassword))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Obecne hasło jest nieprawidłowe");
    }

    @Test
    void updateAllSettings_ShouldUpdateAllFields() {
        UpdateSettingsRequest request = new UpdateSettingsRequest();
        request.setTheme(UserSettings.Theme.dark);
        request.setPrivacy(UserSettings.Privacy.private_);
        request.setShowEmail(true);
        request.setAllowComments(false);
        request.setNotifyComments(true);

        when(authService.getCurrentUser()).thenReturn(testUser);
        when(userSettingsRepository.findByUser(testUser)).thenReturn(Optional.of(testSettings));
        when(userSettingsRepository.save(any(UserSettings.class))).thenReturn(testSettings);
        UserSettings result = userService.updateAllSettings(request);
        assertThat(result.getTheme()).isEqualTo(UserSettings.Theme.dark);
        assertThat(result.getPrivacy()).isEqualTo(UserSettings.Privacy.private_);
        verify(userSettingsRepository).save(testSettings);
    }
}
