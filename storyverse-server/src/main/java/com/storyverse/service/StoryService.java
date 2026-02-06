package com.storyverse.service;

import com.storyverse.dto.StoryRequest;
import com.storyverse.dto.StoryResponse;
import com.storyverse.model.*;
import com.storyverse.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StoryService {

    @Autowired
    private StoryRepository storyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private StoryCategoryRepository storyCategoryRepository;

    @Autowired
    private StoryTagRepository storyTagRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private AuthService authService;

    public StoryResponse createStory(StoryRequest request) {
        User author = authService.getCurrentUser();

        Story story = new Story();
        story.setUser(author);
        story.setTitle(request.getTitle());
        story.setDescription(request.getDescription());
        story.setCoverImage(request.getCoverImageUrl());
        
        if (request.getVisibility() != null) {
            try {
                story.setVisibility(Story.Visibility.valueOf(request.getVisibility()));
            } catch (IllegalArgumentException e) {
                String visibility = request.getVisibility().toLowerCase();
                if (visibility.equals("public") || visibility.equals("public_")) {
                    story.setVisibility(Story.Visibility.public_);
                } else if (visibility.equals("private") || visibility.equals("private_")) {
                    story.setVisibility(Story.Visibility.private_);
                } else {
                    story.setVisibility(Story.Visibility.public_);
                }
            }
        }

        story = storyRepository.save(story);

        if (request.getCategory() != null && !request.getCategory().isEmpty()) {
            Category category = categoryRepository.findByName(request.getCategory())
                    .orElseGet(() -> {
                        Category newCategory = new Category();
                        newCategory.setName(request.getCategory());
                        return categoryRepository.save(newCategory);
                    });
            
            StoryCategory storyCategory = new StoryCategory();
            storyCategory.setStory(story);
            storyCategory.setCategory(category);
            storyCategoryRepository.save(storyCategory);
        }

        if (request.getTags() != null) {
            for (String tagName : request.getTags()) {
                if (tagName != null && !tagName.trim().isEmpty()) {
                    Tag tag = tagRepository.findByName(tagName.trim())
                            .orElseGet(() -> {
                                Tag newTag = new Tag();
                                newTag.setName(tagName.trim());
                                return tagRepository.save(newTag);
                            });
                    
                    StoryTag storyTag = new StoryTag();
                    storyTag.setStory(story);
                    storyTag.setTag(tag);
                    storyTagRepository.save(storyTag);
                }
            }
        }

        return convertToResponse(story, author.getId());
    }

    public StoryResponse updateStory(Integer storyId, StoryRequest request) {
        User currentUser = authService.getCurrentUser();
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));

        if (!story.getUser().getId().equals(currentUser.getId()) && 
            currentUser.getRole() != User.Role.admin) {
            throw new RuntimeException("You are not authorized to update this story");
        }

        story.setTitle(request.getTitle());
        story.setDescription(request.getDescription());
        story.setCoverImage(request.getCoverImageUrl());
        
        if (request.getVisibility() != null) {
            try {
                story.setVisibility(Story.Visibility.valueOf(request.getVisibility()));
            } catch (IllegalArgumentException e) {
                String visibility = request.getVisibility().toLowerCase();
                if (visibility.equals("public") || visibility.equals("public_")) {
                    story.setVisibility(Story.Visibility.public_);
                } else if (visibility.equals("private") || visibility.equals("private_")) {
                    story.setVisibility(Story.Visibility.private_);
                } else {
                    story.setVisibility(Story.Visibility.public_);
                }
            }
        }

        story = storyRepository.save(story);

        if (request.getCategory() != null && !request.getCategory().isEmpty()) {
            List<StoryCategory> existingCategories = storyCategoryRepository.findByStory(story);
            storyCategoryRepository.deleteAll(existingCategories);
            
            Category category = categoryRepository.findByName(request.getCategory())
                    .orElseGet(() -> {
                        Category newCategory = new Category();
                        newCategory.setName(request.getCategory());
                        return categoryRepository.save(newCategory);
                    });
            
            StoryCategory storyCategory = new StoryCategory();
            storyCategory.setStory(story);
            storyCategory.setCategory(category);
            storyCategoryRepository.save(storyCategory);
        }

        if (request.getTags() != null) {
            List<StoryTag> existingTags = storyTagRepository.findByStory(story);
            storyTagRepository.deleteAll(existingTags);
            
            for (String tagName : request.getTags()) {
                if (tagName != null && !tagName.trim().isEmpty()) {
                    Tag tag = tagRepository.findByName(tagName.trim())
                            .orElseGet(() -> {
                                Tag newTag = new Tag();
                                newTag.setName(tagName.trim());
                                return tagRepository.save(newTag);
                            });
                    
                    StoryTag storyTag = new StoryTag();
                    storyTag.setStory(story);
                    storyTag.setTag(tag);
                    storyTagRepository.save(storyTag);
                }
            }
        }

        return convertToResponse(story, currentUser.getId());
    }

    public void deleteStory(Integer storyId) {
        User currentUser = authService.getCurrentUser();
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));

        if (!story.getUser().getId().equals(currentUser.getId()) && 
            currentUser.getRole() != User.Role.admin) {
            throw new RuntimeException("You are not authorized to delete this story");
        }

        storyRepository.delete(story);
    }

    public StoryResponse getStoryById(Integer storyId) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));

        Integer currentUserId = null;
        try {
            currentUserId = authService.getCurrentUser().getId();
        } catch (Exception e) {
        }

        if (story.getVisibility() == Story.Visibility.private_) {
            if (currentUserId == null || !story.getUser().getId().equals(currentUserId)) {
                throw new RuntimeException("You are not authorized to view this story");
            }
        }

        return convertToResponse(story, currentUserId);
    }
    
    public void incrementViews(Integer storyId) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));
        story.setViews(story.getViews() != null ? story.getViews() + 1 : 1);
        storyRepository.save(story);
    }

    public Page<StoryResponse> getPublicStories(int page, int size, String sortBy) {
        Sort sort = getSort(sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        boolean needsRatingSort = sortBy.equals("best_rated");
        
        Page<Story> stories = storyRepository.findByVisibility(Story.Visibility.public_, pageable);
        
        Integer currentUserId = null;
        try {
            currentUserId = authService.getCurrentUser().getId();
        } catch (Exception e) {
        }
        
        final Integer userId = currentUserId;
        Page<StoryResponse> responsePage = stories.map(story -> convertToResponse(story, userId));
        
        if (needsRatingSort) {
            List<StoryResponse> responseList = new java.util.ArrayList<>(responsePage.getContent());
            if (sortBy.equals("best_rated")) {
                responseList.sort((a, b) -> {
                    double ratingA = a.getAverageRating() != null ? a.getAverageRating() : 0.0;
                    double ratingB = b.getAverageRating() != null ? b.getAverageRating() : 0.0;
                    return Double.compare(ratingB, ratingA);
                });
            }
            return new PageImpl<>(responseList, pageable, responsePage.getTotalElements());
        }
        
        return responsePage;
    }

    public Page<StoryResponse> getStoriesByAuthor(Integer authorId, int page, int size) {
        User author = userRepository.findById(authorId)
                .orElseThrow(() -> new RuntimeException("User not found"));
                
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        
        Integer currentUserId = null;
        try {
            currentUserId = authService.getCurrentUser().getId();
        } catch (Exception e) {
        }

        Page<Story> stories;
        if (authorId.equals(currentUserId)) {
            stories = storyRepository.findByUser(author, pageable);
        } else {
            stories = storyRepository.findByUserAndVisibility(author, Story.Visibility.public_, pageable);
        }
        
        final Integer userId = currentUserId;
        return stories.map(story -> convertToResponse(story, userId));
    }

    public Page<StoryResponse> searchStories(String keyword, String categoryName, String tagName, String authorName, int page, int size, String sortBy) {
        Sort sort = getSort(sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        boolean needsRatingSort = sortBy.equals("best_rated");
        
        Page<Story> stories;
        
        if (categoryName != null && !categoryName.isEmpty()) {
            Category category = categoryRepository.findByName(categoryName).orElse(null);
            if (category != null) {
                List<StoryCategory> storyCategories = storyCategoryRepository.findByCategory(category);
                List<Story> categoryStories = storyCategories.stream()
                        .map(StoryCategory::getStory)
                        .filter(story -> story.getVisibility() == Story.Visibility.public_)
                        .sorted(getSortComparator(sortBy))
                        .toList();
                
                int start = page * size;
                int end = Math.min(start + size, categoryStories.size());
                List<Story> paginatedStories = start < categoryStories.size() ? 
                    categoryStories.subList(start, end) : List.of();
                stories = new PageImpl<>(paginatedStories, pageable, categoryStories.size());
            } else {
                stories = Page.empty();
            }
        } else if (tagName != null && !tagName.isEmpty()) {
            Tag tag = tagRepository.findByName(tagName).orElse(null);
            if (tag != null) {
                List<StoryTag> storyTags = storyTagRepository.findByTag(tag);
                List<Story> tagStories = storyTags.stream()
                        .map(StoryTag::getStory)
                        .filter(story -> story.getVisibility() == Story.Visibility.public_)
                        .sorted(getSortComparator(sortBy))
                        .toList();
                
                int start = page * size;
                int end = Math.min(start + size, tagStories.size());
                List<Story> paginatedStories = start < tagStories.size() ? 
                    tagStories.subList(start, end) : List.of();
                stories = new PageImpl<>(paginatedStories, pageable, tagStories.size());
            } else {
                stories = Page.empty();
            }
        } else if (authorName != null && !authorName.isEmpty()) {
            User author = userRepository.findByUsernameIgnoreCaseOrDisplayNameIgnoreCase(authorName, authorName).orElse(null);
            if (author != null) {
                stories = storyRepository.findByUserAndVisibility(author, Story.Visibility.public_, pageable);
            } else {
                stories = Page.empty();
            }
        } else if (keyword != null && !keyword.isEmpty()) {
            stories = storyRepository.searchPublicStories(keyword, pageable);
        } else {
            stories = storyRepository.findByVisibility(Story.Visibility.public_, pageable);
        }
        
        Integer currentUserId = null;
        try {
            currentUserId = authService.getCurrentUser().getId();
        } catch (Exception e) {
        }
        
        final Integer userId = currentUserId;
        Page<StoryResponse> responsePage = stories.map(story -> convertToResponse(story, userId));
        
        if (needsRatingSort) {
            List<StoryResponse> responseList = new java.util.ArrayList<>(responsePage.getContent());
            if (sortBy.equals("best_rated")) {
                responseList.sort((a, b) -> {
                    double ratingA = a.getAverageRating() != null ? a.getAverageRating() : 0.0;
                    double ratingB = b.getAverageRating() != null ? b.getAverageRating() : 0.0;
                    return Double.compare(ratingB, ratingA);
                });
            }
            return new PageImpl<>(responseList, pageable, responsePage.getTotalElements());
        }
        
        return responsePage;
    }

    private Sort getSort(String sortBy) {
        return switch (sortBy) {
            case "updated" -> Sort.by("updatedAt").descending();
            case "oldest" -> Sort.by("createdAt").ascending();
            case "title_asc" -> Sort.by("title").ascending();
            case "title_desc" -> Sort.by("title").descending();
            case "popular" -> Sort.by("views").descending();
            case "best_rated" -> Sort.by("createdAt").descending();
            default -> Sort.by("createdAt").descending();
        };
    }

    private java.util.Comparator<Story> getSortComparator(String sortBy) {
        return switch (sortBy) {
            case "updated" -> java.util.Comparator.comparing(
                Story::getUpdatedAt, 
                java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())
            );
            case "oldest" -> java.util.Comparator.comparing(
                Story::getCreatedAt,
                java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())
            );
            case "title_asc" -> java.util.Comparator.comparing(Story::getTitle);
            case "title_desc" -> java.util.Comparator.comparing(Story::getTitle).reversed();
            case "popular" -> java.util.Comparator.comparing(
                Story::getViews,
                java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())
            );
            case "best_rated" -> java.util.Comparator.comparing(
                Story::getCreatedAt,
                java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())
            );
            default -> java.util.Comparator.comparing(
                Story::getCreatedAt,
                java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())
            );
        };
    }

    private StoryResponse convertToResponse(Story story, Integer currentUserId) {
        StoryResponse response = new StoryResponse();
        response.setId(story.getId());
        response.setTitle(story.getTitle());
        response.setDescription(story.getDescription());
        response.setCoverImage(story.getCoverImage());
        response.setAuthorId(story.getUser().getId());
        response.setAuthorName(story.getUser().getUsername());
        response.setAuthorDisplayName(story.getUser().getDisplayName());
        response.setVisibility(story.getVisibility().name());
        
        List<StoryCategory> storyCategories = storyCategoryRepository.findByStory(story);
        response.setCategories(storyCategories.stream()
                .map(sc -> sc.getCategory().getName())
                .collect(Collectors.toSet()));
        
        List<StoryTag> storyTags = storyTagRepository.findByStory(story);
        response.setTags(storyTags.stream()
                .map(st -> st.getTag().getName())
                .collect(Collectors.toSet()));
        
        List<Chapter> chapters = chapterRepository.findByStoryOrderByCreatedAtAsc(story);
        response.setChapterIds(chapters.stream()
                .map(Chapter::getId)
                .collect(Collectors.toList()));
        
        response.setChapterCount(chapters.size());
        
        response.setViews(story.getViews() != null ? story.getViews() : 0);
        
        List<Rating> ratings = ratingRepository.findByStory(story);
        if (!ratings.isEmpty()) {
            double average = ratings.stream()
                    .mapToInt(Rating::getRating)
                    .average()
                    .orElse(0.0);
            response.setAverageRating(Math.round(average * 10.0) / 10.0);
        } else {
            response.setAverageRating(0.0);
        }
        
        response.setCreatedAt(story.getCreatedAt());
        response.setUpdatedAt(story.getUpdatedAt());

        if (currentUserId != null) {
            response.setLiked(false);
        }

        return response;
    }
}
