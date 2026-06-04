package com.smartcollege.controller;

import com.smartcollege.entity.Role;
import com.smartcollege.entity.User;
import com.smartcollege.repository.FacultyProfileRepository;
import com.smartcollege.repository.StudentProfileRepository;
import com.smartcollege.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/users")
@CrossOrigin
public class UserController {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final FacultyProfileRepository facultyProfileRepository;

    public UserController(UserRepository userRepository,
                          StudentProfileRepository studentProfileRepository,
                          FacultyProfileRepository facultyProfileRepository) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.facultyProfileRepository = facultyProfileRepository;
    }

    // GET /api/v1/users?role=STUDENT
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listUsers(@RequestParam(required = false) Role role) {
        List<User> users = userRepository.findAll();
        List<User> filtered = users;
        if (role != null) {
            filtered = users.stream().filter(u -> u.getRole() == role).collect(Collectors.toList());
        }

        List<Map<String, Object>> result = filtered.stream().map(u -> Map.<String, Object>of(
                "id", u.getId(),
                "name", u.getName(),
                "email", u.getEmail(),
                "role", u.getRole()
        )).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> response = new HashMap<>();
        response.put("id", user.getId());
        response.put("name", user.getName());
        response.put("email", user.getEmail());
        response.put("role", user.getRole());

        if (user.getRole() == Role.STUDENT) {
            studentProfileRepository.findByUserId(user.getId()).ifPresent(sp -> {
                response.put("usn", sp.getUsn());
                response.put("phone", sp.getPhone());
                response.put("parentName", sp.getParentName());
                response.put("parentPhone", sp.getParentPhone());
                response.put("dob", sp.getDob());
                response.put("gender", sp.getGender());
                response.put("address", sp.getAddress());
                response.put("admissionNumber", sp.getAdmissionNumber());
                if (sp.getDepartment() != null) {
                    response.put("department", Map.of(
                            "id", sp.getDepartment().getId(),
                            "name", sp.getDepartment().getName(),
                            "code", sp.getDepartment().getCode()
                    ));
                }
                if (sp.getSection() != null) {
                    response.put("section", Map.of(
                            "id", sp.getSection().getId(),
                            "name", sp.getSection().getName()
                    ));
                }
                if (sp.getSemester() != null) {
                    response.put("semester", Map.of(
                            "id", sp.getSemester().getId(),
                            "name", sp.getSemester().getName(),
                            "number", sp.getSemester().getNumber()
                    ));
                }
            });
        } else if (user.getRole() == Role.FACULTY) {
            facultyProfileRepository.findByUserId(user.getId()).ifPresent(fp -> {
                response.put("employeeId", fp.getEmployeeId());
                response.put("phone", fp.getPhone());
                response.put("designation", fp.getDesignation());
                if (fp.getDepartment() != null) {
                    response.put("department", Map.of(
                            "id", fp.getDepartment().getId(),
                            "name", fp.getDepartment().getName(),
                            "code", fp.getDepartment().getCode()
                    ));
                }
            });
        }

        return ResponseEntity.ok(response);
    }
}
