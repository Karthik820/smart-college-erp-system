package com.smartcollege.controller;

import com.smartcollege.entity.User;
import com.smartcollege.repository.UserRepository;
import com.smartcollege.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;
    private final UserRepository userRepository;

    public DashboardController(DashboardService dashboardService, UserRepository userRepository) {
        this.dashboardService = dashboardService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDashboardSummary() {
        // Fallback or generic summary endpoint
        return ResponseEntity.ok(dashboardService.getAdminDashboard());
    }

    @GetMapping("/admin")
    public ResponseEntity<Map<String, Object>> getAdminMetrics() {
        return ResponseEntity.ok(dashboardService.getAdminDashboard());
    }

    @GetMapping("/faculty")
    public ResponseEntity<Map<String, Object>> getFacultyMetrics() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Faculty user not found"));
        return ResponseEntity.ok(dashboardService.getFacultyDashboard(user.getId()));
    }

    @GetMapping("/student")
    public ResponseEntity<Map<String, Object>> getStudentMetrics() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student user not found"));
        return ResponseEntity.ok(dashboardService.getStudentDashboard(user.getId()));
    }
}

