package com.smartcollege.controller;

import com.smartcollege.entity.Submission;
import com.smartcollege.repository.SubmissionRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/submissions")
public class SubmissionController {

    private final SubmissionRepository repository;

    public SubmissionController(SubmissionRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<List<Submission>> getAllSubmissions() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public ResponseEntity<List<Submission>> getSubmissionsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(repository.findByStudentId(studentId));
    }
    
    @GetMapping("/assignment/{assignmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<List<Submission>> getSubmissionsByAssignment(@PathVariable Long assignmentId) {
        return ResponseEntity.ok(repository.findByAssignmentId(assignmentId));
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Submission> createSubmission(@RequestBody Submission submission) {
        return ResponseEntity.ok(repository.save(submission));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Submission> updateSubmissionStatus(@PathVariable Long id, @RequestBody Submission updatedSubmission) {
        return repository.findById(id)
                .map(submission -> {
                    submission.setStatus(updatedSubmission.getStatus());
                    submission.setSubmissionDate(updatedSubmission.getSubmissionDate());
                    return ResponseEntity.ok(repository.save(submission));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
