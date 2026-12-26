package com.utsavpath.controller;

import com.utsavpath.entity.Booking;
import com.utsavpath.entity.SessionNote;
import com.utsavpath.repository.BookingRepository;
import com.utsavpath.repository.SessionNoteRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/notes")
@CrossOrigin(origins = "*")
public class SessionNoteController {

    private final SessionNoteRepository sessionNoteRepository;
    private final BookingRepository bookingRepository;

    public SessionNoteController(SessionNoteRepository sessionNoteRepository, BookingRepository bookingRepository) {
        this.sessionNoteRepository = sessionNoteRepository;
        this.bookingRepository = bookingRepository;
    }

    @PostMapping("/booking/{bookingId}")
    public ResponseEntity<?> createOrUpdateNote(@PathVariable Long bookingId, @RequestBody Map<String, Object> body) {
        Optional<Booking> optBooking = bookingRepository.findById(bookingId);
        if (optBooking.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("success", false, "message", "Booking not found"));
        }

        Booking booking = optBooking.get();
        SessionNote note = sessionNoteRepository.findByBookingId(bookingId).orElse(new SessionNote());
        
        note.setBooking(booking);
        
        if (body.containsKey("discussionPoints")) note.setDiscussionPoints((String) body.get("discussionPoints"));
        if (body.containsKey("nextSteps")) note.setNextSteps((String) body.get("nextSteps"));
        if (body.containsKey("outcomeTag")) note.setOutcomeTag((String) body.get("outcomeTag"));
        
        if (body.containsKey("followUpDate") && body.get("followUpDate") != null) {
            note.setFollowUpDate(LocalDate.parse((String) body.get("followUpDate")));
        }

        if (body.containsKey("nextStepsResolved")) {
            note.setNextStepsResolved((Boolean) body.get("nextStepsResolved"));
        }

        if (body.containsKey("confidenceRating") && body.get("confidenceRating") != null) {
            note.setConfidenceRating(Integer.parseInt(body.get("confidenceRating").toString()));
        }
        if (body.containsKey("goalClarity") && body.get("goalClarity") != null) {
            note.setGoalClarity(Integer.parseInt(body.get("goalClarity").toString()));
        }
        if (body.containsKey("trackProgress") && body.get("trackProgress") != null) {
            note.setTrackProgress(Integer.parseInt(body.get("trackProgress").toString()));
        }
        if (body.containsKey("mentorFeedback")) {
            note.setMentorFeedback((String) body.get("mentorFeedback"));
        }

        note.setUpdatedAt(LocalDateTime.now());
        sessionNoteRepository.save(note);

        // Once notes are saved, we typically transition the booking to 'completed'
        if ("confirmed".equals(booking.getStatus())) {
            booking.setStatus("completed");
            bookingRepository.save(booking);
        }

        return ResponseEntity.ok(Map.of("success", true, "message", "Note saved successfully", "noteId", note.getId()));
    }

    @GetMapping("/student/{studentEmail}")
    public ResponseEntity<?> getStudentHistory(@PathVariable String studentEmail) {
        return ResponseEntity.ok(sessionNoteRepository.findByBookingStudentEmailOrderByCreatedAtDesc(studentEmail));
    }
}
