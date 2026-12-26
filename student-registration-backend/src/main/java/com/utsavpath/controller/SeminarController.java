package com.utsavpath.controller;

import com.utsavpath.entity.Seminar;
import com.utsavpath.repository.SeminarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seminars")
@CrossOrigin(origins = "*") // In production, restrict to frontend URL
public class SeminarController {

    @Autowired
    private SeminarRepository seminarRepository;

    // Fetch all active seminars
    @GetMapping("/active")
    public ResponseEntity<List<Seminar>> getActiveSeminar() {
        List<Seminar> activeSeminars = seminarRepository.findByIsActiveTrueOrderByIdDesc();
        if (activeSeminars.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(activeSeminars);
    }

    // Admin posts a new seminar
    @PostMapping
    public ResponseEntity<Seminar> createSeminar(@RequestBody Seminar seminar) {
        seminar.setActive(true);
        Seminar saved = seminarRepository.save(seminar);
        return ResponseEntity.ok(saved);
    }
    // Get all seminars (Admin)
    @GetMapping
    public ResponseEntity<List<Seminar>> getAllSeminars() {
        return ResponseEntity.ok(seminarRepository.findAll());
    }

    // Toggle active status
    @PutMapping("/{id}/toggle")
    public ResponseEntity<Seminar> toggleSeminarStatus(@PathVariable Long id) {
        return seminarRepository.findById(id).map(seminar -> {
            boolean newStatus = !seminar.isActive();
            seminar.setActive(newStatus);
            return ResponseEntity.ok(seminarRepository.save(seminar));
        }).orElse(ResponseEntity.notFound().build());
    }

    // Delete a seminar
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeminar(@PathVariable Long id) {
        if (seminarRepository.existsById(id)) {
            seminarRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
