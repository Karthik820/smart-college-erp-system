package com.smartcollege;

import com.smartcollege.entity.*;
import com.smartcollege.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
// Demo data is only seeded when explicitly enabled (app.seed-demo-data=true).
// Production defaults this to false so no demo accounts/data are created.
@ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final FacultyProfileRepository facultyProfileRepository;
    private final DepartmentRepository departmentRepository;
    private final SectionRepository sectionRepository;
    private final SemesterRepository semesterRepository;
    private final AcademicYearRepository academicYearRepository;
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final FacultySubjectSectionRepository facultySubjectSectionRepository;
    private final AssignmentRepository assignmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final AttendanceRecordRepository attendanceRecordRepository;
    private final NoticeRepository noticeRepository;
    private final EventRepository eventRepository;
    private final PlacementRepository placementRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final SubmissionRepository submissionRepository;
    private final AlertRepository alertRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository,
                      StudentProfileRepository studentProfileRepository,
                      FacultyProfileRepository facultyProfileRepository,
                      DepartmentRepository departmentRepository,
                      SectionRepository sectionRepository,
                      SemesterRepository semesterRepository,
                      AcademicYearRepository academicYearRepository,
                      CourseRepository courseRepository,
                      SubjectRepository subjectRepository,
                      FacultySubjectSectionRepository facultySubjectSectionRepository,
                      AssignmentRepository assignmentRepository,
                      AttendanceRepository attendanceRepository,
                      AttendanceRecordRepository attendanceRecordRepository,
                      NoticeRepository noticeRepository,
                      EventRepository eventRepository,
                      PlacementRepository placementRepository,
                      ChatMessageRepository chatMessageRepository,
                      SubmissionRepository submissionRepository,
                      AlertRepository alertRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.facultyProfileRepository = facultyProfileRepository;
        this.departmentRepository = departmentRepository;
        this.sectionRepository = sectionRepository;
        this.semesterRepository = semesterRepository;
        this.academicYearRepository = academicYearRepository;
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.facultySubjectSectionRepository = facultySubjectSectionRepository;
        this.assignmentRepository = assignmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.attendanceRecordRepository = attendanceRecordRepository;
        this.noticeRepository = noticeRepository;
        this.eventRepository = eventRepository;
        this.placementRepository = placementRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.submissionRepository = submissionRepository;
        this.alertRepository = alertRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Ensure admin user password is set to 'admin123'
        userRepository.findByEmail("admin@college.com").ifPresent(admin -> {
            admin.setPassword(passwordEncoder.encode("admin123"));
            userRepository.save(admin);
        });

        // Seeding only runs if there are no students in the database
        if (studentProfileRepository.count() == 0) {
            seedDemoData();
        }
    }

    private void seedDemoData() {
        // Fetch or ensure departments, semesters, academic years exist
        Department cseDept = departmentRepository.findByCode("CSE")
                .orElseGet(() -> departmentRepository.save(new Department(null, "Computer Science and Engineering", "CSE")));

        // Seed Course (Degree Program)
        Course beCseProgram = courseRepository.findByCode("BE-CSE")
                .orElseGet(() -> courseRepository.save(new Course(null, "Bachelor of Engineering in Computer Science & Engineering", "BE-CSE", cseDept)));
        
        Section secA = sectionRepository.findByDepartmentId(cseDept.getId()).stream()
                .filter(s -> "Section A".equalsIgnoreCase(s.getName()))
                .findFirst()
                .orElseGet(() -> {
                    Section newSec = new Section(null, "Section A", cseDept);
                    newSec.setCourse(beCseProgram);
                    return sectionRepository.save(newSec);
                });

        Semester sem1 = semesterRepository.findByNumber(1)
                .orElseGet(() -> semesterRepository.save(new Semester(null, "Semester 1", 1, true)));

        AcademicYear ay = academicYearRepository.findByName("2025-2026")
                .orElseGet(() -> {
                    AcademicYear newAy = new AcademicYear();
                    newAy.setName("2025-2026");
                    newAy.setStartDate(LocalDate.of(2025, 8, 1));
                    newAy.setEndDate(LocalDate.of(2026, 6, 30));
                    newAy.setActive(true);
                    return academicYearRepository.save(newAy);
                });

        // 1. Create Subjects (Data Structures, Machine Learning)
        Subject dsSubject = subjectRepository.findByCode("CSE301")
                .orElseGet(() -> subjectRepository.save(new Subject(null, "Data Structures and Algorithms", "CSE301", 4, sem1, beCseProgram)));
        Subject mlSubject = subjectRepository.findByCode("CSE302")
                .orElseGet(() -> subjectRepository.save(new Subject(null, "Machine Learning Basics", "CSE302", 3, sem1, beCseProgram)));

        // 2. Create Faculty Users & Profiles
        User faculty1User = new User(null, "Dr. Alan Turing", "alan@college.com", passwordEncoder.encode("password"), Role.FACULTY);
        User faculty2User = new User(null, "Dr. Grace Hopper", "grace@college.com", passwordEncoder.encode("password"), Role.FACULTY);
        userRepository.saveAll(List.of(faculty1User, faculty2User));

        FacultyProfile fp1 = new FacultyProfile();
        fp1.setUser(faculty1User);
        fp1.setEmployeeId("EMP101");
        fp1.setFullName(faculty1User.getName());
        fp1.setEmail(faculty1User.getEmail());
        fp1.setPhone("+91-9876543210");
        fp1.setDepartment(cseDept);
        fp1.setDesignation("Professor");
        facultyProfileRepository.save(fp1);

        FacultyProfile fp2 = new FacultyProfile();
        fp2.setUser(faculty2User);
        fp2.setEmployeeId("EMP102");
        fp2.setFullName(faculty2User.getName());
        fp2.setEmail(faculty2User.getEmail());
        fp2.setPhone("+91-9876543211");
        fp2.setDepartment(cseDept);
        fp2.setDesignation("Associate Professor");
        facultyProfileRepository.save(fp2);

        // 3. Assign Faculty to Subject & Section
        facultySubjectSectionRepository.save(new FacultySubjectSection(faculty1User, dsSubject, secA));
        facultySubjectSectionRepository.save(new FacultySubjectSection(faculty2User, mlSubject, secA));

        // 4. Create Students
        List<User> studentUsers = new ArrayList<>();
        List<StudentProfile> studentProfiles = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            User studentUser = new User(null, "Student " + i, "student" + i + "@college.com", passwordEncoder.encode("password"), Role.STUDENT);
            userRepository.save(studentUser);
            studentUsers.add(studentUser);

            StudentProfile sp = new StudentProfile();
            sp.setUser(studentUser);
            sp.setUsn("1ST25CS00" + i);
            sp.setFullName(studentUser.getName());
            sp.setEmail(studentUser.getEmail());
            sp.setPhone("+91-900000000" + i);
            sp.setParentName("Parent " + i);
            sp.setParentPhone("+91-911111111" + i);
            sp.setDepartment(cseDept);
            sp.setSection(secA);
            sp.setSemester(sem1);
            sp.setAcademicYear(ay);
            sp.setCourse(beCseProgram);
            sp.setDob(LocalDate.of(2005, 1, 1).plusDays(i));
            sp.setGender(i % 2 == 0 ? "MALE" : "FEMALE");
            sp.setAddress("Street " + i + ", Neon City");
            sp.setAdmissionNumber("ADM2025CS0" + i);
            studentProfileRepository.save(sp);
            studentProfiles.add(sp);
        }

        // 5. Create Assignments
        Assignment a1 = new Assignment(null, "Data Structures Project", "Implement a Red-Black Tree in Java.", LocalDateTime.now().plusDays(5), dsSubject, secA, faculty1User, null);
        Assignment a2 = new Assignment(null, "Lexical Analyzer", "Write a basic scanner for compiler design.", LocalDateTime.now().plusDays(3), dsSubject, secA, faculty2User, null);
        Assignment a3 = new Assignment(null, "Machine Learning Regression", "Linear regression coding assignment.", LocalDateTime.now().plusDays(7), mlSubject, secA, faculty1User, null);
        assignmentRepository.saveAll(List.of(a1, a2, a3));

        // 6. Create Notices
        Notice n1 = new Notice(null, "Mid-Term Exams Schedule", "The mid-term exams will begin from the 15th of next month.", "HIGH", LocalDateTime.now().minusDays(1), faculty1User);
        Notice n2 = new Notice(null, "Holiday Announcement", "The college will remain closed tomorrow due to heavy rain.", "MEDIUM", LocalDateTime.now().minusHours(5), faculty2User);
        noticeRepository.saveAll(List.of(n1, n2));

        // 7. Create Events
        Event ev1 = new Event(null, "Tech Symposium 2026", "Annual technical fest at Main Auditorium.", LocalDateTime.now().plusDays(10), "Main Auditiorium");
        Event ev2 = new Event(null, "Guest Lecture on AI", "Lecture by an industry expert on Agentic AI.", LocalDateTime.now().plusDays(2), "Seminar Hall 1");
        eventRepository.saveAll(List.of(ev1, ev2));

        // 8. Create Placements
        Placement p1 = new Placement(null, "Google India", "Software Engineer", "Package: 30 LPA", "CGPA > 8.0, CSE/ISE", LocalDateTime.now().plusDays(15));
        Placement p2 = new Placement(null, "Microsoft", "SDE-1", "Package: 25 LPA", "CGPA > 8.5", LocalDateTime.now().plusDays(20));
        placementRepository.saveAll(List.of(p1, p2));

        // 9. Create Attendance historical lectures & records
        // Seed 6 date sessions for CSE301, Section A
        for (int day = 1; day <= 6; day++) {
            Attendance session = new Attendance();
            session.setSubject(dsSubject);
            session.setSection(secA);
            session.setFaculty(faculty1User);
            session.setDate(LocalDate.now().minusDays(day));
            session.setTime(LocalTime.of(9, 0));
            attendanceRepository.save(session);

            for (int i = 0; i < studentUsers.size(); i++) {
                String status;
                if (i == 0) {
                    // Student 1 has low attendance (1/6 = 16.6% to trigger parent alerts)
                    status = (day == 1) ? "PRESENT" : "ABSENT";
                } else {
                    status = (day % 3 == 0) ? "ABSENT" : "PRESENT";
                }

                AttendanceRecord ar = new AttendanceRecord();
                ar.setAttendance(session);
                ar.setStudent(studentUsers.get(i));
                ar.setStatus(status);
                attendanceRecordRepository.save(ar);
            }
        }

        // Trigger Alert for Defaulter Student 1
        Alert alert = new Alert();
        alert.setStudent(studentUsers.get(0));
        alert.setSubject(dsSubject);
        alert.setAttendancePercentage(16.67);
        alert.setStatus("PENDING");
        alert.setFacultyNotified(true);
        alert.setWarningSent(false);
        alert.setParentSmsSent(false);
        alert.setParentCallInitiated(false);
        alertRepository.save(alert);

        // 10. Chat Messages
        ChatMessage msg1 = new ChatMessage(null, String.valueOf(faculty1User.getId()), faculty1User.getName(), "Welcome to the new semester!", LocalDateTime.now().minusHours(2), secA);
        ChatMessage msg2 = new ChatMessage(null, String.valueOf(studentUsers.get(0).getId()), studentUsers.get(0).getName(), "Thank you, professor!", LocalDateTime.now().minusHours(1), secA);
        chatMessageRepository.saveAll(List.of(msg1, msg2));

        // 11. Submissions
        Submission sub1 = new Submission(null, studentUsers.get(0), a1, "SUBMITTED", LocalDateTime.now().minusDays(1), "A-", "Good implementation.", null);
        Submission sub2 = new Submission(null, studentUsers.get(1), a1, "SUBMITTED", LocalDateTime.now().minusHours(5), "A", "Clean code.", null);
        Submission sub3 = new Submission(null, studentUsers.get(2), a2, "PENDING", null, null, null, null);
        submissionRepository.saveAll(List.of(sub1, sub2, sub3));

        System.out.println("Demo Data Seeding Complete!");
    }
}
