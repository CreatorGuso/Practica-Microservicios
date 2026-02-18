package com.lms.enrollmentservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EnrollmentDto {

    @NotNull(message = "El userId es obligatorio")
    private Long userId;

    @NotNull(message = "El courseId es obligatorio")
    private Long courseId;
}
