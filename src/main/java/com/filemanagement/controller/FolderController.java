package com.filemanagement.controller;

import com.filemanagement.entity.Folder;
import com.filemanagement.entity.User;
import com.filemanagement.service.AuthService;
import com.filemanagement.service.FolderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * REST Controller for Folder management
 */
@RestController
@RequestMapping("/api/folders")
public class FolderController {
    
    @Autowired
    private FolderService folderService;
    
    @Autowired
    private AuthService authService;
    
    /**
     * Create a new folder
     */
    @PostMapping
    public ResponseEntity<?> createFolder(@RequestParam String name,
                                       @RequestParam(required = false) String description,
                                       @RequestParam(required = false) Long parentFolderId) {
        try {
            User currentUser = authService.getCurrentUser();
            Folder folder = folderService.createFolder(name, description, currentUser, parentFolderId);
            return ResponseEntity.ok(folder);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body("Error creating folder: " + e.getMessage());
        }
    }
    
    /**
     * Get user folders
     */
    @GetMapping
    public ResponseEntity<List<Folder>> getUserFolders() {
        try {
            User currentUser = authService.getCurrentUser();
            List<Folder> folders = folderService.getFoldersByUser(currentUser);
            return ResponseEntity.ok(folders);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Get root folders
     */
    @GetMapping("/root")
    public ResponseEntity<List<Folder>> getRootFolders() {
        try {
            User currentUser = authService.getCurrentUser();
            List<Folder> folders = folderService.getRootFoldersByUser(currentUser);
            return ResponseEntity.ok(folders);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Get subfolders
     */
    @GetMapping("/{folderId}/subfolders")
    public ResponseEntity<List<Folder>> getSubFolders(@PathVariable Long folderId) {
        try {
            User currentUser = authService.getCurrentUser();
            List<Folder> folders = folderService.getSubFolders(folderId, currentUser);
            return ResponseEntity.ok(folders);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Get folder by ID
     */
    @GetMapping("/{folderId}")
    public ResponseEntity<Folder> getFolder(@PathVariable Long folderId) {
        try {
            User currentUser = authService.getCurrentUser();
            Optional<Folder> folder = folderService.getFolderById(folderId);
            
            if (folder.isPresent() && folder.get().getOwner().equals(currentUser)) {
                return ResponseEntity.ok(folder.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Search folders by name
     */
    @GetMapping("/search")
    public ResponseEntity<List<Folder>> searchFolders(@RequestParam String name) {
        try {
            User currentUser = authService.getCurrentUser();
            List<Folder> folders = folderService.searchFoldersByName(currentUser, name);
            return ResponseEntity.ok(folders);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * Update folder
     */
    @PutMapping("/{folderId}")
    public ResponseEntity<?> updateFolder(@PathVariable Long folderId,
                                       @RequestParam(required = false) String name,
                                       @RequestParam(required = false) String description,
                                       @RequestParam(required = false) Boolean isPublic) {
        try {
            User currentUser = authService.getCurrentUser();
            Optional<Folder> updatedFolder = folderService.updateFolder(folderId, name, description, isPublic, currentUser);
            
            if (updatedFolder.isPresent()) {
                return ResponseEntity.ok(updatedFolder.get());
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body("Error updating folder: " + e.getMessage());
        }
    }
    
    /**
     * Delete folder
     */
    @DeleteMapping("/{folderId}")
    public ResponseEntity<?> deleteFolder(@PathVariable Long folderId) {
        try {
            User currentUser = authService.getCurrentUser();
            boolean deleted = folderService.deleteFolder(folderId, currentUser);
            
            if (deleted) {
                return ResponseEntity.ok("Folder deleted successfully");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body("Error deleting folder: " + e.getMessage());
        }
    }
    
    /**
     * Get public folders
     */
    @GetMapping("/public")
    public ResponseEntity<List<Folder>> getPublicFolders() {
        List<Folder> folders = folderService.getPublicFolders();
        return ResponseEntity.ok(folders);
    }
}
