package payment.logging;

import java.util.logging.Logger;

public final class AppLoggerFactory {
    private AppLoggerFactory() {
    }

    public static AppLogger getLogger(Class<?> ownerType) {
        return new JulAppLogger(Logger.getLogger(ownerType.getName()), ownerType.getName());
    }
}

