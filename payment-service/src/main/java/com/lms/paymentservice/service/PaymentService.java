package com.lms.paymentservice.service;

import com.lms.paymentservice.dto.PaymentDto;
import com.lms.paymentservice.dto.PaymentEvent;
import com.lms.paymentservice.model.Payment;
import com.lms.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String PAYMENT_TOPIC = "lms.payment.events";

    public Payment processPayment(PaymentDto dto) {
        // Determinar status: si no se especifica, APPROVED por defecto
        String status = (dto.getStatus() != null &&
                (dto.getStatus().equals("APPROVED") || dto.getStatus().equals("REJECTED")))
                ? dto.getStatus() : "APPROVED";

        Payment payment = Payment.builder()
                .enrollmentId(dto.getEnrollmentId())
                .userId(dto.getUserId())
                .amount(dto.getAmount())
                .status(status)
                .build();
        payment = paymentRepository.save(payment);

        // Publicar evento Kafka
        PaymentEvent event = new PaymentEvent(
                payment.getId(),
                payment.getEnrollmentId(),
                payment.getUserId(),
                payment.getStatus(),
                payment.getAmount().doubleValue()
        );
        kafkaTemplate.send(PAYMENT_TOPIC, event);
        log.info("PaymentEvent publicado [{}]: {}", status, event);

        return payment;
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado: " + id));
    }
}
