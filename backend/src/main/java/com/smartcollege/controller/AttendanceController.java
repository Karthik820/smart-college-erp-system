package com.smartcollege.controller;

import com.smartcollege.dto.AttendanceAnalyticsDTO;
import com.smartcollege.dto.AttendanceSubmitDTO;
import com.smartcollege.entity.Attendance;
import com.smartcollege.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/attendance")
public class AttendanceController {

    private final AttendanceService service;

    public AttendanceController(AttendanceService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<Attendance>> getAllAttendance() {
        return ResponseEntity.ok(service.getAllAttendance());
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Attendance>> getStudentAttendance(@PathVariable Long studentId) {
        return ResponseEntity.ok(service.getStudentAttendance(studentId));
    }

    @GetMapping("/student/{studentId}/analytics")
    public ResponseEntity<AttendanceAnalyticsDTO> getStudentAnalytics(@PathVariable Long studentId) {
        return ResponseEntity.ok(service.getStudentAnalytics(studentId));
    }

    @GetMapping("/filter")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<List<Attendance>> filterAttendance(
            @RequestParam Long sectionId,
            @RequestParam Long subjectId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return ResponseEntity.ok(service.getAttendanceBySectionSubjectAndDate(sectionId, subjectId, date));
    }

    @PostMapping("/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<List<Attendance>> submitAttendance(@Valid @RequestBody AttendanceSubmitDTO dto) {
        return ResponseEntity.ok(service.submitAttendance(dto));
    }
}

