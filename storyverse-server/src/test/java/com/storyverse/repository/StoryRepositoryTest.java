package com.storyverse.repository;

import com.storyverse.config.TestContainersConfiguration;
import com.storyverse.model.Story;
import com.storyverse.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

/**
 * Repository integration tests using real MySQL via TestContainers.
 * Tests actual JPA queries with Hibernate-generated schema.
 */
@DataJpaTest
@Import(TestContainersConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("integration")
class StoryRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private StoryRepository storyRepository;

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        testUser.setPassword("password");
        testUser.setRole(User.Role.user);
        testUser = entityManager.persist(testUser);
        entityManager.flush();
    }

    @Test
    void findByVisibility_ShouldReturnPublicStories() {
        Story publicStory = new Story();
        publicStory.setUser(testUser);
        publicStory.setTitle("Public Story");
        publicStory.setDescription("Public Description");
        publicStory.setVisibility(Story.Visibility.public_);
        entityManager.persist(publicStory);

        Story privateStory = new Story();
        privateStory.setUser(testUser);
        privateStory.setTitle("Private Story");
        privateStory.setDescription("Private Description");
        privateStory.setVisibility(Story.Visibility.private_);
        entityManager.persist(privateStory);
        entityManager.flush();
        Page<Story> result = storyRepository.findByVisibility(
                Story.Visibility.public_, 
                PageRequest.of(0, 10)
        );
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Public Story");
        assertThat(result.getContent().get(0).getVisibility()).isEqualTo(Story.Visibility.public_);
    }

    @Test
    void findByUser_ShouldReturnUserStories() {
        Story story1 = new Story();
        story1.setUser(testUser);
        story1.setTitle("Story 1");
        story1.setDescription("Description 1");
        story1.setVisibility(Story.Visibility.public_);
        entityManager.persist(story1);

        Story story2 = new Story();
        story2.setUser(testUser);
        story2.setTitle("Story 2");
        story2.setDescription("Description 2");
        story2.setVisibility(Story.Visibility.private_);
        entityManager.persist(story2);
        entityManager.flush();
        Page<Story> result = storyRepository.findByUser(testUser, PageRequest.of(0, 10));
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getContent())
                .extracting(Story::getTitle)
                .contains("Story 1", "Story 2");
    }

    @Test
    void findByUserAndVisibility_ShouldReturnFilteredStories() {
        Story publicStory = new Story();
        publicStory.setUser(testUser);
        publicStory.setTitle("Public Story");
        publicStory.setDescription("Public");
        publicStory.setVisibility(Story.Visibility.public_);
        entityManager.persist(publicStory);

        Story privateStory = new Story();
        privateStory.setUser(testUser);
        privateStory.setTitle("Private Story");
        privateStory.setDescription("Private");
        privateStory.setVisibility(Story.Visibility.private_);
        entityManager.persist(privateStory);
        entityManager.flush();
        Page<Story> result = storyRepository.findByUserAndVisibility(
                testUser, 
                Story.Visibility.public_, 
                PageRequest.of(0, 10)
        );
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Public Story");
    }

    @Test
    void searchPublicStories_ShouldReturnMatchingStories() {
        Story story1 = new Story();
        story1.setUser(testUser);
        story1.setTitle("Fantasy Adventure");
        story1.setDescription("Epic fantasy story");
        story1.setVisibility(Story.Visibility.public_);
        entityManager.persist(story1);

        Story story2 = new Story();
        story2.setUser(testUser);
        story2.setTitle("Science Fiction");
        story2.setDescription("Space adventure");
        story2.setVisibility(Story.Visibility.public_);
        entityManager.persist(story2);

        Story privateStory = new Story();
        privateStory.setUser(testUser);
        privateStory.setTitle("Fantasy Private");
        privateStory.setDescription("Private fantasy");
        privateStory.setVisibility(Story.Visibility.private_);
        entityManager.persist(privateStory);
        entityManager.flush();
        Page<Story> result = storyRepository.searchPublicStories("fantasy", PageRequest.of(0, 10));
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Fantasy Adventure");
    }

    @Test
    void countByUser_ShouldReturnCorrectCount() {
        Story story1 = new Story();
        story1.setUser(testUser);
        story1.setTitle("Story 1");
        story1.setDescription("Desc 1");
        story1.setVisibility(Story.Visibility.public_);
        entityManager.persist(story1);

        Story story2 = new Story();
        story2.setUser(testUser);
        story2.setTitle("Story 2");
        story2.setDescription("Desc 2");
        story2.setVisibility(Story.Visibility.public_);
        entityManager.persist(story2);
        entityManager.flush();
        long count = storyRepository.countByUser(testUser);
        assertThat(count).isEqualTo(2);
    }

    @Test
    void findById_ShouldReturnStory_WhenExists() {
        Story story = new Story();
        story.setUser(testUser);
        story.setTitle("Test Story");
        story.setDescription("Test Description");
        story.setVisibility(Story.Visibility.public_);
        story = entityManager.persist(story);
        entityManager.flush();
        Optional<Story> result = storyRepository.findById(story.getId());
        assertThat(result).isPresent();
        assertThat(result.get().getTitle()).isEqualTo("Test Story");
    }

    @Test
    void save_ShouldPersistStory() {
        Story story = new Story();
        story.setUser(testUser);
        story.setTitle("New Story");
        story.setDescription("New Description");
        story.setVisibility(Story.Visibility.public_);
        Story saved = storyRepository.save(story);
        entityManager.flush();
        assertThat(saved.getId()).isNotNull();
        assertThat(storyRepository.findById(saved.getId())).isPresent();
    }

    @Test
    void delete_ShouldRemoveStory() {
        Story story = new Story();
        story.setUser(testUser);
        story.setTitle("Story to Delete");
        story.setDescription("Will be deleted");
        story.setVisibility(Story.Visibility.public_);
        story = entityManager.persist(story);
        entityManager.flush();
        Integer storyId = story.getId();
        storyRepository.delete(story);
        entityManager.flush();
        assertThat(storyRepository.findById(storyId)).isEmpty();
    }
}
