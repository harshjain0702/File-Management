package com.filemanagement.repository;

import com.filemanagement.entity.FileMetadata;
import com.filemanagement.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for FileMetadata entity
 */
@Repository
public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long> {
    
    /**
     * Find files by owner
     */
    Page<FileMetadata> findByOwner(User owner, Pageable pageable);
    
    /**
     * Find files by owner and folder
     */
    Page<FileMetadata> findByOwnerAndFolder(User owner, com.filemanagement.entity.Folder folder, Pageable pageable);
    
    /**
     * Find files by content hash
     */
    Optional<FileMetadata> findByContentHash(String contentHash);
    
    /**
     * Find files by file name
     */
    List<FileMetadata> findByFileNameContainingIgnoreCase(String fileName);
    
    /**
     * Find files by MIME type
     */
    List<FileMetadata> findByMimeType(String mimeType);
    
    /**
     * Find public files
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.isPublic = true")
    Page<FileMetadata> findPublicFiles(Pageable pageable);
    
    /**
     * Find files by owner and file name
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.owner = :owner AND f.fileName LIKE %:fileName%")
    List<FileMetadata> findByOwnerAndFileNameContaining(@Param("owner") User owner, @Param("fileName") String fileName);
    
    /**
     * Find files created after date
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.owner = :owner AND f.createdAt >= :date")
    List<FileMetadata> findByOwnerAndCreatedAtAfter(@Param("owner") User owner, @Param("date") LocalDateTime date);
    
    /**
     * Find files by file extension
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.owner = :owner AND f.fileExtension = :extension")
    List<FileMetadata> findByOwnerAndFileExtension(@Param("owner") User owner, @Param("extension") String extension);
    
    /**
     * Calculate total storage used by user
     */
    @Query("SELECT COALESCE(SUM(f.fileSizeBytes), 0) FROM FileMetadata f WHERE f.owner = :owner")
    Long calculateTotalStorageByOwner(@Param("owner") User owner);
    
    /**
     * Find most downloaded files
     */
    @Query("SELECT f FROM FileMetadata f WHERE f.isPublic = true ORDER BY f.downloadCount DESC")
    List<FileMetadata> findMostDownloadedFiles(Pageable pageable);
}
