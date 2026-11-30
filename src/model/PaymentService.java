package model;

public class PaymentService {
    private PaymentProcessor processor;

    public PaymentService(PaymentProcessor processor) {
        this.processor = processor;
    }

    public Payment pay(Booking booking, String method) {
        Payment payment = new Payment(booking, method);
        boolean success = processor.pay(payment.getAmount(), method);
        if (success) {
            payment.markAsPaid();
        }
        return payment;
    }
}