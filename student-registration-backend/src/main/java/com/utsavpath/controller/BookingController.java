package com.utsavpath.controller;

import com.utsavpath.dto.ApiResponse;
import com.utsavpath.dto.BookingRequest;
import com.utsavpath.entity.Booking;
import com.utsavpath.entity.Slot;
import com.utsavpath.entity.Student;
import com.utsavpath.repository.BookingRepository;
import com.utsavpath.repository.SlotRepository;
import com.utsavpath.repository.StudentRepository;
import com.utsavpath.repository.MentorRepository;
import com.utsavpath.service.NotificationService;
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
    private final StudentRepository studentRepository;
    private final MentorRepository mentorRepository;
    private final NotificationService notificationService;

    public BookingController(BookingRepository bookingRepository, SlotRepository slotRepository, StudentRepository studentRepository, MentorRepository mentorRepository, NotificationService notificationService) {
        this.bookingRepository = bookingRepository;
        this.slotRepository = slotRepository;
        this.studentRepository = studentRepository;
        this.mentorRepository = mentorRepository;
        this.notificationService = notificationService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest req) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return ResponseEntity.status(401).body(new ApiResponse(false, "Please log in to book a session."));
        }

        Student student = null;
        if (auth.getCredentials() instanceof Long) {
            student = studentRepository.findById((Long) auth.getCredentials()).orElse(null);
        }
        
        if (student == null) {
            String subject = auth.getName();
            List<Student> byEmail = studentRepository.findByEmail(subject);
            if (!byEmail.isEmpty()) {
                student = byEmail.get(0);
            } else {
                List<Student> byPhone = studentRepository.findByStudentPhone(subject);
                if (!byPhone.isEmpty()) {
                    student = byPhone.get(0);
                }
            }
        }

        if (student == null) {
            return ResponseEntity.status(401).body(new ApiResponse(false, "Student account not found."));
        }

        req.setStudentEmail(student.getEmail());
        req.setStudentPhone(student.getStudentPhone());
        req.setStudentName(student.getName());

        String slotId = req.getMentorId() + "-" + req.getScheduledDate() + "-" + req.getScheduledTime();
        
        try {
            java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            LocalDateTime slotTime = LocalDateTime.parse(req.getScheduledDate() + " " + req.getScheduledTime(), formatter);
            if (slotTime.isBefore(LocalDateTime.now())) {
                return ResponseEntity.status(400).body(new ApiResponse(false, "Cannot book a slot in the past."));
            }
        } catch (Exception e) {
            // Ignored, let the normal flow handle
        }

        Optional<Slot> slotOpt = slotRepository.findByIdWithLock(slotId);
        Slot slot;
        if (slotOpt.isEmpty()) {
            slot = new Slot();
            slot.setId(slotId);
            slot.setMentorId(req.getMentorId());
            slot.setDate(req.getScheduledDate());
            slot.setTime(req.getScheduledTime());
            slot.setDuration(req.getDuration());
            slot.setDay("Monday"); // Default fallback day name
            slot.setBooked(true);
            slotRepository.save(slot);
        } else {
            slot = slotOpt.get();
            if (slot.isBooked()) {
                return ResponseEntity.status(409).body(new ApiResponse(false, "This slot has already been booked by another student."));
            }
            slot.setBooked(true);
            slotRepository.save(slot);
        }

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
        b.setStatus("PENDING");
        b.setCreatedAt(LocalDateTime.now());
        b.setUpdatedAt(LocalDateTime.now());
        Booking saved = bookingRepository.save(b);

        notificationService.notifyMentorNewBooking(saved);

        return ResponseEntity.ok(saved);
    }

    @GetMapping("/mentor/{mentorId}")
    public ResponseEntity<?> getByMentor(@PathVariable Long mentorId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return ResponseEntity.status(401).build();
        
        Long jwtUserId = (Long) auth.getCredentials();
        if (!mentorId.equals(jwtUserId) && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).body(List.of());
        }
        List<Booking> bookings = bookingRepository.findAllByMentorIdOrderByCreatedAtDesc(mentorId);
        for (Booking b : bookings) {
            List<Student> students = studentRepository.findByEmail(b.getStudentEmail());
            if (!students.isEmpty()) {
                Student s = students.get(0);
                b.setStudentCollege(s.getSchoolCollege());
                b.setStudentPhotoName(s.getPhotoName());
            }
        }
        return ResponseEntity.ok(bookings);
    }

    @GetMapping("/student")
    public ResponseEntity<?> getByStudent(@RequestParam String email) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return ResponseEntity.status(401).build();

        String jwtEmail = auth.getName();
        if (!email.equalsIgnoreCase(jwtEmail) && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).body(List.of());
        }
        
        List<Booking> bookings = bookingRepository.findAllByStudentEmailOrderByCreatedAtDesc(email);
        for (Booking b : bookings) {
            mentorRepository.findById(b.getMentorId()).ifPresent(m -> b.setMentorPhotoName(m.getPhotoName()));
        }
        return ResponseEntity.ok(bookings);
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return ResponseEntity.status(401).build();
        if (auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).body(new ApiResponse(false, "Access denied."));
        }
        return ResponseEntity.ok(bookingRepository.findAllByOrderByCreatedAtDesc());
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse> approve(@PathVariable Long id,
                                               @RequestParam(required = false) String meetLink) {
        Optional<Booking> opt = bookingRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.badRequest().body(new ApiResponse(false, "Booking not found."));
        Booking b = opt.get();
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long jwtUserId = (Long) auth.getCredentials();
        if (!b.getMentorId().equals(jwtUserId) && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).body(new ApiResponse(false, "Unauthorized to approve this booking."));
        }

        b.setStatus("APPROVED");
        if (meetLink != null && !meetLink.isBlank()) b.setMeetLink(meetLink);
        b.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(b);

        notificationService.notifyStudentBookingApproved(b);

        return ResponseEntity.ok(new ApiResponse(true, "Booking approved."));
    }

    @PostMapping("/{id}/reject")
    @Transactional
    public ResponseEntity<ApiResponse> reject(@PathVariable Long id) {
        Optional<Booking> opt = bookingRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.badRequest().body(new ApiResponse(false, "Booking not found."));
        Booking b = opt.get();
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long jwtUserId = (Long) auth.getCredentials();
        if (!b.getMentorId().equals(jwtUserId) && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).body(new ApiResponse(false, "Unauthorized to reject this booking."));
        }

        b.setStatus("REJECTED");
        b.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(b);

        // Release the slot
        String slotId = b.getMentorId() + "-" + b.getScheduledDate() + "-" + b.getScheduledTime();
        slotRepository.findById(slotId).ifPresent(slot -> {
            slot.setBooked(false);
            slotRepository.save(slot);
        });

        notificationService.notifyStudentBookingRejected(b);

        return ResponseEntity.ok(new ApiResponse(true, "Booking rejected."));
    }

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

        b.setStatus("CANCELLED");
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

        String cancelledBy = isAdmin ? "ADMIN" : (b.getMentorId().equals(jwtUserId) ? "MENTOR" : "STUDENT");
        notificationService.notifyBookingCancelled(b, cancelledBy);

        return ResponseEntity.ok(new ApiResponse(true, "Booking cancelled."));
    }

    @PostMapping("/{id}/rate")
    @Transactional
    public ResponseEntity<?> rateSession(@PathVariable Long id, @RequestParam Integer rating, @RequestParam(required = false) String comment) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return ResponseEntity.status(401).build();

        Optional<Booking> opt = bookingRepository.findById(id);
        if (opt.isEmpty()) return ResponseEntity.badRequest().body(new ApiResponse(false, "Booking not found."));

        Booking b = opt.get();
        String jwtEmail = auth.getName();
        if (!b.getStudentEmail().equalsIgnoreCase(jwtEmail)) {
            return ResponseEntity.status(403).body(new ApiResponse(false, "Unauthorized to rate this session."));
        }

        if (!"COMPLETED".equalsIgnoreCase(b.getStatus())) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Cannot rate an uncompleted session."));
        }

        if (rating < 1 || rating > 5) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Rating must be between 1 and 5."));
        }

        b.setStudentRating(rating);
        if (comment != null) {
            b.setStudentComment(comment.trim());
        }
        bookingRepository.save(b);

        // Recompute mentor's average rating and total reviews
        List<Booking> completedBookingsWithRatings = bookingRepository.findAllByMentorIdOrderByCreatedAtDesc(b.getMentorId()).stream()
                .filter(bk -> "COMPLETED".equalsIgnoreCase(bk.getStatus()) && bk.getStudentRating() != null)
                .toList();

        double sum = 0;
        for (Booking cb : completedBookingsWithRatings) {
            sum += cb.getStudentRating();
        }
        int count = completedBookingsWithRatings.size();
        double avg = count > 0 ? sum / count : 5.0;

        mentorRepository.findById(b.getMentorId()).ifPresent(m -> {
            m.setAvgRating(avg);
            m.setTotalReviews(count);
            mentorRepository.save(m);
        });

        return ResponseEntity.ok(new ApiResponse(true, "Rating saved successfully."));
    }
}
