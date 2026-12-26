package com.utsavpath.service;

import com.utsavpath.dto.AdmissionUpdateRequest;
import com.utsavpath.dto.ApiResponse;
import com.utsavpath.entity.AdmissionUpdate;
import com.utsavpath.repository.AdmissionUpdateRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AdmissionUpdateService {

    private final AdmissionUpdateRepository repository;

    public AdmissionUpdateService(AdmissionUpdateRepository repository) {
        this.repository = repository;
    }

    // â”€â”€ Public: list with optional filters â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public List<Map<String, Object>> list(String status, String category, String state, String classLevel, String search) {
        List<AdmissionUpdate> raw = repository.findFiltered(
                (category == null || category.isBlank()) ? null : category,
                (state == null || state.isBlank()) ? null : state,
                (classLevel == null || classLevel.isBlank()) ? null : classLevel,
                (search == null || search.isBlank()) ? null : search);

        return raw.stream()
                .map(this::toMap)                                    // compute status
                .filter(m -> {
                    if (status == null || status.isBlank()) return true;
                    return status.equalsIgnoreCase((String) m.get("status"));
                })
                .collect(Collectors.toList());
    }

    // â”€â”€ Public: get single by ID â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public Optional<Map<String, Object>> getById(Long id) {
        return repository.findById(id).map(this::toMap);
    }

    // â”€â”€ Admin: create â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public Map<String, Object> create(AdmissionUpdateRequest req) {
        AdmissionUpdate entity = new AdmissionUpdate();
        applyRequest(entity, req);
        entity.setCreatedAt(LocalDateTime.now());
        return toMap(repository.save(entity));
    }

    // â”€â”€ Admin: update â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public Optional<Map<String, Object>> update(Long id, AdmissionUpdateRequest req) {
        return repository.findById(id).map(entity -> {
            applyRequest(entity, req);
            return toMap(repository.save(entity));
        });
    }

    // â”€â”€ Admin: delete â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    public ApiResponse delete(Long id) {
        if (!repository.existsById(id)) {
            return new ApiResponse(false, "Admission update not found.");
        }
        repository.deleteById(id);
        return new ApiResponse(true, "Admission update deleted.");
    }

    // â”€â”€ Helpers â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€

    /** Apply DTO fields to entity and touch lastUpdatedAt. */
    private void applyRequest(AdmissionUpdate e, AdmissionUpdateRequest req) {
        e.setInstitutionName(req.getInstitutionName().trim());
        e.setCategory(req.getCategory().trim());
        e.setStatusOverride(
                req.getStatusOverride() == null || req.getStatusOverride().isBlank()
                        ? "auto"
                        : req.getStatusOverride().trim());
        e.setRegStartDate(req.getRegStartDate());
        e.setRegEndDate(req.getRegEndDate());
        e.setOfficialLink(req.getOfficialLink().trim());
        e.setState(req.getState());
        e.setClassLevel(req.getClassLevel());
        e.setEligibilitySummary(req.getEligibilitySummary());
        e.setReadingGuide(req.getReadingGuide());
        e.setVideoGuideUrl(req.getVideoGuideUrl());
        e.setLastUpdatedBy(req.getLastUpdatedBy());
        e.setLastUpdatedAt(LocalDateTime.now());
    }

    /**
     * Convert entity to response map, injecting the computed (or overridden) status.
     */
    private Map<String, Object> toMap(AdmissionUpdate e) {
        String computedStatus = computeStatus(e);
        return Map.ofEntries(
                Map.entry("id",                  e.getId()),
                Map.entry("institutionName",     e.getInstitutionName()),
                Map.entry("category",            e.getCategory()),
                Map.entry("status",              computedStatus),
                Map.entry("statusOverride",      e.getStatusOverride() == null ? "auto" : e.getStatusOverride()),
                Map.entry("regStartDate",        e.getRegStartDate()   != null ? e.getRegStartDate().toString()   : ""),
                Map.entry("regEndDate",          e.getRegEndDate()     != null ? e.getRegEndDate().toString()     : ""),
                Map.entry("officialLink",        e.getOfficialLink()),
                Map.entry("state",               e.getState()              != null ? e.getState()              : ""),
                Map.entry("classLevel",          e.getClassLevel()         != null ? e.getClassLevel()         : ""),
                Map.entry("eligibilitySummary",  e.getEligibilitySummary() != null ? e.getEligibilitySummary() : ""),
                Map.entry("readingGuide",        e.getReadingGuide()       != null ? e.getReadingGuide()       : ""),
                Map.entry("videoGuideUrl",       e.getVideoGuideUrl()      != null ? e.getVideoGuideUrl()      : ""),
                Map.entry("lastUpdatedBy",       e.getLastUpdatedBy()      != null ? e.getLastUpdatedBy()      : ""),
                Map.entry("lastUpdatedAt",       e.getLastUpdatedAt()      != null ? e.getLastUpdatedAt().toString() : ""),
                Map.entry("createdAt",           e.getCreatedAt()          != null ? e.getCreatedAt().toString()    : "")
        );
    }

    /**
     * Compute effective display status.
     *
     * If statusOverride is not "auto" (or null/blank), return it as-is.
     * Otherwise derive from registration dates:
     *   - today < regStartDate           â†’ "Upcoming"
     *   - today in window, >7 days left  â†’ "Open"
     *   - today in window, â‰¤7 days left  â†’ "Closing Soon"
     *   - today > regEndDate             â†’ "Closed"
     *   - no dates set                   â†’ "Open"  (admin-created, assume open)
     */
    public String computeStatus(AdmissionUpdate e) {
        String override = e.getStatusOverride();
        if (override != null && !override.isBlank() && !override.equalsIgnoreCase("auto")) {
            return override;
        }

        LocalDate today = LocalDate.now();
        LocalDate start = e.getRegStartDate();
        LocalDate end   = e.getRegEndDate();

        if (start == null && end == null) return "Open";
        if (start != null && today.isBefore(start)) return "Upcoming";
        if (end != null && today.isAfter(end))       return "Closed";

        // In window
        if (end != null) {
            long daysLeft = ChronoUnit.DAYS.between(today, end);
            return daysLeft <= 7 ? "Closing Soon" : "Open";
        }
        return "Open";
    }
}
