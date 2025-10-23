package com.filemanagement.controller;

import com.filemanagement.entity.FileMetadata;
import com.filemanagement.entity.User;
import com.filemanagement.service.AuthService;
import com.filemanagement.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

/**
 * REST Controller for File management
 */
@RestController
@RequestMapping("/api/files")
public class FileController {
    
    @Autowired
    private FileService fileService;
    
    @Autowired
    private AuthService authService;
    
    /**
     * Upload a file
     */
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file,
                                       @RequestParam(value = "folderId", required = false) Long folderId) {
        try {
            User currentUser = authService.getCurrentUser();
            FileMetadata uploadedFile = fileService.uploadFile(file, currentUser, folderId);
            
            return ResponseEntity.ok(uploadedFile);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body("Error uploading file: " + e.getMessage());
        }
    }
    
    /**
     * Download a file
     */
    @GetMapping("/download/{fileId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long fileId) {
        try {
            Optional<FileMetadata> fileMetadata = fileService.getFileById(fileId);
            if (fileMetadata.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            // Check permissions
            User currentUser = authService.getCurrentUser();
            if (!fileMetadata.get().getOwner().equals(currentUser) && !fileMetadata.get().getIsPublic()) {
                return ResponseEntity.status(403).build();
            }
            
            Path filePath = Paths.get(fileMetadata.get().getFilePath());
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists()) {
                // Increment download count
                fileService.incrementDownloadCount(fileId);
                
                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(fileMetadata.get().getMimeType()))
                        .header(HttpHeaders.CONTENT_DISPOSITION, 
                                "attachment; filename=\"" + fileMetadata.get().getOriginalFileName() + "\"")
                        .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Get user files
     */
    @GetMapping("/my-files")
    public ResponseEntity<Page<FileMetadata>> getUserFiles(Pageable pageable) {
        try {
            User currentUser = authService.getCurrentUser();
            Page<FileMetadata> files = fileService.getFilesByUser(currentUser, pageable);
            return ResponseEntity.ok(files);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Get files by folder
     */
    @GetMapping("/folder/{folderId}")
    public ResponseEntity<Page<FileMetadata>> getFilesByFolder(@PathVariable Long folderId, Pageable pageable) {
        try {
            User currentUser = authService.getCurrentUser();
            // Additional folder ownership check would be needed here
            Page<FileMetadata> files = fileService.getFilesByUser(currentUser, pageable);
            return ResponseEntity.ok(files);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Search files by name
     */
    @GetMapping("/search")
    public ResponseEntity<List<FileMetadata>> searchFiles(@RequestParam String fileName) {
        try {
            User currentUser = authService.getCurrentUser();
            List<FileMetadata> files = fileService.searchFilesByName(currentUser, fileName);
            return ResponseEntity.ok(files);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Get files by extension
     */
    @GetMapping("/by-extension")
    public ResponseEntity<List<FileMetadata>> getFilesByExtension(@RequestParam String extension) {
        try {
            User currentUser = authService.getCurrentUser();
            List<FileMetadata> files = fileService.getFilesByExtension(currentUser, extension);
            return ResponseEntity.ok(files);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Update file metadata
     */
    @PutMapping("/{fileId}")
    public ResponseEntity<?> updateFile(@PathVariable Long fileId,
                                      @RequestParam(required = false) String newName,
                                      @RequestParam(required = false) Boolean isPublic) {
        try {
            User currentUser = authService.getCurrentUser();
            Optional<FileMetadata> updatedFile = fileService.updateFileMetadata(fileId, newName, isPublic, currentUser);
            
            if (updatedFile.isPresent()) {
                return ResponseEntity.ok(updatedFile.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body("Error updating file: " + e.getMessage());
        }
    }
    
    /**
     * Delete a file
     */
    @DeleteMapping("/{fileId}")
    public ResponseEntity<?> deleteFile(@PathVariable Long fileId) {
        try {
            User currentUser = authService.getCurrentUser();
            boolean deleted = fileService.deleteFile(fileId, currentUser);
            
            if (deleted) {
                return ResponseEntity.ok("File deleted successfully");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body("Error deleting file: " + e.getMessage());
        }
    }
    
    /**
     * Get public files
     */
    @GetMapping("/public")
    public ResponseEntity<Page<FileMetadata>> getPublicFiles(Pageable pageable) {
        Page<FileMetadata> files = fileService.getPublicFiles(pageable);
        return ResponseEntity.ok(files);
    }
    
    /**
     * Get most downloaded files
     */
    @GetMapping("/popular")
    public ResponseEntity<List<FileMetadata>> getMostDownloadedFiles(Pageable pageable) {
        List<FileMetadata> files = fileService.getMostDownloadedFiles(pageable);
        return ResponseEntity.ok(files);
    }
}
