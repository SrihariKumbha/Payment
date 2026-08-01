package payment.repository.memory;

import payment.model.PaymentStatus;
import payment.model.PaymentStatusHistory;
import payment.model.PaymentTransaction;
import payment.repository.PaymentStateStore;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryPaymentStateStore implements PaymentStateStore {
    private final InMemoryTransactionRepository transactionRepository;
    private final InMemoryPaymentStatusHistoryRepository historyRepository;
    private final ConcurrentHashMap<UUID, Object> locks = new ConcurrentHashMap<>();

    public InMemoryPaymentStateStore(InMemoryTransactionRepository transactionRepository,
                                     InMemoryPaymentStatusHistoryRepository historyRepository) {
        this.transactionRepository = transactionRepository;
        this.historyRepository = historyRepository;
    }

    @Override
    public void createPendingTransaction(PaymentTransaction transaction, String historyNote, LocalDateTime changedAt) {
        Object lock = locks.computeIfAbsent(transaction.getTransactionId(), ignored -> new Object());
        synchronized (lock) {
            transactionRepository.save(transaction);
            historyRepository.save(new PaymentStatusHistory(
                    transaction.getTransactionId(),
                    transaction.getStatus(),
                    historyNote,
                    changedAt
            ));
        }
    }

    @Override
    public boolean transitionStatus(UUID transactionId,
                                    PaymentStatus expectedCurrentStatus,
                                    PaymentStatus newStatus,
                                    String failureReason,
                                    String historyNote,
                                    LocalDateTime changedAt) {
        Object lock = locks.computeIfAbsent(transactionId, ignored -> new Object());
        synchronized (lock) {
            PaymentTransaction transaction = transactionRepository.findById(transactionId).orElse(null);
            if (transaction == null || transaction.getStatus() != expectedCurrentStatus) {
                return false;
            }

            transactionRepository.updateStatus(transactionId, newStatus, failureReason);
            historyRepository.save(new PaymentStatusHistory(
                    transactionId,
                    newStatus,
                    historyNote,
                    changedAt
            ));
            return true;
        }
    }
}

