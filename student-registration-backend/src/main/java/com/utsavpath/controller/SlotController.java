package com.utsavpath.controller;

import com.utsavpath.dto.ApiResponse;
import com.utsavpath.entity.Slot;
import com.utsavpath.repository.SlotRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.GrantedAuthority;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/slots")
@CrossOrigin(origins = "*")
public class SlotController {

    private final SlotRepository slotRepository;

    public SlotController(SlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    // Get all slots for a mentor
    @GetMapping("/mentor/{mentorId}")
    public List<Slot> getByMentor(@PathVariable Long mentorId) {
        List<Slot> allSlots = slotRepository.findAllByMentorIdOrderByDateAscTimeAsc(mentorId);
        return filterAndCleanPastSlots(allSlots);
    }

    // Get slots for a mentor on a specific date (for book-session page)
    @GetMapping("/mentor/{mentorId}/date/{date}")
    public List<Slot> getByMentorAndDate(@PathVariable Long mentorId, @PathVariable String date) {
        List<Slot> allSlots = slotRepository.findAllByMentorIdAndDateOrderByTimeAsc(mentorId, date);
        return filterAndCleanPastSlots(allSlots);
    }
    
    private List<Slot> filterAndCleanPastSlots(List<Slot> slots) {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        List<Slot> validSlots = new java.util.ArrayList<>();
        List<String> idsToDelete = new java.util.ArrayList<>();
        
        for (Slot slot : slots) {
            try {
                LocalDateTime slotTime = LocalDateTime.parse(slot.getDate() + " " + slot.getTime(), formatter);
                if (slotTime.isBefore(now)) {
                    if (!slot.isBooked()) {
                        idsToDelete.add(slot.getId());
                    }
                } else {
                    validSlots.add(slot);
                }
            } catch (Exception e) {
                validSlots.add(slot);
            }
        }
        
        if (!idsToDelete.isEmpty()) {
            slotRepository.deleteAllById(idsToDelete);
        }
        
        return validSlots;
    }

    // Save a batch of slots (mentor adds availability)
    @PostMapping("/mentor/{mentorId}/batch")
    public ResponseEntity<ApiResponse> saveBatch(@PathVariable Long mentorId, @RequestBody List<Slot> slots) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long jwtUserId = (Long) auth.getCredentials();
        if (!mentorId.equals(jwtUserId) && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).body(new ApiResponse(false, "Unauthorized."));
        }

        slots.forEach(s -> s.setMentorId(mentorId));
        slotRepository.saveAll(slots);
        return ResponseEntity.ok(new ApiResponse(true, "Saved " + slots.size() + " slots."));
    }

    // Delete a single slot
    @DeleteMapping("/{slotId}")
    public ResponseEntity<ApiResponse> deleteSlot(@PathVariable String slotId) {
        Optional<Slot> opt = slotRepository.findById(slotId);
        if (opt.isEmpty()) return ResponseEntity.badRequest().body(new ApiResponse(false, "Slot not found."));
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long jwtUserId = (Long) auth.getCredentials();
        if (!opt.get().getMentorId().equals(jwtUserId) && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).body(new ApiResponse(false, "Unauthorized."));
        }

        slotRepository.deleteById(slotId);
        return ResponseEntity.ok(new ApiResponse(true, "Slot deleted."));
    }

    // Clear all slots for a mentor
    @DeleteMapping("/mentor/{mentorId}")
    @Transactional
    public ResponseEntity<ApiResponse> clearAllSlots(@PathVariable Long mentorId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Long jwtUserId = (Long) auth.getCredentials();
        if (!mentorId.equals(jwtUserId) && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403).body(new ApiResponse(false, "Unauthorized."));
        }

        slotRepository.deleteAllByMentorId(mentorId);
        return ResponseEntity.ok(new ApiResponse(true, "All slots cleared."));
    }

}
