package com.smartcollege.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class AttendanceRecordDTO {
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotBlank(message = "Status is required")
    private String status; // PRESENT or ABSENT

    public AttendanceRecordDTO() {}

    public AttendanceRecordDTO(Long studentId, String status) {
        this.studentId = studentId;
        this.status = status;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
