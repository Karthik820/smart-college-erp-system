package com.smartcollege.repository;

import com.smartcollege.entity.Semester;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SemesterRepository extends JpaRepository<Semester, Long> {
    Optional<Semester> findByNumber(Integer number);
    List<Semester> findByActive(Boolean active);
}
