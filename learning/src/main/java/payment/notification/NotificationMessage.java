package payment.notification;

import payment.model.PaymentStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record NotificationMessage(UUID userId,
                                  UUID transactionId,
                                  BigDecimal amount,
                                  String currency,
                                  PaymentStatus status,
                                  String targetEmail) {
}

