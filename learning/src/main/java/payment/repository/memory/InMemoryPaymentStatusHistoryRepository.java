package payment.repository.memory;

import payment.model.PaymentStatusHistory;
import payment.repository.PaymentStatusHistoryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class InMemoryPaymentStatusHistoryRepository implements PaymentStatusHistoryRepository {
    private final ConcurrentHashMap<UUID, List<PaymentStatusHistory>> historyStore = new ConcurrentHashMap<>();

    @Override
    public void save(PaymentStatusHistory paymentStatusHistory) {
        historyStore.computeIfAbsent(paymentStatusHistory.getTransactionId(), key -> new CopyOnWriteArrayList<>())
                .add(paymentStatusHistory);
    }

    @Override
    public List<PaymentStatusHistory> findByTransactionId(UUID transactionId) {
        return new ArrayList<>(historyStore.getOrDefault(transactionId, List.of()));
    }
}


