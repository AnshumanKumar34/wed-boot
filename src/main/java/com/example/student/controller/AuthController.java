package com.example.student.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import com.example.student.entity.Admin;
import com.example.student.entity.Student;
import com.example.student.security.JwtUtil;
import com.example.student.service.AdminService;
import com.example.student.service.StudentService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private AdminService adminService;

    @Autowired
    private StudentService studentService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        try {
            String email = credentials.get("email");
            String password = credentials.get("password");

            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
            );

            UserDetails userDetails = userDetailsService.loadUserByUsername(email);

            // ✅ DO NOT strip "ROLE_"
            String role = userDetails.getAuthorities()
                                     .iterator()
                                     .next()
                                     .getAuthority(); // e.g. ROLE_STUDENT

            // Pass role with ROLE_ prefix
            String token = jwtUtil.generateToken(email, role);

            Map<String, String> response = new HashMap<>();
            response.put("token", token);
            response.put("role", role);   // keep ROLE_ prefix
            response.put("email", email);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid email or password"));
        }
    }

    @PostMapping("/register/admin")
    public ResponseEntity<?> registerAdmin(@RequestBody Admin admin) {
        try {
            return ResponseEntity.ok(adminService.saveAdmin(admin));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/register/student")
    public ResponseEntity<?> registerStudent(@RequestBody Student student) {
        try {
            return ResponseEntity.ok(studentService.registerStudent(student));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
    


//    // Delete admin
//    @DeleteMapping("/admins/{id}")
//    public ResponseEntity<?> deleteAdmin(@PathVariable Long id) {
//        try {
//            adminService.deleteAdmin(id);
//            return ResponseEntity.ok(Map.of("message", "Admin deleted successfully"));
//        } catch (Exception e) {
//            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
//        }
//    }

}