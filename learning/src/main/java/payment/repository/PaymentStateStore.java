package payment.repository;

import payment.model.PaymentStatus;
import payment.model.PaymentTransaction;

import java.time.LocalDateTime;
import java.util.UUID;

public interface PaymentStateStore {
    void createPendingTransaction(PaymentTransaction transaction, String historyNote, LocalDateTime changedAt);

    boolean transitionStatus(UUID transactionId,
                             PaymentStatus expectedCurrentStatus,
                             PaymentStatus newStatus,
                             String failureReason,
                             String historyNote,
                             LocalDateTime changedAt);
}

