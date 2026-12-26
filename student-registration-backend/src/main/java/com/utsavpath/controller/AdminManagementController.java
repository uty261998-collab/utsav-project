package com.utsavpath.controller;

import com.utsavpath.dto.ApiResponse;
import com.utsavpath.entity.Admin;
import com.utsavpath.repository.AdminRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/superadmin/admins")
@CrossOrigin(origins = "*")
public class AdminManagementController {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminManagementController(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createAdmin(@RequestBody AdminRequest request, Authentication authentication) {
        if (adminRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Email already exists"));
        }

        boolean isMasterAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MASTER_ADMIN"));

        String role = request.getRole();
        if (role == null || role.isEmpty()) {
            role = "ROLE_ADMIN";
        } else if (!role.startsWith("ROLE_")) {
            role = "ROLE_" + role.toUpperCase();
        }

        if (isMasterAdmin && (role.equals("ROLE_SUPER_ADMIN") || role.equals("ROLE_MASTER_ADMIN"))) {
            return ResponseEntity.status(403).body(new ApiResponse(false, "Master Admins cannot create Super Admins or Master Admins"));
        }

        Admin admin = new Admin();
        admin.setName(request.getName());
        admin.setEmail(request.getEmail());
        admin.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        admin.setRole(role);
        admin.setActive(true);

        adminRepository.save(admin);
        return ResponseEntity.ok(new ApiResponse(true, "Admin created successfully"));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> toggleAdminStatus(@PathVariable Long id, @RequestParam boolean active, Authentication authentication) {
        Optional<Admin> adminOpt = adminRepository.findById(id);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            boolean isMasterAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MASTER_ADMIN"));

            if (isMasterAdmin && (admin.getRole().equals("ROLE_SUPER_ADMIN") || admin.getRole().equals("ROLE_MASTER_ADMIN"))) {
                return ResponseEntity.status(403).body(new ApiResponse(false, "Master Admins cannot modify Super Admins or Master Admins"));
            }

            admin.setActive(active);
            adminRepository.save(admin);
            return ResponseEntity.ok(new ApiResponse(true, "Admin status updated"));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAdmin(@PathVariable Long id, Authentication authentication) {
        Optional<Admin> adminOpt = adminRepository.findById(id);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            boolean isMasterAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_MASTER_ADMIN"));

            if (isMasterAdmin && (admin.getRole().equals("ROLE_SUPER_ADMIN") || admin.getRole().equals("ROLE_MASTER_ADMIN"))) {
                return ResponseEntity.status(403).body(new ApiResponse(false, "Master Admins cannot delete Super Admins or Master Admins"));
            }

            adminRepository.deleteById(id);
            return ResponseEntity.ok(new ApiResponse(true, "Admin deleted"));
        }
        return ResponseEntity.notFound().build();
    }

    public static class AdminRequest {
        private String name;
        private String email;
        private String password;
        private String role;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
    }
}
