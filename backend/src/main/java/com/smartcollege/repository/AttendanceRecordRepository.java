package com.smartcollege.repository;

import com.smartcollege.entity.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    List<AttendanceRecord> findByStudentId(Long studentId);
    List<AttendanceRecord> findByStudentIdAndAttendanceSubjectId(Long studentId, Long subjectId);
    Optional<AttendanceRecord> findByStudentIdAndAttendanceId(Long studentId, Long attendanceId);
    List<AttendanceRecord> findByAttendanceId(Long attendanceId);
    List<AttendanceRecord> findByStudentIdAndAttendanceDateBetween(Long studentId, LocalDate startDate, LocalDate endDate);
}
