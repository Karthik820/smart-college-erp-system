package com.smartcollege.repository;

import com.smartcollege.entity.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {
    Optional<StudentProfile> findByUsn(String usn);
    Optional<StudentProfile> findByUserId(Long userId);
    List<StudentProfile> findBySectionId(Long sectionId);
    List<StudentProfile> findByDepartmentIdAndSemesterIdAndSectionId(Long departmentId, Long semesterId, Long sectionId);
}
