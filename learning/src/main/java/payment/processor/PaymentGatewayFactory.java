package payment.processor;

import payment.model.PaymentMethod;

import java.util.EnumMap;
import java.util.Map;

public class PaymentGatewayFactory {
    private final Map<PaymentMethod, PaymentGateway> gatewayMap = new EnumMap<>(PaymentMethod.class);

    public PaymentGatewayFactory() {
        gatewayMap.put(PaymentMethod.CARD, new CardPaymentGateway());
        gatewayMap.put(PaymentMethod.UPI, new UpiPaymentGateway());
        gatewayMap.put(PaymentMethod.BANK_TRANSFER, new BankTransferPaymentGateway());
    }

    public PaymentGateway getGateway(PaymentMethod paymentMethod) {
        PaymentGateway gateway = gatewayMap.get(paymentMethod);
        if (gateway == null) {
            throw new IllegalArgumentException("Unsupported payment method: " + paymentMethod);
        }
        return gateway;
    }
}

