package com.smartcollege.controller;

import com.smartcollege.entity.Placement;
import com.smartcollege.entity.PlacementApplication;
import com.smartcollege.entity.User;
import com.smartcollege.repository.UserRepository;
import com.smartcollege.service.PlacementService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/placements")
public class PlacementController {

    private final PlacementService placementService;
    private final UserRepository userRepository;

    public PlacementController(PlacementService placementService, UserRepository userRepository) {
        this.placementService = placementService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Placement>> getAllPlacements() {
        return ResponseEntity.ok(placementService.getAllPlacements());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Placement> getPlacementById(@PathVariable Long id) {
        return ResponseEntity.ok(placementService.getPlacementById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Placement> createPlacement(@RequestBody Placement placement) {
        return ResponseEntity.ok(placementService.createPlacement(placement));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Placement> updatePlacement(@PathVariable Long id, @RequestBody Placement updatedPlacement) {
        return ResponseEntity.ok(placementService.updatePlacement(id, updatedPlacement));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Void> deletePlacement(@PathVariable Long id) {
        placementService.deletePlacement(id);
        return ResponseEntity.ok().build();
    }

    // --- Student application ---
    @PostMapping("/{placementId}/apply")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<PlacementApplication> applyToPlacement(
            @PathVariable Long placementId,
            @RequestParam("resume") MultipartFile resume
    ) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged in student not found"));

        return ResponseEntity.ok(placementService.applyToPlacement(placementId, student.getId(), resume));
    }

    @GetMapping("/{placementId}/applications")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<List<PlacementApplication>> getApplicationsByPlacement(@PathVariable Long placementId) {
        return ResponseEntity.ok(placementService.getApplicationsByPlacement(placementId));
    }

    @GetMapping("/applications/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public ResponseEntity<List<PlacementApplication>> getApplicationsByStudent(@PathVariable Long studentId) {
        // Enforce student can only view their own applications
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getRole() == com.smartcollege.entity.Role.STUDENT && !user.getId().equals(studentId)) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(placementService.getApplicationsByStudent(studentId));
    }

    @PutMapping("/applications/{applicationId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<PlacementApplication> updateApplicationStatus(
            @PathVariable Long applicationId,
            @RequestParam String status
    ) {
        return ResponseEntity.ok(placementService.updateApplicationStatus(applicationId, status));
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getPlacementStats() {
        return ResponseEntity.ok(placementService.getPlacementStatistics());
    }
}
