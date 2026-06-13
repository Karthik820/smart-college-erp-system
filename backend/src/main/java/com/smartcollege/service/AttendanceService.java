package com.smartcollege.service;

import com.smartcollege.dto.AttendanceAnalyticsDTO;
import com.smartcollege.dto.AttendanceRecordDTO;
import com.smartcollege.dto.AttendanceSubmitDTO;
import com.smartcollege.entity.*;
import com.smartcollege.exception.BadRequestException;
import com.smartcollege.exception.ResourceNotFoundException;
import com.smartcollege.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final SubjectRepository subjectRepository;
    private final SectionRepository sectionRepository;
    private final UserRepository userRepository;
    private final FacultySubjectSectionRepository facultySubjectSectionRepository;
    private final AlertService alertService;
    private final AuditLogService auditLogService;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             AttendanceRecordRepository attendanceRecordRepository,
                             StudentProfileRepository studentProfileRepository,
                             SubjectRepository subjectRepository,
                             SectionRepository sectionRepository,
                             UserRepository userRepository,
                             FacultySubjectSectionRepository facultySubjectSectionRepository,
                             AlertService alertService,
                             AuditLogService auditLogService) {
        this.attendanceRepository = attendanceRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.subjectRepository = subjectRepository;
        this.sectionRepository = sectionRepository;
        this.userRepository = userRepository;
        this.facultySubjectSectionRepository = facultySubjectSectionRepository;
        this.alertService = alertService;
        this.auditLogService = auditLogService;
    }

    public List<AttendanceRecord> getAllAttendanceRecords() {
        return attendanceRecordRepository.findAll();
    }

    public List<AttendanceRecord> getStudentAttendanceRecords(Long studentUserId) {
        return attendanceRecordRepository.findByStudentId(studentUserId);
    }

    // Verify faculty has permission to access subject + section
    public void verifyFacultyAccess(Long facultyUserId, Long subjectId, Long sectionId) {
        User user = userRepository.findById(facultyUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() == Role.ADMIN) {
            return; // Admins have full access
        }
        boolean assigned = facultySubjectSectionRepository.findByFacultyId(facultyUserId).stream()
                .anyMatch(a -> a.getSubject().getId().equals(subjectId) && a.getSection().getId().equals(sectionId));
        if (!assigned) {
            throw new BadRequestException("Access Denied: You are not assigned to this subject and section!");
        }
    }

    public List<AttendanceRecord> getAttendanceBySectionSubjectAndDate(Long sectionId, Long subjectId, LocalDate date) {
        Optional<Attendance> sessionOpt = attendanceRepository.findBySubjectIdAndSectionIdAndDate(subjectId, sectionId, date);
        if (sessionOpt.isEmpty()) {
            // No session conducted yet, return empty list
            return java.util.Collections.emptyList();
        }
        return attendanceRecordRepository.findByAttendanceId(sessionOpt.get().getId());
    }

    @Transactional
    public List<AttendanceRecord> submitAttendance(AttendanceSubmitDTO dto, Long facultyUserId) {
        // Enforce faculty security
        verifyFacultyAccess(facultyUserId, dto.getSubjectId(), dto.getSectionId());

        Subject subject = subjectRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        
        Section section = sectionRepository.findById(dto.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));

        User faculty = userRepository.findById(facultyUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty user not found"));

        // 1. Get or Create Session
        Attendance session = attendanceRepository.findBySubjectIdAndSectionIdAndDate(dto.getSubjectId(), dto.getSectionId(), dto.getDate())
                .orElseGet(() -> {
                    Attendance newSession = new Attendance();
                    newSession.setSubject(subject);
                    newSession.setSection(section);
                    newSession.setFaculty(faculty);
                    newSession.setDate(dto.getDate());
                    newSession.setTime(LocalTime.now());
                    return attendanceRepository.save(newSession);
                });

        List<AttendanceRecord> savedRecords = new java.util.ArrayList<>();

        // 2. Submit / Update Records for each student
        for (AttendanceRecordDTO recordDTO : dto.getRecords()) {
            User student = userRepository.findById(recordDTO.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student user not found: " + recordDTO.getStudentId()));

            Optional<AttendanceRecord> existing = attendanceRecordRepository.findByStudentIdAndAttendanceId(
                    recordDTO.getStudentId(), session.getId()
            );

            AttendanceRecord record;
            if (existing.isPresent()) {
                record = existing.get();
                record.setStatus(recordDTO.getStatus().toUpperCase());
            } else {
                record = new AttendanceRecord();
                record.setAttendance(session);
                record.setStudent(student);
                record.setStatus(recordDTO.getStatus().toUpperCase());
            }

            AttendanceRecord saved = attendanceRecordRepository.save(record);
            savedRecords.add(saved);

            // Re-evaluate alert thresholds after marking attendance
            alertService.evaluateAttendanceAlert(recordDTO.getStudentId(), dto.getSubjectId());
        }

        auditLogService.log("FACULTY", "ATTENDANCE_SUBMITTED", 
                "Marked attendance for Subject: " + subject.getCode() + ", Section: " + section.getName() + " on " + dto.getDate(), faculty.getEmail());

        return savedRecords;
    }

    public AttendanceAnalyticsDTO getStudentAnalytics(Long studentUserId) {
        List<AttendanceRecord> records = attendanceRecordRepository.findByStudentId(studentUserId);
        int total = records.size();
        if (total == 0) {
            return new AttendanceAnalyticsDTO(0, 0, 0, 100.0, new HashMap<>());
        }

        int present = (int) records.stream().filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus())).count();
        int absent = total - present;
        double overallPercentage = ((double) present / total) * 100.0;

        // Group by subject and calculate percentage
        Map<Subject, List<AttendanceRecord>> groupedBySubject = records.stream()
                .collect(Collectors.groupingBy(r -> r.getAttendance().getSubject()));

        Map<String, Double> subjectWisePercentage = new HashMap<>();
        for (Map.Entry<Subject, List<AttendanceRecord>> entry : groupedBySubject.entrySet()) {
            List<AttendanceRecord> subRecords = entry.getValue();
            long subTotal = subRecords.size();
            long subPresent = subRecords.stream().filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus())).count();
            double subPercent = ((double) subPresent / subTotal) * 100.0;
            subjectWisePercentage.put(entry.getKey().getCode() + " - " + entry.getKey().getName(), subPercent);
        }

        return new AttendanceAnalyticsDTO(total, present, absent, overallPercentage, subjectWisePercentage);
    }
}
