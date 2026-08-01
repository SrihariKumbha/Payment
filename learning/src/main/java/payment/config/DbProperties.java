package payment.config;

public record DbProperties(String url,
                           String username,
                           String password,
                           int sqlRetryMaxAttempts,
                           long sqlRetryBaseDelayMillis) {
    public static DbProperties fromEnvironment() {
        String defaultUrl = "jdbc:postgresql://localhost:5432/payment_db";
        String url = System.getenv().getOrDefault("PAYMENT_DB_URL", defaultUrl);
        String username = System.getenv().getOrDefault("PAYMENT_DB_USER", "postgres");
        String password = System.getenv().getOrDefault("PAYMENT_DB_PASSWORD", "postgres");
        int maxAttempts;
        long baseDelayMillis;

        try {
            maxAttempts = Integer.parseInt(System.getenv().getOrDefault("PAYMENT_DB_SQL_RETRY_MAX_ATTEMPTS", "4"));
        } catch (NumberFormatException ignored) {
            maxAttempts = 4;
        }

        try {
            baseDelayMillis = Long.parseLong(System.getenv().getOrDefault("PAYMENT_DB_SQL_RETRY_BASE_DELAY_MS", "75"));
        } catch (NumberFormatException ignored) {
            baseDelayMillis = 75L;
        }

        return new DbProperties(url, username, password, maxAttempts, baseDelayMillis);
    }
}

