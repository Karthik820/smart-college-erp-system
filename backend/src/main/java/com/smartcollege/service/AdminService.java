package com.smartcollege.service;

import com.smartcollege.entity.*;
import com.smartcollege.exception.ResourceNotFoundException;
import com.smartcollege.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminService {

    private final CollegeRepository collegeRepository;
    private final AcademicYearRepository academicYearRepository;
    private final SemesterRepository semesterRepository;
    private final DepartmentRepository departmentRepository;
    private final SectionRepository sectionRepository;
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;

    public AdminService(CollegeRepository collegeRepository,
                        AcademicYearRepository academicYearRepository,
                        SemesterRepository semesterRepository,
                        DepartmentRepository departmentRepository,
                        SectionRepository sectionRepository,
                        CourseRepository courseRepository,
                        SubjectRepository subjectRepository) {
        this.collegeRepository = collegeRepository;
        this.academicYearRepository = academicYearRepository;
        this.semesterRepository = semesterRepository;
        this.departmentRepository = departmentRepository;
        this.sectionRepository = sectionRepository;
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
    }

    // --- College Info Management ---
    @Transactional
    public College getCollegeInfo() {
        List<College> list = collegeRepository.findAll();
        if (list.isEmpty()) {
            College defaultCollege = new College();
            defaultCollege.setName("Smart College ERP");
            defaultCollege.setAddress("University Campus");
            defaultCollege.setEmail("info@college.edu");
            defaultCollege.setPhone("+91-1234567890");
            defaultCollege.setWebsite("www.college.edu");
            return collegeRepository.save(defaultCollege);
        }
        return list.get(0);
    }

    @Transactional
    public College updateCollegeInfo(College updated) {
        College current = getCollegeInfo();
        current.setName(updated.getName());
        current.setAddress(updated.getAddress());
        current.setPhone(updated.getPhone());
        current.setEmail(updated.getEmail());
        current.setWebsite(updated.getWebsite());
        return collegeRepository.save(current);
    }

    // --- Academic Year Management ---
    public List<AcademicYear> getAllAcademicYears() {
        return academicYearRepository.findAll();
    }

    @Transactional
    public AcademicYear createAcademicYear(AcademicYear ay) {
        if (ay.getActive()) {
            deactivateAllAcademicYears();
        }
        return academicYearRepository.save(ay);
    }

    @Transactional
    public AcademicYear updateAcademicYear(Long id, AcademicYear updated) {
        AcademicYear ay = academicYearRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year not found"));
        ay.setName(updated.getName());
        ay.setStartDate(updated.getStartDate());
        ay.setEndDate(updated.getEndDate());
        if (updated.getActive() && !ay.getActive()) {
            deactivateAllAcademicYears();
            ay.setActive(true);
        } else {
            ay.setActive(updated.getActive());
        }
        return academicYearRepository.save(ay);
    }

    @Transactional
    public void deleteAcademicYear(Long id) {
        if (!academicYearRepository.existsById(id)) {
            throw new ResourceNotFoundException("Academic Year not found");
        }
        academicYearRepository.deleteById(id);
    }

    @Transactional
    public AcademicYear setActiveAcademicYear(Long id) {
        deactivateAllAcademicYears();
        AcademicYear ay = academicYearRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year not found"));
        ay.setActive(true);
        return academicYearRepository.save(ay);
    }

    private void deactivateAllAcademicYears() {
        List<AcademicYear> list = academicYearRepository.findAll();
        for (AcademicYear ay : list) {
            ay.setActive(false);
            academicYearRepository.save(ay);
        }
    }

    // --- Semester Management ---
    public List<Semester> getAllSemesters() {
        return semesterRepository.findAll();
    }

    @Transactional
    public Semester createSemester(Semester sem) {
        return semesterRepository.save(sem);
    }

    @Transactional
    public Semester updateSemester(Long id, Semester updated) {
        Semester sem = semesterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found"));
        sem.setName(updated.getName());
        sem.setNumber(updated.getNumber());
        sem.setActive(updated.getActive());
        return semesterRepository.save(sem);
    }

    @Transactional
    public void deleteSemester(Long id) {
        if (!semesterRepository.existsById(id)) {
            throw new ResourceNotFoundException("Semester not found");
        }
        semesterRepository.deleteById(id);
    }

    @Transactional
    public Semester setActiveSemester(Long id, Boolean active) {
        Semester sem = semesterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found"));
        sem.setActive(active);
        return semesterRepository.save(sem);
    }

    // --- Department Management ---
    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    @Transactional
    public Department createDepartment(Department dept) {
        return departmentRepository.save(dept);
    }

    @Transactional
    public Department updateDepartment(Long id, Department updated) {
        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        dept.setName(updated.getName());
        dept.setCode(updated.getCode());
        return departmentRepository.save(dept);
    }

    @Transactional
    public void deleteDepartment(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Department not found");
        }
        departmentRepository.deleteById(id);
    }

    // --- Section Management ---
    public List<Section> getAllSections() {
        return sectionRepository.findAll();
    }

    public List<Section> getSectionsByDepartment(Long deptId) {
        return sectionRepository.findByDepartmentId(deptId);
    }

    @Transactional
    public Section createSection(Long departmentId, Long courseId, Section sec) {
        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        sec.setDepartment(dept);
        sec.setCourse(course);
        return sectionRepository.save(sec);
    }

    @Transactional
    public Section updateSection(Long id, Long departmentId, Long courseId, Section updated) {
        Section sec = sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        sec.setName(updated.getName());
        sec.setDepartment(dept);
        sec.setCourse(course);
        return sectionRepository.save(sec);
    }

    @Transactional
    public void deleteSection(Long id) {
        if (!sectionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Section not found");
        }
        sectionRepository.deleteById(id);
    }

    // --- Course (Program) Management ---
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
    }

    @Transactional
    public Course createCourse(Long departmentId, Course course) {
        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        course.setDepartment(dept);
        return courseRepository.save(course);
    }

    @Transactional
    public Course updateCourse(Long id, Long departmentId, Course updated) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        course.setName(updated.getName());
        course.setCode(updated.getCode());
        course.setDepartment(dept);
        return courseRepository.save(course);
    }

    @Transactional
    public void deleteCourse(Long id) {
        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Course not found");
        }
        courseRepository.deleteById(id);
    }

    // --- Subject Management ---
    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public Subject getSubjectById(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
    }

    @Transactional
    public Subject createSubject(Long semesterId, Long courseId, Subject subject) {
        Semester sem = semesterRepository.findById(semesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course (Program) not found"));
        subject.setSemester(sem);
        subject.setCourse(course);
        return subjectRepository.save(subject);
    }

    @Transactional
    public Subject updateSubject(Long id, Long semesterId, Long courseId, Subject updated) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        Semester sem = semesterRepository.findById(semesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course (Program) not found"));
        subject.setName(updated.getName());
        subject.setCode(updated.getCode());
        subject.setCredits(updated.getCredits());
        subject.setSemester(sem);
        subject.setCourse(course);
        return subjectRepository.save(subject);
    }

    @Transactional
    public void deleteSubject(Long id) {
        if (!subjectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Subject not found");
        }
        subjectRepository.deleteById(id);
    }

    public List<Subject> getSubjectsByCourse(Long courseId) {
        return subjectRepository.findByCourseId(courseId);
    }

    public List<Subject> getSubjectsByCourseAndSemester(Long courseId, Long semesterId) {
        return subjectRepository.findByCourseIdAndSemesterId(courseId, semesterId);
    }
}
