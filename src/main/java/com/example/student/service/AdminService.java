package com.example.student.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.student.entity.Admin;
import com.example.student.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;


import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ✅ Create or Update Admin (profile)
    public Admin saveAdmin(Admin admin) {
        if (admin.getId() != null) {
            // Fetch existing admin from DB
            Optional<Admin> existingAdminOpt = adminRepository.findById(admin.getId());
            if (existingAdminOpt.isPresent()) {
                Admin existingAdmin = existingAdminOpt.get();

                // Preserve old password if not provided
                if (admin.getPassword() == null || admin.getPassword().isEmpty()) {
                    admin.setPassword(existingAdmin.getPassword());
                } else if (!admin.getPassword().startsWith("$2a$")) {
                    // Encode new password if provided and not already hashed
                    admin.setPassword(passwordEncoder.encode(admin.getPassword()));
                }
            }
        } else {
            // New admin creation - encode password if not encoded
            if (admin.getPassword() != null && !admin.getPassword().startsWith("$2a$")) {
                admin.setPassword(passwordEncoder.encode(admin.getPassword()));
            }
        }
        return adminRepository.save(admin);
    }


    // ✅ Get Admin by ID (for profile)
    public Optional<Admin> getAdminById(Long id) {
        return adminRepository.findById(id);
    }
    
    public Optional<Admin> findByEmail(String email) {
        return adminRepository.findByEmail(email);
    }

}