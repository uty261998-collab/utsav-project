package com.utsavpath.service;

import com.utsavpath.dto.ApiResponse;
import com.utsavpath.dto.MentorRegistrationRequest;
import com.utsavpath.entity.Mentor;
import com.utsavpath.repository.MentorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MentorService {

    private final MentorRepository mentorRepository;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;
    private final FileStorageService fileStorageService;

    public MentorService(MentorRepository mentorRepository,
                          PasswordEncoder passwordEncoder,
                          OtpService otpService,
                          FileStorageService fileStorageService) {
        this.mentorRepository = mentorRepository;
        this.passwordEncoder = passwordEncoder;
        this.otpService = otpService;
        this.fileStorageService = fileStorageService;
    }

    // â”€â”€ Step 1: Register mentor & send OTP â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public ApiResponse registerMentor(MentorRegistrationRequest request,
                                       MultipartFile photo,
                                       MultipartFile videoFile) {

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return new ApiResponse(false, "Passwords do not match.");
        }

        Optional<Mentor> existing = mentorRepository.findByEmail(
                request.getEmail().trim().toLowerCase());
        if (existing.isPresent()) {
            return new ApiResponse(false, "Account already exists, please login.");
        }

        if (request.getPassword().length() < 8) {
            return new ApiResponse(false, "Password too short.");
        }

        // Clean phone â€” keep only digits
        String cleanPhone = request.getPhone().replaceAll("[^0-9]", "");

        // Generate 6-digit OTP
        String otp = otpService.generateOtp();

        Mentor mentor = new Mentor();
        mentor.setFullName(request.getFullName().trim());
        mentor.setEmail(request.getEmail().trim().toLowerCase());
        mentor.setPassword(passwordEncoder.encode(request.getPassword()));
        mentor.setExpertise(request.getExpertise());
        mentor.setPhone(cleanPhone);
        mentor.setLocation(request.getLocation());
        mentor.setBio(request.getBio());
        mentor.setVideoUrl(request.getVideoUrl());
        mentor.setStatus("pending");
        mentor.setEmailVerified(true);           // SKIPPED OTP FOR TESTING
        mentor.setAvgRating(0.0);
        mentor.setTotalReviews(0);
        mentor.setVerificationToken(null);       // NO OTP
        mentor.setTokenExpiry(null);             // NO OTP

        if (photo != null && !photo.isEmpty()) {
            mentor.setPhotoName(fileStorageService.store(photo));
        }
        if (videoFile != null && !videoFile.isEmpty()) {
            mentor.setVideoFileName(fileStorageService.store(videoFile));
        }

        mentorRepository.save(mentor);

        // Send OTP via SMS (SKIPPED FOR TESTING)
        // otpService.sendOtp(cleanPhone, otp);

        return new ApiResponse(true,
                "Registration successful! (OTP bypassed for testing)");
    }

    // â”€â”€ Step 2: Verify OTP sent to phone â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public ApiResponse verifyOtp(String phone, String otp) {
        String cleanPhone = phone.replaceAll("[^0-9]", "");

        Optional<Mentor> opt = mentorRepository.findByPhone(cleanPhone);
        if (opt.isEmpty()) {
            return new ApiResponse(false, "No registration found for this phone number.");
        }

        Mentor mentor = opt.get();

        if (mentor.isEmailVerified()) {
            return new ApiResponse(false, "Phone already verified. Your application is under review.");
        }

        if (mentor.getVerificationToken() == null ||
            !mentor.getVerificationToken().equals(otp)) {
            return new ApiResponse(false, "Incorrect OTP. Please try again.");
        }

        if (mentor.getTokenExpiry() == null ||
            mentor.getTokenExpiry().isBefore(LocalDateTime.now())) {
            return new ApiResponse(false, "OTP has expired. Please request a new one.");
        }

        // Mark as phone-verified
        mentor.setEmailVerified(true);
        mentor.setVerificationToken(null);
        mentor.setTokenExpiry(null);
        mentorRepository.save(mentor);

        return new ApiResponse(true,
                "Phone verified successfully! Your application is now under admin review. " +
                "We will contact you within 3 business days.");
    }

    // â”€â”€ Resend OTP â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public ApiResponse resendOtp(String phone) {
        String cleanPhone = phone.replaceAll("[^0-9]", "");

        Optional<Mentor> opt = mentorRepository.findByPhone(cleanPhone);
        if (opt.isEmpty()) {
            return new ApiResponse(false, "No registration found for this phone number.");
        }

        Mentor mentor = opt.get();

        if (mentor.isEmailVerified()) {
            return new ApiResponse(false, "Phone already verified. Your application is under review.");
        }

        // Generate a fresh OTP
        String newOtp = otpService.generateOtp();
        mentor.setVerificationToken(newOtp);
        mentor.setTokenExpiry(LocalDateTime.now().plusMinutes(5));
        mentorRepository.save(mentor);

        otpService.sendOtp(cleanPhone, newOtp);

        return new ApiResponse(true, "A new OTP has been sent to " + cleanPhone + ".");
    }

    // â”€â”€ Legacy token-based verify (kept for backward compat) â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public ApiResponse verifyMentor(String token) {
        Optional<Mentor> existing = mentorRepository.findByVerificationToken(token);
        if (existing.isEmpty()) {
            return new ApiResponse(false, "Invalid verification link.");
        }
        Mentor mentor = existing.get();
        if (mentor.getTokenExpiry() == null ||
            mentor.getTokenExpiry().isBefore(LocalDateTime.now())) {
            return new ApiResponse(false, "Link expired, request a new one.");
        }
        mentor.setEmailVerified(true);
        mentor.setVerificationToken(null);
        mentor.setTokenExpiry(null);
        mentorRepository.save(mentor);
        return new ApiResponse(true, "Verified. Your application is under review.");
    }

    // â”€â”€ Other service methods â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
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
        if (opt.isEmpty()) return new ApiResponse(false, "Mentor not found.");
        Mentor mentor = opt.get();
        mentor.setStatus("approved");
        mentor.setEmailVerified(true);
        mentorRepository.save(mentor);
        return new ApiResponse(true, "Mentor approved.");
    }

    public ApiResponse rejectMentor(Long id) {
        Optional<Mentor> opt = mentorRepository.findById(id);
        if (opt.isEmpty()) return new ApiResponse(false, "Mentor not found.");
        Mentor mentor = opt.get();
        mentor.setStatus("rejected");
        mentorRepository.save(mentor);
        return new ApiResponse(true, "Mentor rejected.");
    }
}