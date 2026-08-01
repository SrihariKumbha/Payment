package payment;

import payment.config.DatabaseConfig;
import payment.config.DbProperties;
import payment.config.SchemaInitializer;
import payment.dto.PaymentRequest;
import payment.dto.PaymentResponse;
import payment.logging.AppLogger;
import payment.logging.AppLoggerFactory;
import payment.model.PaymentMethod;
import payment.model.User;
import payment.notification.NotificationService;
import payment.processor.PaymentGatewayFactory;
import payment.processor.PaymentProcessorEngine;
import payment.reporting.ReportService;
import payment.repository.PaymentStateStore;
import payment.repository.TransactionRepository;
import payment.repository.UserRepository;
import payment.repository.memory.InMemoryPaymentStateStore;
import payment.repository.memory.InMemoryPaymentStatusHistoryRepository;
import payment.repository.memory.InMemoryTransactionRepository;
import payment.repository.memory.InMemoryUserRepository;
import payment.repository.postgres.PostgresPaymentStateStore;
import payment.repository.postgres.PostgresTransactionRepository;
import payment.repository.postgres.PostgresUserRepository;
import payment.service.PaymentService;
import payment.service.PaymentValidationService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class PaymentApplication {
    private static final AppLogger log = AppLoggerFactory.getLogger(PaymentApplication.class);

    public static void main(String[] args) {
        NotificationService notificationService = null;
        PaymentProcessorEngine processorEngine = null;
        ReportService reportService = null;
        ExecutorService requestThreads = null;

        try {
            String mode = resolveMode(args);

            UserRepository userRepository;
            TransactionRepository transactionRepository;
            PaymentStateStore paymentStateStore;

            if ("postgres".equalsIgnoreCase(mode)) {
                DatabaseConfig databaseConfig = new DatabaseConfig(DbProperties.fromEnvironment());
                new SchemaInitializer(databaseConfig).initialize();
                userRepository = new PostgresUserRepository(databaseConfig);
                transactionRepository = new PostgresTransactionRepository(databaseConfig);
                paymentStateStore = new PostgresPaymentStateStore(databaseConfig);
                log.info("Running payment app", "mode", "postgres");
            } else {
                InMemoryUserRepository inMemoryUserRepository = new InMemoryUserRepository();
                InMemoryTransactionRepository inMemoryTransactionRepository = new InMemoryTransactionRepository();
                InMemoryPaymentStatusHistoryRepository inMemoryHistoryRepository = new InMemoryPaymentStatusHistoryRepository();
                userRepository = inMemoryUserRepository;
                transactionRepository = inMemoryTransactionRepository;
                paymentStateStore = new InMemoryPaymentStateStore(inMemoryTransactionRepository, inMemoryHistoryRepository);
                log.info("Running payment app", "mode", "memory");
            }

            notificationService = new NotificationService(1_000);
            processorEngine = new PaymentProcessorEngine(
                    3,
                    5_000,
                    transactionRepository,
                    paymentStateStore,
                    userRepository,
                    notificationService,
                    new PaymentGatewayFactory()
            );
            reportService = new ReportService(transactionRepository);

            PaymentService paymentService = new PaymentService(
                    userRepository,
                    transactionRepository,
                    paymentStateStore,
                    new PaymentValidationService(),
                    processorEngine
            );

            User sampleUser = new User(
                    UUID.fromString("11111111-1111-1111-1111-111111111111"),
                    "Demo User",
                    "demo.user@payment.local",
                    true,
                    LocalDateTime.now(ZoneOffset.UTC)
            );
            userRepository.save(sampleUser);

            notificationService.start();
            processorEngine.start();
            reportService.start(2, 8);

            List<PaymentRequest> requests = new ArrayList<>();
            requests.add(new PaymentRequest(sampleUser.getUserId(), new BigDecimal("1250.50"), "INR", PaymentMethod.UPI,
                    "idem-001"));
            requests.add(new PaymentRequest(sampleUser.getUserId(), new BigDecimal("240.00"), "USD", PaymentMethod.CARD,
                    "idem-002"));
            requests.add(new PaymentRequest(sampleUser.getUserId(), new BigDecimal("4200.00"), "INR", PaymentMethod.BANK_TRANSFER,
                    "idem-003"));
            requests.add(new PaymentRequest(sampleUser.getUserId(), new BigDecimal("240.00"), "USD", PaymentMethod.CARD,
                    "idem-002"));

            requestThreads = Executors.newFixedThreadPool(4);
            for (PaymentRequest request : requests) {
                requestThreads.submit(() -> submitRequest(paymentService, request));
            }

            requestThreads.shutdown();
            awaitTerminationQuietly(requestThreads, 5, TimeUnit.SECONDS, "request worker pool");
            sleepQuietly(10_000L, "main processing wait");
        } catch (Exception exception) {
            log.error("Payment application failed", exception);
        } finally {
            if (requestThreads != null && !requestThreads.isTerminated()) {
                requestThreads.shutdownNow();
            }
            stopQuietly(reportService, "report service");
            stopQuietly(processorEngine, "payment processor");
            stopQuietly(notificationService, "notification service");
            log.info("Payment application shutdown complete");
        }
    }

    private static void submitRequest(PaymentService paymentService, PaymentRequest request) {
        try {
            PaymentResponse response = paymentService.initiatePayment(request);
            log.info("Payment response",
                    "transactionId", response.transactionId(),
                    "status", response.status(),
                    "message", response.message());
        } catch (Exception ex) {
            log.error("Payment request failed for idempotencyKey=" + request.idempotencyKey(), ex);
        }
    }

    private static String resolveMode(String[] args) {
        for (String arg : args) {
            if (arg.startsWith("--mode=")) {
                return arg.substring("--mode=".length());
            }
        }
        return "memory";
    }

    private static void awaitTerminationQuietly(ExecutorService executorService,
                                                long timeout,
                                                TimeUnit timeUnit,
                                                String componentName) {
        try {
            if (!executorService.awaitTermination(timeout, timeUnit)) {
                log.warn("Timeout waiting for component, forcing shutdown", "component", componentName);
                executorService.shutdownNow();
            }
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            log.error("Interrupted while waiting for component=" + componentName, interruptedException);
            executorService.shutdownNow();
        }
    }

    private static void sleepQuietly(long sleepMillis, String operation) {
        try {
            Thread.sleep(sleepMillis);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            log.error("Interrupted during " + operation, interruptedException);
        }
    }

    private static void stopQuietly(ReportService reportService, String componentName) {
        if (reportService == null) {
            return;
        }
        try {
            reportService.stop();
        } catch (RuntimeException runtimeException) {
            log.error("Failed to stop " + componentName, runtimeException);
        }
    }

    private static void stopQuietly(PaymentProcessorEngine paymentProcessorEngine, String componentName) {
        if (paymentProcessorEngine == null) {
            return;
        }
        try {
            paymentProcessorEngine.stop();
        } catch (RuntimeException runtimeException) {
            log.error("Failed to stop " + componentName, runtimeException);
        }
    }

    private static void stopQuietly(NotificationService notificationService, String componentName) {
        if (notificationService == null) {
            return;
        }
        try {
            notificationService.stop();
        } catch (RuntimeException runtimeException) {
            log.error("Failed to stop " + componentName, runtimeException);
        }
    }
}



