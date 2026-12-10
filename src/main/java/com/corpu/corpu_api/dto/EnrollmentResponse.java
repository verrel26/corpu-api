package com.corpu.corpu_api.dto;

import java.time.LocalDateTime;

import com.corpu.corpu_api.enums.EnrollmentStatus;

public record EnrollmentResponse(Long id, String employeeNip, String employeeName, String courseCode, String courseTitle,
        EnrollmentStatus status, Integer score, LocalDateTime completedAt, LocalDateTime expiredAt) {
}
