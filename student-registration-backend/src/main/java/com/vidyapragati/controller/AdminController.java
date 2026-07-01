package com.vidyapragati.controller;

import com.vidyapragati.dto.ApiResponse;
import com.vidyapragati.service.MentorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/mentors")
public class AdminController {

    private final MentorService mentorService;

    public AdminController(MentorService mentorService) {
        this.mentorService = mentorService;
    }

    @GetMapping("/pending")
    public List<MentorSummaryResponse> listPending() {
        return mentorService.getPendingMentors().stream()
                .map(MentorSummaryResponse::new)
                .collect(Collectors.toList());
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse> approve(@PathVariable Long id) {
        ApiResponse res = mentorService.approveMentor(id);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.badRequest().body(res);
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse> reject(@PathVariable Long id) {
        ApiResponse res = mentorService.rejectMentor(id);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.badRequest().body(res);
    }
}
