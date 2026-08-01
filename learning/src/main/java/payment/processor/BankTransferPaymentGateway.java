package payment.processor;

import payment.model.PaymentTransaction;

import java.util.concurrent.ThreadLocalRandom;

public class BankTransferPaymentGateway implements PaymentGateway {
    @Override
    public GatewayResult process(PaymentTransaction transaction) {
        simulateLatency(400, 900);
        boolean approved = ThreadLocalRandom.current().nextInt(100) > 20;
        return approved ? GatewayResult.approved() : GatewayResult.declined("Beneficiary bank did not confirm settlement");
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


