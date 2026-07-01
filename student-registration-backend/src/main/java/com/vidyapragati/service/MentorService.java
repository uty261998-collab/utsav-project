package com.vidyapragati.service;

import com.vidyapragati.dto.ApiResponse;
import com.vidyapragati.dto.MentorRegistrationRequest;
import com.vidyapragati.entity.Mentor;
import com.vidyapragati.repository.MentorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class MentorService {

    private final MentorRepository mentorRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final FileStorageService fileStorageService;

    public MentorService(MentorRepository mentorRepository,
                          PasswordEncoder passwordEncoder,
                          EmailService emailService,
                          FileStorageService fileStorageService) {
        this.mentorRepository = mentorRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.fileStorageService = fileStorageService;
    }

    public ApiResponse registerMentor(MentorRegistrationRequest request, MultipartFile photo, MultipartFile videoFile) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return new ApiResponse(false, "Passwords do not match.");
        }

        Optional<Mentor> existing = mentorRepository.findByEmail(request.getEmail().trim().toLowerCase());
        if (existing.isPresent()) {
            return new ApiResponse(false, "Account already exists, please login.");
        }

        if (request.getPassword().length() < 8) {
            return new ApiResponse(false, "Password too short.");
        }

        Mentor mentor = new Mentor();
        mentor.setFullName(request.getFullName().trim());
        mentor.setEmail(request.getEmail().trim().toLowerCase());
        mentor.setPassword(passwordEncoder.encode(request.getPassword()));
        mentor.setExpertise(request.getExpertise());
        mentor.setPhone(request.getPhone());
        mentor.setLocation(request.getLocation());
        mentor.setAvailability(request.getAvailability());
        mentor.setBio(request.getBio());
        mentor.setVideoUrl(request.getVideoUrl());
        mentor.setStatus("pending");
        mentor.setEmailVerified(false);
        mentor.setAvgRating(0.0);
        mentor.setTotalReviews(0);
        mentor.setVerificationToken(UUID.randomUUID().toString());
        mentor.setTokenExpiry(LocalDateTime.now().plusHours(24));

        // FIX: actually persist the uploaded bytes to disk via FileStorageService,
        // instead of only remembering the client-supplied filename.
        if (photo != null && !photo.isEmpty()) {
            String storedPhotoName = fileStorageService.store(photo);
            mentor.setPhotoName(storedPhotoName);
        }
        if (videoFile != null && !videoFile.isEmpty()) {
            String storedVideoName = fileStorageService.store(videoFile);
            mentor.setVideoFileName(storedVideoName);
        }

        mentorRepository.save(mentor);

        String link = "http://localhost:8080/api/mentors/verify?token=" + mentor.getVerificationToken();
        emailService.sendVerificationEmail(mentor.getEmail(), link);

        return new ApiResponse(true, "Registration successful. Check your email to verify your account.");
    }

    public ApiResponse verifyMentor(String token) {
        Optional<Mentor> existing = mentorRepository.findByVerificationToken(token);
        if (existing.isEmpty()) {
            return new ApiResponse(false, "Invalid verification link.");
        }

        Mentor mentor = existing.get();
        if (mentor.getTokenExpiry() == null || mentor.getTokenExpiry().isBefore(LocalDateTime.now())) {
            return new ApiResponse(false, "Link expired, request a new one.");
        }

        mentor.setEmailVerified(true);
        mentor.setVerificationToken(null);
        mentor.setTokenExpiry(null);
        mentorRepository.save(mentor);

        return new ApiResponse(true, "Email verified. Your application is under review.");
    }

    public Optional<Mentor> findByEmail(String email) {
        return mentorRepository.findByEmail(email.trim().toLowerCase());
    }

    public Optional<Mentor> findByVerificationToken(String token) {
        return mentorRepository.findByVerificationToken(token);
    }

    public Optional<Mentor> findById(Long id) {
        return mentorRepository.findById(id);
    }

    public List<Mentor> getApprovedMentors() {
        return mentorRepository.findAllByEmailVerifiedTrueAndStatusOrderByAvgRatingDesc("approved");
    }

    public List<Mentor> getPendingMentors() {
        return mentorRepository.findAllByStatus("pending");
    }

    public ApiResponse approveMentor(Long id) {
        Optional<Mentor> opt = mentorRepository.findById(id);
        if (opt.isEmpty()) {
            return new ApiResponse(false, "Mentor not found.");
        }
        Mentor mentor = opt.get();
        mentor.setStatus("approved");
        mentorRepository.save(mentor);
        return new ApiResponse(true, "Mentor approved.");
    }

    public ApiResponse rejectMentor(Long id) {
        Optional<Mentor> opt = mentorRepository.findById(id);
        if (opt.isEmpty()) {
            return new ApiResponse(false, "Mentor not found.");
        }
        Mentor mentor = opt.get();
        mentor.setStatus("rejected");
        mentorRepository.save(mentor);
        return new ApiResponse(true, "Mentor rejected.");
    }
}