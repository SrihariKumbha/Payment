package payment.processor;

public record GatewayResult(boolean success, String failureReason) {
    public static GatewayResult approved() {
        return new GatewayResult(true, null);
    }

    public static GatewayResult declined(String reason) {
        return new GatewayResult(false, reason);
    }
}


