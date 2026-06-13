package com.smartcollege.repository;

import com.smartcollege.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByFacultyId(Long facultyId);
    List<Assignment> findBySectionId(Long sectionId);
    List<Assignment> findBySubjectId(Long subjectId);
}

