package payment.reporting;

import payment.logging.AppLogger;
import payment.logging.AppLoggerFactory;
import payment.model.PaymentStatus;
import payment.model.PaymentTransaction;
import payment.repository.TransactionRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ReportService {
    private static final AppLogger log = AppLoggerFactory.getLogger(ReportService.class);

    private final TransactionRepository transactionRepository;
    private final ScheduledExecutorService reportExecutor;

    public ReportService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
        this.reportExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r);
            thread.setName("report-worker");
            return thread;
        });
    }

    public void start(long initialDelaySeconds, long periodSeconds) {
        reportExecutor.scheduleAtFixedRate(this::generateCurrentDayReport,
                initialDelaySeconds,
                periodSeconds,
                TimeUnit.SECONDS);
    }

    public DailyReport generateReport(LocalDate date) {
        List<PaymentTransaction> transactions = new ArrayList<>(transactionRepository.findByDate(date));
        int total = transactions.size();
        int successCount = 0;
        int failedCount = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (PaymentTransaction transaction : transactions) {
            if (transaction.getStatus() == PaymentStatus.SUCCESS) {
                successCount++;
                totalAmount = totalAmount.add(transaction.getAmount());
            } else if (transaction.getStatus() == PaymentStatus.FAILED) {
                failedCount++;
            }
        }

        return new DailyReport(date, total, successCount, failedCount, totalAmount);
    }

    public void stop() {
        reportExecutor.shutdown();
        try {
            if (!reportExecutor.awaitTermination(3, TimeUnit.SECONDS)) {
                reportExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            reportExecutor.shutdownNow();
        }
    }

    private void generateCurrentDayReport() {
        try {
            DailyReport report = generateReport(LocalDate.now(ZoneOffset.UTC));
            log.info("Daily report generated",
                    "date", report.date(),
                    "total", report.totalTransactions(),
                    "success", report.successCount(),
                    "failed", report.failedCount(),
                    "amount", report.totalProcessedAmount());
        } catch (Exception ex) {
            log.error("Report generation failed", ex);
        }
    }
}



