package com.utsavpath.controller;

import com.utsavpath.entity.Mentor;
import com.utsavpath.entity.Student;
import com.utsavpath.repository.MentorRepository;
import com.utsavpath.repository.StudentRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.utsavpath.security.JwtUtil;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final MentorRepository mentorRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final com.utsavpath.service.OtpService otpService;

    public AuthController(MentorRepository mentorRepository,
                          StudentRepository studentRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil,
                          com.utsavpath.service.OtpService otpService) {
        this.mentorRepository = mentorRepository;
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.otpService = otpService;
    }

    // ── Mentor Login ──────────────────────────────────────────────────────────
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

        if (!"approved".equals(mentor.getStatus()))
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Your account is pending admin approval."));

        if (mentor.getPassword() == null) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "requireSetPassword", true,
                "email", mentor.getEmail(),
                "message", "Please set your password."
            ));
        }

        if (!passwordEncoder.matches(password, mentor.getPassword()))
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Incorrect password."));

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

    // ── Mentor: Set Password (when logging in with an email that has no password yet) ──
    @PostMapping("/mentor/set-password")
    public ResponseEntity<?> mentorSetPassword(@RequestBody Map<String, String> body) {
        String email       = body.get("email");
        String newPassword = body.get("newPassword");

        if (email == null || newPassword == null || newPassword.length() < 6)
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Email and a password of at least 6 characters are required."));

        Optional<Mentor> opt = mentorRepository.findByEmail(email.trim().toLowerCase());
        if (opt.isEmpty())
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "Mentor not found."));

        Mentor mentor = opt.get();

        if (!"approved".equals(mentor.getStatus()))
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Your account is pending admin approval."));

        // Only allow setting if password is null (initial setup)
        if (mentor.getPassword() != null)
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Password already set. Please use the login or forgot password flow."));

        mentor.setPassword(passwordEncoder.encode(newPassword));
        mentorRepository.save(mentor);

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

    // ── Mentor OTP Login: Step 1 — Send OTP ─────────────────────────────────
    @PostMapping("/mentor/send-otp")
    public ResponseEntity<?> sendMentorOtp(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");

        if (phone == null || phone.isBlank())
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number is required."));

        phone = phone.replaceAll("[^0-9]", "");

        Optional<Mentor> opt = mentorRepository.findFirstByPhoneOrderByCreatedAtDesc(phone);
        if (opt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "No account found with this mobile number."));
        }

        if (!"approved".equals(opt.get().getStatus())) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Your account is pending admin approval."));
        }

        com.utsavpath.service.OtpService.OtpResponse otpRes = otpService.requestOtp(phone);
        if (!otpRes.success) {
            return ResponseEntity.status(429).body(Map.of("success", false, "message", otpRes.message));
        }

        return ResponseEntity.ok(Map.of("success", true, "message", otpRes.message));
    }

    // ── Mentor OTP Login: Step 2 — Verify OTP ───────────────────────────────
    @PostMapping("/mentor/verify-otp")
    public ResponseEntity<?> verifyMentorOtp(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String otp   = body.get("otp");

        if (phone == null || otp == null)
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number and OTP are required."));

        phone = phone.replaceAll("[^0-9]", "");

        Optional<Mentor> opt = mentorRepository.findFirstByPhoneOrderByCreatedAtDesc(phone);
        if (opt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "No account found with this mobile number."));
        }

        Mentor mentor = opt.get();

        if (!"approved".equals(mentor.getStatus())) {
            return ResponseEntity.status(403).body(Map.of("success", false, "message", "Your account is pending admin approval."));
        }

        com.utsavpath.service.OtpService.OtpResponse otpRes = otpService.verifyOtp(phone, otp.trim());
        if (!otpRes.success) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", otpRes.message));
        }

        String token = jwtUtil.generateTokenByPhone(mentor.getId(), mentor.getPhone(), "ROLE_MENTOR");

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

    // ── Student Login: Email + Password ───────────────────────────────────────
    @PostMapping("/student/login")
    public ResponseEntity<?> studentLogin(@RequestBody Map<String, String> body) {
        String email    = body.get("email");
        String password = body.get("password");

        if (email == null || password == null)
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Email and password are required."));

        java.util.List<Student> list = studentRepository.findByEmail(email.trim().toLowerCase());
        if (list.isEmpty())
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Email has not been registered. Create an account with your email."));

        Student student = list.get(0);

        if (student.getPassword() == null) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "requireSetPassword", true,
                "email", student.getEmail(),
                "message", "Please set your password."
            ));
        }

        if (!passwordEncoder.matches(password, student.getPassword()))
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Incorrect password."));

        String token = jwtUtil.generateToken(student.getId(), student.getEmail(), "ROLE_STUDENT");

        return ResponseEntity.ok(Map.of(
            "success",     true,
            "token",       token,
            "studentId",   student.getId(),
            "name",        student.getName() != null ? student.getName() : "",
            "email",       student.getEmail() != null ? student.getEmail() : "",
            "phone",       student.getStudentPhone() != null ? student.getStudentPhone() : ""
        ));
    }

    // ── Student: Set Password (when logging in with an email that has no password yet) ──
    @PostMapping("/student/set-password")
    public ResponseEntity<?> studentSetPassword(@RequestBody Map<String, String> body) {
        String email       = body.get("email");
        String newPassword = body.get("newPassword");

        if (email == null || newPassword == null || newPassword.length() < 6)
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Email and a password of at least 6 characters are required."));

        java.util.List<Student> list = studentRepository.findByEmail(email.trim().toLowerCase());
        if (list.isEmpty())
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "Student not found."));

        Student student = list.get(0);

        // Only allow setting if password is null (initial setup)
        if (student.getPassword() != null)
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Password already set. Please use the login or forgot password flow."));

        student.setPassword(passwordEncoder.encode(newPassword));
        studentRepository.save(student);

        // Auto-login after setting password
        String token = jwtUtil.generateToken(student.getId(), student.getEmail(), "ROLE_STUDENT");

        return ResponseEntity.ok(Map.of(
            "success",     true,
            "token",       token,
            "studentId",   student.getId(),
            "name",        student.getName() != null ? student.getName() : "",
            "email",       student.getEmail() != null ? student.getEmail() : "",
            "phone",       student.getStudentPhone() != null ? student.getStudentPhone() : ""
        ));
    }

    // ── Student OTP Login: Step 1 — Send OTP ─────────────────────────────────
    @PostMapping("/student/send-otp")
    public ResponseEntity<?> sendStudentOtp(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String type = body.get("type"); // "login" or "register"

        if (phone == null || phone.isBlank())
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number is required."));

        phone = phone.replaceAll("[^0-9]", "");
        if (!phone.matches("^[6-9][0-9]{9}$"))
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Please enter a valid 10-digit Indian mobile number."));

        java.util.List<Student> list = studentRepository.findByStudentPhone(phone);
        if ("login".equalsIgnoreCase(type) && list.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "No account found with this mobile number. Please register first."));
        }
        if ("register".equalsIgnoreCase(type) && !list.isEmpty()) {
            return ResponseEntity.status(409).body(Map.of("success", false, "message", "An account with this mobile number already exists. Please login."));
        }

        com.utsavpath.service.OtpService.OtpResponse otpRes = otpService.requestOtp(phone);
        if (!otpRes.success) {
            return ResponseEntity.status(429).body(Map.of("success", false, "message", otpRes.message));
        }

        return ResponseEntity.ok(Map.of("success", true, "message", otpRes.message));
    }

    // ── Student OTP Login/Verify: Step 2 — Verify OTP ───────────────────────────────
    @PostMapping("/student/verify-otp")
    public ResponseEntity<?> verifyStudentOtp(@RequestBody Map<String, String> body) {
        String phone = body.get("phone");
        String otp   = body.get("otp");
        String type  = body.get("type"); // "login" or "register"

        if (phone == null || otp == null)
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Mobile number and OTP are required."));

        phone = phone.replaceAll("[^0-9]", "");

        java.util.List<Student> list = studentRepository.findByStudentPhone(phone);
        if ("login".equalsIgnoreCase(type) && list.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("success", false, "message", "No account found with this mobile number."));
        }

        com.utsavpath.service.OtpService.OtpResponse otpRes = otpService.verifyOtp(phone, otp.trim());
        if (!otpRes.success) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", otpRes.message));
        }

        // If it's a registration verification, we just return success without a token
        if ("register".equalsIgnoreCase(type) || list.isEmpty()) {
            return ResponseEntity.ok(Map.of("success", true, "message", "Mobile number verified successfully."));
        }

        Student student = list.get(0);
        // Issue JWT — subject is phone number
        String token = jwtUtil.generateTokenByPhone(student.getId(), student.getStudentPhone(), "ROLE_STUDENT");

        return ResponseEntity.ok(Map.of(
            "success",   true,
            "token",     token,
            "studentId", student.getId(),
            "name",      student.getName() != null ? student.getName() : "",
            "phone",     student.getStudentPhone()
        ));
    }
}
