package com.smartcollege.service;

import com.smartcollege.entity.*;
import com.smartcollege.exception.BadRequestException;
import com.smartcollege.exception.ResourceNotFoundException;
import com.smartcollege.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AlertService {

    private final AlertRepository alertRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final SubjectRepository subjectRepository;
    private final FacultySubjectSectionRepository facultySubjectSectionRepository;
    private final NotificationService notificationService;
    private final TwilioService twilioService;
    private final AuditLogService auditLogService;

    public AlertService(AlertRepository alertRepository,
                        StudentProfileRepository studentProfileRepository,
                        AttendanceRecordRepository attendanceRecordRepository,
                        SubjectRepository subjectRepository,
                        FacultySubjectSectionRepository facultySubjectSectionRepository,
                        NotificationService notificationService,
                        TwilioService twilioService,
                        AuditLogService auditLogService) {
        this.alertRepository = alertRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.subjectRepository = subjectRepository;
        this.facultySubjectSectionRepository = facultySubjectSectionRepository;
        this.notificationService = notificationService;
        this.twilioService = twilioService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public void evaluateAttendanceAlert(Long studentUserId, Long subjectId) {
        List<AttendanceRecord> records = attendanceRecordRepository.findByStudentIdAndAttendanceSubjectId(studentUserId, subjectId);
        if (records.isEmpty()) {
            return;
        }

        long total = records.size();
        long present = records.stream().filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus())).count();
        double percentage = ((double) present / total) * 100.0;

        StudentProfile studentProfile = studentProfileRepository.findByUserId(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found for user: " + studentUserId));

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + subjectId));

        Optional<Alert> existingAlert = alertRepository.findByStudentIdAndSubjectId(studentUserId, subjectId);

        if (percentage < 35.0) {
            Alert alert;
            if (existingAlert.isPresent()) {
                alert = existingAlert.get();
                alert.setAttendancePercentage(percentage);
            } else {
                alert = new Alert();
                alert.setStudent(studentProfile.getUser());
                alert.setSubject(subject);
                alert.setAttendancePercentage(percentage);
                alert.setStatus("PENDING");
                alert.setFacultyNotified(true);
                alert.setWarningSent(false);
                alert.setParentSmsSent(false);
                alert.setParentCallInitiated(false);

                // Notify assigned faculty members
                if (studentProfile.getSection() != null) {
                    List<FacultySubjectSection> assignments = facultySubjectSectionRepository
                            .findBySectionId(studentProfile.getSection().getId());
                    for (FacultySubjectSection assignment : assignments) {
                        if (assignment.getSubject().getId().equals(subjectId)) {
                            notificationService.createNotification(
                                    assignment.getFaculty(),
                                    "Low Attendance Defaulter Flagged",
                                    "Student " + studentProfile.getFullName() + " (" + studentProfile.getUsn() +
                                            ") has dropped to " + String.format("%.2f", percentage) + "% in " + subject.getName()
                            );
                        }
                    }
                }
            }
            alertRepository.save(alert);
        } else {
            // Remove from defaulter list if attendance went back up above 35%
            existingAlert.ifPresent(alertRepository::delete);
        }
    }

    public List<Alert> getAllAlerts() {
        return alertRepository.findAll();
    }

    public List<Alert> getDefaulterList() {
        return alertRepository.findByStatus("PENDING");
    }

    public List<Alert> getAlertsForFaculty(Long facultyUserId) {
        List<FacultySubjectSection> assignments = facultySubjectSectionRepository.findByFacultyId(facultyUserId);
        List<Alert> allAlerts = alertRepository.findAll();
        List<Alert> facultyAlerts = new ArrayList<>();

        for (Alert alert : allAlerts) {
            Optional<StudentProfile> profileOpt = studentProfileRepository.findByUserId(alert.getStudent().getId());
            if (profileOpt.isPresent()) {
                StudentProfile student = profileOpt.get();
                if (student.getSection() != null) {
                    boolean matches = assignments.stream().anyMatch(a ->
                            a.getSection().getId().equals(student.getSection().getId()) &&
                            a.getSubject().getId().equals(alert.getSubject().getId())
                    );
                    if (matches) {
                        facultyAlerts.add(alert);
                    }
                }
            }
        }
        return facultyAlerts;
    }

    @Transactional
    public Alert sendWarningMessage(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert record not found"));

        StudentProfile student = studentProfileRepository.findByUserId(alert.getStudent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        String subject = "URGENT: Low Attendance Warning";
        String body = "Dear " + student.getFullName() + ",\n\n" +
                "Your attendance in subject " + alert.getSubject().getName() + " is currently " +
                String.format("%.2f", alert.getAttendancePercentage()) + "%, which is below the mandatory minimum of 35%.\n" +
                "You have been placed on the academic defaulter list. Please contact your subject faculty immediately.\n\n" +
                "Regards,\nAcademic Administration";

        notificationService.createNotification(alert.getStudent(), subject, body);

        alert.setWarningSent(true);
        alert.setStatus("WARNING_SENT");
        Alert saved = alertRepository.save(alert);

        auditLogService.log("FACULTY", "ALERT_WARNING_SENT", "Sent low attendance warning to student: " + student.getEmail(), null);

        return saved;
    }

    @Transactional
    public Alert sendParentSMS(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert record not found"));

        StudentProfile student = studentProfileRepository.findByUserId(alert.getStudent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        if (student.getParentPhone() == null || student.getParentPhone().isBlank()) {
            throw new BadRequestException("Parent phone number is not available in student profile!");
        }

        String parentPhone = student.getParentPhone();
        String parentName = student.getParentName() != null ? student.getParentName() : "Parent";

        String message = "Dear " + parentName + ", your ward " + student.getFullName() +
                " (USN: " + student.getUsn() + ") has critically low attendance of " +
                String.format("%.2f", alert.getAttendancePercentage()) + "% in " + alert.getSubject().getName() +
                ". Please coordinate with faculty.";

        twilioService.sendSms(parentPhone, message);

        alert.setParentSmsSent(true);
        alert.setStatus("Parent_Contacted");
        Alert saved = alertRepository.save(alert);

        auditLogService.log("FACULTY", "ALERT_PARENT_SMS_SENT", "Sent low attendance SMS warning to parent of USN: " + student.getUsn(), null);

        return saved;
    }

    @Transactional
    public Alert initiatePhoneCall(Long alertId) {
        Alert alert = alertRepository.findById(alertId)
                .orElseThrow(() -> new ResourceNotFoundException("Alert record not found"));

        StudentProfile student = studentProfileRepository.findByUserId(alert.getStudent().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));

        if (student.getParentPhone() == null || student.getParentPhone().isBlank()) {
            throw new BadRequestException("Parent phone number is not available in student profile!");
        }

        String parentPhone = student.getParentPhone();
        String twimlUrl = "https://demo.twilio.com/docs/voice.xml"; 

        twilioService.makeCall(parentPhone, twimlUrl);

        alert.setParentCallInitiated(true);
        alert.setStatus("Parent_Contacted");
        Alert saved = alertRepository.save(alert);

        auditLogService.log("FACULTY", "ALERT_PARENT_CALL_INITIATED", "Initiated voice call to parent of USN: " + student.getUsn(), null);

        return saved;
    }
}
