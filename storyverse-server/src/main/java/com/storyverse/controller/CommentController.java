package com.storyverse.controller;

import com.storyverse.dto.*;
import com.storyverse.model.Comment;
import com.storyverse.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "*", maxAge = 3600)
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/chapter/{chapterId}")
    public ResponseEntity<?> createComment(@PathVariable Integer chapterId,
                                          @Valid @RequestBody CommentRequest request) {
        try {
            Comment comment = commentService.createComment(
                chapterId, 
                request.getContent(), 
                request.getParentCommentId()
            );
            CommentResponse response = commentService.convertCommentToResponse(comment);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/{commentId}")
    public ResponseEntity<?> updateComment(@PathVariable Integer commentId,
                                          @Valid @RequestBody CommentRequest request) {
        try {
            Comment comment = commentService.updateComment(commentId, request.getContent());
            CommentResponse response = commentService.convertCommentToResponse(comment);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<?> deleteComment(@PathVariable Integer commentId) {
        try {
            commentService.deleteComment(commentId);
            return ResponseEntity.ok(new MessageResponse("Comment deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/chapter/{chapterId}")
    public ResponseEntity<?> getCommentsByChapter(
            @PathVariable Integer chapterId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        try {
            Page<Comment> comments = commentService.getCommentsByChapter(chapterId, page, size);
            Page<CommentResponse> responses = commentService.convertCommentsPageToResponses(comments);
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
