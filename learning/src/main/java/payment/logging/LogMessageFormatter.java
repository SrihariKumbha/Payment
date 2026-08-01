package payment.logging;

final class LogMessageFormatter {
    private LogMessageFormatter() {
    }

    static String withContext(String message, Object... keyValues) {
        if (keyValues == null || keyValues.length == 0) {
            return message;
        }

        StringBuilder builder = new StringBuilder(message).append(" | ");
        for (int index = 0; index < keyValues.length; index += 2) {
            if (index > 0) {
                builder.append(' ');
            }

            Object key = keyValues[index];
            Object value = index + 1 < keyValues.length ? keyValues[index + 1] : "<missing>";
            builder.append(String.valueOf(key)).append('=').append(String.valueOf(value));
        }
        return builder.toString();
    }
}

