package com.smartcollege.controller;

import com.smartcollege.entity.Placement;
import com.smartcollege.repository.PlacementRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/placements")
public class PlacementController {

    private final PlacementRepository repository;

    public PlacementController(PlacementRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ResponseEntity<List<Placement>> getAllPlacements() {
        return ResponseEntity.ok(repository.findAll());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Placement> createPlacement(@RequestBody Placement placement) {
        return ResponseEntity.ok(repository.save(placement));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Placement> updatePlacement(@PathVariable Long id, @RequestBody Placement updatedPlacement) {
        return repository.findById(id)
                .map(placement -> {
                    placement.setCompany(updatedPlacement.getCompany());
                    placement.setRoleName(updatedPlacement.getRoleName());
                    placement.setPackageInfo(updatedPlacement.getPackageInfo());
                    placement.setEligibility(updatedPlacement.getEligibility());
                    placement.setDeadline(updatedPlacement.getDeadline());
                    return ResponseEntity.ok(repository.save(placement));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'FACULTY')")
    public ResponseEntity<Void> deletePlacement(@PathVariable Long id) {
        if (repository.existsById(id)) {
            repository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}
