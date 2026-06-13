package com.smartcollege.controller;

import com.smartcollege.dto.AttendanceAnalyticsDTO;
import com.smartcollege.dto.AttendanceSubmitDTO;
import com.smartcollege.entity.AttendanceRecord;
import com.smartcollege.entity.User;
import com.smartcollege.entity.Role;
import com.smartcollege.repository.UserRepository;
import com.smartcollege.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {

    private final AttendanceService service;
    private final UserRepository userRepository;

    public AttendanceController(AttendanceService service, UserRepository userRepository) {
        this.service = service;
        this.userRepository = userRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AttendanceRecord>> getAllAttendance() {
        return ResponseEntity.ok(service.getAllAttendanceRecords());
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public ResponseEntity<List<AttendanceRecord>> getStudentAttendance(@PathVariable Long studentId) {
        // Security check: Student can only access their own records
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
        if (user.getRole() == Role.STUDENT && !user.getId().equals(studentId)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getStudentAttendanceRecords(studentId));
    }

    @GetMapping("/student/{studentId}/analytics")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public ResponseEntity<AttendanceAnalyticsDTO> getStudentAnalytics(@PathVariable Long studentId) {
        // Security check: Student can only access their own records
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
        if (user.getRole() == Role.STUDENT && !user.getId().equals(studentId)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(service.getStudentAnalytics(studentId));
    }

    @GetMapping("/filter")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<List<AttendanceRecord>> filterAttendance(
            @RequestParam Long sectionId,
            @RequestParam Long subjectId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        // Verify faculty assignment access constraints
        service.verifyFacultyAccess(user.getId(), subjectId, sectionId);

        return ResponseEntity.ok(service.getAttendanceBySectionSubjectAndDate(sectionId, subjectId, date));
    }

    @PostMapping("/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<List<AttendanceRecord>> submitAttendance(@Valid @RequestBody AttendanceSubmitDTO dto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        return ResponseEntity.ok(service.submitAttendance(dto, user.getId()));
    }
}
