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

    public AdminService(CollegeRepository collegeRepository,
                        AcademicYearRepository academicYearRepository,
                        SemesterRepository semesterRepository,
                        DepartmentRepository departmentRepository,
                        SectionRepository sectionRepository) {
        this.collegeRepository = collegeRepository;
        this.academicYearRepository = academicYearRepository;
        this.semesterRepository = semesterRepository;
        this.departmentRepository = departmentRepository;
        this.sectionRepository = sectionRepository;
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
    public Section createSection(Long departmentId, Section sec) {
        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        sec.setDepartment(dept);
        return sectionRepository.save(sec);
    }

    @Transactional
    public Section updateSection(Long id, Long departmentId, Section updated) {
        Section sec = sectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        Department dept = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        sec.setName(updated.getName());
        sec.setDepartment(dept);
        return sectionRepository.save(sec);
    }

    @Transactional
    public void deleteSection(Long id) {
        if (!sectionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Section not found");
        }
        sectionRepository.deleteById(id);
    }
}
