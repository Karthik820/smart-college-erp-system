package com.smartcollege.service;

import com.smartcollege.dto.StudentProfileDTO;
import com.smartcollege.entity.*;
import com.smartcollege.exception.BadRequestException;
import com.smartcollege.exception.ResourceNotFoundException;
import com.smartcollege.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class StudentService {

    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;
    private final DepartmentRepository departmentRepository;
    private final CourseRepository courseRepository;
    private final SectionRepository sectionRepository;
    private final SemesterRepository semesterRepository;
    private final AcademicYearRepository academicYearRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditLogService auditLogService;

    public StudentService(StudentProfileRepository studentProfileRepository,
                          UserRepository userRepository,
                          DepartmentRepository departmentRepository,
                          CourseRepository courseRepository,
                          SectionRepository sectionRepository,
                          SemesterRepository semesterRepository,
                          AcademicYearRepository academicYearRepository,
                          PasswordEncoder passwordEncoder,
                          AuditLogService auditLogService) {
        this.studentProfileRepository = studentProfileRepository;
        this.userRepository = userRepository;
        this.departmentRepository = departmentRepository;
        this.courseRepository = courseRepository;
        this.sectionRepository = sectionRepository;
        this.semesterRepository = semesterRepository;
        this.academicYearRepository = academicYearRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditLogService = auditLogService;
    }

    public List<StudentProfile> getAllStudents() {
        return studentProfileRepository.findAll();
    }

    public StudentProfile getStudentByProfileId(Long id) {
        return studentProfileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student Profile not found"));
    }

    public StudentProfile getStudentByUserId(Long userId) {
        return studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student Profile not found for User ID: " + userId));
    }

    @Transactional
    public StudentProfile createStudent(StudentProfileDTO dto) {
        // Validate uniqueness
        if (studentProfileRepository.findByUsn(dto.getUsn()).isPresent()) {
            throw new BadRequestException("Student USN '" + dto.getUsn() + "' already exists");
        }
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BadRequestException("Email '" + dto.getEmail() + "' is already registered");
        }

        // Lookup dependencies
        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        Section sec = sectionRepository.findById(dto.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        Semester sem = semesterRepository.findById(dto.getSemesterId())
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found"));
        AcademicYear ay = academicYearRepository.findById(dto.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year not found"));
        Course course = courseRepository.findById(dto.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course (Program) not found"));

        // Create User
        User user = new User();
        user.setName(dto.getFullName());
        user.setEmail(dto.getEmail());
        String rawPassword = dto.getPassword() != null ? dto.getPassword() : "Welcome@123";
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.STUDENT);
        user = userRepository.save(user);

        // Create Student Profile
        StudentProfile profile = new StudentProfile();
        profile.setUser(user);
        profile.setUsn(dto.getUsn());
        profile.setFullName(dto.getFullName());
        profile.setEmail(dto.getEmail());
        profile.setPhone(dto.getPhone());
        profile.setParentName(dto.getParentName());
        profile.setParentPhone(dto.getParentPhone());
        profile.setDepartment(dept);
        profile.setSection(sec);
        profile.setSemester(sem);
        profile.setAcademicYear(ay);
        profile.setCourse(course);
        profile.setDob(dto.getDob());
        profile.setGender(dto.getGender());
        profile.setAddress(dto.getAddress());
        profile.setAdmissionNumber(dto.getAdmissionNumber());

        StudentProfile saved = studentProfileRepository.save(profile);

        auditLogService.log("ADMIN", "STUDENT_CREATED", "Created student USN: " + dto.getUsn() + ", email: " + dto.getEmail(), null);

        return saved;
    }

    @Transactional
    public StudentProfile updateStudent(Long profileId, StudentProfileDTO dto) {
        StudentProfile profile = studentProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Student Profile not found"));

        // Validate uniqueness if USN changed
        if (!profile.getUsn().equals(dto.getUsn()) && studentProfileRepository.findByUsn(dto.getUsn()).isPresent()) {
            throw new BadRequestException("Student USN '" + dto.getUsn() + "' already exists");
        }
        // Validate uniqueness if Email changed
        if (!profile.getEmail().equals(dto.getEmail()) && userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new BadRequestException("Email '" + dto.getEmail() + "' is already registered");
        }

        // Lookup dependencies
        Department dept = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        Section sec = sectionRepository.findById(dto.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section not found"));
        Semester sem = semesterRepository.findById(dto.getSemesterId())
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found"));
        AcademicYear ay = academicYearRepository.findById(dto.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException("Academic Year not found"));
        Course course = courseRepository.findById(dto.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course (Program) not found"));

        // Update User credentials
        User user = profile.getUser();
        user.setName(dto.getFullName());
        user.setEmail(dto.getEmail());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        userRepository.save(user);

        // Update Profile
        profile.setUsn(dto.getUsn());
        profile.setFullName(dto.getFullName());
        profile.setEmail(dto.getEmail());
        profile.setPhone(dto.getPhone());
        profile.setParentName(dto.getParentName());
        profile.setParentPhone(dto.getParentPhone());
        profile.setDepartment(dept);
        profile.setSection(sec);
        profile.setSemester(sem);
        profile.setAcademicYear(ay);
        profile.setCourse(course);
        profile.setDob(dto.getDob());
        profile.setGender(dto.getGender());
        profile.setAddress(dto.getAddress());
        profile.setAdmissionNumber(dto.getAdmissionNumber());

        StudentProfile saved = studentProfileRepository.save(profile);

        auditLogService.log("ADMIN", "STUDENT_UPDATED", "Updated student USN: " + dto.getUsn(), null);

        return saved;
    }

    @Transactional
    public void deleteStudent(Long profileId) {
        StudentProfile profile = studentProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResourceNotFoundException("Student Profile not found"));

        User user = profile.getUser();
        studentProfileRepository.delete(profile);
        if (user != null) {
            userRepository.delete(user);
        }

        auditLogService.log("ADMIN", "STUDENT_DELETED", "Deleted student USN: " + profile.getUsn(), null);
    }

    @Transactional
    public List<StudentProfile> bulkImportStudents(List<StudentProfileDTO> dtos) {
        List<StudentProfile> imported = new ArrayList<>();
        for (StudentProfileDTO dto : dtos) {
            imported.add(createStudent(dto));
        }
        auditLogService.log("ADMIN", "STUDENT_BULK_IMPORT", "Imported " + dtos.size() + " students successfully", null);
        return imported;
    }

    // --- Bulk Import Parsing Logic ---

    public List<StudentProfileDTO> parseImportFile(InputStream is, String filename) {
        List<StudentProfileDTO> dtos = new ArrayList<>();
        try {
            if (filename != null && (filename.endsWith(".xlsx") || filename.endsWith(".xls"))) {
                // Parse Excel using POI
                org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook(is);
                org.apache.poi.ss.usermodel.Sheet sheet = workbook.getSheetAt(0);
                for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                    org.apache.poi.ss.usermodel.Row row = sheet.getRow(i);
                    if (row == null) continue;
                    
                    String usn = getCellValue(row.getCell(0));
                    String name = getCellValue(row.getCell(1));
                    String email = getCellValue(row.getCell(2));
                    String phone = getCellValue(row.getCell(3));
                    String deptCode = getCellValue(row.getCell(4));
                    String semStr = getCellValue(row.getCell(5));
                    String secName = getCellValue(row.getCell(6));
                    
                    if (usn.isBlank() || name.isBlank() || email.isBlank()) continue;
                    
                    dtos.add(mapImportedRowToDTO(usn, name, email, phone, deptCode, semStr, secName));
                }
                workbook.close();
            } else {
                // Parse CSV
                BufferedReader br = new BufferedReader(new InputStreamReader(is));
                String line;
                boolean header = true;
                while ((line = br.readLine()) != null) {
                    if (header) {
                        header = false;
                        continue;
                    }
                    String[] parts = line.split(",");
                    if (parts.length >= 7) {
                        String usn = parts[0].trim();
                        String name = parts[1].trim();
                        String email = parts[2].trim();
                        String phone = parts[3].trim();
                        String deptCode = parts[4].trim();
                        String semStr = parts[5].trim();
                        String secName = parts[6].trim();
                        
                        if (usn.isEmpty() || name.isEmpty() || email.isEmpty()) continue;
                        dtos.add(mapImportedRowToDTO(usn, name, email, phone, deptCode, semStr, secName));
                    }
                }
            }
        } catch (Exception e) {
            throw new BadRequestException("Failed to parse student import file: " + e.getMessage());
        }
        return dtos;
    }

    private String getCellValue(org.apache.poi.ss.usermodel.Cell cell) {
        if (cell == null) return "";
        switch (cell.getCellType()) {
            case STRING: return cell.getStringCellValue().trim();
            case NUMERIC: 
                if (org.apache.poi.ss.usermodel.DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                return String.valueOf((int) cell.getNumericCellValue());
            case BOOLEAN: return String.valueOf(cell.getBooleanCellValue());
            default: return "";
        }
    }

    private StudentProfileDTO mapImportedRowToDTO(String usn, String name, String email, String phone, String deptCode, String semStr, String secName) {
        AcademicYear activeAy = academicYearRepository.findAll().stream()
                .filter(AcademicYear::getActive)
                .findFirst()
                .orElseThrow(() -> new BadRequestException("No active Academic Year configured for importing students"));

        Department dept = departmentRepository.findByCode(deptCode)
                .orElseThrow(() -> new BadRequestException("Department code '" + deptCode + "' not found"));

        Course course = courseRepository.findByDepartmentId(dept.getId()).stream()
                .findFirst()
                .orElseThrow(() -> new BadRequestException("No program Course seeded for department " + dept.getCode()));

        int semNum;
        try {
            semNum = Integer.parseInt(semStr.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            throw new BadRequestException("Invalid semester value: '" + semStr + "'");
        }
        Semester sem = semesterRepository.findAll().stream()
                .filter(s -> s.getNumber() == semNum)
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Semester number " + semNum + " not found"));

        Section sec = sectionRepository.findByDepartmentId(dept.getId()).stream()
                .filter(s -> s.getName().equalsIgnoreCase(secName) || s.getName().equalsIgnoreCase("Section " + secName) || s.getName().toLowerCase().endsWith(secName.toLowerCase()))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Section '" + secName + "' not found under department " + dept.getCode()));

        StudentProfileDTO dto = new StudentProfileDTO();
        dto.setUsn(usn);
        dto.setFullName(name);
        dto.setEmail(email);
        dto.setPhone(phone);
        dto.setDepartmentId(dept.getId());
        dto.setCourseId(course.getId());
        dto.setSemesterId(sem.getId());
        dto.setSectionId(sec.getId());
        dto.setAcademicYearId(activeAy.getId());
        dto.setGender("MALE");
        dto.setAddress("Campus Dormitory");
        dto.setDob(LocalDate.of(2005, 1, 1));
        dto.setAdmissionNumber("ADM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        
        return dto;
    }
}
