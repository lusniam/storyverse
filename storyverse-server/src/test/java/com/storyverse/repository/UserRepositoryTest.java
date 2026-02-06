package com.storyverse.repository;

import com.storyverse.config.TestContainersConfiguration;
import com.storyverse.model.Follow;
import com.storyverse.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Repository integration tests using real MySQL via TestContainers.
 * Tests actual JPA queries against production schema.
 */
@DataJpaTest
@Import(TestContainersConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("integration")
class UserRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private FollowRepository followRepository;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = new User();
        user1.setUsername("user1");
        user1.setDisplayName("User One");
        user1.setEmail("user1@example.com");
        user1.setPassword("password1");
        user1.setRole(User.Role.user);
        user1 = entityManager.persist(user1);

        user2 = new User();
        user2.setUsername("user2");
        user2.setDisplayName("User Two");
        user2.setEmail("user2@example.com");
        user2.setPassword("password2");
        user2.setRole(User.Role.user);
        user2 = entityManager.persist(user2);

        entityManager.flush();
    }

    @Test
    void findByUsername_ShouldReturnUser_WhenExists() {
        Optional<User> result = userRepository.findByUsername("user1");
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("user1");
        assertThat(result.get().getEmail()).isEqualTo("user1@example.com");
    }

    @Test
    void findByUsername_ShouldReturnEmpty_WhenNotExists() {
        Optional<User> result = userRepository.findByUsername("nonexistent");
        assertThat(result).isEmpty();
    }

    @Test
    void findByEmail_ShouldReturnUser_WhenExists() {
        Optional<User> result = userRepository.findByEmail("user1@example.com");
        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("user1@example.com");
    }

    @Test
    void existsByUsername_ShouldReturnTrue_WhenExists() {
        boolean exists = userRepository.existsByUsername("user1");
        assertThat(exists).isTrue();
    }

    @Test
    void existsByUsername_ShouldReturnFalse_WhenNotExists() {
        boolean exists = userRepository.existsByUsername("nonexistent");
        assertThat(exists).isFalse();
    }

    @Test
    void existsByEmail_ShouldReturnTrue_WhenExists() {
        boolean exists = userRepository.existsByEmail("user1@example.com");
        assertThat(exists).isTrue();
    }

    @Test
    void save_ShouldPersistUser() {
        User newUser = new User();
        newUser.setUsername("newuser");
        newUser.setEmail("new@example.com");
        newUser.setPassword("password");
        newUser.setRole(User.Role.user);
        User saved = userRepository.save(newUser);
        entityManager.flush();
        assertThat(saved.getId()).isNotNull();
        assertThat(userRepository.findByUsername("newuser")).isPresent();
    }

    @Test
    void update_ShouldModifyUser() {
        user1.setDisplayName("Updated Name");
        user1.setBio("Updated bio");
        userRepository.save(user1);
        entityManager.flush();
        entityManager.clear();
        User updated = userRepository.findById(user1.getId()).get();
        assertThat(updated.getDisplayName()).isEqualTo("Updated Name");
        assertThat(updated.getBio()).isEqualTo("Updated bio");
    }

    @Test
    void followRepository_ShouldCreateFollow() {
        Follow follow = new Follow();
        follow.setFollower(user1);
        follow.setFollowing(user2);
        followRepository.save(follow);
        entityManager.flush();
        assertThat(followRepository.existsByFollowerAndFollowing(user1, user2)).isTrue();
    }

    @Test
    void followRepository_ShouldCountFollowers() {
        Follow follow1 = new Follow();
        follow1.setFollower(user1);
        follow1.setFollowing(user2);
        followRepository.save(follow1);

        User user3 = new User();
        user3.setUsername("user3");
        user3.setEmail("user3@example.com");
        user3.setPassword("password3");
        user3.setRole(User.Role.user);
        user3 = entityManager.persist(user3);

        Follow follow2 = new Follow();
        follow2.setFollower(user3);
        follow2.setFollowing(user2);
        followRepository.save(follow2);
        entityManager.flush();
        long count = followRepository.countByFollowing(user2);
        assertThat(count).isEqualTo(2);
    }

    @Test
    void followRepository_ShouldCountFollowing() {
        Follow follow = new Follow();
        follow.setFollower(user1);
        follow.setFollowing(user2);
        followRepository.save(follow);
        entityManager.flush();
        long count = followRepository.countByFollower(user1);
        assertThat(count).isEqualTo(1);
    }
}
