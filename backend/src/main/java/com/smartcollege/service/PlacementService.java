package com.smartcollege.service;

import com.smartcollege.entity.*;
import com.smartcollege.exception.BadRequestException;
import com.smartcollege.exception.ResourceNotFoundException;
import com.smartcollege.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PlacementService {

    private final PlacementRepository placementRepository;
    private final PlacementApplicationRepository placementApplicationRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final AuditLogService auditLogService;

    public PlacementService(PlacementRepository placementRepository,
                            PlacementApplicationRepository placementApplicationRepository,
                            UserRepository userRepository,
                            FileStorageService fileStorageService,
                            AuditLogService auditLogService) {
        this.placementRepository = placementRepository;
        this.placementApplicationRepository = placementApplicationRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.auditLogService = auditLogService;
    }

    public List<Placement> getAllPlacements() {
        return placementRepository.findAll();
    }

    public Placement getPlacementById(Long id) {
        return placementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found"));
    }

    @Transactional
    public Placement createPlacement(Placement placement) {
        Placement saved = placementRepository.save(placement);
        auditLogService.log("ADMIN", "PLACEMENT_DRIVE_CREATED", "Created placement drive for company: " + placement.getCompany(), null);
        return saved;
    }

    @Transactional
    public Placement updatePlacement(Long id, Placement updated) {
        Placement placement = getPlacementById(id);
        placement.setCompany(updated.getCompany());
        placement.setRoleName(updated.getRoleName());
        placement.setPackageInfo(updated.getPackageInfo());
        placement.setEligibility(updated.getEligibility());
        placement.setDeadline(updated.getDeadline());
        Placement saved = placementRepository.save(placement);
        auditLogService.log("ADMIN", "PLACEMENT_DRIVE_UPDATED", "Updated placement drive for company: " + placement.getCompany(), null);
        return saved;
    }

    @Transactional
    public void deletePlacement(Long id) {
        Placement placement = getPlacementById(id);
        placementRepository.delete(placement);
        auditLogService.log("ADMIN", "PLACEMENT_DRIVE_DELETED", "Deleted placement drive for company: " + placement.getCompany(), null);
    }

    // --- Placement Applications ---

    @Transactional
    public PlacementApplication applyToPlacement(Long placementId, Long studentUserId, MultipartFile resume) {
        Placement placement = getPlacementById(placementId);
        if (placement.getDeadline() != null && placement.getDeadline().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("The deadline to apply for this drive has passed.");
        }

        User student = userRepository.findById(studentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Student user not found"));

        if (placementApplicationRepository.findByStudentIdAndPlacementId(studentUserId, placementId).isPresent()) {
            throw new BadRequestException("You have already applied for this placement drive.");
        }

        String uniqueFileName = fileStorageService.storeFile(resume, "resumes");

        PlacementApplication app = new PlacementApplication();
        app.setPlacement(placement);
        app.setStudent(student);
        app.setResumeUrl(uniqueFileName);
        app.setStatus("APPLIED");
        app.setAppliedAt(LocalDateTime.now());

        PlacementApplication saved = placementApplicationRepository.save(app);
        auditLogService.log("STUDENT", "PLACEMENT_APPLIED", "Applied to placement drive: " + placement.getCompany() + " with resume filename: " + uniqueFileName, student.getEmail());

        return saved;
    }

    public List<PlacementApplication> getApplicationsByPlacement(Long placementId) {
        return placementApplicationRepository.findByPlacementId(placementId);
    }

    public List<PlacementApplication> getApplicationsByStudent(Long studentUserId) {
        return placementApplicationRepository.findByStudentId(studentUserId);
    }

    @Transactional
    public PlacementApplication updateApplicationStatus(Long applicationId, String status) {
        PlacementApplication app = placementApplicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Placement application not found"));

        app.setStatus(status.toUpperCase());
        PlacementApplication saved = placementApplicationRepository.save(app);
        auditLogService.log("ADMIN", "PLACEMENT_APPLICATION_STATUS_UPDATED", 
                "Updated application ID: " + applicationId + " status to: " + status, null);

        return saved;
    }

    public Map<String, Object> getPlacementStatistics() {
        List<Placement> drives = placementRepository.findAll();
        List<PlacementApplication> apps = placementApplicationRepository.findAll();

        long totalDrives = drives.size();
        long totalApplications = apps.size();
        long totalSelected = apps.stream().filter(a -> "SELECTED".equalsIgnoreCase(a.getStatus())).count();
        long totalShortlisted = apps.stream().filter(a -> "SHORTLISTED".equalsIgnoreCase(a.getStatus())).count();

        double selectionRate = totalApplications > 0 ? ((double) totalSelected / totalApplications) * 100.0 : 0.0;

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDrives", totalDrives);
        stats.put("totalApplications", totalApplications);
        stats.put("totalSelected", totalSelected);
        stats.put("totalShortlisted", totalShortlisted);
        stats.put("selectionRatePercentage", selectionRate);

        return stats;
    }
}
