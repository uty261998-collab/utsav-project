package com.utsavpath.service;

import com.utsavpath.dto.ApiResponse;
import com.utsavpath.dto.StudentProfileUpdateRequest;
import com.utsavpath.dto.StudentRegistrationRequest;
import com.utsavpath.entity.Student;
import com.utsavpath.repository.StudentRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;
    private final com.utsavpath.repository.OtpRecordRepository otpRepository;

    public StudentService(StudentRepository studentRepository, 
                          PasswordEncoder passwordEncoder, 
                          FileStorageService fileStorageService,
                          com.utsavpath.repository.OtpRecordRepository otpRepository) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
        this.otpRepository = otpRepository;
    }


    public ApiResponse registerStudent(@Valid StudentRegistrationRequest request, MultipartFile document) {
        // Validate phone format
        String phone = request.getStudentPhone().replaceAll("[^0-9]", "");
        if (!phone.matches("^[6-9][0-9]{9}$")) {
            return new ApiResponse(false, "Please enter a valid 10-digit Indian mobile number.");
        }

        // Check for duplicate phone
        java.util.List<Student> existing = studentRepository.findByStudentPhone(phone);
        if (!existing.isEmpty()) {
            return new ApiResponse(false, "An account with this mobile number already exists. Please login.");
        }

        // Verify mobile was OTP verified
        java.util.Optional<com.utsavpath.entity.OtpRecord> recordOpt = 
                otpRepository.findFirstByMobileNumberAndStatusOrderByCreatedAtDesc(phone, "VERIFIED");
        
        if (recordOpt.isEmpty() || !recordOpt.get().isVerified()) {
            return new ApiResponse(false, "Please verify your mobile number with OTP before registering.");
        }

        Student student = new Student();
        student.setName(request.getName().trim());
        student.setStudentPhone(phone);
        student.setMobileVerified(true);
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            // Basic duplicate check for email
            java.util.List<Student> emailCheck = studentRepository.findByEmail(request.getEmail().trim().toLowerCase());
            if (!emailCheck.isEmpty()) {
                return new ApiResponse(false, "An account with this email already exists.");
            }
            student.setEmail(request.getEmail().trim().toLowerCase());
        }

        studentRepository.save(student);
        return new ApiResponse(true, "Registration successful.");
    }

    public Optional<Student> findByEmail(String email) {
        java.util.List<Student> list = studentRepository.findByEmail(email.trim().toLowerCase());
        return list.isEmpty() ? Optional.empty() : Optional.of(list.get(0));
    }


    public ApiResponse updateProfilePhoto(String email, MultipartFile photo) {
        java.util.List<Student> list = studentRepository.findByEmail(email.trim().toLowerCase());
        if (list.isEmpty()) {
            return new ApiResponse(false, "Student not found");
        }
        if (photo == null || photo.isEmpty()) {
            return new ApiResponse(false, "No photo provided");
        }
        try {
            Student student = list.get(0);
            String fileName = fileStorageService.store(photo);
            student.setPhotoName(fileName);
            studentRepository.save(student);
            return new ApiResponse(true, "Profile photo updated successfully");
        } catch (Exception e) {
            return new ApiResponse(false, "Failed to store photo: " + e.getMessage());
        }
    }

    public ApiResponse updateProfileDetails(String email, StudentProfileUpdateRequest updateRequest) {
        java.util.List<Student> list = studentRepository.findByEmail(email.trim().toLowerCase());
        if (list.isEmpty()) {
            return new ApiResponse(false, "Student not found");
        }
        try {
            Student student = list.get(0);
            if (updateRequest.getName() != null) student.setName(updateRequest.getName());
            if (updateRequest.getStudentPhone() != null) student.setStudentPhone(updateRequest.getStudentPhone());
            if (updateRequest.getClassLevel() != null) student.setClassLevel(updateRequest.getClassLevel());
            if (updateRequest.getGender() != null) student.setGender(updateRequest.getGender());
            if (updateRequest.getSchoolCollege() != null) student.setSchoolCollege(updateRequest.getSchoolCollege());
            if (updateRequest.getBoardUniversity() != null) student.setBoardUniversity(updateRequest.getBoardUniversity());
            if (updateRequest.getCity() != null) student.setCity(updateRequest.getCity());
            if (updateRequest.getParentName() != null) student.setParentName(updateRequest.getParentName());
            if (updateRequest.getParentPhone() != null) student.setParentPhone(updateRequest.getParentPhone());

            studentRepository.save(student);
            return new ApiResponse(true, "Profile updated successfully");
        } catch (Exception e) {
            return new ApiResponse(false, "Failed to update profile: " + e.getMessage());
        }
    }
}
