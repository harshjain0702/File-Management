package com.filemanagement.repository;

import com.filemanagement.entity.Folder;
import com.filemanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Folder entity
 */
@Repository
public interface FolderRepository extends JpaRepository<Folder, Long> {
    
    /**
     * Find folders by owner
     */
    List<Folder> findByOwner(User owner);
    
    /**
     * Find folders by owner and parent folder
     */
    List<Folder> findByOwnerAndParentFolder(User owner, Folder parentFolder);
    
    /**
     * Find root folders (no parent)
     */
    @Query("SELECT f FROM Folder f WHERE f.owner = :owner AND f.parentFolder IS NULL")
    List<Folder> findRootFoldersByOwner(@Param("owner") User owner);
    
    /**
     * Find folder by path
     */
    Optional<Folder> findByPath(String path);
    
    /**
     * Find folders by name containing
     */
    List<Folder> findByNameContainingIgnoreCase(String name);
    
    /**
     * Find public folders
     */
    @Query("SELECT f FROM Folder f WHERE f.isPublic = true")
    List<Folder> findPublicFolders();
    
    /**
     * Find folders by owner and name
     */
    @Query("SELECT f FROM Folder f WHERE f.owner = :owner AND f.name LIKE %:name%")
    List<Folder> findByOwnerAndNameContaining(@Param("owner") User owner, @Param("name") String name);
    
    /**
     * Check if folder path exists for owner
     */
    @Query("SELECT COUNT(f) > 0 FROM Folder f WHERE f.owner = :owner AND f.path = :path")
    boolean existsByOwnerAndPath(@Param("owner") User owner, @Param("path") String path);
}
