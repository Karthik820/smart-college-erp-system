package com.smartcollege.service;

import com.smartcollege.entity.*;
import com.smartcollege.exception.BadRequestException;
import com.smartcollege.exception.ResourceNotFoundException;
import com.smartcollege.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PromotionService {

    private final StudentProfileRepository studentProfileRepository;
    private final SemesterRepository semesterRepository;
    private final AcademicYearRepository academicYearRepository;
    private final PromotionHistoryRepository promotionHistoryRepository;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public PromotionService(StudentProfileRepository studentProfileRepository,
                            SemesterRepository semesterRepository,
                            AcademicYearRepository academicYearRepository,
                            PromotionHistoryRepository promotionHistoryRepository,
                            UserRepository userRepository,
                            AuditLogService auditLogService) {
        this.studentProfileRepository = studentProfileRepository;
        this.semesterRepository = semesterRepository;
        this.academicYearRepository = academicYearRepository;
        this.promotionHistoryRepository = promotionHistoryRepository;
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public void promoteIndividual(Long studentUserId, Long targetSemesterId, Long targetAcademicYearId, Long adminUserId) {
        StudentProfile student = studentProfileRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student Profile not found for User: " + studentUserId));

        Semester targetSem = semesterRepository.findById(targetSemesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Target Semester not found"));

        AcademicYear targetAy = academicYearRepository.findById(targetAcademicYearId)
                .orElseThrow(() -> new ResourceNotFoundException("Target Academic Year not found"));

        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));

        Semester fromSem = student.getSemester();
        AcademicYear fromAy = student.getAcademicYear();

        // Update profile
        student.setSemester(targetSem);
        student.setAcademicYear(targetAy);
        studentProfileRepository.save(student);

        // Record history
        PromotionHistory history = new PromotionHistory(null, student.getUser(), fromSem, targetSem, fromAy, targetAy, admin);
        promotionHistoryRepository.save(history);

        auditLogService.log("ADMIN", "STUDENT_PROMOTED", 
                "Promoted Student: " + student.getFullName() + " (USN: " + student.getUsn() + ") from " + 
                (fromSem != null ? fromSem.getName() : "N/A") + " to " + targetSem.getName(), null);
    }

    @Transactional
    public void promoteBulk(Long sourceSemesterId, Long targetSemesterId, Long targetAcademicYearId, Long sectionId, Long adminUserId) {
        List<StudentProfile> students;
        if (sectionId != null) {
            students = studentProfileRepository.findBySectionId(sectionId).stream()
                    .filter(s -> s.getSemester() != null && s.getSemester().getId().equals(sourceSemesterId))
                    .toList();
        } else {
            students = studentProfileRepository.findAll().stream()
                    .filter(s -> s.getSemester() != null && s.getSemester().getId().equals(sourceSemesterId))
                    .toList();
        }

        if (students.isEmpty()) {
            throw new BadRequestException("No students found in the source semester to promote.");
        }

        Semester targetSem = semesterRepository.findById(targetSemesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Target Semester not found"));

        AcademicYear targetAy = academicYearRepository.findById(targetAcademicYearId)
                .orElseThrow(() -> new ResourceNotFoundException("Target Academic Year not found"));

        User admin = userRepository.findById(adminUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin user not found"));

        for (StudentProfile student : students) {
            Semester fromSem = student.getSemester();
            AcademicYear fromAy = student.getAcademicYear();

            student.setSemester(targetSem);
            student.setAcademicYear(targetAy);
            studentProfileRepository.save(student);

            PromotionHistory history = new PromotionHistory(null, student.getUser(), fromSem, targetSem, fromAy, targetAy, admin);
            promotionHistoryRepository.save(history);
        }

        auditLogService.log("ADMIN", "STUDENT_PROMOTED_BULK", 
                "Bulk promoted " + students.size() + " students to " + targetSem.getName(), null);
    }

    public List<PromotionHistory> getPromotionHistory() {
        return promotionHistoryRepository.findAll();
    }
}
