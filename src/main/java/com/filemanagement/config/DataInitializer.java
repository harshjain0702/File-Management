package com.filemanagement.config;

import com.filemanagement.entity.Role;
import com.filemanagement.entity.User;
import com.filemanagement.repository.RoleRepository;
import com.filemanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Data initializer for creating default roles and admin user
 */
@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) throws Exception {
        // Create default roles
        createDefaultRoles();
        
        // Create admin user
        createAdminUser();
    }
    
    private void createDefaultRoles() {
        // Create ROLE_USER if not exists
        if (!roleRepository.existsByName("ROLE_USER")) {
            Role userRole = new Role("ROLE_USER", "Default role for all users");
            roleRepository.save(userRole);
        }
        
        // Create ROLE_ADMIN if not exists
        if (!roleRepository.existsByName("ROLE_ADMIN")) {
            Role adminRole = new Role("ROLE_ADMIN", "Administrator role with full access");
            roleRepository.save(adminRole);
        }
        
        // Create ROLE_MODERATOR if not exists
        if (!roleRepository.existsByName("ROLE_MODERATOR")) {
            Role moderatorRole = new Role("ROLE_MODERATOR", "Moderator role for content management");
            roleRepository.save(moderatorRole);
        }
    }
    
    private void createAdminUser() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@filemanagement.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFirstName("System");
            admin.setLastName("Administrator");
            admin.setIsActive(true);
            admin.setStorageQuotaBytes(10737418240L); // 10GB
            
            // Set admin role
            Set<Role> roles = new HashSet<>();
            Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                    .orElseThrow(() -> new RuntimeException("Admin role not found"));
            roles.add(adminRole);
            admin.setRoles(roles);
            
            userRepository.save(admin);
            System.out.println("Admin user created with username: admin, password: admin123");
        }
    }
}
