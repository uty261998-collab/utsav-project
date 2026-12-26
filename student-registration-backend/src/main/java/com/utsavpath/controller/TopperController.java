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
        return topperRepository.findByApprovedTrueOrderByCreatedAtDesc();
    }

    @GetMapping("/pending")
    public List<Topper> getPendingToppers() {
        return topperRepository.findByApprovedFalseOrderByCreatedAtDesc();
    }

    @PostMapping
    public ResponseEntity<?> addTopper(
            @RequestParam("studentName") String studentName,
            @RequestParam("category") String category,
            @RequestParam("location") String location,
            @RequestParam("percentage") String percentage,
            @RequestParam(value = "classOrCourse", required = false) String classOrCourse,
            @RequestParam(value = "batchOrYear", required = false) String batchOrYear,
            @RequestParam(value = "testimonial", required = false) String testimonial,
            @RequestParam(value = "state", required = false) String state,
            @RequestParam(value = "district", required = false) String district,
            @RequestParam(value = "college", required = false) String college,
            @RequestParam(value = "department", required = false) String department,
            @RequestParam(value = "achievementDetails", required = false) String achievementDetails,
            @RequestParam(value = "linkedInUrl", required = false) String linkedInUrl,
            @RequestParam(value = "approved", required = false, defaultValue = "false") boolean approved,
            @RequestParam(value = "video", required = false) MultipartFile video,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {

        try {
            Topper topper = new Topper();
            topper.setStudentName(studentName);
            topper.setCategory(category);
            topper.setLocation(location);
            topper.setPercentage(percentage);
            topper.setClassOrCourse(classOrCourse);
            topper.setBatchOrYear(batchOrYear);
            topper.setTestimonial(testimonial);
            topper.setState(state);
            topper.setDistrict(district);
            topper.setCollege(college);
            topper.setDepartment(department);
            topper.setAchievementDetails(achievementDetails);
            topper.setLinkedInUrl(linkedInUrl);
            topper.setApproved(approved);

            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) dir.mkdirs();

            if (photo != null && !photo.isEmpty()) {
                String fileName = UUID.randomUUID().toString() + "_" + photo.getOriginalFilename();
                File uploadFile = new File(dir, fileName);
                photo.transferTo(uploadFile);
                topper.setPhotoName(fileName);
            }

            if (video != null && !video.isEmpty()) {
                String videoName = UUID.randomUUID().toString() + "_" + video.getOriginalFilename();
                File uploadFile = new File(dir, videoName);
                video.transferTo(uploadFile);
                topper.setVideoName(videoName);
            }

            topperRepository.save(topper);
            return ResponseEntity.ok(topper);
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Failed to upload media files");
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
    
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveTopper(@PathVariable Long id) {
        return topperRepository.findById(id).map(topper -> {
            topper.setApproved(true);
            topperRepository.save(topper);
            return ResponseEntity.ok(topper);
        }).orElse(ResponseEntity.notFound().build());
    }
}
