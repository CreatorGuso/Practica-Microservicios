package com.lms.enrollmentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EnrollmentUpdatedEvent {
    private Long enrollmentId;
    private Long userId;
    private Long courseId;
    private String status;
}
