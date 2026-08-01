package payment.repository;

import payment.model.PaymentStatus;
import payment.model.PaymentTransaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository {
    void save(PaymentTransaction transaction);

    Optional<PaymentTransaction> findById(UUID transactionId);

    Optional<PaymentTransaction> findByIdempotencyKey(String idempotencyKey);

    void updateStatus(UUID transactionId, PaymentStatus status, String failureReason);

    List<PaymentTransaction> findByDate(LocalDate date);
}

