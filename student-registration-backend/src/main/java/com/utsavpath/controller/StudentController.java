package com.utsavpath.controller;

import com.utsavpath.controller.StudentResponse;
import com.utsavpath.dto.ApiResponse;
import com.utsavpath.dto.StudentRegistrationRequest;
import com.utsavpath.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/api/students")
@CrossOrigin(origins = "*")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping(value = "/register", consumes = "multipart/form-data")
    public ResponseEntity<ApiResponse> register(
            @Valid @ModelAttribute StudentRegistrationRequest request,
            @RequestPart(value = "document", required = false) MultipartFile document) {
        ApiResponse response = studentService.registerStudent(request, document);
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }

    @GetMapping("/health")
    public String health() {
        return "Backend is running";
    }

    @GetMapping("/verify")
    public ResponseEntity<StudentResponse> verify(@RequestParam String email) {
        return studentService.findByEmail(email.trim().toLowerCase())
                .map(student -> ResponseEntity.ok(new StudentResponse(student)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // â”€â”€ Get currently logged in student â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping("/me")
    public ResponseEntity<?> getMe() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(new ApiResponse(false, "Not authenticated"));
        }
        String email = authentication.getName();
        return studentService.findByEmail(email)
                .map(student -> ResponseEntity.ok(new StudentResponse(student)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse> updateProfile(@RequestBody com.utsavpath.dto.StudentProfileUpdateRequest updateRequest) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(new ApiResponse(false, "Not authenticated"));
        }
        String email = authentication.getName();
        ApiResponse response = studentService.updateProfileDetails(email, updateRequest);
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/me/photo")
    public ResponseEntity<ApiResponse> updateProfilePhoto(
            @RequestParam("photo") MultipartFile photo) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(new ApiResponse(false, "Not authenticated"));
        }
        String email = authentication.getName();
        ApiResponse response = studentService.updateProfilePhoto(email, photo);
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }
}
