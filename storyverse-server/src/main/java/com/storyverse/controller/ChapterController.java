package com.storyverse.controller;

import com.storyverse.dto.*;
import com.storyverse.service.ChapterService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chapters")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ChapterController {

    @Autowired
    private ChapterService chapterService;

    @PostMapping("/story/{storyId}")
    public ResponseEntity<?> createChapter(@PathVariable Integer storyId,
                                          @Valid @RequestBody ChapterRequest request) {
        try {
            ChapterResponse response = chapterService.createChapter(storyId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/{chapterId}")
    public ResponseEntity<?> updateChapter(@PathVariable Integer chapterId,
                                          @Valid @RequestBody ChapterRequest request) {
        try {
            ChapterResponse response = chapterService.updateChapter(chapterId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{chapterId}")
    public ResponseEntity<?> deleteChapter(@PathVariable Integer chapterId) {
        try {
            chapterService.deleteChapter(chapterId);
            return ResponseEntity.ok(new MessageResponse("Chapter deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/{chapterId}")
    public ResponseEntity<?> getChapter(@PathVariable Integer chapterId) {
        try {
            ChapterResponse response = chapterService.getChapterById(chapterId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/story/{storyId}")
    public ResponseEntity<?> getChaptersByStory(@PathVariable Integer storyId) {
        try {
            List<ChapterResponse> chapters = chapterService.getChaptersByStory(storyId);
            return ResponseEntity.ok(chapters);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
