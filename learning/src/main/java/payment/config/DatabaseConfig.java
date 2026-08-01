package payment.config;

import payment.exception.DatabaseException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {
    private final DbProperties dbProperties;

    public DatabaseConfig(DbProperties dbProperties) {
        this.dbProperties = dbProperties;
    }

    public Connection getConnection() {
        try {
            return DriverManager.getConnection(dbProperties.url(), dbProperties.username(), dbProperties.password());
        } catch (SQLException e) {
            throw new DatabaseException("Unable to get database connection", e);
        }
    }

    public int sqlRetryMaxAttempts() {
        return dbProperties.sqlRetryMaxAttempts();
    }

    public long sqlRetryBaseDelayMillis() {
        return dbProperties.sqlRetryBaseDelayMillis();
    }
}

