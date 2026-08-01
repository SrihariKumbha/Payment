package payment.repository.postgres;

import payment.config.DatabaseConfig;
import payment.exception.DatabaseException;
import payment.model.PaymentStatus;
import payment.model.PaymentTransaction;
import payment.repository.PaymentStateStore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

public class PostgresPaymentStateStore implements PaymentStateStore {
    private static final String INSERT_TRANSACTION = """
            INSERT INTO transactions(transaction_id, user_id, amount, currency, payment_method, idempotency_key, status,
                                     failure_reason, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String INSERT_STATUS_HISTORY = """
            INSERT INTO payment_status_history(transaction_id, status, note, changed_at)
            VALUES (?, ?, ?, ?)
            """;

    private static final String UPDATE_STATUS_WITH_EXPECTED = """
            UPDATE transactions
            SET status = ?, failure_reason = ?, updated_at = ?
            WHERE transaction_id = ? AND status = ?
            """;

    private static final Set<String> RETRYABLE_SQL_STATES = Set.of(
            "40001", // serialization_failure
            "40P01", // deadlock_detected
            "55P03"  // lock_not_available
    );

    private final DatabaseConfig databaseConfig;

    public PostgresPaymentStateStore(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public void createPendingTransaction(PaymentTransaction transaction, String historyNote, LocalDateTime changedAt) {
        executeWithRetry("create pending transaction", () -> {
            try (Connection connection = databaseConfig.getConnection()) {
                connection.setAutoCommit(false);
                try {
                    insertTransaction(connection, transaction);
                    insertHistory(connection,
                            transaction.getTransactionId(),
                            transaction.getStatus(),
                            historyNote,
                            changedAt);
                    connection.commit();
                } catch (SQLException e) {
                    rollbackQuietly(connection);
                    throw e;
                } finally {
                    connection.setAutoCommit(true);
                }
            }
            return null;
        });
    }

    @Override
    public boolean transitionStatus(UUID transactionId,
                                    PaymentStatus expectedCurrentStatus,
                                    PaymentStatus newStatus,
                                    String failureReason,
                                    String historyNote,
                                    LocalDateTime changedAt) {
        return executeWithRetry("transition status", () -> {
            try (Connection connection = databaseConfig.getConnection()) {
                connection.setAutoCommit(false);
                try {
                    int updatedRows = updateStatus(connection,
                            transactionId,
                            expectedCurrentStatus,
                            newStatus,
                            failureReason,
                            changedAt);
                    if (updatedRows == 0) {
                        connection.rollback();
                        return false;
                    }

                    insertHistory(connection, transactionId, newStatus, historyNote, changedAt);
                    connection.commit();
                    return true;
                } catch (SQLException e) {
                    rollbackQuietly(connection);
                    throw e;
                } finally {
                    connection.setAutoCommit(true);
                }
            }
        });
    }

    private void insertTransaction(Connection connection, PaymentTransaction transaction) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_TRANSACTION)) {
            statement.setObject(1, transaction.getTransactionId());
            statement.setObject(2, transaction.getUserId());
            statement.setBigDecimal(3, transaction.getAmount());
            statement.setString(4, transaction.getCurrency());
            statement.setString(5, transaction.getPaymentMethod().name());
            statement.setString(6, transaction.getIdempotencyKey());
            statement.setString(7, transaction.getStatus().name());
            statement.setString(8, transaction.getFailureReason());
            statement.setTimestamp(9, Timestamp.valueOf(transaction.getCreatedAt()));
            statement.setTimestamp(10, Timestamp.valueOf(transaction.getUpdatedAt()));
            statement.executeUpdate();
        }
    }

    private int updateStatus(Connection connection,
                             UUID transactionId,
                             PaymentStatus expectedCurrentStatus,
                             PaymentStatus newStatus,
                             String failureReason,
                             LocalDateTime changedAt) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_STATUS_WITH_EXPECTED)) {
            statement.setString(1, newStatus.name());
            statement.setString(2, failureReason);
            statement.setTimestamp(3, Timestamp.valueOf(changedAt));
            statement.setObject(4, transactionId);
            statement.setString(5, expectedCurrentStatus.name());
            return statement.executeUpdate();
        }
    }

    private void insertHistory(Connection connection,
                               UUID transactionId,
                               PaymentStatus status,
                               String historyNote,
                               LocalDateTime changedAt) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_STATUS_HISTORY)) {
            statement.setObject(1, transactionId);
            statement.setString(2, status.name());
            statement.setString(3, historyNote);
            statement.setTimestamp(4, Timestamp.valueOf(changedAt));
            statement.executeUpdate();
        }
    }

    private <T> T executeWithRetry(String operationName, SqlOperation<T> operation) {
        int maxAttempts = Math.max(databaseConfig.sqlRetryMaxAttempts(), 1);
        long baseDelayMillis = Math.max(databaseConfig.sqlRetryBaseDelayMillis(), 1L);

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                return operation.execute();
            } catch (SQLException e) {
                if (isRetryable(e) && attempt < maxAttempts) {
                    sleepWithBackoff(baseDelayMillis, attempt);
                    continue;
                }
                throw new DatabaseException("Failed to " + operationName, e);
            } catch (DatabaseException databaseException) {
                throw databaseException;
            } catch (RuntimeException runtimeException) {
                throw new DatabaseException("Unexpected failure while attempting to " + operationName, runtimeException);
            }
        }

        throw new DatabaseException("Failed to " + operationName + " after retry attempts");
    }

    private boolean isRetryable(SQLException exception) {
        return RETRYABLE_SQL_STATES.contains(exception.getSQLState());
    }

    private void sleepWithBackoff(long baseDelayMillis, int attempt) {
        try {
            long delayMillis = baseDelayMillis * attempt;
            Thread.sleep(delayMillis);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new DatabaseException("Retry interrupted", interruptedException);
        }
    }

    private void rollbackQuietly(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // ignore rollback failure and keep original exception
        }
    }

    @FunctionalInterface
    private interface SqlOperation<T> {
        T execute() throws SQLException;
    }
}

