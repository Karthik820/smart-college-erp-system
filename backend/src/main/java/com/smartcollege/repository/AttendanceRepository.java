package com.smartcollege.repository;

import com.smartcollege.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findBySubjectIdAndSectionIdAndDate(Long subjectId, Long sectionId, LocalDate date);
    List<Attendance> findBySubjectIdAndDate(Long subjectId, LocalDate date);
    List<Attendance> findBySectionIdAndSubjectIdAndDate(Long sectionId, Long subjectId, LocalDate date);
    List<Attendance> findByFacultyId(Long facultyId);
    List<Attendance> findBySubjectId(Long subjectId);
}
