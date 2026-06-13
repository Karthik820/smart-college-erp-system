package com.smartcollege.service;

import com.smartcollege.entity.*;
import com.smartcollege.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final FacultyProfileRepository facultyProfileRepository;
    private final DepartmentRepository departmentRepository;
    private final PlacementRepository placementRepository;
    private final FacultySubjectSectionRepository facultySubjectSectionRepository;
    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final AlertRepository alertRepository;
    private final EventRepository eventRepository;
    private final AttendanceRepository attendanceRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final AttendanceService attendanceService;

    public DashboardService(UserRepository userRepository,
                            StudentProfileRepository studentProfileRepository,
                            FacultyProfileRepository facultyProfileRepository,
                            DepartmentRepository departmentRepository,
                            PlacementRepository placementRepository,
                            FacultySubjectSectionRepository facultySubjectSectionRepository,
                            AssignmentRepository assignmentRepository,
                            SubmissionRepository submissionRepository,
                            AlertRepository alertRepository,
                            EventRepository eventRepository,
                            AttendanceRepository attendanceRepository,
                            AttendanceRecordRepository attendanceRecordRepository,
                            AttendanceService attendanceService) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.facultyProfileRepository = facultyProfileRepository;
        this.departmentRepository = departmentRepository;
        this.placementRepository = placementRepository;
        this.facultySubjectSectionRepository = facultySubjectSectionRepository;
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.alertRepository = alertRepository;
        this.eventRepository = eventRepository;
        this.attendanceRepository = attendanceRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.attendanceService = attendanceService;
    }

    public Map<String, Object> getAdminDashboard() {
        Map<String, Object> metrics = new HashMap<>();

        long totalStudents = studentProfileRepository.count();
        long totalFaculty = facultyProfileRepository.count();
        long totalDepts = departmentRepository.count();
        long placementCount = placementRepository.count();

        // Calculate global attendance percentage from attendance records
        List<AttendanceRecord> allRecords = attendanceRecordRepository.findAll();
        double globalAttendance = 100.0;
        if (!allRecords.isEmpty()) {
            long present = allRecords.stream().filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus())).count();
            globalAttendance = ((double) present / allRecords.size()) * 100.0;
        }

        // Students by department
        List<StudentProfile> students = studentProfileRepository.findAll();
        Map<String, Long> studentsByDept = students.stream()
                .filter(s -> s.getDepartment() != null)
                .collect(Collectors.groupingBy(s -> s.getDepartment().getCode(), Collectors.counting()));

        metrics.put("totalStudents", totalStudents);
        metrics.put("totalFaculty", totalFaculty);
        metrics.put("totalDepartments", totalDepts);
        metrics.put("placementOpportunities", placementCount);
        metrics.put("globalAttendancePercentage", globalAttendance);
        metrics.put("studentsByDepartment", studentsByDept);

        return metrics;
    }

    public Map<String, Object> getFacultyDashboard(Long facultyUserId) {
        Map<String, Object> metrics = new HashMap<>();

        // 1. Classes assigned
        List<FacultySubjectSection> assignments = facultySubjectSectionRepository.findByFacultyId(facultyUserId);
        List<Map<String, Object>> classes = assignments.stream().map(a -> {
            Map<String, Object> c = new HashMap<>();
            c.put("assignmentId", a.getId());
            c.put("subjectId", a.getSubject().getId());
            c.put("subjectCode", a.getSubject().getCode());
            c.put("subjectName", a.getSubject().getName());
            c.put("sectionId", a.getSection().getId());
            c.put("sectionName", a.getSection().getName());
            c.put("departmentCode", a.getSection().getDepartment().getCode());
            return c;
        }).collect(Collectors.toList());

        // 2. Total active alerts count for their classes
        long alertsCount = 0;
        List<Alert> allAlerts = alertRepository.findAll();
        for (Alert alert : allAlerts) {
            Optional<StudentProfile> studentProfile = studentProfileRepository.findByUserId(alert.getStudent().getId());
            if (studentProfile.isPresent()) {
                StudentProfile student = studentProfile.get();
                if (student.getSection() != null) {
                    boolean matches = assignments.stream().anyMatch(a ->
                            a.getSection().getId().equals(student.getSection().getId()) &&
                            a.getSubject().getId().equals(alert.getSubject().getId())
                    );
                    if (matches) {
                        alertsCount++;
                    }
                }
            }
        }

        // 3. Pending assignments count (assignments created by this faculty)
        long pendingSubmissionsCount = 0;
        List<Assignment> facultyAssignments = assignmentRepository.findByFacultyId(facultyUserId);
        for (Assignment assignment : facultyAssignments) {
            long pending = submissionRepository.findByAssignmentId(assignment.getId()).stream()
                    .filter(s -> "PENDING".equalsIgnoreCase(s.getStatus()))
                    .count();
            pendingSubmissionsCount += pending;
        }

        // 4. Attendance Summary
        double avgAttendance = 100.0;
        List<AttendanceRecord> records = allAttendanceForFaculty(assignments);
        if (!records.isEmpty()) {
            long present = records.stream().filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus())).count();
            avgAttendance = ((double) present / records.size()) * 100.0;
        }

        metrics.put("classesAssigned", classes);
        metrics.put("activeAlertsCount", alertsCount);
        metrics.put("pendingSubmissionsCount", pendingSubmissionsCount);
        metrics.put("assignedClassesCount", classes.size());
        metrics.put("averageAttendancePercentage", avgAttendance);

        return metrics;
    }

    public Map<String, Object> getStudentDashboard(Long studentUserId) {
        Map<String, Object> metrics = new HashMap<>();

        StudentProfile profile = studentProfileRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new RuntimeException("Student Profile not found for User: " + studentUserId));

        // 1. Attendance stats
        var analytics = attendanceService.getStudentAnalytics(studentUserId);

        // 2. Assignments due
        long dueAssignments = 0;
        if (profile.getSection() != null) {
            List<Assignment> sectionAssignments = assignmentRepository.findBySectionId(profile.getSection().getId());
            List<Submission> studentSubmissions = submissionRepository.findByStudentId(studentUserId);

            for (Assignment assignment : sectionAssignments) {
                boolean submitted = studentSubmissions.stream()
                        .anyMatch(s -> s.getAssignment().getId().equals(assignment.getId()) && !"PENDING".equalsIgnoreCase(s.getStatus()));
                if (!submitted && assignment.getDeadline().isAfter(LocalDateTime.now())) {
                    dueAssignments++;
                }
            }
        }

        // 3. Upcoming events count
        long upcomingEvents = eventRepository.findAll().stream()
                .filter(ev -> ev.getDate().isAfter(LocalDateTime.now()))
                .count();

        // 4. Placements count
        long placementCount = placementRepository.count();

        // 5. Defaulter alert check
        boolean isDefaulter = alertRepository.findByStudentId(studentUserId).stream()
                .anyMatch(a -> "PENDING".equalsIgnoreCase(a.getStatus()) || "WARNING_SENT".equalsIgnoreCase(a.getStatus()) || "Parent_Contacted".equalsIgnoreCase(a.getStatus()));

        metrics.put("overallAttendancePercentage", analytics.getAttendancePercentage());
        metrics.put("totalClasses", analytics.getTotalClasses());
        metrics.put("presentClasses", analytics.getPresentClasses());
        metrics.put("absentClasses", analytics.getAbsentClasses());
        metrics.put("assignmentsDue", dueAssignments);
        metrics.put("upcomingEventsCount", upcomingEvents);
        metrics.put("placementOpportunitiesCount", placementCount);
        metrics.put("isDefaulter", isDefaulter);
        metrics.put("subjectWiseAttendance", analytics.getSubjectWisePercentage());

        return metrics;
    }

    private List<AttendanceRecord> allAttendanceForFaculty(List<FacultySubjectSection> assignments) {
        List<AttendanceRecord> list = new ArrayList<>();
        for (FacultySubjectSection assignment : assignments) {
            List<StudentProfile> students = studentProfileRepository.findBySectionId(assignment.getSection().getId());
            for (StudentProfile student : students) {
                list.addAll(attendanceRecordRepository.findByStudentIdAndAttendanceSubjectId(student.getUser().getId(), assignment.getSubject().getId()));
            }
        }
        return list;
    }
}
