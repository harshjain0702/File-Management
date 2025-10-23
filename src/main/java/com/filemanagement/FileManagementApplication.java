package com.filemanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main application class for File Management System
 * 
 * Features:
 * - File upload/download/management
 * - User authentication and authorization
 * - Database management with JPA
 * - Caching with Redis
 * - File metadata extraction
 * - Role-based access control
 */
@SpringBootApplication
@EnableCaching
@EnableJpaAuditing
public class FileManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(FileManagementApplication.class, args);
    }
}
