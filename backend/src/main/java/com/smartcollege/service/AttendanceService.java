package com.smartcollege.service;

import com.smartcollege.dto.AttendanceAnalyticsDTO;
import com.smartcollege.dto.AttendanceRecordDTO;
import com.smartcollege.dto.AttendanceSubmitDTO;
import com.smartcollege.entity.*;
import com.smartcollege.exception.ResourceNotFoundException;
import com.smartcollege.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final CourseRepository courseRepository;
    private final SectionRepository sectionRepository;
    private final UserRepository userRepository;
    private final AlertService alertService;
    private final AuditLogService auditLogService;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             StudentProfileRepository studentProfileRepository,
                             CourseRepository courseRepository,
                             SectionRepository sectionRepository,
                             UserRepository userRepository,
                             AlertService alertService,
                             AuditLogService auditLogService) {
        this.attendanceRepository = attendanceRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.courseRepository = courseRepository;
        this.sectionRepository = sectionRepository;
        this.userRepository = userRepository;
        this.alertService = alertService;
        this.auditLogService = auditLogService;
    }

    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    public List<Attendance> getStudentAttendance(Long studentUserId) {
        return attendanceRepository.findByStudentId(studentUserId);
    }

    public List<Attendance> getAttendanceBySectionSubjectAndDate(Long sectionId, Long subjectId, LocalDate date) {
        // Fetch students in this section
        List<StudentProfile> studentsInSection = studentProfileRepository.findBySectionId(sectionId);
        List<Long> studentUserIds = studentsInSection.stream()
                .map(sp -> sp.getUser().getId())
                .collect(Collectors.toList());

        // Fetch attendance records for this subject and date
        List<Attendance> attendanceRecords = attendanceRepository.findBySubjectIdAndDate(subjectId, date);

        // Filter and return only records belonging to students of this section
        return attendanceRecords.stream()
                .filter(a -> studentUserIds.contains(a.getStudent().getId()))
                .collect(Collectors.toList());
    }

    @Transactional
    public List<Attendance> submitAttendance(AttendanceSubmitDTO dto) {
        Course subject = courseRepository.findById(dto.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        
        Section section = sectionRepository.findById(dto.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));

        List<Attendance> savedRecords = java.util.Arrays.asList();
        savedRecords = new java.util.ArrayList<>();

        for (AttendanceRecordDTO record : dto.getRecords()) {
            User student = userRepository.findById(record.getStudentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student user not found: " + record.getStudentId()));

            Optional<Attendance> existing = attendanceRepository.findByStudentIdAndSubjectIdAndDate(
                    record.getStudentId(), dto.getSubjectId(), dto.getDate()
            );

            Attendance attendance;
            if (existing.isPresent()) {
                attendance = existing.get();
                attendance.setStatus(record.getStatus().toUpperCase());
            } else {
                attendance = new Attendance();
                attendance.setStudent(student);
                attendance.setSubject(subject);
                attendance.setDate(dto.getDate());
                attendance.setStatus(record.getStatus().toUpperCase());
            }

            Attendance saved = attendanceRepository.save(attendance);
            savedRecords.add(saved);

            // Re-evaluate alert thresholds after updating attendance record
            alertService.evaluateAttendanceAlert(record.getStudentId(), dto.getSubjectId());
        }

        auditLogService.log("FACULTY", "ATTENDANCE_SUBMITTED", 
                "Marked attendance for Subject: " + subject.getCode() + ", Section: " + section.getName() + " on " + dto.getDate(), null);

        return savedRecords;
    }

    public AttendanceAnalyticsDTO getStudentAnalytics(Long studentUserId) {
        List<Attendance> records = attendanceRepository.findByStudentId(studentUserId);
        int total = records.size();
        if (total == 0) {
            return new AttendanceAnalyticsDTO(0, 0, 0, 100.0, new HashMap<>());
        }

        int present = (int) records.stream().filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus())).count();
        int absent = total - present;
        double overallPercentage = ((double) present / total) * 100.0;

        // Group by subject and calculate percentage
        Map<Course, List<Attendance>> groupedBySubject = records.stream()
                .collect(Collectors.groupingBy(Attendance::getSubject));

        Map<String, Double> subjectWisePercentage = new HashMap<>();
        for (Map.Entry<Course, List<Attendance>> entry : groupedBySubject.entrySet()) {
            List<Attendance> subRecords = entry.getValue();
            long subTotal = subRecords.size();
            long subPresent = subRecords.stream().filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus())).count();
            double subPercent = ((double) subPresent / subTotal) * 100.0;
            subjectWisePercentage.put(entry.getKey().getCode() + " - " + entry.getKey().getName(), subPercent);
        }

        return new AttendanceAnalyticsDTO(total, present, absent, overallPercentage, subjectWisePercentage);
    }
}
