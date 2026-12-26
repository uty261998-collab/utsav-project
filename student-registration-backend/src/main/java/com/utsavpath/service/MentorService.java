package com.utsavpath.service;

import com.utsavpath.dto.ApiResponse;
import com.utsavpath.dto.MentorRegistrationRequest;
import com.utsavpath.entity.Mentor;
import com.utsavpath.repository.MentorRepository;
import org.springframework.dao.DataIntegrityViolationException;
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

    // ── Step 1: Register mentor & send OTP ─────────────────────────────────────────
    public ApiResponse registerMentor(MentorRegistrationRequest request,
                                       MultipartFile photo,
                                       MultipartFile videoFile) {

        // Clean inputs
        String cleanPhone = request.getPhone().replaceAll("[^0-9]", "");
        String cleanEmail = request.getEmail().trim().toLowerCase();

        // ── Check email for existing record ──────────────────────────────────────
        Optional<Mentor> existingByEmail = mentorRepository.findByEmail(cleanEmail);
        if (existingByEmail.isPresent()) {
            Mentor ex = existingByEmail.get();
            String status = ex.getStatus();

            if ("rejected".equals(status)) {
                // Previously rejected → allow full re-application
                return updateAndReapply(ex, request, cleanPhone, cleanEmail, photo, videoFile);
            }
            if ("pending".equals(status) && !ex.isEmailVerified()) {
                // Pending but OTP not yet verified (e.g. user refreshed page) → resend OTP
                return updateAndReapply(ex, request, cleanPhone, cleanEmail, photo, videoFile);
            }
            if ("pending".equals(status) && ex.isEmailVerified()) {
                // OTP verified, waiting for admin approval
                return new ApiResponse(false,
                    "Your application is already submitted and pending admin approval. Please wait.");
            }
            if ("approved".equals(status)) {
                return new ApiResponse(false,
                    "An approved account with this email already exists. Please login.");
            }
            return new ApiResponse(false,
                "An account with this email already exists. Please login.");
        }

        // ── Check phone for existing record ───────────────────────────────────────
        Optional<Mentor> existingByPhone = mentorRepository.findFirstByPhoneOrderByCreatedAtDesc(cleanPhone);
        if (existingByPhone.isPresent()) {
            Mentor ex = existingByPhone.get();
            String status = ex.getStatus();

            if ("rejected".equals(status)) {
                // Previously rejected → allow full re-application
                return updateAndReapply(ex, request, cleanPhone, cleanEmail, photo, videoFile);
            }
            if ("pending".equals(status) && !ex.isEmailVerified()) {
                // Pending but OTP not yet verified → resend OTP
                return updateAndReapply(ex, request, cleanPhone, cleanEmail, photo, videoFile);
            }
            if ("pending".equals(status) && ex.isEmailVerified()) {
                return new ApiResponse(false,
                    "Your application is already submitted and pending admin approval. Please wait.");
            }
            if ("approved".equals(status)) {
                return new ApiResponse(false,
                    "An approved account already exists with this mobile number. Please login.");
            }
            return new ApiResponse(false,
                "An account with this mobile number already exists. Please login.");
        }

        // ── Fresh registration ────────────────────────────────────────────────────
        Mentor mentor = buildMentor(request, cleanPhone, cleanEmail, photo, videoFile);

        try {
            mentorRepository.save(mentor);
        } catch (DataIntegrityViolationException ex) {
            return new ApiResponse(false,
                "An account with this email or mobile number already exists. Please try logging in.");
        }

        // ── Send OTP ──────────────────────────────────────────────────────────────
        com.utsavpath.service.OtpService.OtpResponse otpRes = otpService.requestOtp(cleanPhone);
        if (!otpRes.success) {
            return new ApiResponse(false, "Registration saved, but failed to send OTP: " + otpRes.message);
        }

        return new ApiResponse(true, "Registration successful! Please verify OTP.");
    }

    /**
     * Re-applies a previously rejected mentor by updating their existing record
     * with fresh details and resetting status to "pending".
     * This avoids DB unique-constraint issues while enabling clean re-application.
     */
    private ApiResponse updateAndReapply(Mentor mentor,
                                          MentorRegistrationRequest request,
                                          String cleanPhone,
                                          String cleanEmail,
                                          MultipartFile photo,
                                          MultipartFile videoFile) {
        mentor.setFullName(request.getFullName().trim());
        mentor.setEmail(cleanEmail);
        mentor.setPhone(cleanPhone);
        mentor.setExpertise(request.getExpertise());
        mentor.setLocation(request.getLocation());
        mentor.setBio(request.getBio());
        mentor.setVideoUrl(request.getVideoUrl());
        mentor.setStatus("pending");
        mentor.setEmailVerified(false);
        mentor.setPassword(null);
        mentor.setVerificationToken(null);
        mentor.setTokenExpiry(null);
        mentor.setAvgRating(0.0);
        mentor.setTotalReviews(0);
        mentor.setCreatedAt(java.time.LocalDateTime.now());

        if (photo != null && !photo.isEmpty()) {
            mentor.setPhotoName(fileStorageService.store(photo));
        }
        if (videoFile != null && !videoFile.isEmpty()) {
            mentor.setVideoFileName(fileStorageService.store(videoFile));
        }

        mentorRepository.save(mentor);

        com.utsavpath.service.OtpService.OtpResponse otpRes = otpService.requestOtp(cleanPhone);
        if (!otpRes.success) {
            return new ApiResponse(false, "Re-application saved, but failed to send OTP: " + otpRes.message);
        }
        return new ApiResponse(true, "Re-application submitted! Please verify your OTP.");
    }

    /** Builds a brand-new Mentor entity from a registration request. */
    private Mentor buildMentor(MentorRegistrationRequest request,
                                String cleanPhone,
                                String cleanEmail,
                                MultipartFile photo,
                                MultipartFile videoFile) {
        Mentor mentor = new Mentor();
        mentor.setFullName(request.getFullName().trim());
        mentor.setEmail(cleanEmail);
        mentor.setPassword(null);
        mentor.setExpertise(request.getExpertise());
        mentor.setPhone(cleanPhone);
        mentor.setLocation(request.getLocation());
        mentor.setBio(request.getBio());
        mentor.setVideoUrl(request.getVideoUrl());
        mentor.setStatus("pending");
        mentor.setEmailVerified(false);
        mentor.setAvgRating(0.0);
        mentor.setTotalReviews(0);
        mentor.setVerificationToken(null);
        mentor.setTokenExpiry(null);

        if (photo != null && !photo.isEmpty()) {
            mentor.setPhotoName(fileStorageService.store(photo));
        }
        if (videoFile != null && !videoFile.isEmpty()) {
            mentor.setVideoFileName(fileStorageService.store(videoFile));
        }
        return mentor;
    }

    // â”€â”€ Step 2: Verify OTP sent to phone â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public ApiResponse verifyOtp(String phone, String otp) {
        String cleanPhone = phone.replaceAll("[^0-9]", "");

        Optional<Mentor> opt = mentorRepository.findFirstByPhoneOrderByCreatedAtDesc(cleanPhone);
        if (opt.isEmpty()) {
            return new ApiResponse(false, "No registration found for this phone number.");
        }

        Mentor mentor = opt.get();

        if (mentor.isEmailVerified()) {
            return new ApiResponse(false, "Phone already verified. Your application is under review.");
        }

        com.utsavpath.service.OtpService.OtpResponse otpRes = otpService.verifyOtp(cleanPhone, otp);
        if (!otpRes.success) {
            return new ApiResponse(false, otpRes.message);
        }

        mentor.setEmailVerified(true);
        mentorRepository.save(mentor);

        return new ApiResponse(true, "Phone verified successfully! Your application is under review.");
    }

    // ——— Resend OTP ——————————————————————————————————————————————————————————————————————————————
    public ApiResponse resendOtp(String phone) {
        String cleanPhone = phone.replaceAll("[^0-9]", "");

        Optional<Mentor> opt = mentorRepository.findFirstByPhoneOrderByCreatedAtDesc(cleanPhone);
        if (opt.isEmpty()) {
            return new ApiResponse(false, "No registration found for this phone number.");
        }

        Mentor mentor = opt.get();

        if (mentor.isEmailVerified()) {
            return new ApiResponse(false, "Phone already verified. Your application is under review.");
        }

        // Send OTP via new OtpService
        otpService.requestOtp(cleanPhone);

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

    public Optional<Mentor> findFirstByPhone(String phone) {
        return mentorRepository.findFirstByPhoneOrderByCreatedAtDesc(phone);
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
        return mentorRepository.findAllByEmailVerifiedTrueAndStatus("pending");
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

    public ApiResponse deleteMentor(Long id) {
        Optional<Mentor> opt = mentorRepository.findById(id);
        if (opt.isEmpty()) return new ApiResponse(false, "Mentor not found.");
        mentorRepository.delete(opt.get());
        return new ApiResponse(true, "Mentor deleted successfully.");
    }
}