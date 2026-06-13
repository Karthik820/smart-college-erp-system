package com.smartcollege.controller;

import com.smartcollege.entity.PromotionHistory;
import com.smartcollege.entity.User;
import com.smartcollege.repository.UserRepository;
import com.smartcollege.service.PromotionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/promotions")
@PreAuthorize("hasRole('ADMIN')")
public class PromotionController {

    private final PromotionService promotionService;
    private final UserRepository userRepository;

    public PromotionController(PromotionService promotionService, UserRepository userRepository) {
        this.promotionService = promotionService;
        this.userRepository = userRepository;
    }

    @GetMapping("/history")
    public ResponseEntity<List<PromotionHistory>> getPromotionHistory() {
        return ResponseEntity.ok(promotionService.getPromotionHistory());
    }

    @PostMapping("/individual")
    public ResponseEntity<Void> promoteIndividual(
            @RequestParam Long studentUserId,
            @RequestParam Long targetSemesterId,
            @RequestParam Long targetAcademicYearId
    ) {
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Current admin user not found"));

        promotionService.promoteIndividual(studentUserId, targetSemesterId, targetAcademicYearId, admin.getId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/bulk")
    public ResponseEntity<Void> promoteBulk(
            @RequestParam Long sourceSemesterId,
            @RequestParam Long targetSemesterId,
            @RequestParam Long targetAcademicYearId,
            @RequestParam(required = false) Long sectionId
    ) {
        String adminEmail = SecurityContextHolder.getContext().getAuthentication().getName();
        User admin = userRepository.findByEmail(adminEmail)
                .orElseThrow(() -> new RuntimeException("Current admin user not found"));

        promotionService.promoteBulk(sourceSemesterId, targetSemesterId, targetAcademicYearId, sectionId, admin.getId());
        return ResponseEntity.ok().build();
    }
}
