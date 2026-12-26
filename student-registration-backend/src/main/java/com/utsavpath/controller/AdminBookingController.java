package com.utsavpath.controller;

import com.utsavpath.entity.Booking;
import com.utsavpath.repository.BookingRepository;
import com.utsavpath.repository.SlotRepository;
import com.utsavpath.dto.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import java.util.List;

@RestController
@RequestMapping("/api/admin/bookings")
@CrossOrigin(origins = "*")
public class AdminBookingController {

    private final BookingRepository bookingRepository;
    private final SlotRepository slotRepository;

    public AdminBookingController(BookingRepository bookingRepository, SlotRepository slotRepository) {
        this.bookingRepository = bookingRepository;
        this.slotRepository = slotRepository;
    }

    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookingsForAdmin() {
        // Return all bookings ordered by creation date descending
        return ResponseEntity.ok(bookingRepository.findAllByOrderByCreatedAtDesc());
    }

    @PostMapping("/{id}/confirm")
    public ResponseEntity<ApiResponse> confirm(@PathVariable Long id, @RequestParam(required = false) String meetLink) {
        Optional<Booking> opt = bookingRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.badRequest().body(new ApiResponse(false, "Booking not found."));
        Booking b = opt.get();

        b.setStatus("confirmed");
        if (meetLink != null && !meetLink.isBlank()) b.setMeetLink(meetLink);
        b.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(b);
        return ResponseEntity.ok(new ApiResponse(true, "Booking confirmed."));
    }

    @PostMapping("/{id}/cancel")
    @Transactional
    public ResponseEntity<ApiResponse> cancel(@PathVariable Long id, @RequestParam(required = false) String reason) {
        Optional<Booking> opt = bookingRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.badRequest().body(new ApiResponse(false, "Booking not found."));
        Booking b = opt.get();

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
