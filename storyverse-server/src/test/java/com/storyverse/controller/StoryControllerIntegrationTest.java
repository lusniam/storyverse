package com.storyverse.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.storyverse.config.TestContainersConfiguration;
import com.storyverse.dto.StoryRequest;
import com.storyverse.model.Story;
import com.storyverse.model.User;
import com.storyverse.repository.StoryRepository;
import com.storyverse.repository.UserRepository;
import com.storyverse.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashSet;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full integration tests with real MySQL via TestContainers.
 * Tests the entire Spring Boot stack with production schema.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestContainersConfiguration.class)
@ActiveProfiles("integration")
@Transactional
class StoryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StoryRepository storyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private String authToken;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setUsername("testauthor");
        testUser.setEmail("test@example.com");
        testUser.setPassword(passwordEncoder.encode("password123"));
        testUser.setRole(User.Role.user);
        testUser = userRepository.save(testUser);

        authToken = jwtUtil.generateTokenFromUsername(testUser.getUsername());
    }

    @Test
    void createStory_ShouldReturnCreatedStory() throws Exception {
        StoryRequest request = new StoryRequest();
        request.setTitle("Integration Test Story");
        request.setDescription("Test Description");
        request.setVisibility("public_");
        request.setCategory("Fantasy");
        request.setTags(new HashSet<>(Arrays.asList("adventure", "magic")));
        mockMvc.perform(post("/api/stories")
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Integration Test Story"))
                .andExpect(jsonPath("$.description").value("Test Description"))
                .andExpect(jsonPath("$.visibility").value("public_"))
                .andExpect(jsonPath("$.authorName").value("testauthor"));
    }

    @Test
    void createStory_ShouldReturnForbidden_WhenNoToken() throws Exception {
        StoryRequest request = new StoryRequest();
        request.setTitle("Test Story");
        request.setDescription("Test");
        request.setCategory("Fantasy");
        mockMvc.perform(post("/api/stories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void getStory_ShouldReturnStory_WhenExists() throws Exception {
        Story story = new Story();
        story.setUser(testUser);
        story.setTitle("Test Story");
        story.setDescription("Test Description");
        story.setVisibility(Story.Visibility.public_);
        story = storyRepository.save(story);
        mockMvc.perform(get("/api/stories/" + story.getId())
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Story"))
                .andExpect(jsonPath("$.description").value("Test Description"));
    }

    @Test
    void getStory_ShouldReturnNotFound_WhenDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/stories/99999")
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(containsString("Story not found")));
    }

    @Test
    void updateStory_ShouldUpdateStory_WhenOwner() throws Exception {
        Story story = new Story();
        story.setUser(testUser);
        story.setTitle("Original Title");
        story.setDescription("Original Description");
        story.setVisibility(Story.Visibility.public_);
        story = storyRepository.save(story);

        StoryRequest updateRequest = new StoryRequest();
        updateRequest.setTitle("Updated Title");
        updateRequest.setDescription("Updated Description");
        updateRequest.setVisibility("private_");
        updateRequest.setCategory("Fantasy");
        mockMvc.perform(put("/api/stories/" + story.getId())
                .header("Authorization", "Bearer " + authToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Title"))
                .andExpect(jsonPath("$.description").value("Updated Description"))
                .andExpect(jsonPath("$.visibility").value("private_"));
    }

    @Test
    void deleteStory_ShouldDeleteStory_WhenOwner() throws Exception {
        Story story = new Story();
        story.setUser(testUser);
        story.setTitle("Story to Delete");
        story.setDescription("Will be deleted");
        story.setVisibility(Story.Visibility.public_);
        story = storyRepository.save(story);
        mockMvc.perform(delete("/api/stories/" + story.getId())
                .header("Authorization", "Bearer " + authToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Story deleted successfully"));
    }

    @Test
    void getPublicStories_ShouldReturnPageOfStories() throws Exception {
        Story story1 = new Story();
        story1.setUser(testUser);
        story1.setTitle("Public Story 1");
        story1.setDescription("Description 1");
        story1.setVisibility(Story.Visibility.public_);
        storyRepository.save(story1);

        Story story2 = new Story();
        story2.setUser(testUser);
        story2.setTitle("Public Story 2");
        story2.setDescription("Description 2");
        story2.setVisibility(Story.Visibility.public_);
        storyRepository.save(story2);
        mockMvc.perform(get("/api/stories/public")
                .param("page", "0")
                .param("size", "10")
                .param("sortBy", "newest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.content[*].visibility", everyItem(is("public_"))));
    }

    @Test
    void searchStories_ShouldReturnMatchingStories() throws Exception {
        Story story = new Story();
        story.setUser(testUser);
        story.setTitle("Searchable Story Title");
        story.setDescription("Unique description");
        story.setVisibility(Story.Visibility.public_);
        storyRepository.save(story);
        mockMvc.perform(get("/api/stories/search")
                .param("keyword", "Searchable")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.content[0].title", containsString("Searchable")));
    }

    @Test
    void getStoriesByAuthor_ShouldReturnAuthorStories() throws Exception {
        Story story1 = new Story();
        story1.setUser(testUser);
        story1.setTitle("Author Story 1");
        story1.setDescription("Description 1");
        story1.setVisibility(Story.Visibility.public_);
        storyRepository.save(story1);

        Story story2 = new Story();
        story2.setUser(testUser);
        story2.setTitle("Author Story 2");
        story2.setDescription("Description 2");
        story2.setVisibility(Story.Visibility.public_);
        storyRepository.save(story2);
        mockMvc.perform(get("/api/stories/author/" + testUser.getId())
                .header("Authorization", "Bearer " + authToken)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.content[*].authorName", everyItem(is("testauthor"))));
    }
}
