package com.utsavpath.controller;

import com.utsavpath.entity.Story;
import com.utsavpath.repository.StoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/stories")
public class StoryController {

    @Autowired
    private StoryRepository storyRepository;

    // Public endpoint to get only approved stories for the homepage
    @GetMapping
    public List<Story> getApprovedStories() {
        return storyRepository.findByApprovedTrue();
    }

    // Admin endpoint to get all stories (pending and approved)
    @GetMapping("/all")
    public List<Story> getAllStories() {
        return storyRepository.findAll();
    }

    // Endpoint for students to submit a story (defaults to approved=false)
    @PostMapping("/submit")
    public Story submitStory(
            @RequestParam("studentName") String studentName,
            @RequestParam("studentDetails") String studentDetails,
            @RequestParam("achievementTag") String achievementTag,
            @RequestParam("story") String storyText,
            @RequestParam(value = "photo", required = false) org.springframework.web.multipart.MultipartFile photo,
            @RequestParam(value = "video", required = false) org.springframework.web.multipart.MultipartFile video) {
        
        Story story = new Story();
        story.setStudentName(studentName);
        story.setStudentDetails(studentDetails);
        story.setAchievementTag(achievementTag);
        story.setStory(storyText);
        story.setApproved(false);
        
        // Automatically assign a random color if not provided
        if (story.getColor() == null || story.getColor().isEmpty()) {
            String[] colors = {"#E0832E", "#1C7A4D", "#16243F", "#3b82f6"};
            story.setColor(colors[(int)(Math.random() * colors.length)]);
        }

        if (photo != null && !photo.isEmpty()) {
            try {
                String originalFilename = photo.getOriginalFilename();
                String extension = originalFilename != null && originalFilename.contains(".") ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
                String newFileName = java.util.UUID.randomUUID().toString() + extension;
                
                java.nio.file.Path uploadPath = java.nio.file.Paths.get("uploads").toAbsolutePath().normalize();
                if (!java.nio.file.Files.exists(uploadPath)) {
                    java.nio.file.Files.createDirectories(uploadPath);
                }
                
                java.nio.file.Path filePath = uploadPath.resolve(newFileName);
                java.nio.file.Files.copy(photo.getInputStream(), filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                story.setPhotoName(newFileName);
            } catch (java.io.IOException e) {
                e.printStackTrace();
            }
        }

        if (video != null && !video.isEmpty()) {
            try {
                String originalFilename = video.getOriginalFilename();
                String extension = originalFilename != null && originalFilename.contains(".") ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
                String newFileName = java.util.UUID.randomUUID().toString() + extension;
                
                java.nio.file.Path uploadPath = java.nio.file.Paths.get("uploads").toAbsolutePath().normalize();
                if (!java.nio.file.Files.exists(uploadPath)) {
                    java.nio.file.Files.createDirectories(uploadPath);
                }
                
                java.nio.file.Path filePath = uploadPath.resolve(newFileName);
                java.nio.file.Files.copy(video.getInputStream(), filePath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                story.setVideoName(newFileName);
            } catch (java.io.IOException e) {
                e.printStackTrace();
            }
        }

        return storyRepository.save(story);
    }

    // Admin endpoint to approve a story
    @PutMapping("/{id}/approve")
    public ResponseEntity<?> approveStory(@PathVariable Long id) {
        Optional<Story> storyOpt = storyRepository.findById(id);
        if (storyOpt.isPresent()) {
            Story story = storyOpt.get();
            story.setApproved(true);
            storyRepository.save(story);
            return ResponseEntity.ok().body("{\"message\": \"Story approved successfully\"}");
        }
        return ResponseEntity.notFound().build();
    }

    // Admin endpoint to reject/delete a story
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStory(@PathVariable Long id) {
        if (storyRepository.existsById(id)) {
            storyRepository.deleteById(id);
            return ResponseEntity.ok().body("{\"message\": \"Story deleted successfully\"}");
        }
        return ResponseEntity.notFound().build();
    }
}
