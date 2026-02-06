package com.storyverse.controller;

import com.storyverse.dto.MessageResponse;
import com.storyverse.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@CrossOrigin(origins = "*", maxAge = 3600)
public class FileUploadController {

    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file,
                                       @RequestParam(value = "type", defaultValue = "general") String type) {
        try {
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(new MessageResponse("Please select a file to upload"));
            }

            // Validate file type (images only)
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(new MessageResponse("Only image files are allowed"));
            }

            // Validate file size (already limited by Spring config, but double-check)
            if (file.getSize() > 10 * 1024 * 1024) { // 10MB
                return ResponseEntity.badRequest().body(new MessageResponse("File size exceeds maximum limit of 10MB"));
            }

            String fileName = fileStorageService.storeFile(file, type);
            String fileUrl = "/api/files/" + type + "/" + fileName;

            Map<String, String> response = new HashMap<>();
            response.put("fileName", fileName);
            response.put("fileUrl", fileUrl);
            response.put("fileType", file.getContentType());
            response.put("size", String.valueOf(file.getSize()));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Failed to upload file: " + e.getMessage()));
        }
    }

    @GetMapping("/{type}/{fileName:.+}")
    public ResponseEntity<Resource> downloadFile(@PathVariable String type, @PathVariable String fileName) {
        try {
            Resource resource = fileStorageService.loadFileAsResource(fileName, type);

            // Try to determine file's content type
            String contentType = "application/octet-stream";
            if (fileName.toLowerCase().endsWith(".jpg") || fileName.toLowerCase().endsWith(".jpeg")) {
                contentType = "image/jpeg";
            } else if (fileName.toLowerCase().endsWith(".png")) {
                contentType = "image/png";
            } else if (fileName.toLowerCase().endsWith(".gif")) {
                contentType = "image/gif";
            } else if (fileName.toLowerCase().endsWith(".webp")) {
                contentType = "image/webp";
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                    // Cache headers - cache for 7 days
                    .header(HttpHeaders.CACHE_CONTROL, "public, max-age=604800, immutable")
                    .header(HttpHeaders.EXPIRES, String.valueOf(System.currentTimeMillis() + 604800000L))
                    // ETag for validation
                    .header(HttpHeaders.ETAG, "\"" + fileName + "-" + resource.contentLength() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{type}/{fileName:.+}")
    public ResponseEntity<?> deleteFile(@PathVariable String type, @PathVariable String fileName) {
        try {
            fileStorageService.deleteFile(fileName, type);
            return ResponseEntity.ok(new MessageResponse("File deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Failed to delete file: " + e.getMessage()));
        }
    }
}
