package payment.config;

import payment.exception.DatabaseException;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class SchemaInitializer {
    private static final String CREATE_USERS_TABLE = """
            CREATE TABLE IF NOT EXISTS users (
                user_id UUID PRIMARY KEY,
                full_name VARCHAR(120) NOT NULL,
                email VARCHAR(180) NOT NULL UNIQUE,
                active BOOLEAN NOT NULL,
                created_at TIMESTAMP NOT NULL
            )
            """;

    private static final String CREATE_TRANSACTIONS_TABLE = """
            CREATE TABLE IF NOT EXISTS transactions (
                transaction_id UUID PRIMARY KEY,
                user_id UUID NOT NULL,
                amount NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
                currency VARCHAR(3) NOT NULL,
                payment_method VARCHAR(30) NOT NULL,
                idempotency_key VARCHAR(120) NOT NULL UNIQUE,
                status VARCHAR(30) NOT NULL,
                failure_reason VARCHAR(300),
                created_at TIMESTAMP NOT NULL,
                updated_at TIMESTAMP NOT NULL,
                CONSTRAINT fk_transactions_user FOREIGN KEY (user_id) REFERENCES users(user_id)
            )
            """;

    private static final String CREATE_STATUS_HISTORY_TABLE = """
            CREATE TABLE IF NOT EXISTS payment_status_history (
                history_id BIGSERIAL PRIMARY KEY,
                transaction_id UUID NOT NULL,
                status VARCHAR(30) NOT NULL,
                note VARCHAR(300),
                changed_at TIMESTAMP NOT NULL,
                CONSTRAINT fk_history_transaction FOREIGN KEY (transaction_id) REFERENCES transactions(transaction_id)
            )
            """;

    private static final String CREATE_INDEXES = """
            CREATE INDEX IF NOT EXISTS idx_transactions_user_created_at
            ON transactions (user_id, created_at DESC);

            CREATE INDEX IF NOT EXISTS idx_transactions_status
            ON transactions (status);

            CREATE INDEX IF NOT EXISTS idx_status_history_transaction_changed_at
            ON payment_status_history (transaction_id, changed_at DESC);
            """;

    private final DatabaseConfig databaseConfig;

    public SchemaInitializer(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    public void initialize() {
        try (Connection connection = databaseConfig.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(CREATE_USERS_TABLE);
            statement.execute(CREATE_TRANSACTIONS_TABLE);
            statement.execute(CREATE_STATUS_HISTORY_TABLE);
            statement.execute(CREATE_INDEXES);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to initialize schema", e);
        } catch (RuntimeException runtimeException) {
            throw new DatabaseException("Unexpected schema initialization failure", runtimeException);
        }
    }
}

