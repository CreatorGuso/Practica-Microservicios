package com.lms.enrollmentservice.kafka;

import com.lms.enrollmentservice.dto.PaymentEvent;
import com.lms.enrollmentservice.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentEventConsumer {

    // cuando payment-service publica un pago, este metodo se ejecuta solo
    // actualiza la matrícula a CONFIRMED o CANCELLED
    // luego publica EnrollmentUpdatedEvent

    private final EnrollmentService enrollmentService;

    @KafkaListener(topics = "lms.payment.events", groupId = "enrollment-group",
            containerFactory = "kafkaListenerContainerFactory")
    public void handlePaymentEvent(PaymentEvent event) {
        log.info("PaymentEvent recibido en enrollment-service: {}", event);

        String newStatus = "APPROVED".equals(event.getStatus()) ? "CONFIRMED" : "CANCELLED";
        enrollmentService.updateEnrollmentStatus(event.getEnrollmentId(), newStatus);
    }
}
