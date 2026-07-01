package com.utsavpath.controller;

import com.utsavpath.model.Topper;
import com.utsavpath.repository.TopperRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/toppers")
@CrossOrigin(origins = "*") // For development
public class TopperController {

    @Autowired
    private TopperRepository topperRepository;

    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    @GetMapping
    public List<Topper> getAllToppers() {
        return topperRepository.findAllByOrderByCreatedAtDesc();
    }

    @PostMapping
    public ResponseEntity<?> addTopper(
            @RequestParam("studentName") String studentName,
            @RequestParam("category") String category,
            @RequestParam("location") String location,
            @RequestParam("percentage") String percentage,
            @RequestParam("photo") MultipartFile photo) {

        try {
            Topper topper = new Topper();
            topper.setStudentName(studentName);
            topper.setCategory(category);
            topper.setLocation(location);
            topper.setPercentage(percentage);

            if (!photo.isEmpty()) {
                File dir = new File(UPLOAD_DIR);
                if (!dir.exists()) dir.mkdirs();

                String fileName = UUID.randomUUID().toString() + "_" + photo.getOriginalFilename();
                File uploadFile = new File(dir, fileName);
                photo.transferTo(uploadFile);
                topper.setPhotoName(fileName);
            }

            topperRepository.save(topper);
            return ResponseEntity.ok(topper);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Failed to upload photo");
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTopper(@PathVariable Long id) {
        if (topperRepository.existsById(id)) {
            topperRepository.deleteById(id);
            return ResponseEntity.ok("Topper deleted");
        }
        return ResponseEntity.notFound().build();
    }
}
