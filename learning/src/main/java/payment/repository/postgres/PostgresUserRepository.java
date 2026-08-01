package payment.repository.postgres;

import payment.config.DatabaseConfig;
import payment.exception.DatabaseException;
import payment.model.User;
import payment.repository.UserRepository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import java.util.UUID;

public class PostgresUserRepository implements UserRepository {
    private static final String INSERT_USER = """
            INSERT INTO users(user_id, full_name, email, active, created_at)
            VALUES (?, ?, ?, ?, ?)
            ON CONFLICT (user_id) DO NOTHING
            """;

    private static final String SELECT_BY_ID = """
            SELECT user_id, full_name, email, active, created_at
            FROM users
            WHERE user_id = ?
            """;

    private final DatabaseConfig databaseConfig;

    public PostgresUserRepository(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public void save(User user) {
        try (var connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_USER)) {
            statement.setObject(1, user.getUserId());
            statement.setString(2, user.getFullName());
            statement.setString(3, user.getEmail());
            statement.setBoolean(4, user.isActive());
            statement.setTimestamp(5, Timestamp.valueOf(user.getCreatedAt()));
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Failed to save user", e);
        } catch (RuntimeException runtimeException) {
            throw new DatabaseException("Unexpected failure while saving user", runtimeException);
        }
    }

    @Override
    public Optional<User> findById(UUID userId) {
        try (var connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID)) {
            statement.setObject(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                return Optional.of(new User(
                        resultSet.getObject("user_id", UUID.class),
                        resultSet.getString("full_name"),
                        resultSet.getString("email"),
                        resultSet.getBoolean("active"),
                        resultSet.getTimestamp("created_at").toLocalDateTime()
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to find user", e);
        } catch (RuntimeException runtimeException) {
            throw new DatabaseException("Unexpected failure while finding user", runtimeException);
        }
    }
}

