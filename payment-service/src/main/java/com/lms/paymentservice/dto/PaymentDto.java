package com.lms.paymentservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PaymentDto {

    @NotNull(message = "El enrollmentId es obligatorio")
    private Long enrollmentId;

    @NotNull(message = "El userId es obligatorio")
    private Long userId;

    @NotNull(message = "El monto es obligatorio")
    @Positive(message = "El monto debe ser positivo")
    private BigDecimal amount;

    // Si se omite, el sistema asigna APPROVED por defecto
    private String status;
}
