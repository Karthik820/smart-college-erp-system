package com.smartcollege.service;

import com.smartcollege.dto.StudentProfileDTO;
import com.smartcollege.entity.*;
import com.smartcollege.exception.BadRequestException;
import com.smartcollege.exception.ResourceNotFoundException;
import com.smartcollege.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class StudentService {

    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final SectionRepository sectionRepository;
    private final SemesterRepository semesterRepository;
    private final AcademicYearRepository academicYearRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public StudentService(StudentProfileRepository studentProfileRepository,
                          UserRepository userRepository,
                          DepartmentRepository departmentRepository,
                          SectionRepository sectionRepository,
                          SemesterRepository semesterRepository,
                          AcademicYearRepository academicYearRepository,
                          PasswordEncoder passwordEncoder,
                          AuditLogService auditLogService) {
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.sectionRepository = sectionRepository;
        this.semesterRepository = semesterRepository;
        this.academicYearRepository = academicYearRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    public List<StudentProfile> getAllStudents() {
        return studentProfileRepository.findAll();
    }

    public StudentProfile getStudentByProfileId(Long id) {
        return studentProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student Profile not found"));
    }

    public StudentProfile getStudentByUserId(Long userId) {
        return studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student Profile not found for User ID: " + userId));
    }

    @Transactional
    public StudentProfile createStudent(StudentProfileDTO dto) {
        // Validate uniqueness
        if (studentProfileRepository.findByUsn(dto.getUsn()).isPresent()) {
            throw new BadRequestException("Student USN '" + dto.getUsn() + "' already exists");
        }
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BadRequestException("Email '" + dto.getEmail() + "' is already registered");
        }

        // Lookup dependencies
        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        Section sec = sectionRepository.findById(dto.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        Semester sem = semesterRepository.findById(dto.getSemesterId())
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found"));
        AcademicYear ay = academicYearRepository.findById(dto.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year not found"));

        // Create User
        User user = new User();
        user.setName(dto.getFullName());
        user.setEmail(dto.getEmail());
        String rawPassword = dto.getPassword() != null ? dto.getPassword() : "Welcome@123";
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.STUDENT);
        user = userRepository.save(user);

        // Create Student Profile
        StudentProfile profile = new StudentProfile();
        profile.setUser(user);
        profile.setUsn(dto.getUsn());
        profile.setFullName(dto.getFullName());
        profile.setEmail(dto.getEmail());
        profile.setPhone(dto.getPhone());
        profile.setParentName(dto.getParentName());
        profile.setParentPhone(dto.getParentPhone());
        profile.setDepartment(dept);
        profile.setSection(sec);
        profile.setSemester(sem);
        profile.setAcademicYear(ay);
        profile.setDob(dto.getDob());
        profile.setGender(dto.getGender());
        profile.setAddress(dto.getAddress());
        profile.setAdmissionNumber(dto.getAdmissionNumber());

        StudentProfile saved = studentProfileRepository.save(profile);

        auditLogService.log("ADMIN", "STUDENT_CREATED", "Created student USN: " + dto.getUsn() + ", email: " + dto.getEmail(), null);

        return saved;
    }

    @Transactional
    public StudentProfile updateStudent(Long profileId, StudentProfileDTO dto) {
        StudentProfile profile = studentProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Student Profile not found"));

        // Validate uniqueness if USN changed
        if (!profile.getUsn().equals(dto.getUsn()) && studentProfileRepository.findByUsn(dto.getUsn()).isPresent()) {
            throw new BadRequestException("Student USN '" + dto.getUsn() + "' already exists");
        }
        // Validate uniqueness if Email changed
        if (!profile.getEmail().equals(dto.getEmail()) && userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BadRequestException("Email '" + dto.getEmail() + "' is already registered");
        }

        // Lookup dependencies
        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        Section sec = sectionRepository.findById(dto.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        Semester sem = semesterRepository.findById(dto.getSemesterId())
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found"));
        AcademicYear ay = academicYearRepository.findById(dto.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year not found"));

        // Update User credentials
        User user = profile.getUser();
        user.setName(dto.getFullName());
        user.setEmail(dto.getEmail());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        userRepository.save(user);

        // Update Profile
        profile.setUsn(dto.getUsn());
        profile.setFullName(dto.getFullName());
        profile.setEmail(dto.getEmail());
        profile.setPhone(dto.getPhone());
        profile.setParentName(dto.getParentName());
        profile.setParentPhone(dto.getParentPhone());
        profile.setDepartment(dept);
        profile.setSection(sec);
        profile.setSemester(sem);
        profile.setAcademicYear(ay);
        profile.setDob(dto.getDob());
        profile.setGender(dto.getGender());
        profile.setAddress(dto.getAddress());
        profile.setAdmissionNumber(dto.getAdmissionNumber());

        StudentProfile saved = studentProfileRepository.save(profile);

        auditLogService.log("ADMIN", "STUDENT_UPDATED", "Updated student USN: " + dto.getUsn(), null);

        return saved;
    }

    @Transactional
    public void deleteStudent(Long profileId) {
        StudentProfile profile = studentProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Student Profile not found"));

        User user = profile.getUser();
        studentProfileRepository.delete(profile);
        if (user != null) {
            userRepository.delete(user);
        }

        auditLogService.log("ADMIN", "STUDENT_DELETED", "Deleted student USN: " + profile.getUsn(), null);
    }

    @Transactional
    public List<StudentProfile> bulkImportStudents(List<StudentProfileDTO> dtos) {
        List<StudentProfile> imported = new ArrayList<>();
        for (StudentProfileDTO dto : dtos) {
            imported.add(createStudent(dto));
        }
        auditLogService.log("ADMIN", "STUDENT_BULK_IMPORT", "Imported " + dtos.size() + " students successfully", null);
        return imported;
    }
}
