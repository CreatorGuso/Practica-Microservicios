package com.lms.notificationservice.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// ── Evento de matrícula (viene de enrollment-service) ──────────────────────────
@Data
@AllArgsConstructor
@NoArgsConstructor
class EnrollmentEvent {
    private Long enrollmentId;
    private Long userId;
    private Long courseId;
    private String status;
}
