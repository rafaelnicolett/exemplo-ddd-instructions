package com.mba.ddd.payment.application.dto;

import java.math.BigDecimal;

public record ProcessPaymentRequest(
    String purchaseId,
    BigDecimal amount,
    String method,
    String customerName,
    String customerCpf
) {}
