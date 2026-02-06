package com.storyverse.service;

import com.storyverse.dto.StoryRequest;
import com.storyverse.dto.StoryResponse;
import com.storyverse.model.*;
import com.storyverse.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StoryServiceTest {

    @Mock
    private StoryRepository storyRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ChapterRepository chapterRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private StoryCategoryRepository storyCategoryRepository;

    @Mock
    private StoryTagRepository storyTagRepository;

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private AuthService authService;

    @InjectMocks
    private StoryService storyService;

    private User author;
    private Story testStory;
    private Category testCategory;
    private Tag testTag;

    @BeforeEach
    void setUp() {
        author = new User();
        author.setId(1);
        author.setUsername("author");
        author.setDisplayName("Author Name");
        author.setRole(User.Role.user);

        testStory = new Story();
        testStory.setId(1);
        testStory.setUser(author);
        testStory.setTitle("Test Story");
        testStory.setDescription("Test Description");
        testStory.setVisibility(Story.Visibility.public_);
        testStory.setViews(100);

        testCategory = new Category();
        testCategory.setId(1);
        testCategory.setName("Fantasy");

        testTag = new Tag();
        testTag.setId(1);
        testTag.setName("adventure");
    }

    @Test
    void createStory_ShouldCreateStoryWithCategoryAndTags() {
        StoryRequest request = new StoryRequest();
        request.setTitle("New Story");
        request.setDescription("New Description");
        request.setVisibility("public_");
        request.setCategory("Fantasy");
        request.setTags(new HashSet<>(Arrays.asList("adventure", "magic")));

        when(authService.getCurrentUser()).thenReturn(author);
        when(storyRepository.save(any(Story.class))).thenReturn(testStory);
        when(categoryRepository.findByName("Fantasy")).thenReturn(Optional.of(testCategory));
        when(tagRepository.findByName(anyString())).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenAnswer(i -> i.getArgument(0));
        when(storyCategoryRepository.findByStory(any())).thenReturn(List.of());
        when(storyTagRepository.findByStory(any())).thenReturn(List.of());
        when(chapterRepository.findByStoryOrderByCreatedAtAsc(any())).thenReturn(List.of());
        when(ratingRepository.findByStory(any())).thenReturn(List.of());
        StoryResponse response = storyService.createStory(request);
        assertThat(response).isNotNull();
        verify(storyRepository).save(any(Story.class));
        verify(storyCategoryRepository).save(any(StoryCategory.class));
        verify(storyTagRepository, times(2)).save(any(StoryTag.class));
    }

    @Test
    void getStoryById_ShouldReturnStory_WhenPublic() {
        when(storyRepository.findById(1)).thenReturn(Optional.of(testStory));
        when(authService.getCurrentUser()).thenReturn(author);
        when(storyCategoryRepository.findByStory(testStory)).thenReturn(List.of());
        when(storyTagRepository.findByStory(testStory)).thenReturn(List.of());
        when(chapterRepository.findByStoryOrderByCreatedAtAsc(testStory)).thenReturn(List.of());
        when(ratingRepository.findByStory(testStory)).thenReturn(List.of());
        StoryResponse response = storyService.getStoryById(1);
        assertThat(response).isNotNull();
        assertThat(response.getTitle()).isEqualTo("Test Story");
        assertThat(response.getAuthorName()).isEqualTo("author");
    }

    @Test
    void getStoryById_ShouldThrowException_WhenNotFound() {
        when(storyRepository.findById(999)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> storyService.getStoryById(999))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Story not found");
    }

    @Test
    void getStoryById_ShouldThrowException_WhenPrivateAndNotOwner() {
        testStory.setVisibility(Story.Visibility.private_);
        User otherUser = new User();
        otherUser.setId(2);

        when(storyRepository.findById(1)).thenReturn(Optional.of(testStory));
        when(authService.getCurrentUser()).thenReturn(otherUser);
        assertThatThrownBy(() -> storyService.getStoryById(1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("You are not authorized to view this story");
    }

    @Test
    void updateStory_ShouldUpdateStory_WhenOwner() {
        StoryRequest request = new StoryRequest();
        request.setTitle("Updated Title");
        request.setDescription("Updated Description");
        request.setVisibility("private_");

        when(authService.getCurrentUser()).thenReturn(author);
        when(storyRepository.findById(1)).thenReturn(Optional.of(testStory));
        when(storyRepository.save(any(Story.class))).thenReturn(testStory);
        when(storyCategoryRepository.findByStory(any())).thenReturn(List.of());
        when(storyTagRepository.findByStory(any())).thenReturn(List.of());
        when(chapterRepository.findByStoryOrderByCreatedAtAsc(any())).thenReturn(List.of());
        when(ratingRepository.findByStory(any())).thenReturn(List.of());
        StoryResponse response = storyService.updateStory(1, request);
        assertThat(testStory.getTitle()).isEqualTo("Updated Title");
        assertThat(testStory.getVisibility()).isEqualTo(Story.Visibility.private_);
        verify(storyRepository).save(testStory);
    }

    @Test
    void updateStory_ShouldThrowException_WhenNotOwner() {
        User otherUser = new User();
        otherUser.setId(2);
        otherUser.setRole(User.Role.user);

        StoryRequest request = new StoryRequest();
        request.setTitle("Updated Title");

        when(authService.getCurrentUser()).thenReturn(otherUser);
        when(storyRepository.findById(1)).thenReturn(Optional.of(testStory));
        assertThatThrownBy(() -> storyService.updateStory(1, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("You are not authorized to update this story");
    }

    @Test
    void deleteStory_ShouldDeleteStory_WhenOwner() {
        when(authService.getCurrentUser()).thenReturn(author);
        when(storyRepository.findById(1)).thenReturn(Optional.of(testStory));
        storyService.deleteStory(1);
        verify(storyRepository).delete(testStory);
    }

    @Test
    void deleteStory_ShouldThrowException_WhenNotOwner() {
        User otherUser = new User();
        otherUser.setId(2);
        otherUser.setRole(User.Role.user);

        when(authService.getCurrentUser()).thenReturn(otherUser);
        when(storyRepository.findById(1)).thenReturn(Optional.of(testStory));
        assertThatThrownBy(() -> storyService.deleteStory(1))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("You are not authorized to delete this story");
    }

    @Test
    void incrementViews_ShouldIncreaseViewCount() {
        when(storyRepository.findById(1)).thenReturn(Optional.of(testStory));
        when(storyRepository.save(any(Story.class))).thenReturn(testStory);
        storyService.incrementViews(1);
        assertThat(testStory.getViews()).isEqualTo(101);
        verify(storyRepository).save(testStory);
    }

    @Test
    void getPublicStories_ShouldReturnPageOfStories() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        Page<Story> storyPage = new PageImpl<>(List.of(testStory));

        when(storyRepository.findByVisibility(Story.Visibility.public_, pageable)).thenReturn(storyPage);
        when(authService.getCurrentUser()).thenReturn(author);
        when(storyCategoryRepository.findByStory(any())).thenReturn(List.of());
        when(storyTagRepository.findByStory(any())).thenReturn(List.of());
        when(chapterRepository.findByStoryOrderByCreatedAtAsc(any())).thenReturn(List.of());
        when(ratingRepository.findByStory(any())).thenReturn(List.of());
        Page<StoryResponse> result = storyService.getPublicStories(0, 10, "newest");
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTitle()).isEqualTo("Test Story");
    }

    @Test
    void searchStories_ShouldReturnMatchingStories() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        Page<Story> storyPage = new PageImpl<>(List.of(testStory));

        when(storyRepository.searchPublicStories("test", pageable)).thenReturn(storyPage);
        when(authService.getCurrentUser()).thenReturn(author);
        when(storyCategoryRepository.findByStory(any())).thenReturn(List.of());
        when(storyTagRepository.findByStory(any())).thenReturn(List.of());
        when(chapterRepository.findByStoryOrderByCreatedAtAsc(any())).thenReturn(List.of());
        when(ratingRepository.findByStory(any())).thenReturn(List.of());
        Page<StoryResponse> result = storyService.searchStories("test", null, null, null, 0, 10, "newest");
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void getStoriesByAuthor_ShouldReturnAuthorStories() {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        Page<Story> storyPage = new PageImpl<>(List.of(testStory));

        when(userRepository.findById(1)).thenReturn(Optional.of(author));
        when(authService.getCurrentUser()).thenReturn(author);
        when(storyRepository.findByUser(author, pageable)).thenReturn(storyPage);
        when(storyCategoryRepository.findByStory(any())).thenReturn(List.of());
        when(storyTagRepository.findByStory(any())).thenReturn(List.of());
        when(chapterRepository.findByStoryOrderByCreatedAtAsc(any())).thenReturn(List.of());
        when(ratingRepository.findByStory(any())).thenReturn(List.of());
        Page<StoryResponse> result = storyService.getStoriesByAuthor(1, 0, 10);
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(1);
        verify(storyRepository).findByUser(author, pageable);
    }

    @Test
    void getStoriesByAuthor_ShouldReturnOnlyPublic_WhenNotOwner() {
        User otherUser = new User();
        otherUser.setId(2);

        Pageable pageable = PageRequest.of(0, 10, Sort.by("createdAt").descending());
        Page<Story> storyPage = new PageImpl<>(List.of(testStory));

        when(userRepository.findById(1)).thenReturn(Optional.of(author));
        when(authService.getCurrentUser()).thenReturn(otherUser);
        when(storyRepository.findByUserAndVisibility(author, Story.Visibility.public_, pageable)).thenReturn(storyPage);
        when(storyCategoryRepository.findByStory(any())).thenReturn(List.of());
        when(storyTagRepository.findByStory(any())).thenReturn(List.of());
        when(chapterRepository.findByStoryOrderByCreatedAtAsc(any())).thenReturn(List.of());
        when(ratingRepository.findByStory(any())).thenReturn(List.of());
        Page<StoryResponse> result = storyService.getStoriesByAuthor(1, 0, 10);
        assertThat(result).isNotNull();
        verify(storyRepository).findByUserAndVisibility(author, Story.Visibility.public_, pageable);
    }
}
