package com.smartcollege.repository;

import com.smartcollege.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    Optional<Subject> findByCode(String code);
    List<Subject> findBySemesterId(Long semesterId);
    List<Subject> findByCourseId(Long courseId);
    List<Subject> findByCourseIdAndSemesterId(Long courseId, Long semesterId);
}
