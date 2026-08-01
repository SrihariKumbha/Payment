package payment.reporting;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyReport(LocalDate date,
                          int totalTransactions,
                          int successCount,
                          int failedCount,
                          BigDecimal totalProcessedAmount) {
}

