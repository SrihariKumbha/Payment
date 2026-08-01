package payment.processor;

import payment.model.PaymentTransaction;

import java.util.concurrent.ThreadLocalRandom;

public class CardPaymentGateway implements PaymentGateway {
    @Override
    public GatewayResult process(PaymentTransaction transaction) {
        simulateLatency(150, 450);
        boolean approved = ThreadLocalRandom.current().nextInt(100) > 12;
        return approved ? GatewayResult.approved() : GatewayResult.declined("Card issuer declined transaction");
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


