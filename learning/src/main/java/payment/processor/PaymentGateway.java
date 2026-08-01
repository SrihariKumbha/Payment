package payment.processor;

import payment.model.PaymentTransaction;

public interface PaymentGateway {
    GatewayResult process(PaymentTransaction transaction);
}

