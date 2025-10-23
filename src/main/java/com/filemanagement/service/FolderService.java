package com.filemanagement.service;

import com.filemanagement.entity.Folder;
import com.filemanagement.entity.User;
import com.filemanagement.repository.FolderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service class for Folder management
 */
@Service
@Transactional
public class FolderService {
    
    @Autowired
    private FolderRepository folderRepository;
    
    /**
     * Create a new folder
     */
    @CacheEvict(value = "folders", allEntries = true)
    public Folder createFolder(String name, String description, User owner, Long parentFolderId) {
        // Check if folder name already exists in the same parent
        String path = generateFolderPath(name, owner, parentFolderId);
        
        if (folderRepository.existsByOwnerAndPath(owner, path)) {
            throw new RuntimeException("Folder with this name already exists in the same location");
        }
        
        Folder folder = new Folder();
        folder.setName(name);
        folder.setDescription(description);
        folder.setPath(path);
        folder.setOwner(owner);
        
        // Set parent folder if provided
        if (parentFolderId != null) {
            Optional<Folder> parentFolder = folderRepository.findById(parentFolderId);
            if (parentFolder.isPresent() && parentFolder.get().getOwner().equals(owner)) {
                folder.setParentFolder(parentFolder.get());
            }
        }
        
        return folderRepository.save(folder);
    }
    
    /**
     * Get folder by ID
     */
    @Cacheable(value = "folders", key = "#folderId")
    public Optional<Folder> getFolderById(Long folderId) {
        return folderRepository.findById(folderId);
    }
    
    /**
     * Get folders by user
     */
    public List<Folder> getFoldersByUser(User user) {
        return folderRepository.findByOwner(user);
    }
    
    /**
     * Get root folders by user
     */
    public List<Folder> getRootFoldersByUser(User user) {
        return folderRepository.findRootFoldersByOwner(user);
    }
    
    /**
     * Get subfolders
     */
    public List<Folder> getSubFolders(Long folderId, User user) {
        Optional<Folder> parentFolder = folderRepository.findById(folderId);
        if (parentFolder.isPresent() && parentFolder.get().getOwner().equals(user)) {
            return folderRepository.findByOwnerAndParentFolder(user, parentFolder.get());
        }
        return List.of();
    }
    
    /**
     * Search folders by name
     */
    public List<Folder> searchFoldersByName(User user, String name) {
        return folderRepository.findByOwnerAndNameContaining(user, name);
    }
    
    /**
     * Update folder
     */
    @CacheEvict(value = "folders", key = "#folderId")
    public Optional<Folder> updateFolder(Long folderId, String name, String description, Boolean isPublic, User user) {
        Optional<Folder> folder = folderRepository.findById(folderId);
        if (folder.isPresent() && folder.get().getOwner().equals(user)) {
            if (name != null && !name.equals(folder.get().getName())) {
                // Check if new name already exists in the same parent
                String newPath = generateFolderPath(name, user, 
                    folder.get().getParentFolder() != null ? folder.get().getParentFolder().getId() : null);
                
                if (folderRepository.existsByOwnerAndPath(user, newPath)) {
                    throw new RuntimeException("Folder with this name already exists in the same location");
                }
                
                folder.get().setName(name);
                folder.get().setPath(newPath);
            }
            
            if (description != null) {
                folder.get().setDescription(description);
            }
            
            if (isPublic != null) {
                folder.get().setIsPublic(isPublic);
            }
            
            return Optional.of(folderRepository.save(folder.get()));
        }
        return Optional.empty();
    }
    
    /**
     * Delete folder
     */
    @CacheEvict(value = "folders", allEntries = true)
    public boolean deleteFolder(Long folderId, User user) {
        Optional<Folder> folder = folderRepository.findById(folderId);
        if (folder.isPresent() && folder.get().getOwner().equals(user)) {
            // Check if folder has subfolders or files
            if (!folder.get().getSubFolders().isEmpty() || !folder.get().getFiles().isEmpty()) {
                throw new RuntimeException("Cannot delete folder that contains files or subfolders");
            }
            
            folderRepository.delete(folder.get());
            return true;
        }
        return false;
    }
    
    /**
     * Get public folders
     */
    public List<Folder> getPublicFolders() {
        return folderRepository.findPublicFolders();
    }
    
    /**
     * Get folder by path
     */
    public Optional<Folder> getFolderByPath(String path) {
        return folderRepository.findByPath(path);
    }
    
    /**
     * Generate folder path
     */
    private String generateFolderPath(String folderName, User owner, Long parentFolderId) {
        if (parentFolderId == null) {
            return "/" + owner.getUsername() + "/" + folderName;
        } else {
            Optional<Folder> parentFolder = folderRepository.findById(parentFolderId);
            if (parentFolder.isPresent()) {
                return parentFolder.get().getPath() + "/" + folderName;
            }
        }
        return "/" + owner.getUsername() + "/" + folderName;
    }
}
