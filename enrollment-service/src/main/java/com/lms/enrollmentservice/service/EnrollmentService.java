package com.lms.enrollmentservice.service;

import com.lms.enrollmentservice.client.CourseServiceClient;
import com.lms.enrollmentservice.client.UserServiceClient;
import com.lms.enrollmentservice.dto.EnrollmentCreatedEvent;
import com.lms.enrollmentservice.dto.EnrollmentDto;
import com.lms.enrollmentservice.dto.EnrollmentUpdatedEvent;
import com.lms.enrollmentservice.model.Enrollment;
import com.lms.enrollmentservice.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserServiceClient userServiceClient;
    private final CourseServiceClient courseServiceClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String ENROLLMENT_TOPIC = "lms.enrollment.events";

    public Enrollment createEnrollment(EnrollmentDto dto) {
        // 1. Validar usuario vía REST (síncrono)
        userServiceClient.validateUser(dto.getUserId());

        // 2. Validar curso vía REST (síncrono)
        courseServiceClient.validateCourse(dto.getCourseId());

        // 3. Crear matrícula en estado PENDING_PAYMENT
        Enrollment enrollment = Enrollment.builder()
                .userId(dto.getUserId())
                .courseId(dto.getCourseId())
                .status("PENDING_PAYMENT")
                .build();
        enrollment = enrollmentRepository.save(enrollment);

        // 4. Publicar evento Kafka: EnrollmentCreatedEvent
        EnrollmentCreatedEvent event = new EnrollmentCreatedEvent(
                enrollment.getId(),
                enrollment.getUserId(),
                enrollment.getCourseId(),
                enrollment.getStatus()
        );
        kafkaTemplate.send(ENROLLMENT_TOPIC, event);
        log.info("EnrollmentCreatedEvent publicado: {}", event);

        return enrollment;
    }

    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Matrícula no encontrada: " + id));
    }

    public List<Enrollment> getEnrollmentsByUserId(Long userId) {
        return enrollmentRepository.findByUserId(userId);
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    /**
     * Actualiza el estado de la matrícula cuando llega un evento de pago.
     */
    public void updateEnrollmentStatus(Long enrollmentId, String newStatus) {
        Enrollment enrollment = getEnrollmentById(enrollmentId);
        enrollment.setStatus(newStatus);
        enrollment = enrollmentRepository.save(enrollment);

        // Publicar EnrollmentUpdatedEvent
        EnrollmentUpdatedEvent event = new EnrollmentUpdatedEvent(
                enrollment.getId(),
                enrollment.getUserId(),
                enrollment.getCourseId(),
                enrollment.getStatus()
        );
        kafkaTemplate.send(ENROLLMENT_TOPIC, event);
        log.info("EnrollmentUpdatedEvent publicado: {}", event);
    }
}
