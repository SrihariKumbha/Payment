package payment.service;

import payment.dto.PaymentRequest;
import payment.exception.ValidationException;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class PaymentValidationService {
    private final Map<String, AmountLimit> currencyLimits = new HashMap<>();

    public PaymentValidationService() {
        currencyLimits.put("INR", new AmountLimit(new BigDecimal("1.00"), new BigDecimal("500000.00")));
        currencyLimits.put("USD", new AmountLimit(new BigDecimal("0.50"), new BigDecimal("20000.00")));
        currencyLimits.put("EUR", new AmountLimit(new BigDecimal("0.50"), new BigDecimal("18000.00")));
    }

    public void validateRequest(PaymentRequest request) {
        if (request == null) {
            throw new ValidationException("Payment request must not be null");
        }
        if (request.userId() == null) {
            throw new ValidationException("userId is required");
        }
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("amount must be greater than zero");
        }
        if (request.currency() == null || request.currency().isBlank()) {
            throw new ValidationException("currency is required");
        }
        if (request.paymentMethod() == null) {
            throw new ValidationException("paymentMethod is required");
        }
        if (request.idempotencyKey() == null || request.idempotencyKey().isBlank()) {
            throw new ValidationException("idempotencyKey is required");
        }

        String normalizedCurrency = request.currency().toUpperCase(Locale.ROOT);
        AmountLimit amountLimit = currencyLimits.get(normalizedCurrency);
        if (amountLimit == null) {
            throw new ValidationException("Unsupported currency: " + normalizedCurrency);
        }

        if (request.amount().compareTo(amountLimit.min()) < 0 || request.amount().compareTo(amountLimit.max()) > 0) {
            throw new ValidationException("amount out of allowed range for currency " + normalizedCurrency);
        }
    }

    private record AmountLimit(BigDecimal min, BigDecimal max) {
    }
}

