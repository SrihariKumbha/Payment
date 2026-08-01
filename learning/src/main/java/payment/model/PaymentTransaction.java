package payment.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class PaymentTransaction {
    private final UUID transactionId;
    private final UUID userId;
    private final BigDecimal amount;
    private final String currency;
    private final PaymentMethod paymentMethod;
    private final String idempotencyKey;
    private final LocalDateTime createdAt;
    private volatile LocalDateTime updatedAt;
    private volatile PaymentStatus status;
    private volatile String failureReason;

    public PaymentTransaction(UUID transactionId,
                              UUID userId,
                              BigDecimal amount,
                              String currency,
                              PaymentMethod paymentMethod,
                              String idempotencyKey,
                              PaymentStatus status,
                              LocalDateTime createdAt,
                              LocalDateTime updatedAt,
                              String failureReason) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.amount = amount;
        this.currency = currency;
        this.paymentMethod = paymentMethod;
        this.idempotencyKey = idempotencyKey;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.failureReason = failureReason;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public UUID getUserId() {
        return userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public synchronized void markStatus(PaymentStatus status, String failureReason) {
        this.status = status;
        this.failureReason = failureReason;
        this.updatedAt = LocalDateTime.now();
    }
}

