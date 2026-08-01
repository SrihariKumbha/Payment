package payment.dto;

import payment.model.PaymentStatus;

import java.util.UUID;

public record PaymentResponse(UUID transactionId, PaymentStatus status, String message) {
}

