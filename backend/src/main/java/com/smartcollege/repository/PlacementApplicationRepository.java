package com.smartcollege.repository;

import com.smartcollege.entity.PlacementApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlacementApplicationRepository extends JpaRepository<PlacementApplication, Long> {
    List<PlacementApplication> findByPlacementId(Long placementId);
    List<PlacementApplication> findByStudentId(Long studentId);
    Optional<PlacementApplication> findByStudentIdAndPlacementId(Long studentId, Long placementId);
}
