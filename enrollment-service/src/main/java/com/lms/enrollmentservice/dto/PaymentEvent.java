package com.lms.enrollmentservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentEvent {
    private Long paymentId;
    private Long enrollmentId;
    private Long userId;
    private String status; // APPROVED o REJECTED
    private Double amount;
}
