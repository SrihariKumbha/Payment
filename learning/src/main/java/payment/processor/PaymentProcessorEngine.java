package payment.processor;

import payment.model.PaymentStatus;
import payment.model.PaymentTransaction;
import payment.model.User;
import payment.notification.NotificationMessage;
import payment.notification.NotificationService;
import payment.exception.DatabaseException;
import payment.logging.AppLogger;
import payment.logging.AppLoggerFactory;
import payment.repository.PaymentStateStore;
import payment.repository.TransactionRepository;
import payment.repository.UserRepository;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class PaymentProcessorEngine {
    private static final AppLogger log = AppLoggerFactory.getLogger(PaymentProcessorEngine.class);

    private final BlockingQueue<UUID> processingQueue;
    private final ConcurrentHashMap<String, UUID> inFlightByIdempotency;
    private final ExecutorService paymentWorkers;
    private final AtomicBoolean running = new AtomicBoolean(false);

    private final TransactionRepository transactionRepository;
    private final PaymentStateStore paymentStateStore;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final PaymentGatewayFactory gatewayFactory;
    private final int workerCount;

    public PaymentProcessorEngine(int workerCount,
                                  int queueCapacity,
                                  TransactionRepository transactionRepository,
                                  PaymentStateStore paymentStateStore,
                                  UserRepository userRepository,
                                  NotificationService notificationService,
                                  PaymentGatewayFactory gatewayFactory) {
        this.workerCount = workerCount;
        this.processingQueue = new LinkedBlockingQueue<>(queueCapacity);
        this.inFlightByIdempotency = new ConcurrentHashMap<>();
        this.transactionRepository = transactionRepository;
        this.paymentStateStore = paymentStateStore;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.gatewayFactory = gatewayFactory;
        AtomicInteger threadCounter = new AtomicInteger(1);
        this.paymentWorkers = Executors.newFixedThreadPool(workerCount, runnable -> {
            Thread thread = new Thread(runnable);
            thread.setName("payment-worker-" + threadCounter.getAndIncrement());
            return thread;
        });
    }

    public void start() {
        if (running.compareAndSet(false, true)) {
            for (int i = 0; i < workerCount; i++) {
                paymentWorkers.submit(this::consumePayments);
            }
        }
    }

    public boolean submitTransaction(PaymentTransaction transaction) {
        UUID existingTxn = inFlightByIdempotency.putIfAbsent(transaction.getIdempotencyKey(), transaction.getTransactionId());
        if (existingTxn != null) {
            log.warn("Duplicate in-flight request",
                    "idempotencyKey", transaction.getIdempotencyKey(),
                    "existingTxn", existingTxn,
                    "newTxn", transaction.getTransactionId());
            return false;
        }

        boolean queued = processingQueue.offer(transaction.getTransactionId());
        if (!queued) {
            inFlightByIdempotency.remove(transaction.getIdempotencyKey(), transaction.getTransactionId());
            log.error("Payment queue is full", "transactionId", transaction.getTransactionId());
            return false;
        }
        return true;
    }

    public void stop() {
        running.set(false);
        paymentWorkers.shutdown();
        try {
            if (!paymentWorkers.awaitTermination(5, TimeUnit.SECONDS)) {
                paymentWorkers.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            paymentWorkers.shutdownNow();
        }
    }

    public Queue<UUID> queueView() {
        return processingQueue;
    }

    private void consumePayments() {
        while (running.get() || !processingQueue.isEmpty()) {
            try {
                UUID transactionId = processingQueue.poll(500, TimeUnit.MILLISECONDS);
                if (transactionId == null) {
                    continue;
                }
                processSingleTransaction(transactionId);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception ex) {
                log.error("Unexpected payment worker error", ex);
            }
        }
    }

    private void processSingleTransaction(UUID transactionId) {
        Optional<PaymentTransaction> transactionOptional = transactionRepository.findById(transactionId);
        if (transactionOptional.isEmpty()) {
            log.error("Transaction missing in repository", "transactionId", transactionId);
            return;
        }

        PaymentTransaction transaction = transactionOptional.get();
        try {
            boolean movedToProcessing = updateStatus(
                    transaction,
                    PaymentStatus.PENDING,
                    PaymentStatus.PROCESSING,
                    null,
                    "Payment started"
            );
            if (!movedToProcessing) {
                return;
            }

            GatewayResult gatewayResult;
            try {
                PaymentGateway gateway = gatewayFactory.getGateway(transaction.getPaymentMethod());
                gatewayResult = gateway.process(transaction);
            } catch (RuntimeException runtimeException) {
                markGatewayFailure(transaction, runtimeException);
                return;
            }

            boolean movedToTerminal;
            if (gatewayResult.success()) {
                movedToTerminal = updateStatus(
                        transaction,
                        PaymentStatus.PROCESSING,
                        PaymentStatus.SUCCESS,
                        null,
                        "Payment completed"
                );
            } else {
                movedToTerminal = updateStatus(
                        transaction,
                        PaymentStatus.PROCESSING,
                        PaymentStatus.FAILED,
                        gatewayResult.failureReason(),
                        gatewayResult.failureReason()
                );
            }

            if (!movedToTerminal) {
                return;
            }

            Optional<User> userOptional = userRepository.findById(transaction.getUserId());
            String email = userOptional.map(User::getEmail).orElse("unknown@local");
            notificationService.queueNotification(new NotificationMessage(
                    transaction.getUserId(),
                    transaction.getTransactionId(),
                    transaction.getAmount(),
                    transaction.getCurrency(),
                    transaction.getStatus(),
                    email
            ));
        } finally {
            inFlightByIdempotency.remove(transaction.getIdempotencyKey(), transaction.getTransactionId());
        }
    }

    private void markGatewayFailure(PaymentTransaction transaction, RuntimeException runtimeException) {
        String reason = "Gateway processing failed unexpectedly";
        log.error("Gateway processing crashed transactionId=" + transaction.getTransactionId(), runtimeException);
        try {
            boolean movedToFailed = updateStatus(
                    transaction,
                    PaymentStatus.PROCESSING,
                    PaymentStatus.FAILED,
                    reason,
                    reason
            );
            if (movedToFailed) {
                Optional<User> userOptional = userRepository.findById(transaction.getUserId());
                String email = userOptional.map(User::getEmail).orElse("unknown@local");
                notificationService.queueNotification(new NotificationMessage(
                        transaction.getUserId(),
                        transaction.getTransactionId(),
                        transaction.getAmount(),
                        transaction.getCurrency(),
                        transaction.getStatus(),
                        email
                ));
            }
        } catch (DatabaseException databaseException) {
            log.error("Failed to persist FAILED status after gateway crash"
                    + " transactionId=" + transaction.getTransactionId(), databaseException);
        }
    }

    private boolean updateStatus(PaymentTransaction transaction,
                                 PaymentStatus expectedCurrentStatus,
                                 PaymentStatus newStatus,
                                 String failureReason,
                                 String historyNote) {
        boolean transitioned = paymentStateStore.transitionStatus(
                transaction.getTransactionId(),
                expectedCurrentStatus,
                newStatus,
                failureReason,
                historyNote,
                LocalDateTime.now(ZoneOffset.UTC)
        );
        if (!transitioned) {
            log.warn("Skipped transition",
                    "transactionId", transaction.getTransactionId(),
                    "expected", expectedCurrentStatus,
                    "next", newStatus);
            return false;
        }

        transaction.markStatus(newStatus, failureReason);
        log.info("Transaction status changed",
                "transactionId", transaction.getTransactionId(),
                "status", newStatus,
                "note", historyNote);
        return true;
    }
}



