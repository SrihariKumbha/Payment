package payment.logging;

import java.util.logging.Level;
import java.util.logging.Logger;

final class JulAppLogger implements AppLogger {
    private final Logger logger;
    private final String sourceClassName;

    JulAppLogger(Logger logger, String sourceClassName) {
        this.logger = logger;
        this.sourceClassName = sourceClassName;
    }

    @Override
    public void info(String message) {
        logger.logp(Level.INFO, sourceClassName, "", message);
    }

    @Override
    public void warn(String message) {
        logger.logp(Level.WARNING, sourceClassName, "", message);
    }

    @Override
    public void error(String message) {
        logger.logp(Level.SEVERE, sourceClassName, "", message);
    }

    @Override
    public void error(String message, Throwable throwable) {
        logger.logp(Level.SEVERE, sourceClassName, "", message, throwable);
    }
}

