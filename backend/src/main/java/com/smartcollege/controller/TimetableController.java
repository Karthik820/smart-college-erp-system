package com.smartcollege.controller;

import com.smartcollege.entity.Timetable;
import com.smartcollege.service.TimetableService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/timetables")
public class TimetableController {

    private final TimetableService timetableService;

    public TimetableController(TimetableService timetableService) {
        this.timetableService = timetableService;
    }

    @GetMapping
    public ResponseEntity<List<Timetable>> getTimetables(
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long semesterId,
            @RequestParam(required = false) Long sectionId,
            @RequestParam(required = false) Long facultyId
    ) {
        if (facultyId != null) {
            return ResponseEntity.ok(timetableService.getTimetableByFaculty(facultyId));
        } else if (courseId != null && semesterId != null && sectionId != null) {
            return ResponseEntity.ok(timetableService.getTimetableBySection(courseId, semesterId, sectionId));
        } else {
            return ResponseEntity.ok(timetableService.getAllTimetables());
        }
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Timetable> createTimetableSlot(
            @RequestParam Long facultyId,
            @RequestParam Long subjectId,
            @RequestParam Long courseId,
            @RequestParam Long semesterId,
            @RequestParam Long sectionId,
            @RequestParam String day,
            @RequestParam String slot
    ) {
        return ResponseEntity.ok(timetableService.createTimetableSlot(facultyId, subjectId, courseId, semesterId, sectionId, day, slot));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Timetable> updateTimetableSlot(
            @PathVariable Long id,
            @RequestParam Long facultyId,
            @RequestParam Long subjectId,
            @RequestParam Long courseId,
            @RequestParam Long semesterId,
            @RequestParam Long sectionId,
            @RequestParam String day,
            @RequestParam String slot
    ) {
        return ResponseEntity.ok(timetableService.updateTimetableSlot(id, facultyId, subjectId, courseId, semesterId, sectionId, day, slot));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTimetableSlot(@PathVariable Long id) {
        timetableService.deleteTimetableSlot(id);
        return ResponseEntity.ok().build();
    }
}
