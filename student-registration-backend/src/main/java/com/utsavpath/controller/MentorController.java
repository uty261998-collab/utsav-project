package com.utsavpath.controller;

import com.utsavpath.dto.ApiResponse;
import com.utsavpath.dto.MentorRegistrationRequest;
import com.utsavpath.service.MentorService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@RestController
@RequestMapping("/api/mentors")
@CrossOrigin(origins = "*")
public class MentorController {

    private final MentorService mentorService;

    public MentorController(MentorService mentorService) {
        this.mentorService = mentorService;
    }

    // â”€â”€ Step 1: Register (saves mentor + sends OTP SMS) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> register(
            @Valid @ModelAttribute MentorRegistrationRequest request,
            @RequestPart(value = "photo", required = false) MultipartFile photo,
            @RequestPart(value = "video_file", required = false) MultipartFile videoFile) {

        ApiResponse response = mentorService.registerMentor(request, photo, videoFile);
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }

    // â”€â”€ Step 2: Verify OTP sent to phone â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse> verifyOtp(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String otp   = body.get("otp");

        if (phone == null || phone.isBlank() || otp == null || otp.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Phone and OTP are required."));
        }

        ApiResponse response = mentorService.verifyOtp(phone, otp);
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }

    // â”€â”€ Resend OTP â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse> resendOtp(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");

        if (phone == null || phone.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Phone number is required."));
        }

        ApiResponse response = mentorService.resendOtp(phone);
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }

    // â”€â”€ Legacy email-link verify (kept for backward compat) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping("/verify")
    public ResponseEntity<ApiResponse> verify(@RequestParam String token) {
        ApiResponse response = mentorService.verifyMentor(token);
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }

    // â”€â”€ List approved mentors (public) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping
    public List<MentorSummaryResponse> listApprovedMentors() {
        return mentorService.getApprovedMentors().stream()
                .map(MentorSummaryResponse::new)
                .collect(Collectors.toList());
    }

    // â”€â”€ Get single mentor by ID (public) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping("/{id}")
    public ResponseEntity<MentorSummaryResponse> getMentorById(@PathVariable Long id) {
        return mentorService.findById(id)
                .map(mentor -> ResponseEntity.ok(new MentorSummaryResponse(mentor)))
                .orElse(ResponseEntity.notFound().build());
    }

    // â”€â”€ Get currently logged in mentor â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping("/me")
    public ResponseEntity<?> getMe() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body(new ApiResponse(false, "Not authenticated"));
        }
        
        // If credentials hold the user ID, we can use it, otherwise fallback to subject parsing
        Long id = null;
        if (authentication.getCredentials() instanceof Long) {
            id = (Long) authentication.getCredentials();
            return mentorService.findById(id)
                    .map(mentor -> ResponseEntity.ok(mentor))
                    .orElse(ResponseEntity.notFound().build());
        }

        String subject = authentication.getName();
        if (subject != null && subject.contains("@")) {
            return mentorService.findByEmail(subject)
                    .map(mentor -> ResponseEntity.ok(mentor))
                    .orElse(ResponseEntity.notFound().build());
        } else {
            // subject is phone number
            return mentorService.findFirstByPhone(subject)
                    .map(mentor -> ResponseEntity.ok(mentor))
                    .orElse(ResponseEntity.notFound().build());
        }
    }
}
