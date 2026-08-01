package payment.processor;

import payment.model.PaymentTransaction;

import java.util.concurrent.ThreadLocalRandom;

public class UpiPaymentGateway implements PaymentGateway {
    @Override
    public GatewayResult process(PaymentTransaction transaction) {
        simulateLatency(80, 250);
        boolean approved = ThreadLocalRandom.current().nextInt(100) > 6;
        return approved ? GatewayResult.approved() : GatewayResult.declined("UPI handle is temporarily unavailable");
    }

    private void simulateLatency(int minMillis, int maxMillis) {
        try {
            int sleepMillis = ThreadLocalRandom.current().nextInt(minMillis, maxMillis + 1);
            Thread.sleep(sleepMillis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}


