package com.storyverse.service;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path fileStorageLocation;

    public FileStorageService(@Value("${file.upload-dir:uploads}") String uploadDir) {
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
            // Create subdirectories for different file types
            Files.createDirectories(this.fileStorageLocation.resolve("avatars"));
            Files.createDirectories(this.fileStorageLocation.resolve("covers"));
            Files.createDirectories(this.fileStorageLocation.resolve("general"));
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    public String storeFile(MultipartFile file, String type) {
        // Normalize file name
        String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
        
        try {
            // Check if the file's name contains invalid characters
            if (originalFileName.contains("..")) {
                throw new RuntimeException("Sorry! Filename contains invalid path sequence " + originalFileName);
            }

            // Generate unique filename - always use .jpg for compressed images
            String fileName = UUID.randomUUID().toString() + ".jpg";

            // Determine target location based on type
            Path targetLocation;
            if ("avatars".equals(type) || "covers".equals(type)) {
                targetLocation = this.fileStorageLocation.resolve(type).resolve(fileName);
            } else {
                targetLocation = this.fileStorageLocation.resolve("general").resolve(fileName);
            }

            // Check if file is an image and compress it
            String contentType = file.getContentType();
            if (contentType != null && contentType.startsWith("image/")) {
                compressAndStoreImage(file, targetLocation, type);
            } else {
                // Copy file as-is if not an image
                Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }

            return fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + originalFileName + ". Please try again!", ex);
        }
    }

    private void compressAndStoreImage(MultipartFile file, Path targetLocation, String type) throws IOException {
        // Read the image
        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(file.getBytes()));
        
        if (originalImage == null) {
            throw new IOException("Invalid image file");
        }

        // Determine max dimensions based on type
        int maxWidth;
        int maxHeight;
        double quality;

        switch (type) {
            case "avatars":
                // Avatars: smaller, square-ish
                maxWidth = 400;
                maxHeight = 400;
                quality = 0.85;
                break;
            case "covers":
                // Story covers: larger, 3:4 aspect ratio typical
                maxWidth = 800;
                maxHeight = 1200;
                quality = 0.85;
                break;
            default:
                // General images
                maxWidth = 1920;
                maxHeight = 1920;
                quality = 0.85;
                break;
        }

        // Compress and resize the image
        Thumbnails.of(originalImage)
                .size(maxWidth, maxHeight)
                .outputQuality(quality)
                .outputFormat("jpg")
                .toFile(targetLocation.toFile());
    }

    public Resource loadFileAsResource(String fileName, String type) {
        try {
            Path filePath;
            if ("avatars".equals(type) || "covers".equals(type)) {
                filePath = this.fileStorageLocation.resolve(type).resolve(fileName).normalize();
            } else {
                filePath = this.fileStorageLocation.resolve("general").resolve(fileName).normalize();
            }
            
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("File not found " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("File not found " + fileName, ex);
        }
    }

    public void deleteFile(String fileName, String type) {
        try {
            Path filePath;
            if ("avatars".equals(type) || "covers".equals(type)) {
                filePath = this.fileStorageLocation.resolve(type).resolve(fileName).normalize();
            } else {
                filePath = this.fileStorageLocation.resolve("general").resolve(fileName).normalize();
            }
            
            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            throw new RuntimeException("Could not delete file " + fileName, ex);
        }
    }
}
