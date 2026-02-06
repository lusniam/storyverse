package com.storyverse.controller;

import com.storyverse.dto.*;
import com.storyverse.model.Announcement;
import com.storyverse.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/test")
    public ResponseEntity<?> testAdminAccess() {
        return ResponseEntity.ok(new MessageResponse("Admin access working!"));
    }

    @PutMapping("/users/{userId}/ban")
    public ResponseEntity<?> banUser(@PathVariable Integer userId) {
        try {
            adminService.banUser(userId);
            return ResponseEntity.ok(new MessageResponse("User banned successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/users/{userId}/unban")
    public ResponseEntity<?> unbanUser(@PathVariable Integer userId) {
        try {
            adminService.unbanUser(userId);
            return ResponseEntity.ok(new MessageResponse("User unbanned successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PostMapping("/announcements")
    public ResponseEntity<?> createAnnouncement(@RequestBody Map<String, String> request) {
        try {
            String title = request.get("title");
            String content = request.get("content");

            Announcement announcement = adminService.createAnnouncement(title, content);
            return ResponseEntity.ok(announcement);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/announcements")
    public ResponseEntity<?> getAllAnnouncements() {
        try {
            List<Announcement> announcements = adminService.getActiveAnnouncements();
            return ResponseEntity.ok(announcements);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/announcements/{announcementId}")
    public ResponseEntity<?> deleteAnnouncement(@PathVariable Integer announcementId) {
        try {
            adminService.deleteAnnouncement(announcementId);
            return ResponseEntity.ok(new MessageResponse("Announcement deleted"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getStatistics() {
        try {
            Map<String, Object> stats = adminService.getStatistics();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers(@RequestParam(defaultValue = "") String search) {
        try {
            List<Map<String, Object>> users = adminService.getAllUsers(search);
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer userId) {
        try {
            adminService.deleteUser(userId);
            return ResponseEntity.ok(new MessageResponse("User deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @GetMapping("/stories")
    public ResponseEntity<?> getAllStories(@RequestParam(defaultValue = "") String search) {
        try {
            List<Map<String, Object>> stories = adminService.getAllStories(search);
            return ResponseEntity.ok(stories);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/stories/{storyId}")
    public ResponseEntity<?> deleteStory(@PathVariable Integer storyId) {
        try {
            adminService.deleteStory(storyId);
            return ResponseEntity.ok(new MessageResponse("Story deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/stories/{storyId}/visibility")
    public ResponseEntity<?> updateStoryVisibility(@PathVariable Integer storyId, @RequestBody Map<String, String> request) {
        try {
            String visibility = request.get("visibility");
            adminService.updateStoryVisibility(storyId, visibility);
            return ResponseEntity.ok(new MessageResponse("Story visibility updated"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/users/{userId}")
    public ResponseEntity<?> updateUser(@PathVariable Integer userId, @RequestBody Map<String, String> request) {
        try {
            adminService.updateUser(userId, request);
            return ResponseEntity.ok(new MessageResponse("User updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }

    @PutMapping("/users/{userId}/reset-password")
    public ResponseEntity<?> resetUserPassword(@PathVariable Integer userId, @RequestBody Map<String, String> request) {
        try {
            String newPassword = request.get("newPassword");
            adminService.resetUserPassword(userId, newPassword);
            return ResponseEntity.ok(new MessageResponse("Password reset successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
    }
}
