package com.utsavpath.controller;

import com.utsavpath.entity.Admin;
import com.utsavpath.repository.AdminRepository;
import com.utsavpath.security.JwtUtil;
import lombok.Data;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth/admin")
@CrossOrigin(origins = "*")
public class AdminAuthController {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AdminAuthController(AdminRepository adminRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Optional<Admin> adminOpt = adminRepository.findByEmail(request.getEmail());
        
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            if (passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
                if (!admin.isActive()) {
                    return ResponseEntity.status(403).body("Account is inactive.");
                }

                // Update last login
                admin.setLastLoginAt(LocalDateTime.now());
                adminRepository.save(admin);

                // Generate token
                String token = jwtUtil.generateToken(admin.getId(), admin.getEmail(), admin.getRole());
                return ResponseEntity.ok(new JwtResponse(token));
            }
        }
        
        return ResponseEntity.status(401).body("Invalid credentials");
    }

    @Data
    static class LoginRequest {
        private String email;
        private String password;
    }

    @Data
    static class JwtResponse {
        private String token;
        public JwtResponse(String token) {
            this.token = token;
        }
    }
}
