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

import java.io.IOException;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    public StudentService(StudentRepository studentRepository, PasswordEncoder passwordEncoder, FileStorageService fileStorageService) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
        this.fileStorageService = fileStorageService;
    }

    public ApiResponse registerStudent(@Valid StudentRegistrationRequest request, MultipartFile document) {
        if (request.getPassword() == null || !request.getPassword().equals(request.getConfirmPassword())) {
            return new ApiResponse(false, "Passwords do not match.");
        }

        Optional<Student> existing = studentRepository.findByEmail(request.getEmail().trim().toLowerCase());
        if (existing.isPresent()) {
            return new ApiResponse(false, "Account already exists, please login.");
        }

        if (!isStrongPassword(request.getPassword())) {
            return new ApiResponse(false, "Password must contain at least 8 characters, one uppercase letter, one lowercase letter, one number, and one special character.");
        }

        Student student = new Student();
        student.setName(request.getName().trim());
        student.setDob(request.getDob());
        student.setGender(request.getGender());
        student.setClassLevel(request.getClassLevel());
        student.setSchoolCollege(request.getSchoolCollege());
        student.setBoardUniversity(request.getBoardUniversity());
        student.setStudentPhone(request.getStudentPhone());
        student.setEmail(request.getEmail().trim().toLowerCase());
        student.setCity(request.getCity().trim());
        student.setParentName(request.getParentName());
        student.setParentPhone(request.getParentPhone());
        student.setLanguage(request.getLanguage());
        student.setService(request.getService());
        student.setMode(request.getMode());
        student.setGoals(request.getGoals());
        student.setPassword(passwordEncoder.encode(request.getPassword()));

        if (document != null && !document.isEmpty()) {
            try {
                student.setDocumentName(document.getOriginalFilename());
                student.setDocumentData(document.getBytes());
            } catch (IOException e) {
                return new ApiResponse(false, "Failed to process uploaded document.");
            }
        }

        studentRepository.save(student);
        return new ApiResponse(true, "Registration successful.");
    }

    public Optional<Student> findByEmail(String email) {
        return studentRepository.findByEmail(email.trim().toLowerCase());
    }

    private boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean hasUpper = password.matches(".*[A-Z].*");
        boolean hasLower = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecial = password.matches(".*[^A-Za-z0-9].*");
        return hasUpper && hasLower && hasDigit && hasSpecial;
    }

    public ApiResponse updateProfilePhoto(String email, MultipartFile photo) {
        Optional<Student> opt = studentRepository.findByEmail(email.trim().toLowerCase());
        if (!opt.isPresent()) {
            return new ApiResponse(false, "Student not found");
        }
        if (photo == null || photo.isEmpty()) {
            return new ApiResponse(false, "No photo provided");
        }
        try {
            Student student = opt.get();
            String fileName = fileStorageService.store(photo);
            student.setPhotoName(fileName);
            studentRepository.save(student);
            return new ApiResponse(true, "Profile photo updated successfully");
        } catch (Exception e) {
            return new ApiResponse(false, "Failed to store photo: " + e.getMessage());
        }
    }

    public ApiResponse updateProfileDetails(String email, StudentProfileUpdateRequest updateRequest) {
        Optional<Student> opt = studentRepository.findByEmail(email.trim().toLowerCase());
        if (!opt.isPresent()) {
            return new ApiResponse(false, "Student not found");
        }
        try {
            Student student = opt.get();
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
