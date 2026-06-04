package com.smartcollege.controller;

import com.smartcollege.entity.Alert;
import com.smartcollege.entity.User;
import com.smartcollege.repository.UserRepository;
import com.smartcollege.service.AlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/alerts")
@PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
public class AlertController {

    private final AlertService alertService;
    private final UserRepository userRepository;

    public AlertController(AlertService alertService, UserRepository userRepository) {
        this.alertService = alertService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public ResponseEntity<List<Alert>> getAllAlerts() {
        return ResponseEntity.ok(alertService.getAllAlerts());
    }

    @GetMapping("/defaulters")
    public ResponseEntity<List<Alert>> getDefaulters() {
        return ResponseEntity.ok(alertService.getDefaulterList());
    }

    @GetMapping("/faculty")
    public ResponseEntity<List<Alert>> getFacultyAlerts() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
        return ResponseEntity.ok(alertService.getAlertsForFaculty(user.getId()));
    }

    @PostMapping("/{id}/warning")
    public ResponseEntity<Alert> sendWarning(@PathVariable Long id) {
        return ResponseEntity.ok(alertService.sendWarningMessage(id));
    }

    @PostMapping("/{id}/sms")
    public ResponseEntity<Alert> sendParentSms(@PathVariable Long id) {
        return ResponseEntity.ok(alertService.sendParentSMS(id));
    }

    @PostMapping("/{id}/call")
    public ResponseEntity<Alert> initiateParentCall(@PathVariable Long id) {
        return ResponseEntity.ok(alertService.initiatePhoneCall(id));
    }
}
