package com.storyverse.controller;

import com.storyverse.dto.*;
import com.storyverse.model.Library;
import com.storyverse.service.LibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/library")
@CrossOrigin(origins = "*", maxAge = 3600)
public class LibraryController {

    @Autowired
    private LibraryService libraryService;

    @GetMapping
    public ResponseEntity<?> getMyLibrary() {
        try {
            List<LibraryResponse> library = libraryService.getMyLibraryResponses();
            return ResponseEntity.ok(library);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/{storyId}")
    public ResponseEntity<?> addToLibrary(@PathVariable Integer storyId,
                                         @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            if (status == null) {
                status = "to_read";
            }
            Library library = libraryService.addToLibrary(storyId, status);
            LibraryResponse response = libraryService.convertLibraryToResponse(library);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/{storyId}")
    public ResponseEntity<?> updateLibraryItem(@PathVariable Integer storyId,
                                              @RequestBody Map<String, String> request) {
        try {
            String status = request.get("status");
            Library library = libraryService.updateLibraryItem(storyId, status);
            LibraryResponse response = libraryService.convertLibraryToResponse(library);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{storyId}")
    public ResponseEntity<?> removeFromLibrary(@PathVariable Integer storyId) {
        try {
            libraryService.removeFromLibrary(storyId);
            return ResponseEntity.ok(new MessageResponse("Story removed from library"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/{storyId}/check")
    public ResponseEntity<?> checkInLibrary(@PathVariable Integer storyId) {
        try {
            boolean isInLibrary = libraryService.isInLibrary(storyId);
            return ResponseEntity.ok(Map.of("isInLibrary", isInLibrary));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}

