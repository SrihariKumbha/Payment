package payment.repository;

import payment.model.PaymentStatusHistory;

import java.util.List;
import java.util.UUID;

public interface PaymentStatusHistoryRepository {
    void save(PaymentStatusHistory paymentStatusHistory);

    List<PaymentStatusHistory> findByTransactionId(UUID transactionId);
}

