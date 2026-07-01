package com.vidyapragati.controller;

import com.vidyapragati.dto.ApiResponse;
import com.vidyapragati.dto.MentorRegistrationRequest;
import com.vidyapragati.service.MentorService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/mentors")
public class MentorController {

    private final MentorService mentorService;

    public MentorController(MentorService mentorService) {
        this.mentorService = mentorService;
    }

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

    @GetMapping("/verify")
    public ResponseEntity<ApiResponse> verify(@RequestParam String token) {
        ApiResponse response = mentorService.verifyMentor(token);
        return response.isSuccess()
                ? ResponseEntity.ok(response)
                : ResponseEntity.badRequest().body(response);
    }

    @GetMapping
    public List<MentorSummaryResponse> listApprovedMentors() {
        return mentorService.getApprovedMentors().stream()
                .map(MentorSummaryResponse::new)
                .collect(Collectors.toList());
    }
}
