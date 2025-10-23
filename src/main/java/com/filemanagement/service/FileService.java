package com.filemanagement.service;

import com.filemanagement.entity.FileMetadata;
import com.filemanagement.entity.Folder;
import com.filemanagement.entity.User;
import com.filemanagement.repository.FileMetadataRepository;
import com.filemanagement.repository.FolderRepository;
import com.filemanagement.repository.UserRepository;
import org.apache.tika.Tika;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for File management
 */
@Service
@Transactional
public class FileService {
    
    private static final Logger logger = LoggerFactory.getLogger(FileService.class);
    
    @Autowired
    private FileMetadataRepository fileMetadataRepository;
    
    @Autowired
    private FolderRepository folderRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Value("${app.file.upload-dir}")
    private String uploadDir;
    
    private final Tika tika = new Tika();
    
    /**
     * Upload a file
     */
    @CacheEvict(value = "files", allEntries = true)
    public FileMetadata uploadFile(MultipartFile file, User user, Long folderId) {
        try {
            // Validate file
            if (file.isEmpty()) {
                throw new RuntimeException("File is empty");
            }
            
            // Check storage quota
            if (!checkStorageQuota(user, file.getSize())) {
                throw new RuntimeException("Storage quota exceeded");
            }
            
            // Generate unique filename
            String originalFileName = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFileName);
            String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
            
            // Create upload directory if not exists
            Path uploadPath = Paths.get(uploadDir, user.getUsername());
            Files.createDirectories(uploadPath);
            
            // Save file
            Path filePath = uploadPath.resolve(uniqueFileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // Get file metadata
            String mimeType = tika.detect(filePath.toFile());
            String contentHash = calculateFileHash(filePath);
            
            // Create file metadata
            FileMetadata fileMetadata = new FileMetadata();
            fileMetadata.setFileName(uniqueFileName);
            fileMetadata.setOriginalFileName(originalFileName);
            fileMetadata.setFilePath(filePath.toString());
            fileMetadata.setFileSizeBytes(file.getSize());
            fileMetadata.setMimeType(mimeType);
            fileMetadata.setFileExtension(fileExtension);
            fileMetadata.setContentHash(contentHash);
            fileMetadata.setOwner(user);
            
            // Set folder if provided
            if (folderId != null) {
                Optional<Folder> folder = folderRepository.findById(folderId);
                if (folder.isPresent() && folder.get().getOwner().equals(user)) {
                    fileMetadata.setFolder(folder.get());
                }
            }
            
            // Save to database
            FileMetadata savedFile = fileMetadataRepository.save(fileMetadata);
            
            // Update user storage
            updateUserStorage(user);
            
            logger.info("File uploaded successfully: {}", originalFileName);
            return savedFile;
            
        } catch (IOException e) {
            logger.error("Error uploading file: {}", e.getMessage());
            throw new RuntimeException("Error uploading file: " + e.getMessage());
        }
    }
    
    /**
     * Download a file
     */
    @Cacheable(value = "files", key = "#fileId")
    public Optional<FileMetadata> getFileById(Long fileId) {
        return fileMetadataRepository.findById(fileId);
    }
    
    /**
     * Get files by user
     */
    public Page<FileMetadata> getFilesByUser(User user, Pageable pageable) {
        return fileMetadataRepository.findByOwner(user, pageable);
    }
    
    /**
     * Get files by user and folder
     */
    public Page<FileMetadata> getFilesByUserAndFolder(User user, Folder folder, Pageable pageable) {
        return fileMetadataRepository.findByOwnerAndFolder(user, folder, pageable);
    }
    
    /**
     * Search files by name
     */
    public List<FileMetadata> searchFilesByName(User user, String fileName) {
        return fileMetadataRepository.findByOwnerAndFileNameContaining(user, fileName);
    }
    
    /**
     * Get files by extension
     */
    public List<FileMetadata> getFilesByExtension(User user, String extension) {
        return fileMetadataRepository.findByOwnerAndFileExtension(user, extension);
    }
    
    /**
     * Delete a file
     */
    @CacheEvict(value = "files", allEntries = true)
    public boolean deleteFile(Long fileId, User user) {
        Optional<FileMetadata> fileMetadata = fileMetadataRepository.findById(fileId);
        if (fileMetadata.isPresent() && fileMetadata.get().getOwner().equals(user)) {
            try {
                // Delete physical file
                Files.deleteIfExists(Paths.get(fileMetadata.get().getFilePath()));
                
                // Delete from database
                fileMetadataRepository.delete(fileMetadata.get());
                
                // Update user storage
                updateUserStorage(user);
                
                logger.info("File deleted successfully: {}", fileMetadata.get().getOriginalFileName());
                return true;
            } catch (IOException e) {
                logger.error("Error deleting file: {}", e.getMessage());
                return false;
            }
        }
        return false;
    }
    
    /**
     * Update file metadata
     */
    @CacheEvict(value = "files", key = "#fileId")
    public Optional<FileMetadata> updateFileMetadata(Long fileId, String newName, Boolean isPublic, User user) {
        Optional<FileMetadata> fileMetadata = fileMetadataRepository.findById(fileId);
        if (fileMetadata.isPresent() && fileMetadata.get().getOwner().equals(user)) {
            if (newName != null) {
                fileMetadata.get().setOriginalFileName(newName);
            }
            if (isPublic != null) {
                fileMetadata.get().setIsPublic(isPublic);
            }
            return Optional.of(fileMetadataRepository.save(fileMetadata.get()));
        }
        return Optional.empty();
    }
    
    /**
     * Increment download count
     */
    @CacheEvict(value = "files", key = "#fileId")
    public void incrementDownloadCount(Long fileId) {
        Optional<FileMetadata> fileMetadata = fileMetadataRepository.findById(fileId);
        if (fileMetadata.isPresent()) {
            fileMetadata.get().setDownloadCount(fileMetadata.get().getDownloadCount() + 1);
            fileMetadata.get().setLastAccessed(LocalDateTime.now());
            fileMetadataRepository.save(fileMetadata.get());
        }
    }
    
    /**
     * Get public files
     */
    public Page<FileMetadata> getPublicFiles(Pageable pageable) {
        return fileMetadataRepository.findPublicFiles(pageable);
    }
    
    /**
     * Get most downloaded files
     */
    public List<FileMetadata> getMostDownloadedFiles(Pageable pageable) {
        return fileMetadataRepository.findMostDownloadedFiles(pageable);
    }
    
    /**
     * Check if file exists by content hash
     */
    public boolean fileExistsByHash(String contentHash) {
        return fileMetadataRepository.findByContentHash(contentHash).isPresent();
    }
    
    /**
     * Get file extension
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }
    
    /**
     * Calculate file hash
     */
    private String calculateFileHash(Path filePath) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] fileBytes = Files.readAllBytes(filePath);
            byte[] hashBytes = md.digest(fileBytes);
            
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException | IOException e) {
            logger.error("Error calculating file hash: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * Check storage quota
     */
    private boolean checkStorageQuota(User user, long fileSize) {
        long currentUsed = user.getUsedStorageBytes();
        long quota = user.getStorageQuotaBytes();
        return (currentUsed + fileSize) <= quota;
    }
    
    /**
     * Update user storage
     */
    private void updateUserStorage(User user) {
        Long totalStorage = fileMetadataRepository.calculateTotalStorageByOwner(user);
        user.setUsedStorageBytes(totalStorage);
        userRepository.save(user);
    }
}
