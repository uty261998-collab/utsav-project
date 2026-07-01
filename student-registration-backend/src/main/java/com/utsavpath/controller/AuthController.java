package com.utsavpath.controller;

import com.utsavpath.entity.Mentor;
import com.utsavpath.entity.Student;
import com.utsavpath.repository.MentorRepository;
import com.utsavpath.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.utsavpath.security.JwtUtil;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final MentorRepository mentorRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(MentorRepository mentorRepository,
                          StudentRepository studentRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.mentorRepository = mentorRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    // â”€â”€ Mentor Login â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping("/mentor/login")
    public ResponseEntity<?> mentorLogin(@RequestBody Map<String, String> body) {
        String email    = body.get("email");
        String password = body.get("password");

        if (email == null || password == null)
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Email and password are required."));

        Optional<Mentor> opt = mentorRepository.findByEmail(email.trim().toLowerCase());
        if (opt.isEmpty())
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "No mentor found with this email."));

        Mentor mentor = opt.get();

        if (!passwordEncoder.matches(password, mentor.getPassword()))
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Incorrect password."));

        if (!"approved".equals(mentor.getStatus()))
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Your account is pending admin approval."));

        String token = jwtUtil.generateToken(mentor.getId(), mentor.getEmail(), "ROLE_MENTOR");

        return ResponseEntity.ok(Map.of(
            "success", true,
            "token", token,
            "mentorId", mentor.getId(),
            "fullName", mentor.getFullName(),
            "email",    mentor.getEmail(),
            "role",     mentor.getExpertise(),
            "avgRating", mentor.getAvgRating()
        ));
    }

    // â”€â”€ Student Login (by email â€” looks up registered student) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping("/student/login")
    public ResponseEntity<?> studentLogin(@RequestBody Map<String, String> body) {
        String email    = body.get("email");
        String password = body.get("password");

        if (email == null || password == null)
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Email and password are required."));

        Optional<Student> opt = studentRepository.findByEmail(email.trim().toLowerCase());
        if (opt.isEmpty())
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "No student found with this email."));

        Student student = opt.get();

        if (!passwordEncoder.matches(password, student.getPassword()))
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Incorrect password."));

        String token = jwtUtil.generateToken(student.getId(), student.getEmail(), "ROLE_STUDENT");

        return ResponseEntity.ok(Map.of(
            "success",     true,
            "token",       token,
            "studentId",   student.getId(),
            "name",        student.getName(),
            "email",       student.getEmail(),
            "phone",       student.getStudentPhone() != null ? student.getStudentPhone() : ""
        ));
    }
}
