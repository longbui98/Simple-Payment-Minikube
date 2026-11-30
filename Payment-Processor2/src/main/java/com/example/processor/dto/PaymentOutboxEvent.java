package com.example.processor.dto;

import java.math.BigDecimal;

public record PaymentOutboxEvent(String paymentId, String fromUsrId, String toUsrId,
        BigDecimal amount, String currency, String traceId) {}
