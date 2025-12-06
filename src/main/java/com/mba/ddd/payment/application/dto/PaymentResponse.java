package com.mba.ddd.payment.application.dto;

import com.mba.ddd.payment.domain.model.Payment;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
    String id,
    String purchaseId,
    BigDecimal amount,
    String currency,
    String method,
    String status,
    String authorizationCode,
    String rejectionReason,
    LocalDateTime createdAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
            payment.getId(),
            payment.getPurchaseId(),
            payment.getAmount().getAmount(),
            payment.getAmount().getCurrency(),
            payment.getMethod().name(),
            payment.getStatus().name(),
            payment.getAuthorizationCode().map(code -> code.getCode()).orElse(null),
            payment.getRejectionReason().orElse(null),
            payment.getCreatedAt()
        );
    }
}
