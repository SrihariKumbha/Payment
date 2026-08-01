package payment.logging;

public interface AppLogger {
    void info(String message);

    void warn(String message);

    void error(String message);

    void error(String message, Throwable throwable);

    default void info(String message, Object... keyValues) {
        info(LogMessageFormatter.withContext(message, keyValues));
    }

    default void warn(String message, Object... keyValues) {
        warn(LogMessageFormatter.withContext(message, keyValues));
    }

    default void error(String message, Object... keyValues) {
        error(LogMessageFormatter.withContext(message, keyValues));
    }
}

