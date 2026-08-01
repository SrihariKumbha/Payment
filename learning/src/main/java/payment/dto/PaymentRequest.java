package payment.dto;

import payment.model.PaymentMethod;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentRequest(UUID userId,
                             BigDecimal amount,
                             String currency,
                             PaymentMethod paymentMethod,
                             String idempotencyKey) {
}

