package payment.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class PaymentStatusHistory {
    private final UUID transactionId;
    private final PaymentStatus status;
    private final String note;
    private final LocalDateTime changedAt;

    public PaymentStatusHistory(UUID transactionId, PaymentStatus status, String note, LocalDateTime changedAt) {
        this.transactionId = transactionId;
        this.status = status;
        this.note = note;
        this.changedAt = changedAt;
    }

    public UUID getTransactionId() {
        return transactionId;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}
