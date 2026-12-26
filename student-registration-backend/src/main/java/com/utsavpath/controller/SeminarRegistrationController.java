package com.utsavpath.controller;

import com.utsavpath.entity.SeminarRegistration;
import com.utsavpath.repository.SeminarRegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/seminar-registrations")
@CrossOrigin(origins = "*")
public class SeminarRegistrationController {

    @Autowired
    private SeminarRegistrationRepository registrationRepository;

    // Public endpoint to submit a registration
    @PostMapping
    public ResponseEntity<?> submitRegistration(@RequestBody SeminarRegistration registration) {
        // Validate required fields (not null and not empty)
        if (registration.getStudentName() == null || registration.getStudentName().trim().isEmpty() ||
            registration.getEmail() == null || registration.getEmail().trim().isEmpty() ||
            registration.getPhone() == null || registration.getPhone().trim().isEmpty() ||
            registration.getWhatsappNumber() == null || registration.getWhatsappNumber().trim().isEmpty() ||
            registration.getClassName() == null || registration.getClassName().trim().isEmpty() ||
            registration.getCollege() == null || registration.getCollege().trim().isEmpty() ||
            registration.getSeminarId() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "All fields are required and cannot be empty"));
        }

        // Validate email format
        if (!registration.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid email format"));
        }

        // Validate phone format (allow optional + and 10-15 digits after removing spaces and dashes)
        String cleanPhone = registration.getPhone().replaceAll("[\\s\\-]+", "");
        if (!cleanPhone.matches("^\\+?\\d{10,15}$")) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid phone number format"));
        }
        
        String cleanWhatsapp = registration.getWhatsappNumber().replaceAll("[\\s\\-]+", "");
        if (!cleanWhatsapp.matches("^\\+?\\d{10,15}$")) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid WhatsApp number format"));
        }
        
        SeminarRegistration saved = registrationRepository.save(registration);
        return ResponseEntity.ok(saved);
    }

    // Admin endpoint to get all registrations
    @GetMapping
    public ResponseEntity<List<SeminarRegistration>> getAllRegistrations() {
        return ResponseEntity.ok(registrationRepository.findAll());
    }

    // Admin endpoint to get registrations for a specific seminar
    @GetMapping("/seminar/{seminarId}")
    public ResponseEntity<List<SeminarRegistration>> getRegistrationsBySeminar(@PathVariable Long seminarId) {
        return ResponseEntity.ok(registrationRepository.findBySeminarId(seminarId));
    }

    // Admin endpoint to update status (Approve/Reject)
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String newStatus = payload.get("status");
        if (newStatus == null || (!newStatus.equals("APPROVED") && !newStatus.equals("REJECTED") && !newStatus.equals("PENDING"))) {
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid status"));
        }

        Optional<SeminarRegistration> opt = registrationRepository.findById(id);
        if (opt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        SeminarRegistration reg = opt.get();
        reg.setStatus(newStatus);
        registrationRepository.save(reg);

        return ResponseEntity.ok(reg);
    }
}
