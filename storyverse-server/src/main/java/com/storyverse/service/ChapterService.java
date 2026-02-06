package com.storyverse.service;

import com.storyverse.dto.ChapterRequest;
import com.storyverse.dto.ChapterResponse;
import com.storyverse.model.*;
import com.storyverse.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ChapterService {

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private StoryRepository storyRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private FollowRepository followRepository;

    @Autowired
    private UserSettingsRepository userSettingsRepository;

    @Autowired
    private AuthService authService;

    public ChapterResponse createChapter(Integer storyId, ChapterRequest request) {
        User author = authService.getCurrentUser();
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));

        if (!story.getUser().getId().equals(author.getId()) && 
            author.getRole() != User.Role.admin) {
            throw new RuntimeException("You are not authorized to add chapters to this story");
        }

        Chapter chapter = new Chapter();
        chapter.setStory(story);
        chapter.setTitle(request.getTitle());
        chapter.setContent(request.getContent());
        
        if (request.getVisibility() != null && !request.getVisibility().isEmpty()) {
            try {
                chapter.setVisibility(Chapter.Visibility.valueOf(request.getVisibility()));
            } catch (IllegalArgumentException e) {
                chapter.setVisibility(Chapter.Visibility.published);
            }
        } else {
            chapter.setVisibility(Chapter.Visibility.published);
        }

        chapter = chapterRepository.save(chapter);
        
        storyRepository.save(story);

        notifyFollowers(story, author, chapter);

        return convertToResponse(chapter, author.getId());
    }

    public ChapterResponse updateChapter(Integer chapterId, ChapterRequest request) {
        User author = authService.getCurrentUser();
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        Story story = chapter.getStory();
        if (story == null) {
            throw new RuntimeException("Story not found");
        }

        if (!story.getUser().getId().equals(author.getId()) && 
            author.getRole() != User.Role.admin) {
            throw new RuntimeException("You are not authorized to update this chapter");
        }

        chapter.setTitle(request.getTitle());
        chapter.setContent(request.getContent());
        
        if (request.getVisibility() != null && !request.getVisibility().isEmpty()) {
            try {
                chapter.setVisibility(Chapter.Visibility.valueOf(request.getVisibility()));
            } catch (IllegalArgumentException e) {
            }
        }

        chapter = chapterRepository.save(chapter);
        
        storyRepository.save(story);
        
        return convertToResponse(chapter, author.getId());
    }

    public void deleteChapter(Integer chapterId) {
        User currentUser = authService.getCurrentUser();
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        Story story = chapter.getStory();
        if (story == null) {
            throw new RuntimeException("Story not found");
        }

        if (!story.getUser().getId().equals(currentUser.getId()) && 
            currentUser.getRole() != User.Role.admin) {
            throw new RuntimeException("You are not authorized to delete this chapter");
        }

        try {
            if (chapter.getComments() != null) {
                chapter.getComments().clear();
            }
            if (chapter.getRatings() != null) {
                chapter.getRatings().clear();
            }
            
            chapterRepository.delete(chapter);
            chapterRepository.flush();
            
            storyRepository.save(story);
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete chapter: " + e.getMessage(), e);
        }
    }

    public ChapterResponse getChapterById(Integer chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        Integer currentUserId = null;
        boolean isAdmin = false;
        try {
            User currentUser = authService.getCurrentUser();
            currentUserId = currentUser.getId();
            isAdmin = currentUser.getRole() == User.Role.admin;
        } catch (Exception e) {
        }
        
        Story story = chapter.getStory();
        if (chapter.getVisibility() == Chapter.Visibility.draft) {
            if (!isAdmin && (currentUserId == null || !story.getUser().getId().equals(currentUserId))) {
                throw new RuntimeException("Chapter not found");
            }
        }
        
        if (chapter.getVisibility() == Chapter.Visibility.published && story != null) {
            try {
                storyRepository.findById(story.getId()).ifPresent(s -> {
                    s.setViews(s.getViews() != null ? s.getViews() + 1 : 1);
                    storyRepository.save(s);
                });
            } catch (Exception e) {
            }
        }

        return convertToResponse(chapter, currentUserId);
    }

    public List<ChapterResponse> getChaptersByStory(Integer storyId) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new RuntimeException("Story not found"));
                
        List<Chapter> chapters = chapterRepository.findByStoryOrderByCreatedAtAsc(story);
        
        Integer currentUserId = null;
        try {
            currentUserId = authService.getCurrentUser().getId();
        } catch (Exception e) {
        }

        final Integer userId = currentUserId;
        final boolean isAuthor = userId != null && story.getUser().getId().equals(userId);
        
        return chapters.stream()
                .filter(chapter -> isAuthor || chapter.getVisibility() == Chapter.Visibility.published)
                .map(chapter -> convertToResponse(chapter, userId))
                .toList();
    }

    private ChapterResponse convertToResponse(Chapter chapter, Integer currentUserId) {
        ChapterResponse response = new ChapterResponse();
        response.setId(chapter.getId());
        response.setStoryId(chapter.getStory() != null ? chapter.getStory().getId() : null);
        response.setAuthorId(chapter.getStory() != null && chapter.getStory().getUser() != null ? 
                             chapter.getStory().getUser().getId() : null);
        response.setTitle(chapter.getTitle());
        response.setContent(chapter.getContent());
        response.setVisibility(chapter.getVisibility() != null ? chapter.getVisibility().name() : "published");
        response.setCreatedAt(chapter.getCreatedAt());
        response.setUpdatedAt(chapter.getUpdatedAt());
        
        if (currentUserId != null) {
            response.setLiked(false);
        }

        return response;
    }

    private void notifyFollowers(Story story, User author, Chapter chapter) {
        List<Follow> followers = followRepository.findByFollowing(author);
        
        for (Follow follow : followers) {
            UserSettings followerSettings = userSettingsRepository.findByUser(follow.getFollower()).orElse(null);
            if (followerSettings == null || followerSettings.getNotifyChapterUpdates()) {
                String authorName = (author.getDisplayName() != null && !author.getDisplayName().isEmpty()) 
                    ? author.getDisplayName() + " (" + author.getUsername() + ")" 
                    : author.getUsername();
                Notification notification = new Notification();
                notification.setUser(follow.getFollower());
                notification.setType(Notification.NotificationType.story_update);
                notification.setMessage(authorName + " dodał(a) nowy rozdział do \"" + story.getTitle() + "\"");
                notification.setStoryId(story.getId());
                notification.setChapterId(chapter.getId());
                notificationRepository.save(notification);
            }
        }
    }
}
