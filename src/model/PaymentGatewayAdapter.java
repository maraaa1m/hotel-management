package model;

import external.ExternalPaymentGateway;

public class PaymentGatewayAdapter implements PaymentProcessor {
    private ExternalPaymentGateway gateway;

    public PaymentGatewayAdapter(ExternalPaymentGateway gateway) {
        this.gateway = gateway;
    }

    @Override
    public boolean pay(double amount, String method) {
        long cents = Math.round(amount * 100);
        String token = "tok_" + method.trim();
        int status = gateway.makeTransaction(cents, "USD", token);
        return status == 0;
    }
}