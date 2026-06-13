package com.smartcollege.repository;

import com.smartcollege.entity.Timetable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TimetableRepository extends JpaRepository<Timetable, Long> {
    List<Timetable> findByCourseIdAndSemesterIdAndSectionId(Long courseId, Long semesterId, Long sectionId);
    List<Timetable> findByFacultyId(Long facultyId);
    List<Timetable> findBySectionId(Long sectionId);
    Optional<Timetable> findByFacultyIdAndDayOfWeekAndTimeSlot(Long facultyId, String dayOfWeek, String timeSlot);
    Optional<Timetable> findBySectionIdAndDayOfWeekAndTimeSlot(Long sectionId, String dayOfWeek, String timeSlot);
}
