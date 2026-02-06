package com.storyverse.service;

import com.storyverse.dto.CommentResponse;
import com.storyverse.model.*;
import com.storyverse.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ChapterRepository chapterRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserSettingsRepository userSettingsRepository;

    @Autowired
    private AuthService authService;

    public Comment createComment(Integer chapterId, String content, Integer parentCommentId) {
        User currentUser = authService.getCurrentUser();
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));

        // Check if story author allows comments (skip check for admins)
        boolean isAdmin = currentUser.getRole() == User.Role.admin;
        Story story = chapter.getStory();
        if (story != null && !isAdmin) {
            UserSettings authorSettings = userSettingsRepository.findByUser(story.getUser()).orElse(null);
            if (authorSettings != null && !authorSettings.getAllowComments()) {
                throw new RuntimeException("Author has disabled comments on their stories");
            }
        }

        Comment comment = new Comment();
        comment.setChapter(chapter);
        comment.setUser(currentUser);
        comment.setContent(content);
        
        if (parentCommentId != null) {
            Comment parentComment = commentRepository.findById(parentCommentId)
                    .orElseThrow(() -> new RuntimeException("Parent comment not found"));
            comment.setParentComment(parentComment);
            
            // Powiadom autora komentarza o odpowiedzi
            if (!parentComment.getUser().getId().equals(currentUser.getId())) {
                String commenterName = (currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) 
                    ? currentUser.getDisplayName() + " (" + currentUser.getUsername() + ")" 
                    : currentUser.getUsername();
                Notification notification = new Notification();
                notification.setUser(parentComment.getUser());
                notification.setType(Notification.NotificationType.comment);
                notification.setMessage(commenterName + " odpowiedział(a) na Twój komentarz");
                notification.setStoryId(chapter.getStory() != null ? chapter.getStory().getId() : null);
                notification.setChapterId(chapter.getId());
                notification.setCommentId(parentComment.getId());
                notificationRepository.save(notification);
            }
        } else {
            // Powiadom autora opowiadania o nowym komentarzu (reuse story variable from above)
            if (story != null && !story.getUser().getId().equals(currentUser.getId())) {
                // Check if author wants comment notifications
                UserSettings authorSettings = userSettingsRepository.findByUser(story.getUser()).orElse(null);
                if (authorSettings == null || authorSettings.getNotifyComments()) {
                    String commenterName = (currentUser.getDisplayName() != null && !currentUser.getDisplayName().isEmpty()) 
                        ? currentUser.getDisplayName() + " (" + currentUser.getUsername() + ")" 
                        : currentUser.getUsername();
                    Notification notification = new Notification();
                    notification.setUser(story.getUser());
                    notification.setType(Notification.NotificationType.comment);
                    notification.setMessage(commenterName + " skomentował(a) \"" + story.getTitle() + "\"");
                    notification.setStoryId(story.getId());
                    notification.setChapterId(chapter.getId());
                    notificationRepository.save(notification);
                }
            }
        }

        return commentRepository.save(comment);
    }

    public Comment updateComment(Integer commentId, String content) {
        User currentUser = authService.getCurrentUser();
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        // Allow admin or comment owner to update
        boolean isAdmin = currentUser.getRole() == User.Role.admin;
        if (!comment.getUser().getId().equals(currentUser.getId()) && !isAdmin) {
            throw new RuntimeException("You are not authorized to update this comment");
        }

        comment.setContent(content);
        return commentRepository.save(comment);
    }

    public void deleteComment(Integer commentId) {
        User currentUser = authService.getCurrentUser();
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        boolean isAdmin = currentUser.getRole() == User.Role.admin;
        if (!comment.getUser().getId().equals(currentUser.getId()) && !isAdmin) {
            throw new RuntimeException("You are not authorized to delete this comment");
        }

        commentRepository.delete(comment);
    }

    public Page<Comment> getCommentsByChapter(Integer chapterId, int page, int size) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new RuntimeException("Chapter not found"));
        Pageable pageable = PageRequest.of(page, size);
        return commentRepository.findByChapter(chapter, pageable);
    }

    // Convert Comment to CommentResponse DTO
    private CommentResponse convertToResponse(Comment comment) {
        CommentResponse response = new CommentResponse();
        response.setId(comment.getId());
        response.setUserId(comment.getUser().getId());
        response.setUsername(comment.getUser().getUsername());
        response.setDisplayName(comment.getUser().getDisplayName());
        response.setChapterId(comment.getChapter().getId());
        response.setParentCommentId(comment.getParentComment() != null ? comment.getParentComment().getId() : null);
        response.setContent(comment.getContent());
        response.setCreatedAt(comment.getCreatedAt());
        return response;
    }

    public CommentResponse convertCommentToResponse(Comment comment) {
        return convertToResponse(comment);
    }

    public Page<CommentResponse> convertCommentsPageToResponses(Page<Comment> comments) {
        return comments.map(this::convertToResponse);
    }
}

