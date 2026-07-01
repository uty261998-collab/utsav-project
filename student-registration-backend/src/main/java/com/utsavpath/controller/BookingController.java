package com.utsavpath.controller;

import com.utsavpath.dto.ApiResponse;
import com.utsavpath.dto.BookingRequest;
import com.utsavpath.entity.Booking;
import com.utsavpath.entity.Slot;
import com.utsavpath.repository.BookingRepository;
import com.utsavpath.repository.SlotRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.GrantedAuthority;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final SlotRepository slotRepository;

    public BookingController(BookingRepository bookingRepository, SlotRepository slotRepository) {
        this.bookingRepository = bookingRepository;
        this.slotRepository = slotRepository;
    }

    // â”€â”€ Student creates a booking â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping
    @Transactional
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest req) {
        String slotId = req.getMentorId() + "-" + req.getScheduledDate() + "-" + req.getScheduledTime();
        
        Optional<Slot> slotOpt = slotRepository.findByIdWithLock(slotId);
        if (slotOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Slot not found."));
        }
        
        Slot slot = slotOpt.get();
        if (slot.isBooked()) {
            return ResponseEntity.status(409).body(new ApiResponse(false, "This slot has already been booked by another student."));
        }
        
        slot.setBooked(true);
        slotRepository.save(slot);

        Booking b = new Booking();
        b.setMentorId(req.getMentorId());
        b.setMentorName(req.getMentorName());
        b.setMentorEmail(req.getMentorEmail());
        b.setMentorPhone(req.getMentorPhone());
        b.setStudentName(req.getStudentName());
        b.setStudentEmail(req.getStudentEmail());
        b.setStudentPhone(req.getStudentPhone());
        b.setStudentClass(req.getStudentClass());
        b.setStudentGoal(req.getStudentGoal());
        b.setScheduledDate(req.getScheduledDate());
        b.setScheduledTime(req.getScheduledTime());
        b.setDuration(req.getDuration());
        b.setStatus("pending");
        b.setCreatedAt(LocalDateTime.now());
        b.setUpdatedAt(LocalDateTime.now());
        Booking saved = bookingRepository.save(b);
        return ResponseEntity.ok(saved);
    }

    // â”€â”€ Mentor fetches their bookings â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping("/mentor/{mentorId}")
    public ResponseEntity<?> getByMentor(@PathVariable Long mentorId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return ResponseEntity.status(401).build();
        
        Long jwtUserId = (Long) auth.getCredentials();
        if (!mentorId.equals(jwtUserId) && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).body(List.of());
        }
        return ResponseEntity.ok(bookingRepository.findAllByMentorIdOrderByCreatedAtDesc(mentorId));
    }

    // â”€â”€ Student fetches their bookings by email â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping("/student")
    public ResponseEntity<?> getByStudent(@RequestParam String email) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return ResponseEntity.status(401).build();

        String jwtEmail = auth.getName();
        if (!email.equalsIgnoreCase(jwtEmail) && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).body(List.of());
        }
        return ResponseEntity.ok(bookingRepository.findAllByStudentEmailOrderByCreatedAtDesc(email));
    }

    // â”€â”€ Admin: all bookings â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping
    public List<Booking> getAll() {
        return bookingRepository.findAllByOrderByCreatedAtDesc();
    }

    // â”€â”€ Mentor confirms a booking â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse> confirm(@PathVariable Long id,
                                               @RequestParam(required = false) String meetLink) {
        Optional<Booking> opt = bookingRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.badRequest().body(new ApiResponse(false, "Booking not found."));
        Booking b = opt.get();
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long jwtUserId = (Long) auth.getCredentials();
        if (!b.getMentorId().equals(jwtUserId) && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).body(new ApiResponse(false, "Unauthorized to confirm this booking."));
        }

        b.setStatus("confirmed");
        if (meetLink != null && !meetLink.isBlank()) b.setMeetLink(meetLink);
        b.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(b);
        return ResponseEntity.ok(new ApiResponse(true, "Booking confirmed."));
    }

    // â”€â”€ Mentor / Admin cancels a booking â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping("/{id}/cancel")
    @Transactional
    public ResponseEntity<ApiResponse> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        Optional<Booking> opt = bookingRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.badRequest().body(new ApiResponse(false, "Booking not found."));
        Booking b = opt.get();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long jwtUserId = (Long) auth.getCredentials();
        String jwtEmail = auth.getName();
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        if (!b.getMentorId().equals(jwtUserId) && !b.getStudentEmail().equalsIgnoreCase(jwtEmail) && !isAdmin) {
            return ResponseEntity.status(403).body(new ApiResponse(false, "Unauthorized to cancel this booking."));
        }

        b.setStatus("cancelled");
        if (reason != null && !reason.isBlank()) {
            b.setCancellationReason(reason);
        }
        b.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(b);
        
        // Release the slot
        String slotId = b.getMentorId() + "-" + b.getScheduledDate() + "-" + b.getScheduledTime();
        slotRepository.findById(slotId).ifPresent(slot -> {
            slot.setBooked(false);
            slotRepository.save(slot);
        });

        return ResponseEntity.ok(new ApiResponse(true, "Booking cancelled."));
    }
}
