package com.utsavpath.controller;

import com.utsavpath.dto.AdmissionUpdateRequest;
import com.utsavpath.dto.ApiResponse;
import com.utsavpath.service.AdmissionUpdateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * REST controller for Admission Updates.
 *
 * Public:  GET /api/admission-updates            (list, with ?status= &category= &search=)
 *          GET /api/admission-updates/{id}        (single)
 *
 * Admin:   POST   /api/admission-updates
 *          PUT    /api/admission-updates/{id}
 *          DELETE /api/admission-updates/{id}
 *
 * NOTE: All routes are permit-all in SecurityConfig (same pattern as /api/admin/**).
 *       In production, POST/PUT/DELETE should be protected by JWT + ROLE_ADMIN.
 */
@RestController
@RequestMapping("/api/admission-updates")
@CrossOrigin(origins = "*")
public class AdmissionUpdateController {

    private final AdmissionUpdateService service;

    public AdmissionUpdateController(AdmissionUpdateService service) {
        this.service = service;
    }

    // â”€â”€ Public: list with filters â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping
    public List<Map<String, Object>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String state,
            @RequestParam(required = false) String classLevel,
            @RequestParam(required = false) String search) {
        return service.list(status, category, state, classLevel, search);
    }

    // â”€â”€ Public: single by ID â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // â”€â”€ Admin: create â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(
            @Valid @RequestBody AdmissionUpdateRequest request) {
        Map<String, Object> created = service.create(request);
        return ResponseEntity.ok(created);
    }

    // â”€â”€ Admin: update â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(
            @PathVariable Long id,
            @Valid @RequestBody AdmissionUpdateRequest request) {
        return service.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ────────────────────────────────────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> delete(@PathVariable Long id) {
        ApiResponse res = service.delete(id);
        return res.isSuccess()
                ? ResponseEntity.ok(res)
                : ResponseEntity.notFound().build();
    }

    // ── Admin: upload document ───────────────────────────────────────────────────
    @PostMapping("/upload-document")
    public ResponseEntity<Map<String, String>> uploadDocument(@RequestParam("document") MultipartFile document) {
        try {
            if (!document.isEmpty()) {
                String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";
                File dir = new File(UPLOAD_DIR);
                if (!dir.exists()) dir.mkdirs();

                String fileName = UUID.randomUUID().toString() + "_" + document.getOriginalFilename();
                File uploadFile = new File(dir, fileName);
                document.transferTo(uploadFile);
                
                String fileUrl = "http://localhost:8080/uploads/" + fileName;
                return ResponseEntity.ok(Map.of("url", fileUrl));
            }
            return ResponseEntity.badRequest().body(Map.of("error", "Empty file"));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Failed to upload document"));
        }
    }
}
