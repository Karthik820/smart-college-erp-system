package com.smartcollege.controller;

import com.smartcollege.entity.Submission;
import com.smartcollege.entity.Assignment;
import com.smartcollege.entity.User;
import com.smartcollege.entity.Role;
import com.smartcollege.repository.SubmissionRepository;
import com.smartcollege.repository.AssignmentRepository;
import com.smartcollege.repository.UserRepository;
import com.smartcollege.service.FileStorageService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/submissions")
public class SubmissionController {

    private final SubmissionRepository repository;
    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public SubmissionController(SubmissionRepository repository,
                                AssignmentRepository assignmentRepository,
                                UserRepository userRepository,
                                FileStorageService fileStorageService) {
        this.repository = repository;
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<List<Submission>> getAllSubmissions() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY', 'STUDENT')")
    public ResponseEntity<List<Submission>> getSubmissionsByStudent(@PathVariable Long studentId) {
        // Enforce student only views their own submissions
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Current user not found"));
        if (user.getRole() == Role.STUDENT && !user.getId().equals(studentId)) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(repository.findByStudentId(studentId));
    }
    
    @GetMapping("/assignment/{assignmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<List<Submission>> getSubmissionsByAssignment(@PathVariable Long assignmentId) {
        return ResponseEntity.ok(repository.findByAssignmentId(assignmentId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Submission> createSubmission(
            @RequestParam("assignmentId") Long assignmentId,
            @RequestParam("file") MultipartFile file
    ) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged in student not found"));

        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        // Check if submission already exists, if so update it
        Submission submission = repository.findByStudentId(student.getId()).stream()
                .filter(s -> s.getAssignment().getId().equals(assignmentId))
                .findFirst()
                .orElseGet(() -> {
                    Submission newSub = new Submission();
                    newSub.setStudent(student);
                    newSub.setAssignment(assignment);
                    return newSub;
                });

        String uniqueFileName = fileStorageService.storeFile(file, "submissions");
        submission.setFilePath(uniqueFileName);
        submission.setStatus("SUBMITTED");
        submission.setSubmissionDate(LocalDateTime.now());

        return ResponseEntity.ok(repository.save(submission));
    }

    // JSON-based submission (status toggle, no file upload) used by the student assignments page.
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Submission> createSubmissionJson(@RequestBody Map<String, Object> body) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged in student not found"));

        Long assignmentId = extractNestedId(body, "assignment");
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new RuntimeException("Assignment not found"));

        String status = body.get("status") != null ? body.get("status").toString() : "SUBMITTED";

        Submission submission = repository.findByStudentId(student.getId()).stream()
                .filter(s -> s.getAssignment().getId().equals(assignmentId))
                .findFirst()
                .orElseGet(() -> {
                    Submission newSub = new Submission();
                    newSub.setStudent(student);
                    newSub.setAssignment(assignment);
                    return newSub;
                });

        submission.setStatus(status);
        submission.setSubmissionDate(LocalDateTime.now());

        return ResponseEntity.ok(repository.save(submission));
    }

    // Student toggles the status of their own existing submission.
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Submission> updateSubmissionStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body
    ) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User student = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged in student not found"));

        return repository.findById(id)
                .map(submission -> {
                    if (!submission.getStudent().getId().equals(student.getId())) {
                        return ResponseEntity.status(403).<Submission>build();
                    }
                    if (body.get("status") != null) {
                        submission.setStatus(body.get("status").toString());
                    }
                    submission.setSubmissionDate(LocalDateTime.now());
                    return ResponseEntity.ok(repository.save(submission));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @SuppressWarnings("unchecked")
    private Long extractNestedId(Map<String, Object> body, String key) {
        Object nested = body.get(key);
        if (!(nested instanceof Map)) {
            throw new RuntimeException("Missing '" + key + "' object in request body");
        }
        Object id = ((Map<String, Object>) nested).get("id");
        if (id == null) {
            throw new RuntimeException("Missing '" + key + ".id' in request body");
        }
        return Long.valueOf(id.toString());
    }

    @PutMapping("/{id}/grade")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Submission> gradeSubmission(
            @PathVariable Long id,
            @RequestParam("grade") String grade,
            @RequestParam(value = "comments", required = false) String comments
    ) {
        return repository.findById(id)
                .map(submission -> {
                    submission.setGrade(grade);
                    submission.setComments(comments);
                    submission.setStatus("GRADED");
                    return ResponseEntity.ok(repository.save(submission));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
