package payment.repository.postgres;

import payment.config.DatabaseConfig;
import payment.exception.DatabaseException;
import payment.model.PaymentMethod;
import payment.model.PaymentStatus;
import payment.model.PaymentTransaction;
import payment.repository.TransactionRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PostgresTransactionRepository implements TransactionRepository {
    private static final String INSERT_TRANSACTION = """
            INSERT INTO transactions(transaction_id, user_id, amount, currency, payment_method, idempotency_key, status,
                                     failure_reason, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_BY_ID = """
            SELECT transaction_id, user_id, amount, currency, payment_method, idempotency_key,
                   status, failure_reason, created_at, updated_at
            FROM transactions
            WHERE transaction_id = ?
            """;

    private static final String SELECT_BY_IDEMPOTENCY = """
            SELECT transaction_id, user_id, amount, currency, payment_method, idempotency_key,
                   status, failure_reason, created_at, updated_at
            FROM transactions
            WHERE idempotency_key = ?
            """;

    private static final String UPDATE_STATUS = """
            UPDATE transactions
            SET status = ?, failure_reason = ?, updated_at = ?
            WHERE transaction_id = ?
            """;

    private static final String SELECT_BY_DATE = """
            SELECT transaction_id, user_id, amount, currency, payment_method, idempotency_key,
                   status, failure_reason, created_at, updated_at
            FROM transactions
            WHERE DATE(created_at) = ?
            ORDER BY created_at ASC
            """;

    private final DatabaseConfig databaseConfig;

    public PostgresTransactionRepository(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public void save(PaymentTransaction transaction) {
        try (var connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_TRANSACTION)) {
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
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save transaction", e);
        } catch (RuntimeException runtimeException) {
            throw new DatabaseException("Unexpected failure while saving transaction", runtimeException);
        }
    }

    @Override
    public Optional<PaymentTransaction> findById(UUID transactionId) {
        try (var connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {
            statement.setObject(1, transactionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(resultSet));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find transaction by id", e);
        } catch (RuntimeException runtimeException) {
            throw new DatabaseException("Unexpected failure while finding transaction by id", runtimeException);
        }
    }

    @Override
    public Optional<PaymentTransaction> findByIdempotencyKey(String idempotencyKey) {
        try (var connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_IDEMPOTENCY)) {
            statement.setString(1, idempotencyKey);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(map(resultSet));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find transaction by idempotency key", e);
        } catch (RuntimeException runtimeException) {
            throw new DatabaseException("Unexpected failure while finding transaction by idempotency key", runtimeException);
        }
    }

    @Override
    public void updateStatus(UUID transactionId, PaymentStatus status, String failureReason) {
        try (var connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_STATUS)) {
            statement.setString(1, status.name());
            statement.setString(2, failureReason);
            statement.setTimestamp(3, Timestamp.valueOf(java.time.LocalDateTime.now()));
            statement.setObject(4, transactionId);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update transaction status", e);
        } catch (RuntimeException runtimeException) {
            throw new DatabaseException("Unexpected failure while updating transaction status", runtimeException);
        }
    }

    @Override
    public List<PaymentTransaction> findByDate(LocalDate date) {
        List<PaymentTransaction> transactions = new ArrayList<>();
        try (var connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_DATE)) {
            statement.setObject(1, date);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    transactions.add(map(resultSet));
                }
            }
            return transactions;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch transactions by date", e);
        } catch (RuntimeException runtimeException) {
            throw new DatabaseException("Unexpected failure while fetching transactions by date", runtimeException);
        }
    }

    private PaymentTransaction map(ResultSet resultSet) throws SQLException {
        return new PaymentTransaction(
                resultSet.getObject("transaction_id", UUID.class),
                resultSet.getObject("user_id", UUID.class),
                resultSet.getBigDecimal("amount"),
                resultSet.getString("currency"),
                PaymentMethod.valueOf(resultSet.getString("payment_method")),
                resultSet.getString("idempotency_key"),
                PaymentStatus.valueOf(resultSet.getString("status")),
                resultSet.getTimestamp("created_at").toLocalDateTime(),
                resultSet.getTimestamp("updated_at").toLocalDateTime(),
                resultSet.getString("failure_reason")
        );
    }
}

