package com.smartcollege.service;

import com.smartcollege.dto.FacultyProfileDTO;
import com.smartcollege.entity.*;
import com.smartcollege.exception.BadRequestException;
import com.smartcollege.exception.ResourceNotFoundException;
import com.smartcollege.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FacultyService {

    private final FacultyProfileRepository facultyProfileRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final SectionRepository sectionRepository;
    private final SubjectRepository subjectRepository;
    private final FacultySubjectSectionRepository facultySubjectSectionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public FacultyService(FacultyProfileRepository facultyProfileRepository,
                          UserRepository userRepository,
                          DepartmentRepository departmentRepository,
                          CourseRepository courseRepository,
                          SectionRepository sectionRepository,
                          SubjectRepository subjectRepository,
                          FacultySubjectSectionRepository facultySubjectSectionRepository,
                          PasswordEncoder passwordEncoder,
                          AuditLogService auditLogService) {
        this.facultyProfileRepository = facultyProfileRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
        this.sectionRepository = sectionRepository;
        this.subjectRepository = subjectRepository;
        this.facultySubjectSectionRepository = facultySubjectSectionRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    public List<FacultyProfile> getAllFaculty() {
        return facultyProfileRepository.findAll();
    }

    public FacultyProfile getFacultyByProfileId(Long id) {
        return facultyProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty Profile not found"));
    }

    public FacultyProfile getFacultyByUserId(Long userId) {
        return facultyProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty Profile not found for User ID: " + userId));
    }

    @Transactional
    public FacultyProfile createFaculty(FacultyProfileDTO dto) {
        if (facultyProfileRepository.findByEmployeeId(dto.getEmployeeId()).isPresent()) {
            throw new BadRequestException("Employee ID '" + dto.getEmployeeId() + "' already exists");
        }
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BadRequestException("Email '" + dto.getEmail() + "' is already registered");
        }

        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        User user = new User();
        user.setName(dto.getFullName());
        user.setEmail(dto.getEmail());
        String rawPassword = dto.getPassword() != null ? dto.getPassword() : "Welcome@123";
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.FACULTY);
        user = userRepository.save(user);

        FacultyProfile profile = new FacultyProfile();
        profile.setUser(user);
        profile.setEmployeeId(dto.getEmployeeId());
        profile.setFullName(dto.getFullName());
        profile.setEmail(dto.getEmail());
        profile.setPhone(dto.getPhone());
        profile.setDepartment(dept);
        profile.setDesignation(dto.getDesignation());

        FacultyProfile saved = facultyProfileRepository.save(profile);

        auditLogService.log("ADMIN", "FACULTY_CREATED", "Created faculty EmployeeID: " + dto.getEmployeeId(), null);

        return saved;
    }

    @Transactional
    public FacultyProfile updateFaculty(Long profileId, FacultyProfileDTO dto) {
        FacultyProfile profile = facultyProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty Profile not found"));

        if (!profile.getEmployeeId().equals(dto.getEmployeeId()) && facultyProfileRepository.findByEmployeeId(dto.getEmployeeId()).isPresent()) {
            throw new BadRequestException("Employee ID '" + dto.getEmployeeId() + "' already exists");
        }
        if (!profile.getEmail().equals(dto.getEmail()) && userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BadRequestException("Email '" + dto.getEmail() + "' is already registered");
        }

        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        User user = profile.getUser();
        user.setName(dto.getFullName());
        user.setEmail(dto.getEmail());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        userRepository.save(user);

        profile.setEmployeeId(dto.getEmployeeId());
        profile.setFullName(dto.getFullName());
        profile.setEmail(dto.getEmail());
        profile.setPhone(dto.getPhone());
        profile.setDepartment(dept);
        profile.setDesignation(dto.getDesignation());

        FacultyProfile saved = facultyProfileRepository.save(profile);

        auditLogService.log("ADMIN", "FACULTY_UPDATED", "Updated faculty EmployeeID: " + dto.getEmployeeId(), null);

        return saved;
    }

    @Transactional
    public void deleteFaculty(Long profileId) {
        FacultyProfile profile = facultyProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty Profile not found"));

        User user = profile.getUser();
        facultyProfileRepository.delete(profile);
        if (user != null) {
            userRepository.delete(user);
        }

        auditLogService.log("ADMIN", "FACULTY_DELETED", "Deleted faculty EmployeeID: " + profile.getEmployeeId(), null);
    }

    // --- Faculty Subject Section Allocations ---

    @Transactional
    public FacultySubjectSection assignFacultyToSubjectSection(Long facultyUserId, Long subjectId, Long sectionId) {
        User faculty = userRepository.findById(facultyUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty User not found"));
        if (faculty.getRole() != Role.FACULTY) {
            throw new BadRequestException("User must have the role of FACULTY");
        }

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));

        // Check if allocation already exists
        if (facultySubjectSectionRepository.findByFacultyIdAndSubjectIdAndSectionId(facultyUserId, subjectId, sectionId).isPresent()) {
            throw new BadRequestException("This subject-section allocation is already assigned to this faculty member");
        }

        FacultySubjectSection assignment = new FacultySubjectSection(faculty, subject, section);
        FacultySubjectSection saved = facultySubjectSectionRepository.save(assignment);

        auditLogService.log("ADMIN", "FACULTY_ALLOCATION", "Assigned Faculty: " + faculty.getName() + " to Subject: " + subject.getCode() + ", Section: " + section.getName(), null);

        return saved;
    }

    public List<FacultySubjectSection> getAssignmentsByFaculty(Long facultyUserId) {
        return facultySubjectSectionRepository.findByFacultyId(facultyUserId);
    }

    public List<FacultySubjectSection> getAllAssignments() {
        return facultySubjectSectionRepository.findAll();
    }

    @Transactional
    public void removeFacultyAssignment(Long assignmentId) {
        FacultySubjectSection allocation = facultySubjectSectionRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Allocation not found"));
        facultySubjectSectionRepository.delete(allocation);
        auditLogService.log("ADMIN", "FACULTY_ALLOCATION_REMOVED", "Removed allocation ID: " + assignmentId, null);
    }

    @Transactional
    public void setFacultyStatus(Long profileId, Boolean enabled) {
        FacultyProfile profile = facultyProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty Profile not found"));
        User user = profile.getUser();
        if (user != null) {
            user.setAccountNonLocked(enabled);
            userRepository.save(user);
            auditLogService.log("ADMIN", enabled ? "FACULTY_ACTIVATED" : "FACULTY_DISABLED", 
                    "Updated faculty EmployeeID: " + profile.getEmployeeId() + " status to enabled=" + enabled, null);
        }
    }
}
