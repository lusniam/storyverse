package com.storyverse.controller;

import com.storyverse.dto.*;
import com.storyverse.model.Rating;
import com.storyverse.service.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/ratings")
@CrossOrigin(origins = "*", maxAge = 3600)
public class RatingController {

    @Autowired
    private RatingService ratingService;

    @PostMapping("/chapter/{chapterId}")
    public ResponseEntity<?> rateChapter(@PathVariable Integer chapterId,
                                        @RequestBody Map<String, Integer> request) {
        try {
            Integer rating = request.get("rating");
            if (rating == null) {
                return ResponseEntity.badRequest().body(new MessageResponse("Rating is required"));
            }
            Rating result = ratingService.rateChapter(chapterId, rating);
            RatingResponse response = ratingService.convertRatingToResponse(result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/chapter/{chapterId}")
    public ResponseEntity<?> getChapterRatings(@PathVariable Integer chapterId,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        try {
            Map<String, Object> result = ratingService.getChapterRatingsWithPagination(chapterId, page, size);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/chapter/{chapterId}/my")
    public ResponseEntity<?> getMyRating(@PathVariable Integer chapterId) {
        try {
            Optional<Rating> rating = ratingService.getMyRating(chapterId);
            if (rating.isPresent()) {
                RatingResponse response = ratingService.convertRatingToResponse(rating.get());
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/chapter/{chapterId}/average")
    public ResponseEntity<?> getAverageRating(@PathVariable Integer chapterId) {
        try {
            double average = ratingService.getAverageRating(chapterId);
            Map<String, Object> response = new HashMap<>();
            response.put("chapterId", chapterId);
            response.put("averageRating", average);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    // Story rating endpoints
    @PostMapping("/story/{storyId}")
    public ResponseEntity<?> rateStory(@PathVariable Integer storyId,
                                       @RequestBody Map<String, Integer> request) {
        try {
            Integer rating = request.get("rating");
            if (rating == null) {
                return ResponseEntity.badRequest().body(new MessageResponse("Rating is required"));
            }
            Rating result = ratingService.rateStory(storyId, rating);
            RatingResponse response = ratingService.convertStoryRatingResponse(result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/story/{storyId}")
    public ResponseEntity<?> getStoryRatings(@PathVariable Integer storyId,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        try {
            Map<String, Object> result = ratingService.getStoryRatingsWithPagination(storyId, page, size);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/story/{storyId}/my")
    public ResponseEntity<?> getMyStoryRating(@PathVariable Integer storyId) {
        try {
            Optional<Rating> rating = ratingService.getMyStoryRating(storyId);
            if (rating.isPresent()) {
                RatingResponse response = ratingService.convertStoryRatingResponse(rating.get());
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/story/{storyId}/average")
    public ResponseEntity<?> getStoryAverageRating(@PathVariable Integer storyId) {
        try {
            double average = ratingService.getStoryAverageRating(storyId);
            Map<String, Object> response = new HashMap<>();
            response.put("storyId", storyId);
            response.put("averageRating", average);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
