package com.lms.notificationservice.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.notificationservice.model.Notification;
import com.lms.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationKafkaConsumer {

    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @KafkaListener(topics = "lms.enrollment.events", groupId = "notification-group")
    public void handleEnrollmentEvent(String message) {
        try {
            log.info("EnrollmentEvent recibido: {}", message);
            Map<String, Object> event = objectMapper.readValue(message, Map.class);

            Long userId = Long.valueOf(event.get("userId").toString());
            Long enrollmentId = Long.valueOf(event.get("enrollmentId").toString());
            Long courseId = Long.valueOf(event.get("courseId").toString());
            String status = event.get("status").toString();

            String text = buildEnrollmentMessage(enrollmentId, courseId, status);
            saveNotification(userId, text);

        } catch (Exception e) {
            log.error("Error procesando EnrollmentEvent: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "lms.payment.events", groupId = "notification-group")
    public void handlePaymentEvent(String message) {
        try {
            log.info("PaymentEvent recibido: {}", message);
            Map<String, Object> event = objectMapper.readValue(message, Map.class);

            Long userId = Long.valueOf(event.get("userId").toString());
            Long paymentId = Long.valueOf(event.get("paymentId").toString());
            Long enrollmentId = Long.valueOf(event.get("enrollmentId").toString());
            String status = event.get("status").toString();
            Double amount = Double.valueOf(event.get("amount").toString());

            String text = buildPaymentMessage(paymentId, enrollmentId, status, amount);
            saveNotification(userId, text);

        } catch (Exception e) {
            log.error("Error procesando PaymentEvent: {}", e.getMessage());
        }
    }

    private String buildEnrollmentMessage(Long enrollmentId, Long courseId, String status) {
        return switch (status) {
            case "PENDING_PAYMENT" ->
                    "Tu matrícula #" + enrollmentId + " para el curso #" + courseId + " fue registrada. Pendiente de pago.";
            case "CONFIRMED" ->
                    "¡Felicitaciones! Tu matrícula #" + enrollmentId + " para el curso #" + courseId + " ha sido CONFIRMADA.";
            case "CANCELLED" ->
                    "Tu matrícula #" + enrollmentId + " para el curso #" + courseId + " ha sido CANCELADA.";
            default ->
                    "Tu matrícula #" + enrollmentId + " cambió de estado a: " + status;
        };
    }

    private String buildPaymentMessage(Long paymentId, Long enrollmentId, String status, Double amount) {
        return "APPROVED".equals(status)
                ? "Pago #" + paymentId + " de S/." + amount + " APROBADO para la matrícula #" + enrollmentId + "."
                : "Pago #" + paymentId + " RECHAZADO para la matrícula #" + enrollmentId + ". Verifica tu método de pago.";
    }

    private void saveNotification(Long userId, String message) {
        Notification notification = Notification.builder()
                .userId(userId)
                .message(message)
                .sent(true)
                .build();
        notificationRepository.save(notification);
        log.info("Notificación guardada para usuario {}: {}", userId, message);
    }
}