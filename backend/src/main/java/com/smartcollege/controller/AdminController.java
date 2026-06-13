package com.smartcollege.controller;

import com.smartcollege.dto.FacultyProfileDTO;
import com.smartcollege.dto.StudentProfileDTO;
import com.smartcollege.entity.*;
import com.smartcollege.service.AdminService;
import com.smartcollege.service.AuditLogService;
import com.smartcollege.service.FacultyService;
import com.smartcollege.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final StudentService studentService;
    private final FacultyService facultyService;
    private final AuditLogService auditLogService;

    public AdminController(AdminService adminService,
                           StudentService studentService,
                           FacultyService facultyService,
                           AuditLogService auditLogService) {
        this.adminService = adminService;
        this.studentService = studentService;
        this.facultyService = facultyService;
        this.auditLogService = auditLogService;
    }

    // --- Audit Logs ---
    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLog>> getAuditLogs() {
        return ResponseEntity.ok(auditLogService.getAllLogs());
    }

    // --- College Management ---
    @GetMapping("/college")
    public ResponseEntity<College> getCollegeInfo() {
        return ResponseEntity.ok(adminService.getCollegeInfo());
    }

    @PutMapping("/college")
    public ResponseEntity<College> updateCollegeInfo(@RequestBody College college) {
        return ResponseEntity.ok(adminService.updateCollegeInfo(college));
    }

    // --- Academic Year Management ---
    @GetMapping("/academic-years")
    public ResponseEntity<List<AcademicYear>> getAllAcademicYears() {
        return ResponseEntity.ok(adminService.getAllAcademicYears());
    }

    @PostMapping("/academic-years")
    public ResponseEntity<AcademicYear> createAcademicYear(@RequestBody AcademicYear ay) {
        return ResponseEntity.ok(adminService.createAcademicYear(ay));
    }

    @PutMapping("/academic-years/{id}")
    public ResponseEntity<AcademicYear> updateAcademicYear(@PathVariable Long id, @RequestBody AcademicYear ay) {
        return ResponseEntity.ok(adminService.updateAcademicYear(id, ay));
    }

    @DeleteMapping("/academic-years/{id}")
    public ResponseEntity<Void> deleteAcademicYear(@PathVariable Long id) {
        adminService.deleteAcademicYear(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/academic-years/{id}/active")
    public ResponseEntity<AcademicYear> setActiveAcademicYear(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.setActiveAcademicYear(id));
    }

    // --- Semester Management ---
    @GetMapping("/semesters")
    public ResponseEntity<List<Semester>> getAllSemesters() {
        return ResponseEntity.ok(adminService.getAllSemesters());
    }

    @PostMapping("/semesters")
    public ResponseEntity<Semester> createSemester(@RequestBody Semester sem) {
        return ResponseEntity.ok(adminService.createSemester(sem));
    }

    @PutMapping("/semesters/{id}")
    public ResponseEntity<Semester> updateSemester(@PathVariable Long id, @RequestBody Semester sem) {
        return ResponseEntity.ok(adminService.updateSemester(id, sem));
    }

    @DeleteMapping("/semesters/{id}")
    public ResponseEntity<Void> deleteSemester(@PathVariable Long id) {
        adminService.deleteSemester(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/semesters/{id}/active")
    public ResponseEntity<Semester> setActiveSemester(@PathVariable Long id, @RequestParam Boolean active) {
        return ResponseEntity.ok(adminService.setActiveSemester(id, active));
    }

    // --- Department Management ---
    @GetMapping("/departments")
    public ResponseEntity<List<Department>> getAllDepartments() {
        return ResponseEntity.ok(adminService.getAllDepartments());
    }

    @PostMapping("/departments")
    public ResponseEntity<Department> createDepartment(@RequestBody Department dept) {
        return ResponseEntity.ok(adminService.createDepartment(dept));
    }

    @PutMapping("/departments/{id}")
    public ResponseEntity<Department> updateDepartment(@PathVariable Long id, @RequestBody Department dept) {
        return ResponseEntity.ok(adminService.updateDepartment(id, dept));
    }

    @DeleteMapping("/departments/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {
        adminService.deleteDepartment(id);
        return ResponseEntity.ok().build();
    }

    // --- Section Management ---
    @GetMapping("/sections")
    public ResponseEntity<List<Section>> getAllSections() {
        return ResponseEntity.ok(adminService.getAllSections());
    }

    @GetMapping("/sections/department/{deptId}")
    public ResponseEntity<List<Section>> getSectionsByDepartment(@PathVariable Long deptId) {
        return ResponseEntity.ok(adminService.getSectionsByDepartment(deptId));
    }

    @PostMapping("/sections")
    public ResponseEntity<Section> createSection(@RequestParam Long departmentId, @RequestParam Long courseId, @RequestBody Section sec) {
        return ResponseEntity.ok(adminService.createSection(departmentId, courseId, sec));
    }

    @PutMapping("/sections/{id}")
    public ResponseEntity<Section> updateSection(@PathVariable Long id, @RequestParam Long departmentId, @RequestParam Long courseId, @RequestBody Section sec) {
        return ResponseEntity.ok(adminService.updateSection(id, departmentId, courseId, sec));
    }

    @DeleteMapping("/sections/{id}")
    public ResponseEntity<Void> deleteSection(@PathVariable Long id) {
        adminService.deleteSection(id);
        return ResponseEntity.ok().build();
    }

    // --- Student Management ---
    @GetMapping("/students")
    public ResponseEntity<List<StudentProfile>> getAllStudents() {
        return ResponseEntity.ok(studentService.getAllStudents());
    }

    @GetMapping("/students/{id}")
    public ResponseEntity<StudentProfile> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(studentService.getStudentByProfileId(id));
    }

    @PostMapping("/students")
    public ResponseEntity<StudentProfile> createStudent(@Valid @RequestBody StudentProfileDTO dto) {
        return ResponseEntity.ok(studentService.createStudent(dto));
    }

    @PutMapping("/students/{id}")
    public ResponseEntity<StudentProfile> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentProfileDTO dto) {
        return ResponseEntity.ok(studentService.updateStudent(id, dto));
    }

    @DeleteMapping("/students/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/students/bulk")
    public ResponseEntity<List<StudentProfile>> bulkImportStudents(@Valid @RequestBody List<StudentProfileDTO> dtos) {
        return ResponseEntity.ok(studentService.bulkImportStudents(dtos));
    }

    // --- Faculty Management ---
    @GetMapping("/faculties")
    public ResponseEntity<List<FacultyProfile>> getAllFaculty() {
        return ResponseEntity.ok(facultyService.getAllFaculty());
    }

    @GetMapping("/faculties/{id}")
    public ResponseEntity<FacultyProfile> getFacultyById(@PathVariable Long id) {
        return ResponseEntity.ok(facultyService.getFacultyByProfileId(id));
    }

    @PostMapping("/faculties")
    public ResponseEntity<FacultyProfile> createFaculty(@Valid @RequestBody FacultyProfileDTO dto) {
        return ResponseEntity.ok(facultyService.createFaculty(dto));
    }

    @PutMapping("/faculties/{id}")
    public ResponseEntity<FacultyProfile> updateFaculty(@PathVariable Long id, @Valid @RequestBody FacultyProfileDTO dto) {
        return ResponseEntity.ok(facultyService.updateFaculty(id, dto));
    }

    @DeleteMapping("/faculties/{id}")
    public ResponseEntity<Void> deleteFaculty(@PathVariable Long id) {
        facultyService.deleteFaculty(id);
        return ResponseEntity.ok().build();
    }

    // --- Faculty Assignment/Allocation Management ---
    @GetMapping("/faculties/allocations")
    public ResponseEntity<List<FacultySubjectSection>> getAllAllocations() {
        return ResponseEntity.ok(facultyService.getAllAssignments());
    }

    @PostMapping("/faculties/allocations")
    public ResponseEntity<FacultySubjectSection> assignFaculty(@RequestParam Long facultyUserId,
                                                               @RequestParam Long subjectId,
                                                               @RequestParam Long sectionId) {
        return ResponseEntity.ok(facultyService.assignFacultyToSubjectSection(facultyUserId, subjectId, sectionId));
    }

    @DeleteMapping("/faculties/allocations/{id}")
    public ResponseEntity<Void> removeAllocation(@PathVariable Long id) {
        facultyService.removeFacultyAssignment(id);
        return ResponseEntity.ok().build();
    }

    // --- Course (Program) Management Endpoints ---
    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(adminService.getAllCourses());
    }

    @PostMapping("/courses")
    public ResponseEntity<Course> createCourse(@RequestParam Long departmentId, @RequestBody Course course) {
        return ResponseEntity.ok(adminService.createCourse(departmentId, course));
    }

    @PutMapping("/courses/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable Long id, @RequestParam Long departmentId, @RequestBody Course course) {
        return ResponseEntity.ok(adminService.updateCourse(id, departmentId, course));
    }

    @DeleteMapping("/courses/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        adminService.deleteCourse(id);
        return ResponseEntity.ok().build();
    }

    // --- Subject Management Endpoints ---
    @GetMapping("/subjects")
    public ResponseEntity<List<Subject>> getAllSubjects() {
        return ResponseEntity.ok(adminService.getAllSubjects());
    }

    @GetMapping("/subjects/course/{courseId}")
    public ResponseEntity<List<Subject>> getSubjectsByCourse(@PathVariable Long courseId) {
        return ResponseEntity.ok(adminService.getSubjectsByCourse(courseId));
    }

    @PostMapping("/subjects")
    public ResponseEntity<Subject> createSubject(@RequestParam Long semesterId, @RequestParam Long courseId, @RequestBody Subject subject) {
        return ResponseEntity.ok(adminService.createSubject(semesterId, courseId, subject));
    }

    @PutMapping("/subjects/{id}")
    public ResponseEntity<Subject> updateSubject(@PathVariable Long id, @RequestParam Long semesterId, @RequestParam Long courseId, @RequestBody Subject subject) {
        return ResponseEntity.ok(adminService.updateSubject(id, semesterId, courseId, subject));
    }

    @DeleteMapping("/subjects/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {
        adminService.deleteSubject(id);
        return ResponseEntity.ok().build();
    }

    // --- Faculty Activation/Disable ---
    @PostMapping("/faculties/{id}/status")
    public ResponseEntity<Void> setFacultyStatus(@PathVariable Long id, @RequestParam Boolean enabled) {
        facultyService.setFacultyStatus(id, enabled);
        return ResponseEntity.ok().build();
    }

    // --- Bulk Student File Upload Importer Preview ---
    @PostMapping("/students/import/preview")
    public ResponseEntity<List<StudentProfileDTO>> previewImportStudents(@RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        try (java.io.InputStream is = file.getInputStream()) {
            List<StudentProfileDTO> previewData = studentService.parseImportFile(is, file.getOriginalFilename());
            return ResponseEntity.ok(previewData);
        } catch (java.io.IOException e) {
            throw new com.smartcollege.exception.BadRequestException("Failed to read uploaded file: " + e.getMessage());
        }
    }
}
