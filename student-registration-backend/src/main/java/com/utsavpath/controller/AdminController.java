package com.utsavpath.controller;

import com.utsavpath.dto.ApiResponse;
import com.utsavpath.service.MentorService;
import com.utsavpath.entity.Student;
import com.utsavpath.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/mentors")
public class AdminController {

    private final MentorService mentorService;
    private final StudentRepository studentRepository;

    public AdminController(MentorService mentorService, StudentRepository studentRepository) {
        this.mentorService = mentorService;
        this.studentRepository = studentRepository;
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

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteMentor(@PathVariable Long id) {
        ApiResponse res = mentorService.deleteMentor(id);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.badRequest().body(res);
    }

    @GetMapping("/students")
    public List<Student> listStudents() {
        return studentRepository.findAll();
    }

    @DeleteMapping("/students/{id}")
    @Transactional
    public ResponseEntity<ApiResponse> deleteStudent(@PathVariable Long id) {
        if (!studentRepository.existsById(id)) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Student not found."));
        }
        studentRepository.deleteById(id);
        return ResponseEntity.ok(new ApiResponse(true, "Student profile deleted successfully."));
    }
}
