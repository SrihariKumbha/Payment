package payment.notification;

import payment.logging.AppLogger;
import payment.logging.AppLoggerFactory;

import java.util.Queue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class NotificationService {
    private static final AppLogger log = AppLoggerFactory.getLogger(NotificationService.class);

    private final BlockingQueue<NotificationMessage> notificationQueue;
    private final ExecutorService notificationWorker;
    private final AtomicBoolean running = new AtomicBoolean(false);

    public NotificationService(int queueCapacity) {
        this.notificationQueue = new LinkedBlockingQueue<>(queueCapacity);
        this.notificationWorker = Executors.newSingleThreadExecutor(r -> {
            Thread thread = new Thread(r);
            thread.setName("notification-worker");
            return thread;
        });
    }

    public void start() {
        if (running.compareAndSet(false, true)) {
            notificationWorker.submit(this::consumeNotifications);
        }
    }

    public void queueNotification(NotificationMessage message) {
        if (message == null) {
            log.warn("Ignoring null notification message");
            return;
        }

        try {
            boolean queued = notificationQueue.offer(message);
            if (!queued) {
                log.error("Notification queue is full", "transactionId", message.transactionId());
            }
        } catch (RuntimeException runtimeException) {
            log.error("Failed to enqueue notification for transaction=" + message.transactionId(), runtimeException);
        }
    }

    public Queue<NotificationMessage> queueView() {
        return notificationQueue;
    }

    public void stop() {
        running.set(false);
        notificationWorker.shutdown();
        try {
            if (!notificationWorker.awaitTermination(3, TimeUnit.SECONDS)) {
                notificationWorker.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            notificationWorker.shutdownNow();
        }
    }

    private void consumeNotifications() {
        while (running.get() || !notificationQueue.isEmpty()) {
            try {
                NotificationMessage message = notificationQueue.poll(500, TimeUnit.MILLISECONDS);
                if (message == null) {
                    continue;
                }
                log.info("Sending notification",
                        "userId", message.userId(),
                        "transactionId", message.transactionId(),
                        "status", message.status(),
                        "email", message.targetEmail());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception ex) {
                log.error("Notification worker failed", ex);
            }
        }
    }
}


