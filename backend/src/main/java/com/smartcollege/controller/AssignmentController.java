package com.smartcollege.controller;

import com.smartcollege.entity.Assignment;
import com.smartcollege.entity.Subject;
import com.smartcollege.entity.Section;
import com.smartcollege.entity.User;
import com.smartcollege.repository.AssignmentRepository;
import com.smartcollege.repository.SubjectRepository;
import com.smartcollege.repository.SectionRepository;
import com.smartcollege.repository.UserRepository;
import com.smartcollege.service.FileStorageService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/assignments")
public class AssignmentController {

    private final AssignmentRepository repository;
    private final SubjectRepository subjectRepository;
    private final SectionRepository sectionRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public AssignmentController(AssignmentRepository repository,
                                SubjectRepository subjectRepository,
                                SectionRepository sectionRepository,
                                UserRepository userRepository,
                                FileStorageService fileStorageService) {
        this.repository = repository;
        this.subjectRepository = subjectRepository;
        this.sectionRepository = sectionRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping
    public ResponseEntity<List<Assignment>> getAllAssignments() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<List<Assignment>> getAssignmentsBySubject(@PathVariable Long subjectId) {
        return ResponseEntity.ok(repository.findBySubjectId(subjectId));
    }

    @GetMapping("/section/{sectionId}")
    public ResponseEntity<List<Assignment>> getAssignmentsBySection(@PathVariable Long sectionId) {
        return ResponseEntity.ok(repository.findBySectionId(sectionId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Assignment> createAssignment(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("deadline") String deadline,
            @RequestParam("subjectId") Long subjectId,
            @RequestParam("sectionId") Long sectionId,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User faculty = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new RuntimeException("Section not found"));

        Assignment assignment = new Assignment();
        assignment.setTitle(title);
        assignment.setDescription(description);
        assignment.setDeadline(LocalDateTime.parse(deadline, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        assignment.setSubject(subject);
        assignment.setSection(section);
        assignment.setFaculty(faculty);

        if (file != null && !file.isEmpty()) {
            String uniqueName = fileStorageService.storeFile(file, "assignments");
            assignment.setFilePath(uniqueName);
        }

        return ResponseEntity.ok(repository.save(assignment));
    }

    // JSON-based creation used by the faculty assignments page (no file upload).
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Assignment> createAssignmentJson(@RequestBody Map<String, Object> body) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User faculty = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        Long subjectId = requireLong(body, "subjectId");
        Long sectionId = requireLong(body, "sectionId");

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new RuntimeException("Section not found"));

        Assignment assignment = new Assignment();
        assignment.setTitle(requireString(body, "title"));
        assignment.setDescription(body.get("description") != null ? body.get("description").toString() : null);
        assignment.setDeadline(LocalDateTime.parse(requireString(body, "deadline"), DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        assignment.setSubject(subject);
        assignment.setSection(section);
        assignment.setFaculty(faculty);

        return ResponseEntity.ok(repository.save(assignment));
    }

    // JSON-based update used by the faculty assignments page (no file upload).
    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Assignment> updateAssignmentJson(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return repository.findById(id)
                .map(assignment -> {
                    assignment.setTitle(requireString(body, "title"));
                    assignment.setDescription(body.get("description") != null ? body.get("description").toString() : null);
                    assignment.setDeadline(LocalDateTime.parse(requireString(body, "deadline"), DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                    if (body.get("subjectId") != null) {
                        subjectRepository.findById(Long.valueOf(body.get("subjectId").toString()))
                                .ifPresent(assignment::setSubject);
                    }
                    if (body.get("sectionId") != null) {
                        sectionRepository.findById(Long.valueOf(body.get("sectionId").toString()))
                                .ifPresent(assignment::setSection);
                    }
                    return ResponseEntity.ok(repository.save(assignment));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    private Long requireLong(Map<String, Object> body, String key) {
        Object v = body.get(key);
        if (v == null) {
            throw new RuntimeException("Missing required field: " + key);
        }
        return Long.valueOf(v.toString());
    }

    private String requireString(Map<String, Object> body, String key) {
        Object v = body.get(key);
        if (v == null) {
            throw new RuntimeException("Missing required field: " + key);
        }
        return v.toString();
    }

    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Assignment> updateAssignment(
            @PathVariable Long id,
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("deadline") String deadline,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) {
        return repository.findById(id)
                .map(assignment -> {
                    assignment.setTitle(title);
                    assignment.setDescription(description);
                    assignment.setDeadline(LocalDateTime.parse(deadline, DateTimeFormatter.ISO_LOCAL_DATE_TIME));
                    if (file != null && !file.isEmpty()) {
                        String uniqueName = fileStorageService.storeFile(file, "assignments");
                        assignment.setFilePath(uniqueName);
                    }
                    return ResponseEntity.ok(repository.save(assignment));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Void> deleteAssignment(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
