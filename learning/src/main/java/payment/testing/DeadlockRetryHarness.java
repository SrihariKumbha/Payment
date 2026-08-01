package payment.testing;

import payment.config.DatabaseConfig;
import payment.config.DbProperties;
import payment.exception.DatabaseException;
import payment.logging.AppLogger;
import payment.logging.AppLoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public final class DeadlockRetryHarness {
    private static final AppLogger log = AppLoggerFactory.getLogger(DeadlockRetryHarness.class);

    private static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS deadlock_lab (
                account_id INT PRIMARY KEY,
                balance INT NOT NULL,
                updated_at TIMESTAMP NOT NULL DEFAULT NOW()
            )
            """;

    private static final String UPSERT_SEED = """
            INSERT INTO deadlock_lab(account_id, balance)
            VALUES (?, ?)
            ON CONFLICT (account_id) DO UPDATE SET balance = EXCLUDED.balance
            """;

    private static final String LOCK_ROW = """
            SELECT account_id FROM deadlock_lab
            WHERE account_id = ?
            FOR UPDATE
            """;

    private static final String INCREMENT_BALANCE = """
            UPDATE deadlock_lab
            SET balance = balance + 1, updated_at = NOW()
            WHERE account_id = ?
            """;

    private static final String READ_BALANCE = """
            SELECT balance FROM deadlock_lab
            WHERE account_id = ?
            """;

    private static final Set<String> RETRYABLE_SQL_STATES = Set.of(
            "40001", // serialization_failure
            "40P01", // deadlock_detected
            "55P03"  // lock_not_available
    );

    private DeadlockRetryHarness() {
    }

    public static void main(String[] args) {
        DbProperties properties = DbProperties.fromEnvironment();
        DatabaseConfig databaseConfig = new DatabaseConfig(properties);

        int maxAttempts = parseIntArg(args, "--attempts=", Math.max(properties.sqlRetryMaxAttempts(), 3));
        long baseDelayMillis = parseLongArg(args, "--base-delay-ms=", Math.max(properties.sqlRetryBaseDelayMillis(), 75L));
        long lockHoldMillis = parseLongArg(args, "--lock-hold-ms=", 250L);

        if (!isDatabaseReachable(databaseConfig)) {
            log.warn("PostgreSQL not reachable. Skipping deadlock harness run.");
            return;
        }

        initializeLabTable(databaseConfig);

        CountDownLatch startGate = new CountDownLatch(1);
        ExecutorService workers = Executors.newFixedThreadPool(2);

        try {
            Future<WorkerResult> first = workers.submit(() -> runWorker(
                    "worker-A",
                    1,
                    2,
                    lockHoldMillis,
                    maxAttempts,
                    baseDelayMillis,
                    startGate,
                    databaseConfig
            ));

            Future<WorkerResult> second = workers.submit(() -> runWorker(
                    "worker-B",
                    2,
                    1,
                    lockHoldMillis,
                    maxAttempts,
                    baseDelayMillis,
                    startGate,
                    databaseConfig
            ));

            log.info("Starting contention run", "lockHoldMs", lockHoldMillis, "maxAttempts", maxAttempts);
            startGate.countDown();

            WorkerResult firstResult = first.get();
            WorkerResult secondResult = second.get();

            log.info("Worker result", "worker", firstResult.workerName(), "success", firstResult.success(),
                    "attemptsUsed", firstResult.attemptsUsed(), "lastSqlState", firstResult.lastSqlState());
            log.info("Worker result", "worker", secondResult.workerName(), "success", secondResult.success(),
                    "attemptsUsed", secondResult.attemptsUsed(), "lastSqlState", secondResult.lastSqlState());

            int balance1 = readBalance(databaseConfig, 1);
            int balance2 = readBalance(databaseConfig, 2);
            log.info("Final balances", "account1", balance1, "account2", balance2);
        } catch (Exception exception) {
            log.error("Deadlock harness failed", exception);
        } finally {
            workers.shutdown();
            try {
                if (!workers.awaitTermination(5, TimeUnit.SECONDS)) {
                    workers.shutdownNow();
                }
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                workers.shutdownNow();
            }
        }
    }

    private static WorkerResult runWorker(String workerName,
                                          int firstAccountId,
                                          int secondAccountId,
                                          long lockHoldMillis,
                                          int maxAttempts,
                                          long baseDelayMillis,
                                          CountDownLatch startGate,
                                          DatabaseConfig databaseConfig) {
        try {
            startGate.await();
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            return WorkerResult.failed(workerName, 0, "INTERRUPTED", "Interrupted before start");
        }

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                executeContentionTransaction(databaseConfig, firstAccountId, secondAccountId, lockHoldMillis);
                return WorkerResult.success(workerName, attempt);
            } catch (SQLException sqlException) {
                String sqlState = sqlException.getSQLState();
                if (isRetryable(sqlState) && attempt < maxAttempts) {
                    long delayMillis = baseDelayMillis * attempt;
                    log.warn("Retrying contention transaction",
                            "worker", workerName,
                            "sqlState", sqlState,
                            "attempt", attempt,
                            "delayMs", delayMillis);
                    sleepQuietly(delayMillis);
                    continue;
                }
                return WorkerResult.failed(workerName,
                        attempt,
                        sqlState,
                        sqlException.getMessage());
            } catch (RuntimeException runtimeException) {
                return WorkerResult.failed(workerName,
                        attempt,
                        "RUNTIME",
                        runtimeException.getMessage());
            }
        }

        return WorkerResult.failed(workerName, maxAttempts, "UNKNOWN", "Exhausted attempts");
    }

    private static void executeContentionTransaction(DatabaseConfig databaseConfig,
                                                     int firstAccountId,
                                                     int secondAccountId,
                                                     long lockHoldMillis) throws SQLException {
        try (Connection connection = databaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try {
                lockRow(connection, firstAccountId);
                sleepForLockHold(lockHoldMillis);
                lockRow(connection, secondAccountId);
                incrementBalance(connection, firstAccountId);
                incrementBalance(connection, secondAccountId);
                connection.commit();
            } catch (SQLException sqlException) {
                rollbackQuietly(connection);
                throw sqlException;
            } catch (RuntimeException runtimeException) {
                rollbackQuietly(connection);
                throw runtimeException;
            } finally {
                try {
                    connection.setAutoCommit(true);
                } catch (SQLException ignored) {
                    // best effort in finally block
                }
            }
        }
    }

    private static void lockRow(Connection connection, int accountId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(LOCK_ROW)) {
            statement.setInt(1, accountId);
            try (ResultSet ignored = statement.executeQuery()) {
                // row lock acquired by FOR UPDATE
            }
        }
    }

    private static void incrementBalance(Connection connection, int accountId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INCREMENT_BALANCE)) {
            statement.setInt(1, accountId);
            statement.executeUpdate();
        }
    }

    private static void initializeLabTable(DatabaseConfig databaseConfig) {
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement createStatement = connection.prepareStatement(CREATE_TABLE);
             PreparedStatement upsertStatement = connection.prepareStatement(UPSERT_SEED)) {
            createStatement.execute();

            upsertStatement.setInt(1, 1);
            upsertStatement.setInt(2, 100);
            upsertStatement.executeUpdate();

            upsertStatement.setInt(1, 2);
            upsertStatement.setInt(2, 100);
            upsertStatement.executeUpdate();
        } catch (SQLException sqlException) {
            throw new DatabaseException("Failed to initialize deadlock lab", sqlException);
        }
    }

    private static int readBalance(DatabaseConfig databaseConfig, int accountId) {
        try (Connection connection = databaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(READ_BALANCE)) {
            statement.setInt(1, accountId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    return -1;
                }
                return resultSet.getInt("balance");
            }
        } catch (SQLException sqlException) {
            throw new DatabaseException("Failed to read deadlock lab balance", sqlException);
        }
    }

    private static boolean isDatabaseReachable(DatabaseConfig databaseConfig) {
        try (Connection connection = databaseConfig.getConnection()) {
            return connection.isValid(2);
        } catch (SQLException | RuntimeException exception) {
            return false;
        }
    }

    private static boolean isRetryable(String sqlState) {
        return sqlState != null && RETRYABLE_SQL_STATES.contains(sqlState);
    }

    private static void rollbackQuietly(Connection connection) {
        try {
            connection.rollback();
        } catch (SQLException ignored) {
            // keep the original failure
        }
    }

    private static void sleepForLockHold(long lockHoldMillis) throws SQLException {
        try {
            Thread.sleep(lockHoldMillis);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new SQLException("Interrupted while holding row lock", "57014", interruptedException);
        }
    }

    private static void sleepQuietly(long delayMillis) {
        try {
            Thread.sleep(delayMillis);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }

    private static int parseIntArg(String[] args, String prefix, int defaultValue) {
        for (String arg : args) {
            if (arg.startsWith(prefix)) {
                String value = arg.substring(prefix.length());
                try {
                    return Integer.parseInt(value);
                } catch (NumberFormatException ignored) {
                    return defaultValue;
                }
            }
        }
        return defaultValue;
    }

    private static long parseLongArg(String[] args, String prefix, long defaultValue) {
        for (String arg : args) {
            if (arg.startsWith(prefix)) {
                String value = arg.substring(prefix.length());
                try {
                    return Long.parseLong(value);
                } catch (NumberFormatException ignored) {
                    return defaultValue;
                }
            }
        }
        return defaultValue;
    }

    private record WorkerResult(String workerName,
                                boolean success,
                                int attemptsUsed,
                                String lastSqlState,
                                String details) {
        private static WorkerResult success(String workerName, int attemptsUsed) {
            return new WorkerResult(workerName, true, attemptsUsed, "NONE", "completed");
        }

        private static WorkerResult failed(String workerName,
                                           int attemptsUsed,
                                           String sqlState,
                                           String details) {
            return new WorkerResult(workerName, false, attemptsUsed, sqlState, details);
        }
    }
}

