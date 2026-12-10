package com.corpu.corpu_api.dto;

import jakarta.validation.constraints.NotBlank;

public record EnrollmentRequest(@NotBlank String employeeNip, @NotBlank String courseCode) {

}
