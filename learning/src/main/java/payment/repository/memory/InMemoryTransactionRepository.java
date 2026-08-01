package payment.repository.memory;

import payment.exception.DatabaseException;
import payment.model.PaymentStatus;
import payment.model.PaymentTransaction;
import payment.repository.TransactionRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTransactionRepository implements TransactionRepository {
    private final ConcurrentHashMap<UUID, PaymentTransaction> transactionsById = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, UUID> idempotencyToTransaction = new ConcurrentHashMap<>();

    @Override
    public void save(PaymentTransaction transaction) {
        UUID existingTransactionId = idempotencyToTransaction.putIfAbsent(
                transaction.getIdempotencyKey(),
                transaction.getTransactionId()
        );
        if (existingTransactionId != null) {
            throw new DatabaseException("Duplicate idempotency key: " + transaction.getIdempotencyKey());
        }
        transactionsById.putIfAbsent(transaction.getTransactionId(), transaction);
    }

    @Override
    public Optional<PaymentTransaction> findById(UUID transactionId) {
        return Optional.ofNullable(transactionsById.get(transactionId));
    }

    @Override
    public Optional<PaymentTransaction> findByIdempotencyKey(String idempotencyKey) {
        UUID transactionId = idempotencyToTransaction.get(idempotencyKey);
        return transactionId == null ? Optional.empty() : Optional.ofNullable(transactionsById.get(transactionId));
    }

    @Override
    public void updateStatus(UUID transactionId, PaymentStatus status, String failureReason) {
        PaymentTransaction transaction = transactionsById.get(transactionId);
        if (transaction != null) {
            transaction.markStatus(status, failureReason);
        }
    }

    @Override
    public List<PaymentTransaction> findByDate(LocalDate date) {
        List<PaymentTransaction> transactions = new ArrayList<>();
        for (PaymentTransaction transaction : transactionsById.values()) {
            if (transaction.getCreatedAt().toLocalDate().equals(date)) {
                transactions.add(transaction);
            }
        }
        return transactions;
    }
}

