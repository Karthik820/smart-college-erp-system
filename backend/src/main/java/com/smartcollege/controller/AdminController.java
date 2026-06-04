package com.smartcollege.controller;

import com.smartcollege.dto.FacultyProfileDTO;
import com.smartcollege.dto.StudentProfileDTO;
import com.smartcollege.entity.*;
import com.smartcollege.service.AdminService;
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

    public AdminController(AdminService adminService,
                           StudentService studentService,
                           FacultyService facultyService) {
        this.adminService = adminService;
        this.studentService = studentService;
        this.facultyService = facultyService;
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
    public ResponseEntity<Section> createSection(@RequestParam Long departmentId, @RequestBody Section sec) {
        return ResponseEntity.ok(adminService.createSection(departmentId, sec));
    }

    @PutMapping("/sections/{id}")
    public ResponseEntity<Section> updateSection(@PathVariable Long id, @RequestParam Long departmentId, @RequestBody Section sec) {
        return ResponseEntity.ok(adminService.updateSection(id, departmentId, sec));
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
}
