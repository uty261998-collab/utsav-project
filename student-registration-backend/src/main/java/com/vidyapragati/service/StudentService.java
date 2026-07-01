package com.vidyapragati.service;

import com.vidyapragati.dto.ApiResponse;
import com.vidyapragati.dto.StudentRegistrationRequest;
import com.vidyapragati.entity.Student;
import com.vidyapragati.repository.StudentRepository;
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

    public StudentService(StudentRepository studentRepository, PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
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
}
