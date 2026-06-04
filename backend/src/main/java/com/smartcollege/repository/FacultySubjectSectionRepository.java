package com.smartcollege.repository;

import com.smartcollege.entity.FacultySubjectSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FacultySubjectSectionRepository extends JpaRepository<FacultySubjectSection, Long> {
    List<FacultySubjectSection> findByFacultyId(Long facultyId);
    List<FacultySubjectSection> findBySectionId(Long sectionId);
    List<FacultySubjectSection> findBySubjectId(Long subjectId);
    Optional<FacultySubjectSection> findByFacultyIdAndSubjectIdAndSectionId(Long facultyId, Long subjectId, Long sectionId);
}
