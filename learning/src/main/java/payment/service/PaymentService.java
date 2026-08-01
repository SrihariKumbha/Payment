package payment.service;

import payment.dto.PaymentRequest;
import payment.dto.PaymentResponse;
import payment.exception.DatabaseException;
import payment.exception.ProcessingException;
import payment.exception.ValidationException;
import payment.logging.AppLogger;
import payment.logging.AppLoggerFactory;
import payment.model.PaymentStatus;
import payment.model.PaymentTransaction;
import payment.model.User;
import payment.processor.PaymentProcessorEngine;
import payment.repository.PaymentStateStore;
import payment.repository.TransactionRepository;
import payment.repository.UserRepository;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public class PaymentService {
    private static final AppLogger log = AppLoggerFactory.getLogger(PaymentService.class);

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final PaymentStateStore paymentStateStore;
    private final PaymentValidationService validationService;
    private final PaymentProcessorEngine processorEngine;

    public PaymentService(UserRepository userRepository,
                          TransactionRepository transactionRepository,
                          PaymentStateStore paymentStateStore,
                          PaymentValidationService validationService,
                          PaymentProcessorEngine processorEngine) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.paymentStateStore = paymentStateStore;
        this.validationService = validationService;
        this.processorEngine = processorEngine;
    }

    public PaymentResponse initiatePayment(PaymentRequest request) {
        try {
            validatePayment(request);

            Optional<PaymentTransaction> existing = transactionRepository.findByIdempotencyKey(request.idempotencyKey());
            if (existing.isPresent()) {
                PaymentTransaction existingTransaction = existing.get();
                log.info("Idempotent payment call ignored",
                        "idempotencyKey", request.idempotencyKey(),
                        "transactionId", existingTransaction.getTransactionId());
                return new PaymentResponse(existingTransaction.getTransactionId(),
                        existingTransaction.getStatus(),
                        "Existing transaction returned for idempotency key");
            }

            User user = userRepository.findById(request.userId())
                    .orElseThrow(() -> new ValidationException("User not found for userId=" + request.userId()));

            if (!user.isActive()) {
                throw new ValidationException("User is inactive and cannot initiate payments");
            }

            LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
            PaymentTransaction transaction = new PaymentTransaction(
                    UUID.randomUUID(),
                    request.userId(),
                    request.amount(),
                    request.currency().toUpperCase(Locale.ROOT),
                    request.paymentMethod(),
                    request.idempotencyKey(),
                    PaymentStatus.PENDING,
                    now,
                    now,
                    null
            );

            try {
                paymentStateStore.createPendingTransaction(transaction, "Payment accepted", now);
            } catch (DatabaseException databaseException) {
                Optional<PaymentTransaction> existingTransaction = transactionRepository.findByIdempotencyKey(request.idempotencyKey());
                if (existingTransaction.isPresent()) {
                    PaymentTransaction duplicate = existingTransaction.get();
                    return new PaymentResponse(duplicate.getTransactionId(),
                            duplicate.getStatus(),
                            "Existing transaction returned for idempotency key");
                }
                throw databaseException;
            }

            boolean queued = processorEngine.submitTransaction(transaction);
            if (!queued) {
                paymentStateStore.transitionStatus(
                        transaction.getTransactionId(),
                        PaymentStatus.PENDING,
                        PaymentStatus.FAILED,
                        "System is busy, retry later",
                        "System queue full",
                        LocalDateTime.now(ZoneOffset.UTC)
                );
                throw new ProcessingException("Payment accepted but processing queue is full");
            }

            return new PaymentResponse(transaction.getTransactionId(), PaymentStatus.PENDING,
                    "Payment accepted for asynchronous processing");
        } catch (ValidationException | DatabaseException | ProcessingException knownException) {
            throw knownException;
        } catch (RuntimeException runtimeException) {
            log.error("Unexpected error during initiatePayment"
                            + " idempotencyKey=" + (request == null ? "null" : request.idempotencyKey()),
                    runtimeException);
            throw new ProcessingException("Unexpected error while initiating payment", runtimeException);
        }
    }

    public void validatePayment(PaymentRequest request) {
        try {
            validationService.validateRequest(request);
        } catch (ValidationException validationException) {
            throw validationException;
        } catch (RuntimeException runtimeException) {
            throw new ValidationException("Invalid payment request structure", runtimeException);
        }
    }
}



