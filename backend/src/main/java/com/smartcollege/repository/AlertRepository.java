package com.smartcollege.repository;

import com.smartcollege.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByStudentId(Long studentId);
    List<Alert> findByStatus(String status);
    Optional<Alert> findByStudentIdAndSubjectId(Long studentId, Long subjectId);
}
