package payment;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import payment.dto.PaymentRequest;
import payment.dto.PaymentResponse;
import payment.model.PaymentMethod;
import payment.model.PaymentStatus;
import payment.model.PaymentTransaction;
import payment.model.User;
import payment.notification.NotificationService;
import payment.processor.PaymentGatewayFactory;
import payment.processor.PaymentProcessorEngine;
import payment.repository.PaymentStatusHistoryRepository;
import payment.repository.PaymentStateStore;
import payment.repository.TransactionRepository;
import payment.repository.UserRepository;
import payment.repository.memory.InMemoryPaymentStateStore;
import payment.repository.memory.InMemoryPaymentStatusHistoryRepository;
import payment.repository.memory.InMemoryTransactionRepository;
import payment.repository.memory.InMemoryUserRepository;
import payment.service.PaymentService;
import payment.service.PaymentValidationService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

class PaymentWorkflowTest {
    private UserRepository userRepository;
    private TransactionRepository transactionRepository;
    private PaymentStatusHistoryRepository historyRepository;
    private PaymentStateStore paymentStateStore;
    private NotificationService notificationService;
    private PaymentProcessorEngine processorEngine;
    private PaymentService paymentService;

    @BeforeEach
    void setup() {
        InMemoryUserRepository inMemoryUserRepository = new InMemoryUserRepository();
        InMemoryTransactionRepository inMemoryTransactionRepository = new InMemoryTransactionRepository();
        InMemoryPaymentStatusHistoryRepository inMemoryHistoryRepository = new InMemoryPaymentStatusHistoryRepository();
        userRepository = inMemoryUserRepository;
        transactionRepository = inMemoryTransactionRepository;
        historyRepository = inMemoryHistoryRepository;
        paymentStateStore = new InMemoryPaymentStateStore(inMemoryTransactionRepository, inMemoryHistoryRepository);
        notificationService = new NotificationService(200);

        processorEngine = new PaymentProcessorEngine(
                2,
                500,
                transactionRepository,
                paymentStateStore,
                userRepository,
                notificationService,
                new PaymentGatewayFactory()
        );

        paymentService = new PaymentService(
                userRepository,
                transactionRepository,
                paymentStateStore,
                new PaymentValidationService(),
                processorEngine
        );

        userRepository.save(new User(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                "Test User",
                "test.user@payment.local",
                true,
                LocalDateTime.now()
        ));

        notificationService.start();
        processorEngine.start();
    }

    @AfterEach
    void tearDown() {
        processorEngine.stop();
        notificationService.stop();
    }

    @Test
    void paymentMovesToTerminalState() throws Exception {
        PaymentRequest request = new PaymentRequest(
                UUID.fromString("22222222-2222-2222-2222-222222222222"),
                new BigDecimal("1234.00"),
                "INR",
                PaymentMethod.CARD,
                "idem-test-001"
        );

        PaymentResponse response = paymentService.initiatePayment(request);
        Assertions.assertEquals(PaymentStatus.PENDING, response.status());

        PaymentTransaction transaction = waitForTerminalState(response.transactionId(), 6_000);
        Assertions.assertTrue(
                transaction.getStatus() == PaymentStatus.SUCCESS || transaction.getStatus() == PaymentStatus.FAILED,
                "Transaction should be terminal"
        );
    }

    private PaymentTransaction waitForTerminalState(UUID transactionId, long timeoutMillis) throws InterruptedException {
        long startedAt = System.currentTimeMillis();
        while (System.currentTimeMillis() - startedAt < timeoutMillis) {
            Optional<PaymentTransaction> transactionOptional = transactionRepository.findById(transactionId);
            if (transactionOptional.isPresent()) {
                PaymentTransaction transaction = transactionOptional.get();
                if (transaction.getStatus() == PaymentStatus.SUCCESS || transaction.getStatus() == PaymentStatus.FAILED) {
                    return transaction;
                }
            }
            Thread.sleep(120);
        }
        throw new IllegalStateException("Timed out waiting for transaction terminal state");
    }
}

