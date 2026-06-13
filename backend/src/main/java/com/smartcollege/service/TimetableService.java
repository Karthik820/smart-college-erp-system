package com.smartcollege.service;

import com.smartcollege.entity.*;
import com.smartcollege.exception.BadRequestException;
import com.smartcollege.exception.ResourceNotFoundException;
import com.smartcollege.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TimetableService {

    private final TimetableRepository timetableRepository;
    private final UserRepository userRepository;
    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;
    private final SemesterRepository semesterRepository;
    private final SectionRepository sectionRepository;
    private final AuditLogService auditLogService;

    public TimetableService(TimetableRepository timetableRepository,
                            UserRepository userRepository,
                            SubjectRepository subjectRepository,
                            CourseRepository courseRepository,
                            SemesterRepository semesterRepository,
                            SectionRepository sectionRepository,
                            AuditLogService auditLogService) {
        this.timetableRepository = timetableRepository;
        this.userRepository = userRepository;
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
        this.semesterRepository = semesterRepository;
        this.sectionRepository = sectionRepository;
        this.auditLogService = auditLogService;
    }

    public List<Timetable> getAllTimetables() {
        return timetableRepository.findAll();
    }

    public List<Timetable> getTimetableBySection(Long courseId, Long semesterId, Long sectionId) {
        return timetableRepository.findByCourseIdAndSemesterIdAndSectionId(courseId, semesterId, sectionId);
    }

    public List<Timetable> getTimetableByFaculty(Long facultyId) {
        return timetableRepository.findByFacultyId(facultyId);
    }

    @Transactional
    public Timetable createTimetableSlot(Long facultyId, Long subjectId, Long courseId, Long semesterId, Long sectionId, String day, String slot) {
        User faculty = userRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty user not found"));
        if (faculty.getRole() != Role.FACULTY) {
            throw new BadRequestException("Selected user must have the role of FACULTY");
        }

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course (Program) not found"));

        Semester sem = semesterRepository.findById(semesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found"));

        Section sec = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));

        // Check if faculty has conflict
        Optional<Timetable> facultyConflict = timetableRepository.findByFacultyIdAndDayOfWeekAndTimeSlot(facultyId, day.toUpperCase(), slot);
        if (facultyConflict.isPresent()) {
            throw new BadRequestException("Faculty member " + faculty.getName() + " is already booked for " + day + " at " + slot);
        }

        // Check if section has conflict
        Optional<Timetable> sectionConflict = timetableRepository.findBySectionIdAndDayOfWeekAndTimeSlot(sectionId, day.toUpperCase(), slot);
        if (sectionConflict.isPresent()) {
            throw new BadRequestException("Section " + sec.getName() + " already has a class scheduled for " + day + " at " + slot);
        }

        Timetable timetable = new Timetable();
        timetable.setFaculty(faculty);
        timetable.setSubject(subject);
        timetable.setCourse(course);
        timetable.setSemester(sem);
        timetable.setSection(sec);
        timetable.setDayOfWeek(day.toUpperCase());
        timetable.setTimeSlot(slot);

        Timetable saved = timetableRepository.save(timetable);
        auditLogService.log("ADMIN", "TIMETABLE_CREATED", 
                "Created timetable slot for " + subject.getCode() + " in " + sec.getName() + " (" + day + " " + slot + ")", null);
        
        return saved;
    }

    @Transactional
    public Timetable updateTimetableSlot(Long id, Long facultyId, Long subjectId, Long courseId, Long semesterId, Long sectionId, String day, String slot) {
        Timetable timetable = timetableRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable slot not found"));

        User faculty = userRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty user not found"));
        if (faculty.getRole() != Role.FACULTY) {
            throw new BadRequestException("Selected user must have the role of FACULTY");
        }

        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course (Program) not found"));

        Semester sem = semesterRepository.findById(semesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found"));

        Section sec = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));

        // Check if faculty has conflict (excluding current slot)
        timetableRepository.findByFacultyIdAndDayOfWeekAndTimeSlot(facultyId, day.toUpperCase(), slot)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new BadRequestException("Faculty member " + faculty.getName() + " is already booked for " + day + " at " + slot);
                    }
                });

        // Check if section has conflict (excluding current slot)
        timetableRepository.findBySectionIdAndDayOfWeekAndTimeSlot(sectionId, day.toUpperCase(), slot)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(id)) {
                        throw new BadRequestException("Section " + sec.getName() + " already has a class scheduled for " + day + " at " + slot);
                    }
                });

        timetable.setFaculty(faculty);
        timetable.setSubject(subject);
        timetable.setCourse(course);
        timetable.setSemester(sem);
        timetable.setSection(sec);
        timetable.setDayOfWeek(day.toUpperCase());
        timetable.setTimeSlot(slot);

        Timetable saved = timetableRepository.save(timetable);
        auditLogService.log("ADMIN", "TIMETABLE_UPDATED", 
                "Updated timetable slot id: " + id + " (" + day + " " + slot + ")", null);
        
        return saved;
    }

    @Transactional
    public void deleteTimetableSlot(Long id) {
        if (!timetableRepository.existsById(id)) {
            throw new ResourceNotFoundException("Timetable slot not found");
        }
        timetableRepository.deleteById(id);
        auditLogService.log("ADMIN", "TIMETABLE_DELETED", "Deleted timetable slot id: " + id, null);
    }
}
