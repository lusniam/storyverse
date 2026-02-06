package com.storyverse.controller;

import com.storyverse.model.Announcement;
import com.storyverse.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AnnouncementController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/active")
    public ResponseEntity<?> getActiveAnnouncements() {
        try {
            List<Announcement> announcements = adminService.getActiveAnnouncements();
            return ResponseEntity.ok(announcements);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
