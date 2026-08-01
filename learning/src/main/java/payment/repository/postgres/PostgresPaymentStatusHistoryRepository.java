package payment.repository.postgres;

import payment.config.DatabaseConfig;
import payment.exception.DatabaseException;
import payment.model.PaymentStatus;
import payment.model.PaymentStatusHistory;
import payment.repository.PaymentStatusHistoryRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class PostgresPaymentStatusHistoryRepository implements PaymentStatusHistoryRepository {
    private static final String INSERT_HISTORY = """
            INSERT INTO payment_status_history(transaction_id, status, note, changed_at)
            VALUES (?, ?, ?, ?)
            """;

    private static final String SELECT_BY_TRANSACTION_ID = """
            SELECT transaction_id, status, note, changed_at
            FROM payment_status_history
            WHERE transaction_id = ?
            ORDER BY changed_at ASC
            """;

    private final DatabaseConfig databaseConfig;

    public PostgresPaymentStatusHistoryRepository(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public void save(PaymentStatusHistory paymentStatusHistory) {
        try (var connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_HISTORY)) {
            statement.setObject(1, paymentStatusHistory.getTransactionId());
            statement.setString(2, paymentStatusHistory.getStatus().name());
            statement.setString(3, paymentStatusHistory.getNote());
            statement.setTimestamp(4, Timestamp.valueOf(paymentStatusHistory.getChangedAt()));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save payment status history", e);
        } catch (RuntimeException runtimeException) {
            throw new DatabaseException("Unexpected failure while saving payment status history", runtimeException);
        }
    }

    @Override
    public List<PaymentStatusHistory> findByTransactionId(UUID transactionId) {
        List<PaymentStatusHistory> history = new ArrayList<>();
        try (var connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_TRANSACTION_ID)) {
            statement.setObject(1, transactionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    history.add(new PaymentStatusHistory(
                            resultSet.getObject("transaction_id", UUID.class),
                            PaymentStatus.valueOf(resultSet.getString("status")),
                            resultSet.getString("note"),
                            resultSet.getTimestamp("changed_at").toLocalDateTime()
                    ));
                }
            }
            return history;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch payment status history", e);
        } catch (RuntimeException runtimeException) {
            throw new DatabaseException("Unexpected failure while fetching payment status history", runtimeException);
        }
    }
}

