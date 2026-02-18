package com.lms.paymentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentEvent {
    private Long paymentId;
    private Long enrollmentId;
    private Long userId;
    private String status;   // APPROVED | REJECTED
    private Double amount;
}
