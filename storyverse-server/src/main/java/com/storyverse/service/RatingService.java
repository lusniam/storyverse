package com.storyverse.service;

import com.storyverse.dto.RatingResponse;
import com.storyverse.model.*;
import com.storyverse.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class RatingService {

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private StoryRepository storyRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserSettingsRepository userSettingsRepository;

    @Autowired
    private AuthService authService;

    public Rating rateChapter(Integer chapterId, int ratingValue) {
        if (ratingValue < 1 || ratingValue > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        User currentUser = authService.getCurrentUser();
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        boolean isAdmin = currentUser.getRole() == User.Role.admin;
        Story story = chapter.getStory();
        if (story != null && !isAdmin) {
            UserSettings authorSettings = userSettingsRepository.findByUser(story.getUser()).orElse(null);
            if (authorSettings != null && !authorSettings.getAllowRatings()) {
                throw new RuntimeException("Author has disabled ratings on their stories");
            }
        }

        Optional<Rating> existingRating = ratingRepository.findByChapterAndUser(chapter, currentUser);

        Rating rating;
        boolean isNewRating = existingRating.isEmpty();

        if (existingRating.isPresent()) {
            rating = existingRating.get();
            rating.setRating(ratingValue);
        } else {
            rating = new Rating();
            rating.setChapter(chapter);
            rating.setUser(currentUser);
            rating.setRating(ratingValue);
        }

        rating = ratingRepository.save(rating);

        if (isNewRating && story != null && !story.getUser().getId().equals(currentUser.getId())) {
            UserSettings authorSettings = userSettingsRepository.findByUser(story.getUser()).orElse(null);
            if (authorSettings == null || authorSettings.getNotifyRatings()) {
                String raterName = (currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) 
                    ? currentUser.getDisplayName() + " (" + currentUser.getUsername() + ")" 
                    : currentUser.getUsername();
                Notification notification = new Notification();
                notification.setUser(story.getUser());
                notification.setType(Notification.NotificationType.rating);
                notification.setMessage(raterName + " ocenił(a) rozdział \"" + chapter.getTitle() + "\" na " + ratingValue + " gwiazdek");
                notification.setStoryId(story.getId());
                notification.setChapterId(chapter.getId());
                notificationRepository.save(notification);
            }
        }

        return rating;
    }

    public Optional<Rating> getMyRating(Integer chapterId) {
        User currentUser = authService.getCurrentUser();
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));
        return ratingRepository.findByChapterAndUser(chapter, currentUser);
    }

    public List<Rating> getChapterRatings(Integer chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));
        return ratingRepository.findByChapter(chapter);
    }

    public double getAverageRating(Integer chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));
        List<Rating> ratings = ratingRepository.findByChapter(chapter);
        
        if (ratings.isEmpty()) {
            return 0.0;
        }
        
        double average = ratings.stream()
                .mapToInt(Rating::getRating)
                .average()
                .orElse(0.0);
        return Math.round(average * 10.0) / 10.0;
    }

    private RatingResponse convertToResponse(Rating rating) {
        RatingResponse response = new RatingResponse();
        response.setId(rating.getId());
        response.setUserId(rating.getUser().getId());
        response.setUsername(rating.getUser().getUsername());
        response.setDisplayName(rating.getUser().getDisplayName());
        response.setUserAvatar(rating.getUser().getAvatar());
        response.setChapterId(rating.getChapter().getId());
        response.setRating(rating.getRating());
        response.setCreatedAt(rating.getCreatedAt());
        return response;
    }

    public RatingResponse convertRatingToResponse(Rating rating) {
        return convertToResponse(rating);
    }

    public List<RatingResponse> convertRatingsToResponses(List<Rating> ratings) {
        return ratings.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Story rating methods
    public Rating rateStory(Integer storyId, int ratingValue) {
        if (ratingValue < 1 || ratingValue > 5) {
            throw new RuntimeException("Rating must be between 1 and 5");
        }

        User currentUser = authService.getCurrentUser();
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));

        boolean isAdmin = currentUser.getRole() == User.Role.admin;
        UserSettings authorSettings = userSettingsRepository.findByUser(story.getUser()).orElse(null);
        if (!isAdmin && authorSettings != null && !authorSettings.getAllowRatings()) {
            throw new RuntimeException("Author has disabled ratings on their stories");
        }

        // Check if user already rated
        Optional<Rating> existingRating = ratingRepository.findByStoryAndUser(story, currentUser);

        Rating rating;
        boolean isNewRating = existingRating.isEmpty();

        if (existingRating.isPresent()) {
            rating = existingRating.get();
            rating.setRating(ratingValue);
        } else {
            rating = new Rating();
            rating.setStory(story);
            rating.setUser(currentUser);
            rating.setRating(ratingValue);
        }

        rating = ratingRepository.save(rating);

        // Notify author about new rating
        if (isNewRating && !story.getUser().getId().equals(currentUser.getId())) {
            // Check if author wants rating notifications (reuse authorSettings from above)
            if (authorSettings == null || authorSettings.getNotifyRatings()) {
                String raterName = (currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) 
                    ? currentUser.getDisplayName() + " (" + currentUser.getUsername() + ")" 
                    : currentUser.getUsername();
                Notification notification = new Notification();
                notification.setUser(story.getUser());
                notification.setType(Notification.NotificationType.rating);
                notification.setMessage(raterName + " ocenił(a) historię \"" + story.getTitle() + "\" na " + ratingValue + " gwiazdek");
                notification.setStoryId(story.getId());
                notificationRepository.save(notification);
            }
        }

        return rating;
    }

    public Optional<Rating> getMyStoryRating(Integer storyId) {
        User currentUser = authService.getCurrentUser();
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));
        return ratingRepository.findByStoryAndUser(story, currentUser);
    }

    public List<Rating> getStoryRatings(Integer storyId) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));
        return ratingRepository.findByStory(story);
    }

    public double getStoryAverageRating(Integer storyId) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));
        List<Rating> ratings = ratingRepository.findByStory(story);
        
        if (ratings.isEmpty()) {
            return 0.0;
        }
        
        double average = ratings.stream()
                .mapToInt(Rating::getRating)
                .average()
                .orElse(0.0);
        return Math.round(average * 10.0) / 10.0;
    }

    private RatingResponse convertStoryRatingToResponse(Rating rating) {
        RatingResponse response = new RatingResponse();
        response.setId(rating.getId());
        response.setUserId(rating.getUser().getId());
        response.setUsername(rating.getUser().getUsername());
        response.setDisplayName(rating.getUser().getDisplayName());
        response.setUserAvatar(rating.getUser().getAvatar());
        if (rating.getStory() != null) {
            response.setStoryId(rating.getStory().getId());
        }
        response.setRating(rating.getRating());
        response.setCreatedAt(rating.getCreatedAt());
        return response;
    }

    public RatingResponse convertStoryRatingResponse(Rating rating) {
        return convertStoryRatingToResponse(rating);
    }

    public List<RatingResponse> convertStoryRatingsToResponses(List<Rating> ratings) {
        return ratings.stream()
                .map(this::convertStoryRatingToResponse)
                .collect(Collectors.toList());
    }

    // Pagination methods
    public java.util.Map<String, Object> getChapterRatingsWithPagination(Integer chapterId, int page, int size) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));
        
        List<Rating> allRatings = ratingRepository.findByChapter(chapter);
        
        // Calculate pagination
        int totalElements = allRatings.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int start = page * size;
        int end = Math.min(start + size, totalElements);
        
        List<Rating> paginatedRatings = allRatings.subList(
            Math.min(start, totalElements),
            Math.min(end, totalElements)
        );
        
        // Convert to responses with display names
        List<RatingResponse> responses = paginatedRatings.stream()
                .map(rating -> {
                    RatingResponse response = convertToResponse(rating);
                    response.setDisplayName(rating.getUser().getDisplayName());
                    return response;
                })
                .collect(Collectors.toList());
        
        double averageRating = getAverageRating(chapterId);
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("content", responses);
        result.put("totalElements", totalElements);
        result.put("totalPages", totalPages);
        result.put("currentPage", page);
        result.put("averageRating", averageRating);
        
        return result;
    }

    public java.util.Map<String, Object> getStoryRatingsWithPagination(Integer storyId, int page, int size) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));
        
        List<Rating> allRatings = ratingRepository.findByStory(story);
        
        // Calculate pagination
        int totalElements = allRatings.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int start = page * size;
        int end = Math.min(start + size, totalElements);
        
        List<Rating> paginatedRatings = allRatings.subList(
            Math.min(start, totalElements),
            Math.min(end, totalElements)
        );
        
        // Convert to responses with display names
        List<RatingResponse> responses = paginatedRatings.stream()
                .map(rating -> {
                    RatingResponse response = convertStoryRatingToResponse(rating);
                    response.setDisplayName(rating.getUser().getDisplayName());
                    return response;
                })
                .collect(Collectors.toList());
        
        double averageRating = getStoryAverageRating(storyId);
        
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        result.put("content", responses);
        result.put("totalElements", totalElements);
        result.put("totalPages", totalPages);
        result.put("currentPage", page);
        result.put("averageRating", averageRating);
        
        return result;
    }
}

