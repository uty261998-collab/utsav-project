package com.vidyapragati.controller;

import com.vidyapragati.controller.StudentResponse;
import com.vidyapragati.dto.ApiResponse;
import com.vidyapragati.dto.StudentRegistrationRequest;
import com.vidyapragati.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.ModelAttribute;

@RestController
@RequestMapping("/api/students")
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
}
